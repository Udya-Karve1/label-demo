package com.label.service;

import java.text.SimpleDateFormat;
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

import com.label.domain.User;
import com.label.model.DateCode;
import com.label.model.LabelPrintData;
import com.label.webservice.ECCShipLabelInstructionsVSClient;
import com.label.webservice.EvolveFreightCarrierVSClient;

import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;
import getEvolveFreightCarrierVS.wsdl.ZPTPCARRIERFREIGHTResponse;
import getEvolveFreightCarrierVS.wsdl.ZSPTPFRECARRIERITM;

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
		System.out.println(" 1 - START RP12 processing...");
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
		labelPrintData.setMfgPartNumber(deliveryBySHC.getEOUTPUT().getMFRPN());
		labelPrintData.setOrderType(deliveryBySHC.getEOUTPUT().getAUART());
		labelPrintData.setPartDesc(deliveryBySHC.getEOUTPUT().getCSTD1());
		pbFree = (String)deliveryBySHC.getEOUTPUT().getMATPBFREE();
		System.out.println("SAP Values - pbFree: "+(pbFree != null ? pbFree : "null from SAP")+" | green: "+(deliveryBySHC.getEOUTPUT().getMATGREEN() != null ? deliveryBySHC.getEOUTPUT().getMATGREEN() : "null from SAP")+" | rohs: "+(deliveryBySHC.getEOUTPUT().getMATROHS() != null ? deliveryBySHC.getEOUTPUT().getMATROHS() : "null from SAP"));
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
		labelPrintData.setSpecialInstructions(deliveryBySHC.getEOUTPUT().getSPINSTTXT());
		labelPrintData.setWaybill(deliveryBySHC.getEOUTPUT().getZWAYBILL());
		labelPrintData.setWarehouse(user.getWarehouse());
		
		
		List<String> specialHandlingTextList = new ArrayList<String>();
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT1())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT1());
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT2())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT2());
		if (StringUtils.isNoneBlank(deliveryBySHC.getEOUTPUT().getSHCTEXT3())) specialHandlingTextList.add(deliveryBySHC.getEOUTPUT().getSHCTEXT3());
		labelPrintData.setSpecialHandlingTextList(specialHandlingTextList);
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
					if(dateCodeVal.getDateCode() != null) {
						labelPrintData.setDateCode1(dateCodeVal.getDateCode());
					}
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
		//	labelPrintData.setLabelList(labelPrintData.getLabelList());
			labelPrintData.setRpmOrderFl(true);
		// ME: 12/17/2019 - Per Leslie - We should NOT be calling RP09 at all!
	/* 
		} else if(labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2009")) {
	//		System.out.println(" 1 - START RP09 processing...");
			if (labelPrintData.getDateCodeList() == null || labelPrintData.getDateCodeList().size() == 0) {
				// Check RP2009
				labelPrintData.setDateCodeList(redPrairie2009EVService.getPickDetailsByDelivery(deliveryNo, deliveryLineNo));
			}
			// ME: 12/12/2019 - Handle when you have NO data found in RP2009
			if (labelPrintData.getDateCodeList() == null || labelPrintData.getDateCodeList().size() == 0) {
				DateCode dateCode = new DateCode();
				dateCode.setDateCode("No Data");
				dateCode.setLotCode("");
				dateCode.setCoo("");
				Integer i = this.returnAsInteger(labelPrintData.getDeliveryQty());
	            dateCode.setQuantity((i != null ? i : new Integer(0)));
	            List<DateCode> l = new ArrayList<DateCode>();
	            l.add(dateCode);
	            labelPrintData.setDateCodeList(l);
			}
	*/	
		// ME: 12/16/2019 - Don't limit this only to ASRS.  If not RP12 and RP09 - this is the SAP call.
		// ME: 12/17/2019 - Per leslie, we should only be calling RP12 or SAP.
		} else {
		//	else if(labelPrintData.getWarehouse().getWmsTypeCd().equals("ASRS")) {
			// If there are no date codes from RedPrairie check Evolve
			if (labelPrintData.getDateCodeList() == null || labelPrintData.getDateCodeList().size() == 0) {
				labelPrintData.setRpmOrderFl(false);
				try {
					List<DateCode> dateCodeList = new ArrayList<DateCode>();
					ZPTPCARRIERFREIGHTResponse freightResponse = evolveFreightCarrierVSClient.call(deliveryNo);
					if (freightResponse != null) {
						System.out.println(" 1 - START feightResponse from SAP processing...");
						for (ZSPTPFRECARRIERITM feightItem : freightResponse.getFREIGHTOUTITM().getItem()) {
							System.out.println(" 2 - deliveryLineNo: "+deliveryLineNo+" | feightItem.getDELIVERYITEM(): "+StringUtils.stripStart(feightItem.getDELIVERYITEM(), "0"));
							// The delivery line number from Evolve comes with leading zeros
							if (StringUtils.equals(deliveryLineNo, StringUtils.stripStart(feightItem.getDELIVERYITEM(), "0"))) {
								if (feightItem.getPICKQTY().intValue() > 0) {
									DateCode dateCode = new DateCode();
									// ME: 12/11/2019 - If date code coming from this interface is blank, show an n/a so user can click on it!
									dateCode.setDateCode((feightItem.getDATECODE() == null || "".equals(feightItem.getDATECODE().trim()) ? "No Data" : feightItem.getDATECODE()));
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
									System.out.println(" 2a - dc: "+dateCode.getDateCode()+"	| lc: "+dateCode.getLotCode()+"	| coo: "+dateCode.getCoo()+"	| qty: "+dateCode.getQuantity().toString());
								}
							}
						}
						// No date codes were found using the delivery line number because there were multiple picks.  We need to match on MATNR.
						if (dateCodeList.size() == 0) {
							System.out.println(" 7 - START processing of freightResponse now...");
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
									dc.setLotCode(fi.getLOTCODE());
									dc.setCoo(fi.getCOO());
									dc.setQuantity((fi.getPICKQTY() != null ? fi.getPICKQTY().intValue() : (dq != null ? dq : new Integer(0))));
									dateCodeList.add(dc);
									System.out.println(" 7b - dc: "+dc.getDateCode()+"	| lc: "+dc.getLotCode()+"	| coo: "+dc.getCoo()+"	| qty: "+dc.getQuantity().toString());
								}
							}
							/*
							// ME: 12/12/2019 - My attempt at doing the consolidation that dans code was trying to do but was not correct
							List<ZSPTPFRECARRIERITM> l = (List<ZSPTPFRECARRIERITM>)freightResponse.getFREIGHTOUTITM().getItem();
							if(l != null && l.size() > 0) {
								ZSPTPFRECARRIERITM fi = null;
								String tmp_dc = "", tmp_lc = "";
								int qty = 0;
								for(int i = 0; i < l.size(); i++) {
									fi = (ZSPTPFRECARRIERITM)l.get(i);
									// Initialize on first record
									if(i == 0) {
										tmp_dc = fi.getDATECODE();
										tmp_lc = fi.getLOTCODE();
									}
									System.out.println(" 7a - DC: "+fi.getDATECODE()+" | LC: "+fi.getLOTCODE()+" | COO: "+fi.getCOO()+" | QTY: "+fi.getPICKQTY().intValue()+" | BATCH: "+fi.getBATCH()+" | F_matnr: "+fi.getMATERIAL()+" | LP_matnr: "+labelPrintData.getInventoryPartNumber());
									if(tmp_dc.equalsIgnoreCase(fi.getDATECODE())) {
										qty = fi.getPICKQTY().intValue();
				//						System.out.println(" | dc is same ");
									} else if("".equals(StringUtils.stripToEmpty(fi.getDATECODE()))) {
										qty += fi.getPICKQTY().intValue();
				//						System.out.println(" | fi.dc is blank - use last known dc now");
									} else {
				//						System.out.println(" | they are different, not sure I will ever get here?  If so then store out the new dc into tmp_dc and persist the previsous record");
										DateCode dateCode = new DateCode();
										dateCode.setDateCode(tmp_dc);
										dateCode.setLotCode(tmp_lc);
										dateCode.setCoo(fi.getCOO());
										dateCode.setQuantity(new Integer(qty));
										dateCodeList.add(dateCode);
				//						System.out.println(" | reset values");
										tmp_dc = fi.getDATECODE();
										tmp_lc = fi.getLOTCODE();
										qty = fi.getPICKQTY().intValue();
									}
				//					System.out.println(" | tmp_dc = "+tmp_dc+" | qty: "+qty);
									if(i == (l.size()-1)) {
				//						System.out.println(" | persist the last record now...");
										DateCode dateCode = new DateCode();
										dateCode.setDateCode(tmp_dc);
										dateCode.setLotCode(tmp_lc);
										dateCode.setCoo(fi.getCOO());
										dateCode.setQuantity(new Integer(qty));
										dateCodeList.add(dateCode);
									}
								}
							}
							if(dateCodeList.size() > 0) {
								System.out.println(" 7b - DUMP dateCodeList now (this is what should go to the view)...");
								for (DateCode cd : dateCodeList) {
									System.out.println(" 7b - dc: "+cd.getDateCode()+" | lc: "+cd.getLotCode()+" | coo: "+cd.getCoo()+" | qty: "+cd.getQuantity().toString());
								}
							}
							*/
							/*
							//
							boolean dateCodeMatch = false;
							for (ZSPTPFRECARRIERITM feightItem : freightResponse.getFREIGHTOUTITM().getItem()) {
								System.out.println(" 8 - DC: "+feightItem.getDATECODE()+" | LC: "+feightItem.getLOTCODE()+" | COO: "+feightItem.getCOO()+" | QTY: "+feightItem.getPICKQTY().intValue()+" | BATCH: "+feightItem.getBATCH()+" | F_matnr: "+feightItem.getMATERIAL()+" | LP_matnr: "+labelPrintData.getInventoryPartNumber());
								if (StringUtils.equals(labelPrintData.getInventoryPartNumber(), feightItem.getMATERIAL())) {
									System.out.println(" 9");
									if (feightItem.getPICKQTY().intValue() > 0) {
										System.out.println(" 10");
										// Multiple picks are based on batch number.  Different batches might have the same date/lot/coo combination.  Add them together.
										dateCodeMatch = false;
										for (DateCode curDateCode : dateCodeList) {
											System.out.println(" 10a - DC: "+curDateCode.getDateCode());
											if (StringUtils.equals(curDateCode.getDateCode(), feightItem.getDATECODE()) &&
												StringUtils.equals(curDateCode.getLotCode(), feightItem.getLOTCODE()) &&
												StringUtils.equals(curDateCode.getCoo(), feightItem.getCOO())) {
												curDateCode.setQuantity(curDateCode.getQuantity() + feightItem.getPICKQTY().intValue());
												dateCodeMatch = true;
												System.out.println(" 10b - DC: "+curDateCode.getDateCode());
											}
										}
										if (!dateCodeMatch) {
											DateCode dateCode = new DateCode();
											dateCode.setDateCode(feightItem.getDATECODE());
										//	dateCode.setDateCode((feightItem.getDATECODE() == null || "".equals(feightItem.getDATECODE().trim()) ? "N/A" : feightItem.getDATECODE()));
											dateCode.setLotCode(feightItem.getLOTCODE());
											dateCode.setCoo(feightItem.getCOO());
											dateCode.setQuantity(feightItem.getPICKQTY().intValue());
											dateCodeList.add(dateCode);
											System.out.println(" 10c - DC: "+dateCode.getDateCode());
										}
									}
								}
							}
							*/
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
						System.out.println(" | Nogales service returned NO data");
					}
					labelPrintData.setDateCodeList(dateCodeList);
				} catch (Exception e) {
					log.error("Problem processing line item data from Evolve", e);
				}
			}
		
		} 
	//	else {
	//		System.out.println("no data found");
	//	}
		// ME 10/17/2019 - Outputting object once it populated.  
		// This can probably be commented out after we go live.
		if(labelPrintData != null) {
			System.out.println(labelPrintData.toString());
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
}
