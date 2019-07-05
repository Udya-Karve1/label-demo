package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelJob extends Warehouse {
	private Integer labelJobsId;
	private Integer loadId;
	private String deliveryNo;
	private String deliveryLineNo;

}
