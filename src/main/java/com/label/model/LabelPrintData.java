package com.label.model;

import java.util.Date;
import java.util.List;

import com.label.domain.LabelNote;
import com.label.domain.Warehouse;
import com.label.service.BartenderLabelService;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrintData {

	private String commodityCode;
	private String customerNumber;
	private String customerPartDesc;
	private String customerPartNumber;
	private String poNumber;
	private String poLineNumber;
	private String customerRef1;
	private String customerRef2;
	private Date deliveryCreationDate;
	private String deliveryNumber;
	private String deliveryLineNumber;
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
	private List<String> specialHandlingTextList;
	private String specialInstructions;
	private String waybill;
	private String batch;
	private String dateCode1;
	private String lotCode1;
	private String coo1;
	private List<DateCode> dateCodeList;
	private Warehouse warehouse;
	private Integer dateCodeQty1;
	//private List<LabelNote> labelList;
	
	private List<LabelNote> labelNoteList;
	private boolean rpmOrderFl;
	
	public String getDeliveryCreationDate() {
		if (deliveryCreationDate != null) return BartenderLabelService.BARTENDER_DATE_FROMAT.format(deliveryCreationDate);
		return "";
	}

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
	
	public String getWarehouseCode() {
		if (warehouse != null) return warehouse.getCode();
		return "";
	}
	
	public String getWarehouseName() {
		if (warehouse != null) return warehouse.getName();
		return "";
	}
	
	public String getWarehouseAddress1() {
		if (warehouse != null) return warehouse.getAddressTx01();
		return "";
	}
	
	public String getWarehouseAddress2() {
		if (warehouse != null) return warehouse.getAddressTx02();
		return "";
	}
	
	public String getWarehouseAddress3() {
		if (warehouse != null) return warehouse.getAddressTx03();
		return "";
	}
	
	public String getWarehouseAddress4() {
		if (warehouse != null) return warehouse.getAddressTx04();
		return "";
	}
}