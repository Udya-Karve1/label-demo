package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class AvgCostXref extends CodeName{
	private Warehouse warehouse;
	private LabelPackagingType packagingType;
	private Double averageCost;
}
