package com.label.domain;

import java.util.Date;
import java.util.List;

import com.label.model.DateCode;
import com.label.model.LabelPrintData;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelNote {
private String noteLine;
private String noteType;
private String noteText;
private String shortDesc;

}
