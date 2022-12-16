package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class LabelPrintHistDelivery extends LabelPrintHist {
	private Integer id;
	private Integer labelQty;
	private String deliveryNo;
	private String deliveryLineNo;
	private Integer labelId;
	private String billToCustomer;
	private String shipToCustomer;
	private String xml;
	private Integer jobId;
	private Integer labelQt;
	private String pieceIdentifier;
	private String caseIdentifier;
	// QC47600
	private String procStrategyCd;
	private String soldToAccNo;
	private String vendorPartNo;
	// QC47600
	private Integer labelPckgTypeId; //QC#47682
	//QC#49333
	private String rePrintFl;
	private String serialNumber;
	private String labelName;
	private String labelPackageTypeName;
	private String dateTime;
	private Integer labelPrintQty;
	private String rePrintFl;
	private String labelName;
	private String labelPackageTypeName;
}