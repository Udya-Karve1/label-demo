package com.label.domain;

import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobLoad extends CodeName{
	private String loadId;
	private String pieceIdentifierCd;
	private Job job;
	private JobRequest jobRequest;
	private JobLoad jobLoad;
	private List<JobLoadLabel> jobLoadLabelList;
	private String caseIdentifierCd;
	// QC 41477
	private String shipLineIdCd;
}
