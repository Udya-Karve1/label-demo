package com.label.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class PackageData {

	private Integer packageNumber;
	private Integer quantity;
	private String weight;
}
