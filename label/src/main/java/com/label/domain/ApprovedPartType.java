package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor

public class ApprovedPartType {
	private Integer approvedPartTypeId;
	private String partTypeName;
	private String approvalGroupEmail; //QC53722
	private String activeFl;
	@ToString.Exclude private User CreateUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User UpdateUser;
	@ToString.Exclude private Date updateDt;


	
}