package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class JobData extends CodeName{
	private String jobId;
	private String deliveryNo;
	private String deliveryLineNo;
	private String userName;
	private String startDate;
	private String minutesOpen;
	private String completionDate;
	private String minDiff;
}
