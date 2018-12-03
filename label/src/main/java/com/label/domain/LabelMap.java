package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class LabelMap extends CodeName {

	private Label label;
	private CodeName labelMapType;
	private String labelMapValueTx;
}