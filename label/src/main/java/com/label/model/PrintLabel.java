package com.label.model;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data @NoArgsConstructor
public class PrintLabel {
	
	private String id;
	private String printCustLabelId;
	private String DO;
	private String labelCode;
	private String labelFormat;
	private String CPN;
	private String APN;
	private String PN;
	private String DC;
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

	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getPrintCustLabelId() {
		return printCustLabelId;
	}
	public void setPrintCustLabelId(String printCustLabelId) {
		this.printCustLabelId = printCustLabelId;
	}
	public String getDO() {
		return DO;
	}
	public void setDO(String dO) {
		DO = dO;
	}
	public String getLabelCode() {
		return labelCode;
	}
	public void setLabelCode(String labelCode) {
		this.labelCode = labelCode;
	}
	public String getLabelFormat() {
		return labelFormat;
	}
	public void setLabelFormat(String labelFormat) {
		this.labelFormat = labelFormat;
	}
	public String getCPN() {
		return CPN;
	}
	public void setCPN(String cPN) {
		CPN = cPN;
	}
	public String getAPN() {
		return APN;
	}
	public void setAPN(String aPN) {
		APN = aPN;
	}
	public String getPN() {
		return PN;
	}
	public void setPN(String pN) {
		PN = pN;
	}
	public String getDC() {
		return DC;
	}
	public void setDC(String dC) {
		DC = dC;
	}
	public String getLot() {
		return Lot;
	}
	public void setLot(String lot) {
		Lot = lot;
	}
	public int getDoQty() {
		return DoQty;
	}
	public void setDoQty(int doQty) {
		DoQty = doQty;
	}
	public int getLabelType() {
		return labelType;
	}
	public void setLabelType(int labelType) {
		this.labelType = labelType;
	}
	public int getPrintNum() {
		return printNum;
	}
	public void setPrintNum(int printNum) {
		this.printNum = printNum;
	}
	public int getLabelPrintQty() {
		return labelPrintQty;
	}
	public void setLabelPrintQty(int labelPrintQty) {
		this.labelPrintQty = labelPrintQty;
	}
	public int getNoOfSets() {
		return noOfSets;
	}
	public void setNoOfSets(int noOfSets) {
		this.noOfSets = noOfSets;
	}
	public int getSetId() {
		return setId;
	}
	public void setSetId(int setId) {
		this.setId = setId;
	}
	public String getVendorLot() {
		return vendorLot;
	}
	public void setVendorLot(String vendorLot) {
		this.vendorLot = vendorLot;
	}
	public String getAttribute1() {
		return attribute1;
	}
	public void setAttribute1(String attribute1) {
		this.attribute1 = attribute1;
	}
	public String getAttribute2() {
		return attribute2;
	}
	public void setAttribute2(String attribute2) {
		this.attribute2 = attribute2;
	}
	public String getAttribute3() {
		return attribute3;
	}
	public void setAttribute3(String attribute3) {
		this.attribute3 = attribute3;
	}
	public String getAttribute4() {
		return attribute4;
	}
	public void setAttribute4(String attribute4) {
		this.attribute4 = attribute4;
	}
	public String getAttribute5() {
		return attribute5;
	}
	public void setAttribute5(String attribute5) {
		this.attribute5 = attribute5;
	}
	public Date getCreatedOn() {
		return createdOn;
	}
	public void setCreatedOn(Date createdOn) {
		this.createdOn = createdOn;
	}
	public int getIsUpdatedLine() {
		return isUpdatedLine;
	}
	public void setIsUpdatedLine(int isUpdatedLine) {
		this.isUpdatedLine = isUpdatedLine;
	}
	public String getValidationResult() {
		return validationResult;
	}
	public void setValidationResult(String validationResult) {
		this.validationResult = validationResult;
	}
	public String getFailureReason() {
		return failureReason;
	}
	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	
	
	
	
	
	
}
