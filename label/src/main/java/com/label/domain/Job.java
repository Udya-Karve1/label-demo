package com.label.domain;

import java.util.Date;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class Job extends CodeName {
	private String deliveryNo;
	private String deliveryLineNo;
	private String shcCode;
	private String billToAcctNo;
	private String shipToAcctNo;
	private String sentToLscFl;
	private String sentToWmsFl;
	private List<JobLoad> jobLoadList;
	private String labelType; //QC#44423
	private String loadNo; //QC#44423

}
