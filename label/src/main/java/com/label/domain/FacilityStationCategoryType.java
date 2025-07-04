package com.label.domain;

import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data @NoArgsConstructor
public class FacilityStationCategoryType {
	private Integer stationCategoryId;
	private String stationCategoryName;
	private String activeFlag;
	private String createUser;
	private Date createDt;
	private String updateUser;
	private Date updateDt;
}
