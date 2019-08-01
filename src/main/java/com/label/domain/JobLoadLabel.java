package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobLoadLabel extends CodeName{
	private JobLoad jobLoad;
	private Integer jobLoadId;
	private Integer labelId;
	private Integer labelQt;
	
		
}
