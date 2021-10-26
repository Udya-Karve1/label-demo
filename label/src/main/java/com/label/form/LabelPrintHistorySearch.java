package com.label.form;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrintHistorySearch {

	private String searchLabelTypeCode;
	private String deliveryNo;
	private String deliveryLineNo;
	private Double timezoneOffest; // Changed the datatype to Double
	private Integer languageId;
}