package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class FacilityStationCategory extends CodeName{
private Integer stationCategoryId;
private String stationCategoryNm;
private String activeFl;

}
