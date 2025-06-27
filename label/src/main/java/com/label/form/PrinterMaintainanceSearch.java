package com.label.form;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class PrinterMaintainanceSearch {

	private String loadNumberSearch;
	private String doNumber;
	private String processAuditTypeID;
	private Date fromdatepicker;
	private Date todatepicker;
	private String datatoshow;
}