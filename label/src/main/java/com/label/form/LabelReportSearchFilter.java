package com.label.form;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelReportSearchFilter {
	private String searchPackageTypeId;
	private Date fromdatepicker;
	private Date todatepicker;
	private String datatoshow;
	private String shccode;
	private String deliveryNo;
	private String lblname;
	private String selectedWarehouses;
	private String cmpltJobOnly;		//QC#52689 -- By C22916
}
