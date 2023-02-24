package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelPackagingType extends CodeName {
	private String packagingTypeName;
	private Double averageCost;
	private String activeFl;
	private List<Label> labels;
	private Label currentLabel;
	private int aoiLabelTypeID; //QC#44423

}
