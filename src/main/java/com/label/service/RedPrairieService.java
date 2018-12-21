package com.label.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.model.DateCode;
import com.label.springconfig.YAMLConfig;
import com.redprairie.moca.MocaResults;
import com.redprairie.moca.client.ConnectionUtils;
import com.redprairie.moca.client.MocaConnection;

@Component
public class RedPrairieService {

	private static final Log log = LogFactory.getLog(RedPrairieService.class);
	private static final String INV_ATTR_STR1 = "inv_attr_str1";
	private static final String LOTNUM = "lotnum";
	private static final String ORGCOD = "orgcod";
	private static final String PCKQTY = "pckqty";
	
	@Autowired
	private YAMLConfig yamlConfig;
	
	public List<DateCode> getPickDetailsByDelivery(String deliveryNo, String deliveryLineNo) {
		MocaConnection conn = null;
		List<DateCode> dateCodeList = new ArrayList<DateCode>();
		try {
			conn = this.getNewRedPrairieConnection();

			MocaResults results = 
					conn.executeCommandWithArgs(MOCA_GET_PICK_DETAILS_BY_DELIVERY.replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
			while (results.next()) {
				DateCode dateCode = new DateCode();
				dateCode.setDateCode(cleanNonAsciiAndTrim(results.getString(RedPrairieService.INV_ATTR_STR1)));
				dateCode.setLotCode(StringUtils.replace(cleanNonAsciiAndTrim(results.getString(RedPrairieService.LOTNUM)), "-", ""));
				dateCode.setQuantity(new Integer(results.getInt(RedPrairieService.PCKQTY)));
				dateCode.setCoo(cleanNonAsciiAndTrim(results.getString(RedPrairieService.ORGCOD)));
				dateCodeList.add(dateCode);
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			log.error("No RPM pick data found for " + deliveryNo + " " + deliveryLineNo);
		} catch (Exception e) {
			log.error("Problem getting pick data for " + deliveryNo + " " + deliveryLineNo, e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}	
		return dateCodeList;
	}

	private String cleanNonAsciiAndTrim(String value) {
		if (StringUtils.isNotBlank(value)) {
			String newString = Normalizer.normalize(value, Normalizer.Form.NFD); // This strips accent characters
			return StringUtils.trimToEmpty(newString).replaceAll("[^\\p{ASCII}]", "");
		} else {
			return "";
		}
	}

	private MocaConnection getNewRedPrairieConnection() {
		MocaConnection conn = null;
		try {
			conn = ConnectionUtils.createConnection(yamlConfig.getRedprairie2012Url(), null);
			ConnectionUtils.login(conn, yamlConfig.getRedprairie2012User(), yamlConfig.getRedprairie2012Password());
		} catch (Exception e) {
			log.error("Error opening RP connection", e);
		}
		return conn;
	}
	
	private void closeRedPrairieConnection(MocaConnection conn) {
		if (conn != null) {
			try {
				ConnectionUtils.logout(conn);
				conn.close();
			} catch (Exception e) {
				log.error("Error closing RP connection", e);
			}
		}
	}
	
	private static final String MOCA_GET_PICK_DETAILS_BY_DELIVERY =
		"[select id.inv_attr_str1, id.lotnum, id.orgcod, sum(id.untqty) as pckqty "
		+ "from pckwrk_dtl pd "
		+ "inner join invdtl id on id.wrkref = pd.wrkref "
		+ "where pd.ordnum = '@ordnum' and pd.ordlin = '@ordlin' "
		+ "group by id.inv_attr_str1, id.lotnum, id.orgcod]";
}