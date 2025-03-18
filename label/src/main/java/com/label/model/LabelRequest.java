package com.label.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.label.domain.Label;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelRequest {

	private String printer;
	private Label label;
	private String totalQuantity;
	private Integer totalPackage;
	private Map<String, String> namedSubStringMap = new HashMap<String, String>();
	private Integer printQty;
	private List<PackageData> packageDataList;
	private TreeMap<Integer, List<DateCode>> dateCodeBoxData;
	//QC47600
	private String procStrategyCd;
	private String soldToAccNo;
	private String shipToAccNo;
	private String billToAccNo;
	private String vendorPartNo;
	private Integer identicalCopies;
	private String serialNumber;//QC#49333
	private String labelTypeCode; //QC51303
	//QC47600
	
	public Integer getTotalQuantityAcrossAllBoxes() {
		int total = 0;
		if (packageDataList != null) {
			for (PackageData packageData : packageDataList) {
				total += packageData.getQuantity().intValue();
			}
		}
		return new Integer(total);
	}
	
	public String getPackageWeight(Integer packageNumber) {
		if (packageDataList != null) {
			for (PackageData packageData : packageDataList) {
				if (packageData.getPackageNumber().equals(packageNumber) && packageData.getWeight() != null) return packageData.getWeight();
			}
		}
		
		return "";
	}

	public String getLabelFilePath() {
		return label.getLabelType().getDirectoryPathTx() + label.getLabelFolderLocation() + label.getName();
	}
}