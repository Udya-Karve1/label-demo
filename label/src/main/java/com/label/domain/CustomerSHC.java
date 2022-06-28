package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor

public class CustomerSHC {
	private Integer customerSHCTypeID;
	private Integer customerSHCID;
	private Integer customerSHCCode;
	@ToString.Exclude private User CreateUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User UpdateUser;
	@ToString.Exclude private Date updateDt;


	
}