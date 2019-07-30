package com.label.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobLoadLabel extends CodeName{
	private Integer jobLoadId;
	private Integer labelId;
	private Integer labelQt;
	private Job job;
		
}
