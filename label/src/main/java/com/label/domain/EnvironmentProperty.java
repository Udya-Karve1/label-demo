package com.label.domain;

import java.util.Date;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class EnvironmentProperty extends CodeName {
	private String tier;
	private String name;
	private String value;

}
