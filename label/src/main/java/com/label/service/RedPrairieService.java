package com.label.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.LabelNote;
import com.label.domain.LabelType;
import com.label.domain.User;
import com.label.mapper.LabelDao;
import com.label.model.DateCode;
import com.label.springconfig.YAMLConfig;
import com.redprairie.moca.MocaResults;
import com.redprairie.moca.client.ConnectionUtils;
import com.redprairie.moca.client.MocaConnection;

@Component
public class RedPrairieService {

	private static final Log log = LogFactory.getLog(RedPrairieService.class);
	private static final String INV_ATTR_STR1 = "inv_attr_str1"; // DATE_CODE
	private static final String INV_ATTR_STR2 = "inv_attr_str2"; // LOAD_ID
	private static final String LOTNUM = "lotnum";
	private static final String ORGCOD = "orgcod";
	private static final String UNTQTY = "untqty";
	private static final String SHTDESC = "short_desc";
	private static final String NOTTXT = "nottxt";
	private static final String BTCUST = "btcust";
	private static final String STCUST = "stcust";
	private static final String UC_SOLD_TO = "uc_sold_to";		// QC 47471 - ME: 07/13/2021
	private static final String NOTLIN = "notlin";
	private static final String NOTTYP = "nottyp";
	private static final String LODNUM = "lodnum";
	private static final String BATCH = "batchNo";
	// ME: 08/07/2019 - Added for these 2 new attributes
	private static final String CASE_IDENTIFIER = "subnum";
	private static final String PIECE_IDENTIFITER = "dtlnum";
	// DC: QC-41072
	private static final String MULTIPLE_DC_FLAG="multipleDCFlag";
	// QC 41477
	private static final String SHIP_LINE_ID="ship_line_id";
	// QC 47100
	private static final String SHC = "vc_special_handling_cd";
	@Autowired
	private YAMLConfig yamlConfig;
	@Autowired
	private LabelDao labelDao;

