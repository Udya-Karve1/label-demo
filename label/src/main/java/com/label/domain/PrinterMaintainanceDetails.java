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
	private String facility;
	private String stationName;
	private String printerCategory;
	private String activeFlag;
	private String notesText;
	private String printerType;
	private String makeName;
	private String modelName;
	private String serialNumber;
}
