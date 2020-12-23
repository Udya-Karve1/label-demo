package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class LabelPrintHist {

	private Integer id;
	private Label label;
	
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
}