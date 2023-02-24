package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
@Data @NoArgsConstructor
public class JobStatusType extends CodeName {
	private Integer jobStatusId;
	private String nameTx;
	private String activeFl;
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User updateUser;
	@ToString.Exclude private Date updateDt;
}
