package com.label.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class MoistureSensitivityLevel extends CodeName {

	private Integer maxExposeHoursAm;
}
