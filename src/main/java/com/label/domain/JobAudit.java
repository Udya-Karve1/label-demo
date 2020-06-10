package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobAudit extends CodeName {
	private Integer jobAuditId;
	private Integer jobId;
	private String deliveryNo;
	private String deliveryLineNo;
	private Date origCompDt;
	private Date newCompDt;
	private Integer jobCreatedByUserId;
	private String changeRsn;
	
}
