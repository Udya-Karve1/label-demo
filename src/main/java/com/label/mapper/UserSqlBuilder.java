package com.label.mapper;

import org.apache.ibatis.jdbc.SQL;
import org.apache.logging.log4j.util.Strings;

import com.label.form.UpdateLabelSearch;

public class UserSqlBuilder {

	public static String buildLabelSearch(final UpdateLabelSearch updateLabelSearch) {
		return new SQL() {
			{
				SELECT("distinct l.label_id, l.label_nm, l.default_label_fl, lt.label_type_id, lt.label_type_cd, lt.label_type_nm");
				FROM("label_own.label l");
				INNER_JOIN("label_own.label_type lt on lt.label_type_id = l.label_type_id");
				if (updateLabelSearch != null) {
					if (updateLabelSearch.getSearchLabelMapTypeId() != null && !Strings.isBlank(updateLabelSearch.getSearchLabelMapTypeValue())) {
						INNER_JOIN("label_own.label_map lm on lm.label_id = l.label_id");
						WHERE("lm.label_map_type_id = #{searchLabelMapTypeId}", "lm.label_map_value_tx like '%" + updateLabelSearch.getSearchLabelMapTypeValue() + "%'");
					}
					if (!Strings.isBlank(updateLabelSearch.getSearchLabelTypeId())) {
						WHERE("lt.label_type_id = #{searchLabelTypeId}");
					}
					if (!Strings.isBlank(updateLabelSearch.getSearchLabelName())) {
						WHERE("l.label_nm like '%" + updateLabelSearch.getSearchLabelName() + "%'");
					}
				}
				ORDER_BY("label_nm");
			}
		}.toString();
	}
}