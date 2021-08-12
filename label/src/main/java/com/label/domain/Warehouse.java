package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class Warehouse extends CodeName {

	private String addressTx01;
	private String addressTx02;
	private String addressTx03;
	private String addressTx04;
	private String sendToLscFl;
	private String sendToWmsFl;
	private String wmsTypeCd;
	private String activeFlag;//QC45708-ALPS - Add an Active_FL column to the warehouse table
	private Double averageLabelRate;
	private String shcUrl;
	private String freightCarrierInfo;
	private LabelPackagingType packagingType;
	
}
