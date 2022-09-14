package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class JobRequest {
	private String deliveryNo;
	private String pieceIdentifierCd;
	private String deliveryLineNo;
	private List<JobLoad> jobLoadList;
	private Integer labelId;
	private Integer packagingType;
	private List<String> avgLabelList;
	private Integer labelQt;
	private String noLabel;
	private List<String> loadId;
	private List<LabelPrintAudit> labelPrintAuditList;
	private String caseIdentifierCd;
	private String totalLabelCnt;
	// QC 41477
	private String shipLineIdCd;
	//DD: 41527
	private String jobId;
	private String searchLabelTypeCode; //QC#44423
}
