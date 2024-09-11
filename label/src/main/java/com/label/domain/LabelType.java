package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelType extends CodeName {

	public static final String DELIVERY_BY_SHC = "DOSHC";
	public static final String RECEIVING_WAYBILL = "RECWY";
	public static final String INBOND_LABEL = "INBND";
	public static final String LABELING_MACHINE = "LBLMH"; //QC#44423
	public static final String MANUAL_WHS_LABEL = "MLWHS"; //QC51303
	
	private String directoryPathTx;
}