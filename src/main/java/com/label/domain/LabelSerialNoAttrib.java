package com.label.domain;

import java.sql.Date;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data 
@NoArgsConstructor
public class LabelSerialNoAttrib extends CodeName {
	private Integer id;
	private Integer labelId;
	private String labelIdS;
	private String useAlphaPrefix;
	private String nextAlphaToUse;
	private Integer maxSizeOfSn;
	private String labelNm;
	@ToString.Exclude private User createUser;
	@ToString.Exclude private Date createDt;
	@ToString.Exclude private User updateUser;
	@ToString.Exclude private Date updateDt;
}
