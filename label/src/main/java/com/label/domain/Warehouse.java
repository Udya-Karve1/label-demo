package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class Warehouse extends CodeName {

	private String addressTx01;
	private String addressTx02;
	private String addressTx03;
	private String addressTx04;
}
