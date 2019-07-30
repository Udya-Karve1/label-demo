package com.label.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobLoad extends CodeName{
	private Integer jobId;
	private String loadId;
	private Job job;
}
