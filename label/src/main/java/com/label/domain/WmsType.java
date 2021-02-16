package com.label.domain;

import org.springframework.security.core.GrantedAuthority;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class WmsType extends CodeName{
	private String wmsTypeCd;
	private String nameTx;
	private String active;

}
