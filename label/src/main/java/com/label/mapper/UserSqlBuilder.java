package com.label.mapper;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import com.label.form.LabelPrintHistorySearch;
import com.label.form.UpdateLabelSearch;
import com.label.form.UpdateUserSearch;
import com.label.form.UpdateWarehouseSearch;

public class UserSqlBuilder {

	public static String buildLabelSearch(final UpdateLabelSearch updateLabelSearch) {
		return new SQL() {
			{
				SELECT("distinct l.label_id, l.label_nm, l.default_label_fl, lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm");
				FROM("label_own.label l");
				INNER_JOIN("label_own.label_type lt on lt.label_type_id = l.label_type_id");
				LEFT_OUTER_JOIN("label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId}");
				if (updateLabelSearch != null) {
					if(updateLabelSearch.getPackagingTypeId() != null ) {
						INNER_JOIN("label_own.label_packaging_xref lpx on lpx.label_id = l.label_id");
					}
					if (updateLabelSearch.getSearchLabelMapTypeId() != null && StringUtils.isNotBlank(updateLabelSearch.getSearchLabelMapTypeValue())) {
						INNER_JOIN("label_own.label_map lm on lm.label_id = l.label_id");
						WHERE("lm.label_map_type_id = #{searchLabelMapTypeId}", "lm.label_map_value_tx like '%" + updateLabelSearch.getSearchLabelMapTypeValue() + "%'");
					}
					if (updateLabelSearch.getSearchLabelTypeId() != null) {
						WHERE("lt.label_type_id = #{searchLabelTypeId}");
					}
					if (StringUtils.isNotBlank(updateLabelSearch.getSearchLabelName())) {
						WHERE("l.label_nm like '%" + updateLabelSearch.getSearchLabelName().toUpperCase() + "%'");
					}
					if (StringUtils.isNotBlank(updateLabelSearch.getDefaultLabelFl())) {
						WHERE("l.default_label_fl = #{defaultLabelFl}");
					}
					if(updateLabelSearch.getPackagingTypeId() != null ) {
						WHERE("lpx.packaging_type_id = #{packagingTypeId}");
					}
				}
				ORDER_BY("label_nm");
			}
		}.toString();
	}
	
	public static String buildLabelPrintHistDeliverySearch(final LabelPrintHistorySearch search) {
		return new SQL() {
			{
				SELECT("lphd.label_print_hist_delivery_id, lphd.delivery_no, lphd.delivery_line_no, l.label_nm, lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, u.user_id, " +
						"u.avnet_global_user_id, u.last_nm, u.first_nm, (lphd.create_dt-#{timezoneOffest}/24) as create_dt ");
				FROM("label_own.label_print_hist_delivery lphd");
				INNER_JOIN("label_own.label l on l.label_id = lphd.label_id");
				INNER_JOIN("label_own.label_type lt on lt.label_type_id = l.label_type_id");
				LEFT_OUTER_JOIN("label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId}");
				INNER_JOIN("label_own.users u on u.user_id = lphd.create_user_id");
				if (search != null) {
					WHERE("lphd.delivery_no = #{deliveryNo}");
					if (StringUtils.isNotBlank(search.getDeliveryLineNo())) {
						WHERE("lphd.delivery_line_no = #{deliveryLineNo}");
					}
				}
				ORDER_BY("create_dt");
			}
		}.toString();
	}
	
	public static String buildUserSearch(final UpdateUserSearch updateUserSearch) {
		return new SQL() {
			{
				SELECT("u.user_id, u.first_nm, u.last_nm, u.active_fl, u.last_login_dt, u.avnet_global_user_id, ur.user_role_id, ur.user_role_cd, nvl(url.user_role_nm, ur.user_role_nm) as user_role_nm");
				FROM("label_own.users u");
				INNER_JOIN("label_own.user_role ur on ur.user_role_id = u.user_role_id");
				LEFT_OUTER_JOIN("label_own.user_role_lang url on url.user_role_id = ur.user_role_id and url.language_id = #{languageId}");
				if (updateUserSearch != null) {
					if (StringUtils.isNotBlank(updateUserSearch.getAvnetGlobalUserId())) {
						WHERE("u.avnet_global_user_id = #{avnetGlobalUserId}");
					}
					if (StringUtils.isNotBlank(updateUserSearch.getLastNm())) {
						WHERE("upper(u.last_nm) like '%" + updateUserSearch.getLastNm().toUpperCase() + "%'");
					}
				}
			}
		}.toString();
	}
	
	public static String buildWarehouseSearch(final UpdateWarehouseSearch updateWarehouseSearch) {
		return new SQL() {
			{
				SELECT("warehouse_id as id, warehouse_cd as code, warehouse_nm as name, address_tx_01 as addressTx01, address_tx_02 as addressTx02, address_tx_03 as addressTx03, address_tx_04 as addressTx04, send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl, wms_type_cd as wmsTypeCd, average_label_rate as averageLabelRate");
				FROM("label_own.warehouse");
				if (updateWarehouseSearch != null) {
					if (StringUtils.isNotBlank(updateWarehouseSearch.getWarehouseCd())) {
						WHERE("upper(warehouse_cd) like '%" + updateWarehouseSearch.getWarehouseCd().toUpperCase() + "%'");
					}
				}
			}
		}.toString();
	}
}