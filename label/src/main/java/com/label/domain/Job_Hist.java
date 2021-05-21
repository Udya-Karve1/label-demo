package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class Job_Hist extends Job {
	private Integer secondsDiff;
	private Date completedDt;
	private Integer completedUserId;


}