	public List<DateCode> getPickDetailsByDelivery(String deliveryNo, String deliveryLineNo) {
		
		MocaConnection conn = null;
		List<DateCode> dateCodeList = new ArrayList<DateCode>();
		try {
			conn = this.getNewRedPrairieConnection();
			//
			MocaResults results = conn.executeCommandWithArgs(MOCA_GET_PICK_DETAILS_BY_DELIVERY.replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
			while (results.next()) {
				DateCode dateCode = new DateCode();
				dateCode.setBatch(cleanNonAsciiAndTrim(results.getString(RedPrairieService.BATCH)));
				dateCode.setDateCode(cleanNonAsciiAndTrim(results.getString(RedPrairieService.INV_ATTR_STR1)));
				// QC 44635 - If coming from RP12 and it's 5001 then convert it to be '----'.
				if(dateCode.getDateCode().equals("5001")) {
					System.out.println(" | 5001 date code coming from RP12 - Converting to ---- now...");
					dateCode.setDateCode("----");
				}
				dateCode.setLotCode(StringUtils.replace(cleanNonAsciiAndTrim(results.getString(RedPrairieService.LOTNUM)), "-", ""));
				dateCode.setQuantity(new Integer(results.getInt(RedPrairieService.UNTQTY)));
				dateCode.setCoo(cleanNonAsciiAndTrim(results.getString(RedPrairieService.ORGCOD)));
				// dateCode.setLoadId(cleanNonAsciiAndTrim(results.getString(RedPrairieService.INV_ATTR_STR2)));
				dateCode.setLoadId(cleanNonAsciiAndTrim(results.getString(RedPrairieService.LODNUM)));
				//QC 47600 - Commented Bill To, Ship To and Sold To. This will comes from IN_LOG301 service
				/*dateCode.setBillToCustomer(cleanNonAsciiAndTrim(results.getString(RedPrairieService.BTCUST)));
				dateCode.setShipToCustomer(cleanNonAsciiAndTrim(results.getString(RedPrairieService.STCUST)));
				// ME: 07/13/2021 - QC 47471 
				dateCode.setSoldToCustomer(cleanNonAsciiAndTrim(results.getString(RedPrairieService.UC_SOLD_TO)));*/
				// ME: 08/07/2019 - Added for these 2 new attributes
				dateCode.setCaseIdentifier(cleanNonAsciiAndTrim(results.getString(RedPrairieService.CASE_IDENTIFIER)));
				dateCode.setPieceIdentifier(
						cleanNonAsciiAndTrim(results.getString(RedPrairieService.PIECE_IDENTIFITER)));
				// QC 41477
				dateCode.setShipLineId(cleanNonAsciiAndTrim(results.getString(RedPrairieService.SHIP_LINE_ID)));
				// DC: QC-41072
				dateCode.setDateCodeFlag(new Integer(results.getInt(RedPrairieService.MULTIPLE_DC_FLAG))==0?"N":"Y");
				dateCodeList.add(dateCode);
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			// No need log an error this is expected for non RPM orders
		} catch (Exception e) {
			log.error("Problem getting pick data for " + deliveryNo + " " + deliveryLineNo, e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}
	//	getRPdata(deliveryNo, deliveryLineNo);
		return dateCodeList;
	}

	public List<LabelNote> getLabelNotesByDelivery(String deliveryNo, String deliveryLineNo) {

		MocaConnection conn = null;
		List<LabelNote> labelNoteList = new ArrayList<LabelNote>();
		try {
			conn = this.getNewRedPrairieConnection();
			// ME: 05/19/2021 per Jeff Kitch.
			MocaResults results = conn.executeCommandWithArgs(MOCA_GET_LABEL_NOTES_BY_DELIVERY_NO_NEW.replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
			while (results.next()) {
				LabelNote labelNote = new LabelNote();
				labelNote.setNoteLine(cleanNonAsciiAndTrim(results.getString(RedPrairieService.NOTLIN)));
				labelNote.setNoteText(cleanNonAsciiAndTrim(results.getString(RedPrairieService.NOTTXT)));
				labelNote.setNoteType(cleanNonAsciiAndTrim(results.getString(RedPrairieService.NOTTYP)));
				labelNote.setShortDesc(cleanNonAsciiAndTrim(results.getString(RedPrairieService.SHTDESC)));
				
				labelNoteList.add(labelNote);
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			// No need log an error this is expected for non RPM orders
		} catch (Exception e) {
			log.error("Problem getting pick data for " + deliveryNo + " " + deliveryLineNo, e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}
		//getRPdata(deliveryNo, deliveryLineNo);
		return labelNoteList;
	}
	
	
	/**
	 * QC 47100 - Now pulling SHC from RP12 for RP12 DOs.  06/08/2021  
	 * <br>
	 * @param deliveryNo (String)
	 * @param deliveryLineNo (String)
	 * @author 019569
	 * @return Empty String if null or String value.
	 */
	public String getRP12_SHC(String deliveryNo, String deliveryLineNo) {
		MocaConnection conn = null;
		String retVal = "";
		try {
			conn = this.getNewRedPrairieConnection();
			MocaResults results = conn.executeCommandWithArgs(MOCA_GET_SHC.replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
			if (results.next()) {
				retVal = (String)cleanNonAsciiAndTrim(results.getString(RedPrairieService.SHC));
				if(retVal == null) {
					retVal = "";
				}
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			// No need log an error this is expected for non RPM orders
		} catch (Exception e) {
			log.error(" | Problem getting SHC from RP12 for " + deliveryNo + " " + deliveryLineNo, e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}
		return retVal;
	}
	
	//QC48068 start
	public Map<String,String> getDoByLoadNumberRP2021(String loadNo) {
		MocaConnection conn = null;
		Map<String,String> map= new HashMap<>();
		try {
			conn = this.getNewRedPrairieConnection();
			MocaResults results = conn.executeCommandWithArgs(MOCA_GET_DO_BY_LOADNUMBER.replaceAll("@subnum", loadNo));
			while (results.next()) {
				map.put("do", cleanNonAsciiAndTrim(results.getString("DO")));
				map.put("line", cleanNonAsciiAndTrim(results.getString("DOLine")));
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			log.error(" | No Data returned from RP for loadNo: " + loadNo , nfe);
		} catch (Exception e) {
			log.error(" | Problem getting do from RP12 for loadNo:" + loadNo , e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}
		System.out.println("MAP***"+map);
		return map;
	}
	//QC48068 end 
	/*
	 * MocaResults results =
	 * conn.executeCommandWithArgs(MOCA_GET_LABEL_NOTES_BY_DELIVERY
	 * .replaceAll("@ordnum", deliveryNo).replaceAll("@ordlin", deliveryLineNo));
	 * System.out.println(" @ @ @ @ middle3 @ @ @ @ ");
	 * 
	 * // String labelNote = null; String labelNote = null; //
	 * System.out.println(" - - - - results1- - - - " + results1); //
	 * System.out.println(" @ @ @ @ result @ @ @ @ " + results); while
	 * (results.next()) { System.out.println(" @ @ @ @ result @ @ @ @ " + results +
	 * "--TEXT--" +
	 * cleanNonAsciiAndTrim(results.getString(RedPrairieService.NOTTXT)) +
	 * "--DESC--"+
	 * cleanNonAsciiAndTrim(results.getString(RedPrairieService.SHTDESC)));
	 * labelNote =
	 * cleanNonAsciiAndTrim(results.getString(RedPrairieService.NOTTXT)); labelNote
	 * += " " +cleanNonAsciiAndTrim(results.getString(RedPrairieService.SHTDESC));
	 * System.out.println(" @ @ @ @ result @ @ @ @ " + labelNote); if
	 * (StringUtils.isNoneBlank(labelNote)) returnList.add(labelNote); }
	 * 
	 * } catch (com.redprairie.moca.NotFoundException nfe) { // No need log an error
	 * this is expected for non RPM orders } catch (Exception e) {
	 * log.error("Problem getting label notes for " + deliveryNo + " " +
	 * deliveryLineNo, e); } finally { this.closeRedPrairieConnection(conn); }
	 * return returnList; }
	 */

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
			conn = ConnectionUtils.createConnection(labelDao.getRedprairie2012Url(), null);//QC 48843 changed yamlconfig to labelDao
			ConnectionUtils.login(conn, labelDao.getRedprairie2012User(), labelDao.getRedprairie2012Password());//QC 48843 changed yamlconfig to labelDao
		System.out.println(labelDao.getRedprairie2012User().toString() + ' ' + labelDao.getRedprairie2012Password().toString());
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

	/* POC method: dont forget to remove */
	public void getRPdata(String deliveryNo, String deliveryLineNo) {
		
		MocaConnection conn = null;
		List<DateCode> dateCodeList = new ArrayList<DateCode>();
		try {
			conn = this.getNewRedPrairieConnection();

			MocaResults results = conn.executeCommandWithArgs(
					"[select id.inv_attr_str1, id.lotnum, id.orgcod, id.untqty, iv.lodnum, od.wh_id,od.btcust, od.stcust,pd.ordnum, pd.ordlin from pckwrk_dtl pd inner join invdtl id on id.wrkref = pd.wrkref inner join ord od on pd.ordnum = od.ordnum inner join inventory_view iv on iv.wrkref = pd.wrkref where rownum<=20 and pd.ordnum = '8009055176']");
			while (results.next()) {
				/*
				 * DateCode dateCode = new DateCode();
				 * dateCode.setDateCode(cleanNonAsciiAndTrim(results.getString(RedPrairieService
				 * .INV_ATTR_STR1)));
				 * dateCode.setLotCode(StringUtils.replace(cleanNonAsciiAndTrim(results.
				 * getString(RedPrairieService.LOTNUM)), "-", "")); dateCode.setQuantity(new
				 * Integer(results.getInt(RedPrairieService.UNTQTY)));
				 * dateCode.setCoo(cleanNonAsciiAndTrim(results.getString(RedPrairieService.
				 * ORGCOD)));
				 * dateCode.setLoadId(cleanNonAsciiAndTrim(results.getString(RedPrairieService.
				 * INV_ATTR_STR2))); dateCodeList.add(dateCode);
				 */
				for (int i = 0; i < results.getColumnCount(); i++) {
					System.out.println("col>>>" + results.getColumnName(i));
					System.out.println("val>>>" + results.getValue(results.getColumnName(i)));
				}
			}
		} catch (com.redprairie.moca.NotFoundException nfe) {
			// No need log an error this is expected for non RPM orders
			nfe.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
			log.error("Problem getting pick data for " + deliveryNo + " " + deliveryLineNo, e);
		} finally {
			this.closeRedPrairieConnection(conn);
		}

	}

	public void updateWMS(String caseIdentifier, String whId) {

		MocaConnection conn = null;
		List<DateCode> dateCodeList = new ArrayList<DateCode>();
		try {
			conn = this.getNewRedPrairieConnection();
		//	System.out.println("executing::"
		//			+ MOCA_UPDATE_WMS_COMMAND.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId));
		//	MocaResults results = conn.executeCommandWithArgs(
		//			MOCA_UPDATE_WMS_COMMAND.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId));
			
			System.out.println("executing:"+MOCA_UPDATE_WMS_COMMAND_2.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId));
			MocaResults results = conn.executeCommandWithArgs(MOCA_UPDATE_WMS_COMMAND_2.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId));

		} catch (com.redprairie.moca.NotFoundException nfe) {
			// remove
			nfe.printStackTrace();
		} catch (Exception e) {
			log.error(e.getMessage());
		} finally {
			this.closeRedPrairieConnection(conn);
		}
		System.out.println("done updating");
	}

	/**
	 * ME: 02/07/2020 - New method to pass employee id to RP - Testing with Mike D.
	 * @param caseIdentifier (String)
	 * @param whId (String)
	 * @param user (User)
	 */
	public void updateWMS3(String caseIdentifier, String whId, User user) {
		MocaConnection conn = null;
		try {
			conn = this.getNewRedPrairieConnection();
			
			System.out.println(" | Executing:"+MOCA_UPDATE_WMS_COMMAND_3.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId).replaceAll("@USR_ID",user.getAvnetGlobalUserId()));
			MocaResults results = conn.executeCommandWithArgs(MOCA_UPDATE_WMS_COMMAND_3.replaceAll("@LOADNUM", caseIdentifier).replaceAll("@WHNAME", whId).replaceAll("@USR_ID", user.getAvnetGlobalUserId()));

		} catch (com.redprairie.moca.NotFoundException nfe) {
			nfe.printStackTrace();
		} catch (Exception e) {
			log.error(e.getMessage());
		} finally {
			this.closeRedPrairieConnection(conn);
			System.out.println(" | Execution Completed");
		}
	}

	/**
	 * ME: 08/07/2019 - Added to correct issue with using inventory_view. No need
	 * for that. Also added additional data in case we need it!<br>
	 * ME: 07/13/2021 - Added o.rtcust (route to) to this SQL per QC 47471
	 * AND o.uc_sold_to (sold to) as well.
	 * ME: 08/12/2021 - Removed need for route to... no longer necessary!
	 */
	private static final String MOCA_GET_PICK_DETAILS_BY_DELIVERY = "[select p.ordnum, p.ordlin, p.wrkref, p.wrkref_dtl, p.wh_id, p.client_id, p.appqty"
			+ ", d.inv_attr_str1, d.lotnum, d.dtlnum, d.subnum, d.orgcod, d.untqty, d.inv_attr_str13 as batchNo, s.lodnum " // , o.btcust, o.stcust" // QC 47600 - removed two columns
			+ ", d.inv_attr_int1 as multipleDCFlag , p.ship_line_id "
//			+", o.uc_sold_to "  //QC47600 - Removed Sold to
			+ "from pckwrk_dtl p, invdtl d, invsub s, ord o "
			+ "where p.ordnum = '@ordnum' and p.ordlin = '@ordlin' "
			+ "and p.wrkref = d.wrkref and d.subnum = s.subnum " + "and o.ordnum = p.ordnum "
			+ "order by s.lodnum, d.dtlnum]";

	/*
	 * private static final String MOCA_GET_PICK_DETAILS_BY_DELIVERY =
	 * "[select id.inv_attr_str1, id.lotnum, id.orgcod, id.untqty, iv.lodnum, od.btcust, od.stcust "
	 * + "from pckwrk_dtl pd " + "inner join invdtl id on id.wrkref = pd.wrkref " +
	 * "inner join ord od on pd.ordnum = od.ordnum " +
	 * "inner join inventory_view iv on iv.wrkref = pd.wrkref " +
	 * "where pd.ordnum = '@ordnum' and pd.ordlin = '@ordlin']";
	 */
	/*
	 * private static final String MOCA_GET_PICK_DETAILS_BY_DELIVERY =
	 * "[select id.inv_attr_str1, id.lotnum, id.orgcod, id.untqty, id.inv_attr_str2, od.btcust, od.stcust "
	 * + "from pckwrk_dtl pd " + "inner join invdtl id on id.wrkref = pd.wrkref " +
	 * "inner join ord od on pd.ordnum = od.ordnum " +
	 * "inner join inventory_view iv on iv.wrkref = pd.wrkref " +
	 * "where pd.ordnum = '@ordnum' and pd.ordlin = '@ordlin']";
	 */
	//QC48068 start
	private static final String MOCA_GET_DO_BY_LOADNUMBER = "[select p.ordnum as DO, p.ordlin as DOLine from invdtl d, pckwrk_dtl p "
			+ " where d.wrkref_dtl = p.wrkref_dtl and d.subnum ='@subnum']";
	//QC48068 end
	
	private static final String MOCA_GET_LABEL_NOTES_BY_DELIVERY = "[select distinct n.notlin, n.nottxt "
			+ "from ord_line_note n where n.wh_id = 'USMC' and n.nottyp in ('I') "
			+ "and n.ordnum = '@ordnum' and n.ordlin = '@ordlin' order by n.notlin]";
	private static final String MOCA_GET_LABEL_NOTES_BY_DELIVERY_NO = "[select notlin, nottyp, nottxt, decode(nottyp, 'I', 'LABELS', 'A', 'PACKING', 'OTHER') as short_desc "
			+ "from ord_line_note where ordnum = '@ordnum' and ordlin = '@ordlin' "
			+ "and nottyp in ('A','I') minus select notlin, nottyp, nottxt, decode(nottyp, 'I', 'LABELS', 'A', 'PACKING', 'OTHER') as short_desc "
			+ "from ord_note where ordnum = '@ordnum' and nottyp in ('A','I') order by notlin]";
	
	/**
	 * QC 46650 
	 */
	private static final String MOCA_GET_LABEL_NOTES_BY_DELIVERY_NO_NEW = "[select notlin, nottyp, '(H) '||nottxt as nottxt, decode(substr(nottyp,1,1), 'I', 'LABELS', 'A', 'PACKING', 'OTHER') as short_desc "
			+ "from ord_note where ordnum = '@ordnum' and (nottyp like 'A%' or nottyp like 'I%') "
			+ "union " 
			+ "select notlin, nottyp, '(L) '||nottxt as nottxt, decode(substr(nottyp,1,1), 'I', 'LABELS', 'A', 'PACKING', 'OTHER') as short_desc " 
			+ "from ord_line_note where ordnum = '@ordnum' and ordlin = '@ordlin' " 
			+ "and (nottyp like 'A%' or nottyp like 'I%')]";
	
	
	/**
	 * ME: 06/08/2021 - QC 47100 - Query to get SHC from RP12
	 */
	private static final String MOCA_GET_SHC = "[select distinct vc_special_handling_cd from ord_line where ordnum = '@ordnum' and ordlin = '@ordlin' and rownum = 1]";
	
	
	private static final String MOCA_UPDATE_WMS_COMMAND = "complete usr special handling where lodnum = '@LOADNUM' and wh_id = '@WHNAME'";
	
	private static final String MOCA_UPDATE_WMS_COMMAND_2 = "publish data where lodnum = '@LOADNUM' and wh_id = '@WHNAME' | complete usr special handling";
	
	private static final String MOCA_UPDATE_WMS_COMMAND_3 = "publish data where lodnum = '@LOADNUM' and wh_id = '@WHNAME' and sh_user_id = '@USR_ID' | complete usr special handling";
}