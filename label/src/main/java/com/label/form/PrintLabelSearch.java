package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class PrintLabelSearch {

	private String searchLabelTypeCode;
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
	 
}