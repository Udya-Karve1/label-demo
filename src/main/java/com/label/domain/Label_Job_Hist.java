package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class Label_Job_Hist extends LabelJob {
	private Integer secondsDiff;
	private Date completedDt;
	private Integer completedUserId;


}
