package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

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
	//QC#44423 
	private String labelName;
	private String shcnumber; 
	private int DOQty;
	private String labelType;
	private String mfgPartNum;
	private String dateCode1;
	private String lotCode1;
	private String customerPartNo;
	private int qtyPerPackage;
	private String mfgCode;
	private String poNumber;
	private int aoiId; //AOI inserted ID
}

	
	
	 
