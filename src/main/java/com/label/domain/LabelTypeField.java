package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelTypeField extends CodeName {

	private LabelType labelType;
	private String displayFieldNm;
	private String javaFieldNm;
	private String labelApplicationFieldNm;
	private String userInputRequiredFl;
	private String displayFieldHelpTx;
	private String maximumOccurrenceFl;
}