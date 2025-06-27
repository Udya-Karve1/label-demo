package com.label.domain;


import java.util.Date;

import org.apache.ibatis.annotations.Result;

import lombok.Data;

import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor
public class PrinterMaintainanceDetails {
	private Integer printerId;	
	private String printerName;
	private String networkName;
	private String ipAddress;
	private String activeFlag;
	private String notesText;

}
