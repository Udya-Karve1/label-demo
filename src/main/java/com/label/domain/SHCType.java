package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class SHCType extends CodeName {
	private Integer shcTypeId;
	private String nameTx;
	private String activeFl;
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User updateUser;
	@ToString.Exclude private Date updateDt;
	private Integer approvedPartTypeId;		// Added as part of QC#56428
	private String approvedPartTypeNameTx;	// Added as part of QC#56428
}
