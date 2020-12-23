package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelField extends CodeName {

	public static final String TOTAL_QUANTITY = "TOTAL_QUANTITY";
	//public static final String PACKAGE_NUMBER = "PACKAGE_NUMBER"; 
	public static final String PACKAGE_WEIGHT = "PACKAGE_WEIGHT";
	public static final String TOTAL_PACKAGES = "TOTAL_PACKAGES";
	public static final String QTY_PER_PACKAGE = "QTY_PER_PACKAGE";
	public static final String DATE_CODE = "DATE_CODE";
	public static final String TRACE_CODE = "TRACE_CODE";
	public static final String LOT_CODE = "LOT_CODE";
	public static final String COO_CODE = "COO_CODE";
	public static final String COO_NAME = "COO_NAME";
	public static final String DATE_CODE_QTY = "DATE_CODE_QTY";
	public static final String MSL_CODE = "MSL_CODE";
	public static final String MSL_EXPOSED_HOURS = "MSL_EXPOSED_HOURS";
	public static final String DATE_LOT_COO_PER_PACKAGE = "DATE_LOT_COO_PER_PACKAGE";
	public static final String REVISION = "REVISION";
	public static final String SERIAL = "SERIAL";
	public static final String BATCH = "BATCH";
	public static final String CAGE = "CAGE";
	private Label label;
	private LabelTypeField labelTypeField;
	private Integer fieldMaximumOccurrenceQt;
	private String dataRequiredFl;
	private String displayFieldHelpTx;
	private String userInputStartValue;
}