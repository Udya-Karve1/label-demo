package com.label.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class DateCode {

	private String dateCode;
	private String lotCode;
	private String traceCode;
	private String batch;
	private String coo;
	private Integer quantity;
	private String loadId;
	private String billToCustomer;
	private String shipToCustomer;
	// ME: 07/13/2021 - QC 47471
	private String soldToCustomer;
	// ME: 08/07/2019 - Added for these 2 new attributes
	private String caseIdentifier;
	private String pieceIdentifier;
	// DC: QC-41072
	private String dateCodeFlag;
	//QC 41477
	private String shipLineId;
	//QC 49345 
	private String dateCodeYYYYMMDD;
}