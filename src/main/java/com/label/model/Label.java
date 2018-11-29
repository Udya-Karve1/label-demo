package com.label.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class Label extends CodeName {

	private String defaultLabelFl;
	private LabelType labelType;
}