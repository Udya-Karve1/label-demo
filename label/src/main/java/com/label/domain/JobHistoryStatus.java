package com.label.domain;


import java.util.Date;

import lombok.Data;

import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class JobHistoryStatus {
	private Integer jobId;
	private String currentStatus;
	private String nameTx;
	private String dlvryNo;
	private String dlvryLnNo;
	private String loadNmbr;
	private String statuschangeId;
 private String createUserNm;
 private Date createDt;
 private Date completeDt;
 private String completeUserNm;

}