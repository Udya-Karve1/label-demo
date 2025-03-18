package com.label.domain;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data @NoArgsConstructor
public class PrinterType {
	private Integer printerTypeId;
	private String printertypeName;
	private String labelFolderLocation;
	private String activeFlag;
	private String createUser;
	private Date createDt;
	private String updateUser;
	private Date updateDt;
}
