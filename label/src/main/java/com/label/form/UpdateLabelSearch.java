package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class UpdateLabelSearch {

	private Integer searchLabelTypeId;
	private String searchLabelName;
	private Integer searchLabelMapTypeId;
	private String searchLabelMapTypeValue;
	private Integer languageId;
	private String defaultLabelFl;
	private Integer packagingTypeId;
}