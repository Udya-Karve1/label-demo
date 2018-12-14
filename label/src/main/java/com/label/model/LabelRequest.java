package com.label.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.label.domain.Label;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
public class LabelRequest {

	private String printer;
	private Label label;
	private Map<String, String> namedSubStringMap = new HashMap<String, String>();
	private Integer printQty;
	private List<Integer> boxQuantites;
	private TreeMap<Integer, List<DateCode>> dateCodeBoxData;
	private TreeMap<Integer, String> boxWeightData;
	
	public Integer getTotalQuantityAcrossAllBoxes() {
		int total = 0;
		if (boxQuantites != null) {
			for (Integer boxQuantity : boxQuantites) {
				total += boxQuantity.intValue();
			}
		}
		return new Integer(total);
	}
	
	public String getLabelFilePath() {
		return label.getLabelType().getDirectoryPathTx() + label.getName();
	}
}