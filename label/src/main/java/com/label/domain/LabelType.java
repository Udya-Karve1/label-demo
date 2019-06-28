package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Data is located in the label_own.label_type table.  This is where you will find the
 * location of where the label directory path is.  There is no CRUD so you will have to modify manually.
 * <br>Keywords: Format, Label Directory
 *
 */
@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class LabelType extends CodeName {

	public static final String DELIVERY_BY_SHC = "DOSHC";
	public static final String RECEIVING_WAYBILL = "RECWY";
	public static final String INBOND_LABEL = "INBND";
	
	private String directoryPathTx;
}