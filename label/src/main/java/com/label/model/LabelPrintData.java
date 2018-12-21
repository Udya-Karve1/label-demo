package com.label.model;

import java.util.Date;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrintData {

	private String commodityCode;
	private String customerNumber;
	private String customerPartDesc;
	private String customerPartNumber;
	private String customerPoNumber;
	private String customerRef1;
	private String customerRef2;
	private Date deliveryCreationDate;
	private String deliveryNumber;
	private String deliveryQty;
	private String drawingNumber;
	private String inventoryPartNumber;
	private String rohs;
	private String green;
	private String pbfree;
	private String mfgCode;
	private String mfgName;
	private String mfgPartNumber;
	private String orderType;
	private String partDesc;
	private String poLineNumber;
	private String releaseNumber;
	private String salesOrderNumber;
	private String shipFromCompany;
	private String shipToAddress1;
	private String shipToAddress2;
	private String shipToAddress3;
	private String shipToAttn;
	private String shipToCity;
	private String shipToCountryCode;
	private String shipToName;
	private String shipToState;
	private String shipToZip;
	private String shipVia;
	private String shipmentLineNumber;
	private String specialHandlingCode;
	private String specialHandlingText1;
	private String specialHandlingText2;
	private String specialHandlingText3;
	private String specialInstructions;
	private String waybill;
	private List<DateCode> dateCodeList;
	
	public String getFirstDateCode() {
		if (dateCodeList != null && dateCodeList.size() > 0) {
			return dateCodeList.get(0).getDateCode();
		} else {
			return "";
		}
	}
	
	public String getFirstLotCode() {
		if (dateCodeList != null && dateCodeList.size() > 0) {
			return dateCodeList.get(0).getLotCode();
		} else {
			return "";
		}
	}
	
	public String getFirstCoo() {
		if (dateCodeList != null && dateCodeList.size() > 0) {
			return dateCodeList.get(0).getCoo();
		} else {
			return "";
		}
	}
	
	public Integer getFirstDateCodeQuantity() {
		if (dateCodeList != null && dateCodeList.size() > 0) {
			return dateCodeList.get(0).getQuantity();
		} else {
			return new Integer(0);
		}
	}
}