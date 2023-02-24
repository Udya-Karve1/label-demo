package com.label.domain;


import java.util.Date;

import lombok.Data;

import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class JobProcessAudit {
	private Integer processAuditId;	
	private Integer jobId;
	private Integer processAuditTypeId;
	private String transactionUser;
	private String transactionDt;
	private String notesTx;
	private String nameTx;
	private String doNo;
	private String loadNo;	
@ToString.Exclude private User createUserId;
@ToString.Exclude private Date createDt;

}
