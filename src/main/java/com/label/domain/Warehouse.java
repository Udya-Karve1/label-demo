package com.label.domain;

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
	private Integer averageLabelRate;
	private String shcUrl;
}
