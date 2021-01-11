package com.label.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelResponse {

	private boolean success = true;
	private String message;
	private String xml;
}