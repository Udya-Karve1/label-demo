package com.label.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class AvgCostPerLoad extends CodeName {
	private Integer jobId;
	private String loadId;
	private Integer labelId;
	private Integer packagingTypeId;
	private Double averageCost;
	private Integer cnt;
	private String caseIdentifier;
	private String shipLineId;
}
