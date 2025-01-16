package com.label.domain;


import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class ApprovedPart {
		private Integer approvedPartId;	
		private String partNumber;
		private Integer approvedPartTypeId;
		private Integer approvedPartStatusList;
		private String partMfgId;
		private String custPartNo;
		private String activeFl;
		private String supplierCode;
		private String approvedPartCd; //QC53722
		@ToString.Exclude private User createUser;
		@ToString.Exclude private Date createDt;
		@ToString.Exclude private User updateUser;
		@ToString.Exclude private Date updateDt;
		
		// New field to store formatted date
	    private String formattedUpdateDt; //QC53722
	}
