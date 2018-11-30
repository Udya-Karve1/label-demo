package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class UpdateLabelSearch {

	private String searchLabelTypeId;
	private String searchLabelName;
	private Integer searchLabelMapTypeId;
	private String searchLabelMapTypeValue;
}