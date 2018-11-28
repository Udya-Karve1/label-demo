package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class UpdateLabelSearch {

	private String searchLabelTypeCode;
	private String searchLabelTypeValue;
	private String searchLabelName;
}
