package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class LabelChangeHistory extends CodeName {

	private Label label;
	private String labelHistoryTx;
	private String commentTx;
}