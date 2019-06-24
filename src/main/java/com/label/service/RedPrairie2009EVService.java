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
public class RedPrairie2009EVService {

	private static final Log log = LogFactory.getLog(RedPrairie2009EVService.class);
	private static final String LODNUM = "lodnum";
	private static final String ORGCOD = "orgcod";
	private static final String QTY = "qty";
	private static final String BTCUST = "btcust";
	private static final String STCUST = "stcust";

	@Autowired
	private YAMLConfig yamlConfig;
	
	public List<DateCode> getPickDetailsByDelivery(String deliveryNo, String deliveryLineNo) {
		MocaConnection conn = null;
		List<DateCode> dateCodeList = new ArrayList<DateCode>();
		try {
			conn = this.getRedPrairieConnection();

			MocaResults results = 
					conn.executeCommandWithArgs(MOCA_GET_PICK_DETAILS_BY_DELIVERY.replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
			while (results.next()) {
				DateCode dateCode = new DateCode();
				//dateCode.setDateCode(cleanNonAsciiAndTrim(results.getString(RedPrairieService.INV_ATTR_STR1)));
				dateCode.setQuantity(new Integer(results.getInt(RedPrairie2009EVService.QTY)));
				System.out.println("quantity++++++"+results.getInt(RedPrairie2009EVService.QTY));
				dateCode.setCoo(cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.ORGCOD)));
				System.out.println("coo++++++++"+cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.ORGCOD)));
				dateCode.setLoadId(cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.LODNUM)));
				System.out.println("loadID++++++++++++++++++++"+cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.LODNUM)));
				dateCode.setBillToCustomer(cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.BTCUST)));
				System.out.println("bill to customer++++++++"+cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.BTCUST)));
				dateCode.setShipToCustomer(cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.STCUST)));
				System.out.println("ship to Customer++++++"+cleanNonAsciiAndTrim(results.getString(RedPrairie2009EVService.STCUST)));
				dateCodeList.add(dateCode);
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			// No need log an error this is expected for non RPM orders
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

	private MocaConnection getRedPrairieConnection() {
		MocaConnection conn = null;
		try {
			conn = ConnectionUtils.createConnection(yamlConfig.getRedprairie2009EVUrl(), null);
			ConnectionUtils.login(conn, yamlConfig.getRedprairie2009EVUser(), yamlConfig.getRedprairie2009EVPassword());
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
		"[select iv.lodnum, iv.orgcod, sum(iv.untqty) as qty , od.btcust, od.stcust "
		 + "from shipment_line sl "
		 + "inner join inventory_view iv on iv.ship_line_id = sl.ship_line_id "
		 + "inner join ord od on od.ordnum = sl.ordnum "
		 + "where sl.ordnum = '@ordnum' and sl.ordlin = '@ordlin' "
		 + "group by iv.lodnum, iv.orgcod, od.btcust, od.stcust]";
}
