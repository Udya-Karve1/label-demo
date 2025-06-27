package com.label.domain;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelPrinterCategory extends CodeName{
private Integer labelPrinterCategoryId;
private String categoryName;
private String activeFl;

}
