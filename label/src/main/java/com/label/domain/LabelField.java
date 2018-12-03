package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class LabelField extends CodeName {

	private Label label;
	private LabelTypeField labelTypeField;
	private Integer fieldMaximuOccuranceQt;
	private String dataRequiredFl;
}