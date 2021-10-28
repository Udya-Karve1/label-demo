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
	private String multiDateCodeFl;
	//QC47600
	private String procStrategyCd;
	private String soldToAccNo;
	private String shipToAccNo;
	private String billToAccNo;
	private String vendorPartNo;
	// QC47600
	private String orgMfgPartNumber; //QC 48398
	
	/**
	 * Dumps the values contained within this object. Not all of them but most.
	 * Data get's populated from the DeliveryDataService.getData() method so this is basically what
	 * comes from SAP.
	 */
	public String toString() {
		StringBuffer sb = new StringBuffer();
		sb.append("*** Outbound from LabelPrintData object:\n"+
			"deliveryNumber: "+this.getDeliveryNumber()+"\n"+
			"deliveryLineNumber: "+this.getDeliveryLineNumber()+"\n"+
			"commodityCode: "+this.getCommodityCode()+"\n"+
			"customerNumber: "+this.getCustomerNumber()+"\n"+
			"customerPartDesc: "+this.getCustomerPartDesc()+"\n"+
			"customerPartNumber: "+this.getCustomerPartNumber()+"\n"+
			"poNumber: "+this.getPoNumber()+"\n"+
			"poLineNumber: "+this.getPoLineNumber()+"\n"+
			"customerRef1: "+this.getCustomerRef1()+"\n"+
			"customerRef2: "+this.getCustomerRef2()+"\n"+
		//	"deliveryCreationDate: "+this.getDeliveryCreationDate().toString()+"\n"+
			"deliveryQty: "+this.getDeliveryQty()+"\n"+
			"drawingNumber: "+this.getDrawingNumber()+"\n"+
			"inventoryPartNumber: "+this.getInventoryPartNumber()+"\n"+
			"rohs: "+this.getRohs()+"\n"+
			"green: "+this.getGreen()+"\n"+
			"pbfree: "+this.getPbfree()+"\n"+
			"mfgCode: "+this.getMfgCode()+"\n"+
			"mfgName: "+this.getMfgName()+"\n"+
			"mfgPartNumber: "+this.getMfgPartNumber()+"\n"+
			"orderType: "+this.getOrderType()+"\n"+
			"partDesc: "+this.getPartDesc()+"\n"+
			"releaseNumber: "+this.getReleaseNumber()+"\n"+
			"salesOrderNumber: "+this.getSalesOrderNumber()+"\n"+
			"shipFromCompany: "+this.getShipFromCompany()+"\n"+
			"shipToAddress1: "+this.getShipToAddress1()+"\n"+
			"shipToAddress2: "+this.getShipToAddress2()+"\n"+
			"shipToAddress3: "+this.getShipToAddress3()+"\n"+
			"shipToAttn: "+this.getShipToAttn()+"\n"+
			"shipToCity: "+this.getShipToCity()+"\n"+
			
			"shipToCountryCode: "+this.getShipToCountryCode()+"\n"+
			"shipToName: "+this.getShipToName()+"\n"+
			"shipToState: "+this.getShipToState()+"\n"+
			"shipToZip: "+this.getShipToZip()+"\n"+
			"shipVia: "+this.getShipVia()+"\n"+
			"shipmentLineNumber: "+this.getShipmentLineNumber()+"\n"+
			"specialHandlingCode: "+this.getSpecialHandlingCode()+"\n"+
		//	"specialHandlingTextList: "+this.getSpecialHandlingTextList().size()+"\n"+
			"specialInstructions: "+this.getSpecialInstructions()+"\n"+
			"waybill: "+this.getWaybill()+"\n"+
			"batch: "+this.getBatch()+"\n"+
			"dateCode1: "+this.getDateCode1()+"\n"+
			"dateCodeQty1: "+(this.getDateCodeQty1() != null ? this.getDateCodeQty1().intValue() : "null")+"\n"+
			"lotCode1: "+this.getLotCode1()+"\n"+
			"coo1: "+this.getCoo1()+"\n"+
			//QC47600
			"procurementStrategyCode: "+this.getProcStrategyCd()+"\n"+
			"shipToAccountNo: "+this.getShipToAccNo()+"\n"+
			"billToAccountNo: "+this.getBillToAccNo()+"\n"+
			"soldToAccountNo: "+this.getSoldToAccNo()+"\n"+
			"vendorPartNo: "+this.getVendorPartNo()+"\n"+
			//QC47600
			"END ***\n"
		//	"dateCodeList: "+this.getDateCodeList().size()+"\n"+
		//	"warehouse: "+this.getShipToCity()+"\n"+
		//	"labelNoteList: "+this.getLabelNoteList().size()+"\n"
		);
		return (String)sb.toString();
	}
	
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