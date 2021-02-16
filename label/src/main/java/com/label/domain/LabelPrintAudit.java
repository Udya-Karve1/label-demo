package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrintAudit extends CodeName {
	private Integer jobId;
	private String loadId;
	private String pieceIdentifierCD;
	private LabelField labelField;
	private String originalValueTx;
	private String newValueTx;
	
}
