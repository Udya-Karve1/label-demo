package com.label.domain;


import java.sql.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
public class DateCodeStartDates {
	private Integer id;
	private Integer year;
	private Date startingDate;
	private String formatDate;
}
