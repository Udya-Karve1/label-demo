package com.label.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
public class PartsPendingApprovalQueue {
	//QC53722 Created POJO class
	private Integer id;
	private String partNumber;
	private String approvedPartTypeName;
	private String partMfgId;
	private String custPartNo;
	private String supplierCode;
}
