package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrinter extends CodeName{
private Integer labelPrinterId;
private String printerNm;
private String networkNm;
private String networkIpAddr;
private Integer facilityId;
private String facilityName;
private String activeFl;
private String notesTx;
private Integer printerTypeId; //QC#60794
private Integer stationId;
private String stationName;
private Integer printerCategoryId; 
private String categoryName;
private String makeName;
private String modelName;
private String serialNumber;
}
