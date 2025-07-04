package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class FacilityStation extends CodeName{
private Integer stationId;
private String stationName;
private Integer facilityId;
private String facilityName;
private Integer stationCategoryId;
private String stationCategoryName;
private String activeFl;

}
