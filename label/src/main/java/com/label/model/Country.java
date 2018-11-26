package com.label.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false)
public class Country extends CodeName {

	private String countryIsoAlpha2Code;
	private String countryIsoAlpha3Code;
	private Integer countryIsoNo;
}
