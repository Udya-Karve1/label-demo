package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class LabelTypeField extends CodeName {

	private LabelType labelType;
	private String displayFieldNm;
	private String javaFieldNm;
	private String labelApplicationFieldNm;
	private String userInputRequiredFl;
}