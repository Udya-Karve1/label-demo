package com.label.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class Warehouse extends CodeName {

	private String adderssTx01;
	private String adderssTx02;
	private String adderssTx03;
	private String adderssTx04;
}
