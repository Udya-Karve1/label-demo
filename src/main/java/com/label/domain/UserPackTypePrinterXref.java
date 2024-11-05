package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class UserPackTypePrinterXref{
	private Integer packTypePrintXrefId;
	private Integer userId;
	private Integer labelPackagingTypeId;
	private Integer labelPrinterId;
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User updateUser;
	@ToString.Exclude private Date updateDt;
}
