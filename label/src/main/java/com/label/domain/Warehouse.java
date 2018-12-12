package com.label.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data @NoArgsConstructor @EqualsAndHashCode(callSuper=false) @ToString(callSuper=true)
public class Warehouse extends CodeName {

	private String addressTx01;
	private String addressTx02;
	private String addressTx03;
	private String addressTx04;
	private String shcUrl = "https://avtinc.sharepoint.com/sites/Global-Logistics/quality/CIIs/Forms/AllItems.aspx?id=%2Fsites%2FGlobal-Logistics%2Fquality%2FCIIs%2FCIIs";
}
