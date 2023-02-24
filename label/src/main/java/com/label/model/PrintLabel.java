package com.label.model;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data @NoArgsConstructor
public class PrintLabel {
	
	private int id;
	private String printCustLabelId;
	private String DO;
	private String labelCode;
	private String labelFormat;
	private String cpn;
	private String apn;
	private String pn;
	private String dc;
	private String Lot;
	private int DoQty;
	private int labelType;
	private int printNum;
	private int labelPrintQty;
	private int noOfSets;
	private int setId;
	private String vendorLot;
	private String attribute1;
	private String attribute2;
	private String attribute3;
	private String attribute4;
	private String attribute5;
	private Date createdOn;
	private int isUpdatedLine;
	private String validationResult;
	private String failureReason;


	
}
