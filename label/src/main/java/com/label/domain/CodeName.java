package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class CodeName {

	public static final String USER_ROLE_ADMIN_CD = "ADMIN";
	public static final String USER_ROLE_LABEL_PRINTER_CD = "PRINT";
	
	public static final String LANGUAGE_ENGLISH_CD = "EN";
	
	private Integer id;
	private String code;
	private String name;
	
	private User createUser;
	private Date createDt;
	private User updateUser;
	private Date updateDt;
}
