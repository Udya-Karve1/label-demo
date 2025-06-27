package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelFacility extends CodeName{
private Integer facilityId;
private String facilityName;
private String activeFl;

}
