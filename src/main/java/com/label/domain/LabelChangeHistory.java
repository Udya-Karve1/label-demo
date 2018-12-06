package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelChangeHistory extends CodeName {

	private Label label;
	private String labelHistoryTx;
	private String commentTx;
}