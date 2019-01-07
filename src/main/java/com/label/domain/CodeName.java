package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class CodeName {

	public static final String USER_ROLE_ADMIN_CD = "ADMIN";
	public static final String USER_ROLE_LABEL_PRINTER_CD = "PRINT";
	
	public static final Integer LANGUAGE_ENGLISH_ID = new Integer(1);
	public static final String LANGUAGE_ENGLISH_CD = "EN";
	
	public static final String LABEL_MAP_TYPE_SHC_CD = "SHC";
	
	private Integer id;
	private String code;
	private String name;
	
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User updateUser;
	@ToString.Exclude private Date updateDt;
}
