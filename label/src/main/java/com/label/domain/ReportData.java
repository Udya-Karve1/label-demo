package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class ReportData {
	private String labelName;
	private String lastPrintDate;
	private String totalPrintCount;
	private Integer packageTypeId;
	private String packageName;
	private String jobDate;
	private String userName;
	private String packageType;
	private String totalJobCompleted;
	private String totalLabelPrinted;
	private String totalTimeInminutes;
	private String shcCode;
	private String deliveryNo;
	private String deliveryLineNo;
	private String billToAccNo;
	private String shipToAccNo;
	private String jobId;
	private String jobStartDate;
	private String jobCompleteDate;
	private String totalJobMinute;
	private String qtyPrinted;
	private String totalInnerLabels;
	private String totalOuterLabels;
	private String totalDeviceLabel;
	private String innerTime;
	private String outterTime;
	private String deviceTime;
	private String whsCd; //QC 47471 Added warehouse code
	private String soldToAccNo; //QC 47471 Added Sold To Account No
	private String printerName;
	private String printerCategoryName;
	private String printerType;
	private String facilityName;
	private String stationName;
}
