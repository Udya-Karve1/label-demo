package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelField extends LabelTypeField {

	private Label label;
	private LabelTypeField labelTypeField;
	private Integer fieldMaxOccurrenceQt;
	private String dataRequiredFl;
}