package com.label.domain;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class Label extends CodeName {

	private String defaultLabelFl;
	private String customerSHCCode;
	private LabelType labelType;
	private List<LabelField> labelFieldList;
	/*ALPS Enhancements: added for saving packagingTypes for label*/
	private List<LabelPackagingType> packagingTypeList;
	private List<LabelMap> labelMapList; //QC53326
	private String labelFolderLocation;
	public LabelField getMultiOccurrenceField() {
		if (labelFieldList != null) {
			for (LabelField labelField : labelFieldList) {
				// A label can only have multi occurance field
				if ("Y".equals(labelField.getLabelTypeField().getMaximumOccurrenceFl())) {
					return labelField;
				}
			}
		}
		return null;
	}
}