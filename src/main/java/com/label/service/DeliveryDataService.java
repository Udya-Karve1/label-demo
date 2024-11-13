package com.label.service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.DateCodeStartDates;
import com.label.domain.User;
import com.label.mapper.LabelDao;
import com.label.model.DateCode;
import com.label.model.LabelPrintData;
import com.label.webservice.ECCShipLabelInstructionsVSClient;
import com.label.webservice.EvolveFreightCarrierVSClient;

import getECCShipLabelInstructions.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;
import getEvolveFreightCarrier.wsdl.ZPTPCARRIERFREIGHTResponse;
import getEvolveFreightCarrier.wsdl.ZSPTPFRECARRIERITM;

@Component
public class DeliveryDataService {

	private static final Log log = LogFactory.getLog(DeliveryDataService.class);
	
	private SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
	
	@Autowired
	ECCShipLabelInstructionsVSClient shipLabelClient;
	
	@Autowired
	EvolveFreightCarrierVSClient evolveFreightCarrierVSClient;
	
	@Autowired
	RedPrairieService redPrairieService;
	
	@Autowired
	RedPrairie2009EVService redPrairie2009EVService;
	
	@Autowired
	LabelDao labelDao;
	
	private static Map<String, String> rohsMap = new HashMap<String, String>();
	private static Map<String, String> greenMap = new HashMap<String, String>();
	private static Map<String, String> pbfreeMap = new HashMap<String, String>();
	
	static { 
		rohsMap.put("", "NODATA");
		rohsMap.put("+", "NODATA");
		rohsMap.put("-", "NODATA");
		rohsMap.put("R", "NODATA"); 	// This is not currently in RP12
		rohsMap.put("U", "NODATA");
		rohsMap.put("1", "YES1");
		rohsMap.put("2", "YES2");
		rohsMap.put("3", "YES3");
		rohsMap.put("4", "YES4");
		rohsMap.put("N", "NO");
		rohsMap.put("X", "EXEMPT");
		rohsMap.put("Y", "YES");		// This is not currently in RP12
		
		greenMap.put("", "NODATA");
		greenMap.put("+", "NODATA");
		greenMap.put("-", "NODATA");
		greenMap.put("G", "NODATA");	// This is not currently in RP12
		greenMap.put("U", "NODATA");
		greenMap.put("Y", "YES");
		greenMap.put("N", "NO");
		greenMap.put("X", "EXEMPT");
		
		pbfreeMap.put("", "NODATA");
		pbfreeMap.put("+", "NODATA");
		pbfreeMap.put("-", "NODATA");
		pbfreeMap.put("L", "NODATA");	// This is not currently in RP12 - in WBS
		pbfreeMap.put("U", "NODATA");	// This is not currently in RP12 - in WBS
		pbfreeMap.put("Y", "YES");		// in WBS
		pbfreeMap.put("N", "NO");		// in WBS
		pbfreeMap.put("X", "EXEMPT");	// in WBS
	}
	
