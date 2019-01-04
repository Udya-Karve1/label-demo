package com.label.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.User;
import com.label.model.LabelPrintData;
import com.label.webservice.ECCShipLabelInstructionsVSClient;

import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;

@Component
public class DeliveryDataService {

	private SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
	
	@Autowired
	ECCShipLabelInstructionsVSClient shipLabelClient;
	
	@Autowired
	RedPrairieService redPrairieService;
	
	private static Map<String, String> rohsMap = new HashMap<String, String>();
	private static Map<String, String> greenMap = new HashMap<String, String>();
	private static Map<String, String> pbfreeMap = new HashMap<String, String>();
	
	static {
		rohsMap.put("", "NODATA");
		rohsMap.put("R", "NODATA");
		rohsMap.put("U", "NODATA");
		rohsMap.put("1", "YES1");
		rohsMap.put("2", "YES2");
		rohsMap.put("N", "NO");
		rohsMap.put("X", "EXEMPT");
		rohsMap.put("Y", "YES");
		
		greenMap.put("", "NODATA");
		greenMap.put("G", "NODATA");
		greenMap.put("U", "NODATA");
		greenMap.put("Y", "YES");
		greenMap.put("N", "NO");
		
		pbfreeMap.put("", "NODATA");
		pbfreeMap.put("L", "NODATA");
		pbfreeMap.put("U", "NODATA");
		pbfreeMap.put("Y", "YES");
		pbfreeMap.put("N", "NO");
		pbfreeMap.put("X", "EXEMPT");
	}
	
	public LabelPrintData getData(String deliveryNo, String deliveryLineNo, User user) {
		LabelPrintData labelPrintData = new LabelPrintData();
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
		
		labelPrintData.setDateCodeList(redPrairieService.getPickDetailsByDelivery(deliveryNo, deliveryLineNo));
		labelPrintData.setLabelNoteList(redPrairieService.getLabelNotesByDelivery(deliveryNo, deliveryLineNo));
		
		return labelPrintData;
	}
	
	private Date parseDate(String stringDate) {
		Date returnDate = null;
		try {
			returnDate = sdf.parse(stringDate);
		} catch (Exception e) {}
		return returnDate;
	}
}
