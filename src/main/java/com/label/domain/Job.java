package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class Job extends Warehouse {
	private Integer jobId;
	//private Integer loadId;
	private String deliveryNo;
	private String deliveryLineNo;
	private String billToAcctNo;
	private String shipToAcctNo;
	private String sentToLscFl;
	private String sentToWmsFl;

}