	public LabelPrintData getData(String deliveryNo, String deliveryLineNo, User user) {
		LabelPrintData labelPrintData = new LabelPrintData();
		String pbFree = "";
		//redPrairieService.getRPdata(deliveryNo, deliveryLineNo);
		log.info(" 1 - START LOG301 processing...");
		ZLOG301ECCTOWBSSHPINSTResponse deliveryBySHC = shipLabelClient.call(deliveryNo, deliveryLineNo);
		if (deliveryBySHC == null || StringUtils.isBlank(deliveryBySHC.getEOUTPUT().getVBELN())) {
			return null;
		}
		labelPrintData.setDeliveryLineNumber(deliveryLineNo);
		
		labelPrintData.setCommodityCode(deliveryBySHC.getEOUTPUT().getCOMMCODE());
		labelPrintData.setCustomerNumber(deliveryBySHC.getEOUTPUT().getKUNNR());
		labelPrintData.setCustomerPartDesc(deliveryBySHC.getEOUTPUT().getARKTX());
		labelPrintData.setCustomerPartNumber(deliveryBySHC.getEOUTPUT().getMFGPNSP());
		labelPrintData.setPoNumber(deliveryBySHC.getEOUTPUT().getBSTKD());
		labelPrintData.setCustomerRef1(deliveryBySHC.getEOUTPUT().getZZCUSTREF01());
		labelPrintData.setCustomerRef2(deliveryBySHC.getEOUTPUT().getZZCUSTREF02());
		labelPrintData.setDeliveryCreationDate(parseDate(deliveryBySHC.getEOUTPUT().getERDAT()));
		labelPrintData.setDeliveryNumber(deliveryBySHC.getEOUTPUT().getVBELN());
		if (deliveryBySHC.getEOUTPUT().getQTY() != null) labelPrintData.setDeliveryQty(String.valueOf(deliveryBySHC.getEOUTPUT().getQTY().intValue()));
		labelPrintData.setDrawingNumber(deliveryBySHC.getEOUTPUT().getZZDAWN());
		labelPrintData.setGreen(greenMap.get(deliveryBySHC.getEOUTPUT().getMATGREEN()));
		labelPrintData.setInventoryPartNumber(deliveryBySHC.getEOUTPUT().getMATNR());
		labelPrintData.setMfgCode(deliveryBySHC.getEOUTPUT().getMFGCODE());
		labelPrintData.setMfgName(deliveryBySHC.getEOUTPUT().getMFGSNAME());
		//QC 48398
		//labelPrintData.setMfgPartNumber(deliveryBySHC.getEOUTPUT().getMFRPN());
		labelPrintData.setOrgMfgPartNumber(deliveryBySHC.getEOUTPUT().getMFRPN());
		//
		labelPrintData.setOrderType(deliveryBySHC.getEOUTPUT().getAUART());
		labelPrintData.setPartDesc(deliveryBySHC.getEOUTPUT().getCSTD1());
		//QC47600
		labelPrintData.setProcStrategyCd(deliveryBySHC.getEOUTPUT().getPRCCODE());
		labelPrintData.setSoldToAccNo(deliveryBySHC.getEOUTPUT().getSOLDTO());
		labelPrintData.setShipToAccNo(deliveryBySHC.getEOUTPUT().getSHIPTO());
		labelPrintData.setBillToAccNo(deliveryBySHC.getEOUTPUT().getBILLTO());
		labelPrintData.setVendorPartNo(deliveryBySHC.getEOUTPUT().getVENDPARTNO());
		//QC47600
		//QC 48398
		if (StringUtils.isNotBlank(labelPrintData.getProcStrategyCd())
				&& "ONP".equals(labelPrintData.getProcStrategyCd())
				&& StringUtils.isNotBlank(labelPrintData.getOrgMfgPartNumber())
				&& labelPrintData.getOrgMfgPartNumber().length() > 3) {
			// QC58727 -IF the first 3 digits of the ONP part is "LU_", then strip the "LU_"
			// from the mfg part number and pass the stripped part to the label, otherwise
			// just send the value to the label.
			if ("LU_".equalsIgnoreCase(labelPrintData.getOrgMfgPartNumber().substring(3))) {
				labelPrintData.setMfgPartNumber(labelPrintData.getOrgMfgPartNumber().substring(3));
			} else {
				labelPrintData.setMfgPartNumber(labelPrintData.getOrgMfgPartNumber());
			}
		} else {
			labelPrintData.setMfgPartNumber(labelPrintData.getOrgMfgPartNumber());
		}
		//
		pbFree = (String)deliveryBySHC.getEOUTPUT().getMATPBFREE();
		log.info("SAP Values - pbFree: "+(pbFree != null ? pbFree : "null from SAP")+" | green: "+(deliveryBySHC.getEOUTPUT().getMATGREEN() != null ? deliveryBySHC.getEOUTPUT().getMATGREEN() : "null from SAP")+" | rohs: "+(deliveryBySHC.getEOUTPUT().getMATROHS() != null ? deliveryBySHC.getEOUTPUT().getMATROHS() : "null from SAP"));
		labelPrintData.setPbfree(pbfreeMap.get(deliveryBySHC.getEOUTPUT().getMATPBFREE()));
		labelPrintData.setPoLineNumber(deliveryBySHC.getEOUTPUT().getPOSEX());
		labelPrintData.setReleaseNumber(deliveryBySHC.getEOUTPUT().getIHREZE());
		labelPrintData.setRohs(rohsMap.get(deliveryBySHC.getEOUTPUT().getMATROHS()));
		labelPrintData.setSalesOrderNumber(deliveryBySHC.getEOUTPUT().getSCN());
		labelPrintData.setShipFromCompany(deliveryBySHC.getEOUTPUT().getLGORT());
		labelPrintData.setShipmentLineNumber(deliveryBySHC.getEOUTPUT().getSHPPOSNR());
		labelPrintData.setShipToAddress1(deliveryBySHC.getEOUTPUT().getSHP2ADD1());
		labelPrintData.setShipToAddress2(deliveryBySHC.getEOUTPUT().getSHP2ADD2());
		labelPrintData.setShipToAddress3(deliveryBySHC.getEOUTPUT().getSHP2ADD3());
		labelPrintData.setShipToAttn(deliveryBySHC.getEOUTPUT().getSHP2ATTN());
		labelPrintData.setShipToCity(deliveryBySHC.getEOUTPUT().getSHP2CITY());
		labelPrintData.setShipToCountryCode(deliveryBySHC.getEOUTPUT().getSHP2CTRY());
		labelPrintData.setShipToName(deliveryBySHC.getEOUTPUT().getSHP2NAME());
		labelPrintData.setShipToState(deliveryBySHC.getEOUTPUT().getREGION());
		labelPrintData.setShipToZip(deliveryBySHC.getEOUTPUT().getSHP2ZIP());
		labelPrintData.setShipVia(deliveryBySHC.getEOUTPUT().getZCARID());
		labelPrintData.setSpecialHandlingCode(deliveryBySHC.getEOUTPUT().getSHCCODE());
		if(null==labelPrintData.getSpecialHandlingCode() || "".equalsIgnoreCase(labelPrintData.getSpecialHandlingCode())) {
			labelPrintData.setSpecialHandlingCode("00000");
		}
		labelPrintData.setSpecialInstructions(deliveryBySHC.getEOUTPUT().getSPINSTTXT());
		labelPrintData.setWaybill(deliveryBySHC.getEOUTPUT().getZWAYBILL());
		labelPrintData.setWarehouse(user.getWarehouse());
		//
		List<String> specialHandlingTextList = new ArrayList<String>();
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT1())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT1());
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT2())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT2());
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT3())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT3());
		labelPrintData.setSpecialHandlingTextList(specialHandlingTextList);
		//
		if(labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2012")) {
			labelPrintData.setDateCodeList(redPrairieService.getPickDetailsByDelivery(deliveryNo, deliveryLineNo));
			if(labelPrintData.getDateCodeList() != null && labelPrintData.getDateCodeList().size() > 0) {
				for (DateCode dateCodeVal : labelPrintData.getDateCodeList()) {
					if(dateCodeVal.getBatch() != null) {
						labelPrintData.setBatch(dateCodeVal.getBatch());
					}
					if(dateCodeVal.getQuantity() != null)
					{
						labelPrintData.setDateCodeQty1(dateCodeVal.getQuantity());
					}
					if(dateCodeVal.getCoo() != null) {
						labelPrintData.setCoo1(dateCodeVal.getCoo());
					}
					if(dateCodeVal.getLotCode() != null) {
						labelPrintData.setLotCode1(dateCodeVal.getLotCode());
					}
					//QC49345 start
					if(dateCodeVal.getDateCode() != null) {
						String date = this.convertYYWWDateCodeToYYYYMMDD(dateCodeVal.getDateCode()); 
						dateCodeVal.setDateCodeYYYYMMDD(date);
						labelPrintData.setDateCode1(dateCodeVal.getDateCode());
					}
					//QC49345 end
					if(dateCodeVal.getDateCodeFlag() != null && !"".equalsIgnoreCase(dateCodeVal.getDateCodeFlag().trim())) {
						labelPrintData.setMultiDateCodeFl(dateCodeVal.getDateCodeFlag());
					}
				}
			} else {
	            // ME: 10/30/2019 - Not sure this will work but should, in theory, build a list that can be displayed on the print page
	            // if data is not returned by the RP12 Moca call.
	            DateCode dc = new DateCode();
	            dc.setLoadId("No Data");
	            dc.setDateCode("No Data");
	            dc.setCaseIdentifier("No Data");
	            Integer i = this.returnAsInteger(labelPrintData.getDeliveryQty());
	            dc.setQuantity((i != null ? i : new Integer(0)));
	            List<DateCode> l = new ArrayList<DateCode>();
	            l.add(dc);
	            labelPrintData.setDateCodeList(l);
			}
			//
			labelPrintData.setLabelNoteList(redPrairieService.getLabelNotesByDelivery(deliveryNo, deliveryLineNo));
			// ME: 06/08/2021 - QC 47100
			String shcVal = (String)redPrairieService.getRP12_SHC(deliveryNo, deliveryLineNo);
			log.info(" | RP12 SHC Pulled: "+shcVal+" | Original value from SAP: "+labelPrintData.getSpecialHandlingCode());
			if(!"".equalsIgnoreCase(shcVal)) {
				labelPrintData.setSpecialHandlingCode(shcVal);
				log.info(" | RP12 SHC value of: "+labelPrintData.getSpecialHandlingCode()+" set...");
			}
		//	labelPrintData.setLabelList(labelPrintData.getLabelList());
			labelPrintData.setRpmOrderFl(true);
		// ME: 12/17/2019 - Per leslie, we should only be calling RP12 or SAP.
		} else {
			List<DateCode> dateCodeList = new ArrayList<DateCode>();
			if(!labelPrintData.getWarehouse().getFreightCarrierInfo().equals("N")) {
			// If there are no date codes from RedPrairie and freight carrier is checked yes check Evolve
			if (labelPrintData.getDateCodeList() == null || labelPrintData.getDateCodeList().size() == 0) {
				labelPrintData.setRpmOrderFl(false);
				try {					
					ZPTPCARRIERFREIGHTResponse freightResponse = evolveFreightCarrierVSClient.call(deliveryNo);
					if (freightResponse != null) {
						log.info(" 1 - START feightResponse from SAP processing...");
						for (ZSPTPFRECARRIERITM feightItem : freightResponse.getFREIGHTOUTITM().getItem()) {
							log.info(" 2 - deliveryLineNo: "+deliveryLineNo+" | feightItem.getDELIVERYITEM(): "+StringUtils.stripStart(feightItem.getDELIVERYITEM(), "0"));
							// The delivery line number from Evolve comes with leading zeros
							if (StringUtils.equals(deliveryLineNo, StringUtils.stripStart(feightItem.getDELIVERYITEM(), "0"))) {
								if (feightItem.getPICKQTY().intValue() > 0) {
									DateCode dateCode = new DateCode();
									// ME: 12/11/2019 - If date code coming from this interface is blank, show an n/a so user can click on it!
									dateCode.setDateCode((feightItem.getDATECODE() == null || "".equals(feightItem.getDATECODE().trim()) ? "No Data" : feightItem.getDATECODE()));
									// TESTING
							//		log.info(" | switch date code of "+dateCode.getDateCode()+" to 5001 for testing...");
							//		dateCode.setDateCode("5001");
									if(dateCode.getDateCode().equals("5001")) {
										log.info(" | 5001 date code coming from SAP - Converting to ---- now...");
										dateCode.setDateCode("----");
									}
									dateCode.setLotCode(feightItem.getLOTCODE());
									dateCode.setCoo(feightItem.getCOO());
									dateCode.setQuantity(feightItem.getPICKQTY().intValue());
									dateCode.setBatch(feightItem.getBATCH());
									labelPrintData.setBatch(dateCode.getBatch());
									labelPrintData.setCoo1(dateCode.getCoo());
									labelPrintData.setLotCode1(dateCode.getLotCode());
									labelPrintData.setDateCode1(dateCode.getDateCode());
									if(dateCode.getQuantity() != null) {
										labelPrintData.setDateCodeQty1(dateCode.getQuantity());
									}
									dateCodeList.add(dateCode);
									log.info(" 2a - dc: "+dateCode.getDateCode()+"	| lc: "+dateCode.getLotCode()+"	| coo: "+dateCode.getCoo()+"	| qty: "+dateCode.getQuantity().toString());
								}
							}
						}
						// No date codes were found using the delivery line number because there were multiple picks.  We need to match on MATNR.
						if (dateCodeList.size() == 0) {
							log.info(" 7 - START processing of freightResponse now...");
							List<ZSPTPFRECARRIERITM> l = (List<ZSPTPFRECARRIERITM>)freightResponse.getFREIGHTOUTITM().getItem();
							// ME: 12/12/2019 - After talking to Tom we decided it would be best to just dump what the service calls here.
							if(l != null && l.size() > 0) {
								ZSPTPFRECARRIERITM fi = null;
								DateCode dc = new DateCode();
								Integer dq = this.returnAsInteger(labelPrintData.getDeliveryQty());
								for(int i = 0; i < l.size(); i++) {
									fi = (ZSPTPFRECARRIERITM)l.get(i);
									dc = new DateCode();
									dc.setDateCode((fi.getDATECODE() == null || "".equals(fi.getDATECODE().trim()) ? "No Data" : fi.getDATECODE()));
									// QC 44635 per Leslie - This is for non-RP12 items...
									log.info(" | switch date code of "+dc.getDateCode()+" to 5001 for testing...");
									dc.setDateCode("5001");
									if(dc.getDateCode().equals("5001")) {
										dc.setDateCode("----");
									}
									dc.setLotCode(fi.getLOTCODE());
									dc.setCoo(fi.getCOO());
									dc.setQuantity((fi.getPICKQTY() != null ? fi.getPICKQTY().intValue() : (dq != null ? dq : new Integer(0))));
									dateCodeList.add(dc);
									log.info(" 7b - dc: "+dc.getDateCode()+"	| lc: "+dc.getLotCode()+"	| coo: "+dc.getCoo()+"	| qty: "+dc.getQuantity().toString());
								}
							}
						}
						// ME - 12/11/2019 - So if dateCodeList is still null at this point, go ahead and create a bogus record
						// in the list that gets sent back to view.  QTY will default to what comes from SAP
						if (dateCodeList.size() == 0) {
							DateCode dateCode = new DateCode();
							dateCode.setDateCode("No Data");
							dateCode.setLotCode("");
							dateCode.setCoo("");
							Integer i = this.returnAsInteger(labelPrintData.getDeliveryQty());
				            dateCode.setQuantity((i != null ? i : new Integer(0)));
							dateCodeList.add(dateCode);
						}
					} else {
						log.info(" | Nogales service returned NO data");
					}
					labelPrintData.setDateCodeList(dateCodeList);
				} catch (Exception e) {
					log.error("Problem processing line item data from Evolve", e);
				}
			}
			} else {
				if (dateCodeList.size() == 0) {
					DateCode dateCode = new DateCode();
					dateCode.setDateCode("");
					dateCode.setLotCode("");
					dateCode.setCoo("");
					Integer i = this.returnAsInteger(labelPrintData.getDeliveryQty());
		            dateCode.setQuantity((i != null ? i : new Integer(0)));
					dateCodeList.add(dateCode);
				} else {
					log.info(" | Nogales service returned NO data");
				}
			}
		} 
		// ME 10/17/2019 - Outputting object once it populated.  
		// This can probably be commented out after we go live.
		if(labelPrintData != null) {
			log.info(labelPrintData.toString());
		}
		
		return labelPrintData;
	}
	
	private Date parseDate(String stringDate) {
		Date returnDate = null;
		try {
			returnDate = sdf.parse(stringDate);
		} catch (Exception e) {}
		return returnDate;
	}
	
	public void updateWMS(List<String> caseIdentifiers, String whName) {
		for(String caseId : caseIdentifiers) {
			
			redPrairieService.updateWMS(caseId, whName);
		}
	}
	
	/**
	 * ME: 02/07/2020 - New method to pass employee number to RP - Testing with Mike D
	 * @param caseIdentifiers (String)
	 * @param whName (String)
	 * @param user (User)
	 */
	public void updateWMS3(List<String> caseIdentifiers, String whName, User user) {
		for(String caseId : caseIdentifiers) {
			log.info(" | caseId: "+caseId);
			redPrairieService.updateWMS3(caseId, whName, user);
		}
	}
	
	/**
	 * Pass in a String and get back either an Integer object or null.
	 * @param fieldVal
	 * @return Integer or null if it can't be converted.
	 */
	private Integer returnAsInteger(String fieldVal) {
		if(fieldVal == null || fieldVal.trim().length() == 0)
			return null;
		try {
			return Integer.valueOf(fieldVal);
		} catch(Exception ex) {
			return null;
		}
	}
	//QC49345 start
	public String convertYYWWDateCodeToYYYYMMDD(String dateCode) {
		String formatDate;
		DateCodeStartDates dateCodeStartDates = labelDao.getDateCodeStartDateByYear("%"+dateCode.substring(0,2));
		if(dateCodeStartDates != null) {
			java.sql.Date startDate = dateCodeStartDates.getStartingDate();
			LocalDate date2 = LocalDate.parse(startDate.toString()).plusDays((Integer.parseInt(dateCode.substring(2))*7)-7);
			DateTimeFormatter formatters = DateTimeFormatter.ofPattern("yyyyMMdd");
			formatDate = date2.format(formatters);
		}else {
			formatDate = "";
		}
		return formatDate;
	}
	//QC49345 end
}
