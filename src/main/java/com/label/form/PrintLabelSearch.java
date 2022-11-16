package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class PrintLabelSearch {

	private String searchLabelTypeCode;
	private String loadNumber;//QC48068
	private String delivery;
	private String deliveryLine;
	private String printer;
	private Integer labelsPerPackage;
	private Integer totalPackages;
	private String[] multiLabelRowQty;
	private String packageWeight;
	private String currentPackageNumber;
	private String quantityPerPackage;
	private String[] multiNoLabel; 
	private Integer labelPckgTypeId;
	//QC#49333
	private Integer xmlQty;
	private Integer identicalCopies;
	private Integer quantity;
	private String serialNumberFlag;
}