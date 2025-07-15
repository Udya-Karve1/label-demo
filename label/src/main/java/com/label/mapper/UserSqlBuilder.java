package com.label.mapper;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.jdbc.SQL;
import com.label.form.JobHistoryStatusSearch;
import com.label.form.JobProcessAuditSearch;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.LabelReportSearchFilter;
import com.label.form.PrinterMaintainanceSearch;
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
						"u.avnet_global_user_id, u.last_nm, u.first_nm, (lphd.create_dt-#{timezoneOffest}/24) as create_dt,  w.WAREHOUSE_CD AS whs_cd"); //QC 47471 - Added Warehouse Code
				FROM("label_own.label_print_hist_delivery lphd");
				INNER_JOIN("label_own.label l on l.label_id = lphd.label_id");
				INNER_JOIN("label_own.label_type lt on lt.label_type_id = l.label_type_id");
				LEFT_OUTER_JOIN("label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId}");
				INNER_JOIN("label_own.users u on u.user_id = lphd.create_user_id");
				LEFT_OUTER_JOIN("label_own.warehouse w ON w.WAREHOUSE_ID = u.WAREHOUSE_ID "); //QC 47471 - Added this join clause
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
				SELECT("warehouse_id as id, warehouse_cd as code, warehouse_nm as name, address_tx_01 as addressTx01, address_tx_02 as addressTx02, address_tx_03 as addressTx03, address_tx_04 as addressTx04, send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl, wms_type_cd as wmsTypeCd, average_label_rate as averageLabelRate, DISPLAY_FC_INFO_FL as freightCarrierInfo");
				FROM("label_own.warehouse");
				if (updateWarehouseSearch != null) {
					if (StringUtils.isNotBlank(updateWarehouseSearch.getWarehouseCd())) {
						WHERE("upper(warehouse_cd) like '%" + updateWarehouseSearch.getWarehouseCd().toUpperCase() + "%'");
					}
				}
			}
		}.toString();
	}
	// DC : 41084
//	public static String buildreportOneSearch(final LabelReportSearchFilter searchFilter) {
//		return new SQL() {
//			{
//				SELECT("to_char(jh.completed_dt,'MM/DD/YYYY') as job_date, u.first_nm||' '||u.last_nm as user_name,"
//						+ " pt.name_tx as package_type, count( distinct jh.job_id) as total_jobs_completed, "
//						+ "count(phd.label_id) as total_labels_printed, round(sum((jh.completed_dt - jh.create_dt)*24*60),0) as total_time_minutes ");
//				
//				FROM("label_own.job_hist jh, label_own.users u, label_own.label_print_hist_delivery phd, "
//						+ "label_own.label_packaging_xref px,label_own.label_packaging_type pt");
//				
//				WHERE("jh.completed_user_id = u.user_id");
//				WHERE("jh.job_id = phd.job_id");
//				WHERE("phd.label_id = px.label_id");
//				WHERE("px.packaging_type_id = pt.packaging_type_id");
//				
//				if (searchFilter != null) {
//					if(searchFilter.getSearchPackageTypeId()!=null && !searchFilter.getSearchPackageTypeId().equalsIgnoreCase("ALL")) {
//						WHERE("pt.PACKAGING_TYPE_ID="+searchFilter.getSearchPackageTypeId());
//					}
//					if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
//						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
//						String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
//						String toDate=dateFormat.format(searchFilter.getTodatepicker());
//					//	WHERE("phd.create_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
//						WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
//					}
//				}
//				GROUP_BY("to_char(jh.completed_dt,'MM/DD/YYYY'), u.first_nm||' '||u.last_nm, pt.name_tx");
//				ORDER_BY("1, 2, 3");
//			}
//		}.toString();
//	}
	// DC : 41084
		public static String buildreportOneSearch(final LabelReportSearchFilter searchFilter) {
			return new SQL() {
				{
				//47682
					SELECT("to_char(jh.completed_dt,'MM/DD/YYYY') as job_date, u.first_nm||' '||u.last_nm as user_name,"
							//+ " pt.name_tx as package_type, count( distinct jh.job_id) as total_jobs_completed, "
							+ "sum(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0)) as total_labels_printed,"
							+ "sum(round(((jh.completed_dt - jh.create_dt)*24*60),2)) as total_time_minutes, "
							//Adding new columns
							+"sum(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 1),0)) as total_Inner_Labels,"
							+"sum(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 2),0)) as total_Outer_Labels,"
							+"sum(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 3),0)) as total_Device_Labels,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(((nvl((select count(phd.label_id) "
							+"from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 1),0)) "
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as inner_time,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(("
							+"(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 2),0)) "
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as outer_time,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(("
							+"(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 3),0))"
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as device_time,"
							//+"w.warehouse_cd as whs_cd");//QC 47471 added warehouse code
							+"jh.SHIP_FROM_COMPANY_CD as whs_cd ");//QC 49515 warehouse code table changed 
					//47682 end to label_print_hist_delivery
					
					//FROM("label_own.job_hist jh, label_own.users u, label_own.warehouse w");//QC 47471 added warehouse table to fetch warehouse code
					FROM("label_own.job_hist jh, label_own.users u"); //QC 49515 warehouse table removed
					
					WHERE("jh.completed_user_id = u.user_id");
					//WHERE("lp.ship_from_company_cd = u.warehouse_id"); //QC 47471 added this clause
					WHERE("jh.job_id in (select job_id from label_own.label_print_hist_delivery where job_id = jh.job_id)");
//					WHERE("phd.label_id = px.label_id");
//					WHERE("px.packaging_type_id = pt.packaging_type_id");
					
					if (searchFilter != null) {
//						if(searchFilter.getSearchPackageTypeId()!=null && !searchFilter.getSearchPackageTypeId().equalsIgnoreCase("ALL")) {
//							WHERE("pt.PACKAGING_TYPE_ID="+searchFilter.getSearchPackageTypeId());
//						}
						if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
							DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
							String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
							String toDate=dateFormat.format(searchFilter.getTodatepicker());
						//	WHERE("phd.create_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
							WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
						}
						//QC#52689 - Start - By C22916
						if(!searchFilter.getCmpltJobOnly().isEmpty() && searchFilter.getCmpltJobOnly().equalsIgnoreCase("Y")) {
							WHERE("jh.JOB_STATUS_ID = '1'");
						}
						//QC#52689 - End
					}
					//GROUP_BY("to_char(jh.completed_dt,'MM/DD/YYYY'), u.first_nm||' '||u.last_nm, w.warehouse_cd");//QC 47471 added warehouse code
					GROUP_BY("to_char(jh.completed_dt,'MM/DD/YYYY'), u.first_nm||' '||u.last_nm, jh.SHIP_FROM_COMPANY_CD");//QC 49515 warehouse table removed
					ORDER_BY("1, 2");
				}
			}.toString();
			
		}
		
		//QC #44840
		public static String buildreportOneSearchNew(final LabelReportSearchFilter searchFilter) {
			return new SQL() {
				{
					//QC47682
					SELECT("to_char(jh.completed_dt,'MM/DD/YYYY') as job_date, u.first_nm||' '||u.last_nm as user_name,"
							//+ " pt.name_tx as package_type, count( distinct jh.job_id) as total_jobs_completed, "
							+ "sum(nvl((select sum(label_qt) from label_own.label_print_hist_delivery where job_id = jh.job_id),0)) as total_labels_printed,"
							+ "sum(round(((jh.completed_dt - jh.create_dt)*24*60),2)) as total_time_minutes, "
							//Adding new columns
							+"sum(nvl((select sum(phd.label_qt) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 1),0)) as total_Inner_Labels,"
							+"sum(nvl((select sum(phd.label_qt) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 2),0)) as total_Outer_Labels,"
							+"sum(nvl((select sum(phd.label_qt) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 3),0)) as total_Device_Labels,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(((nvl((select count(phd.label_id) "
							+"from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 1),0)) "
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as inner_time,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(("
							+"(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 2),0)) "
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as outer_time,"
							+"sum(nvl(round(((round(((jh.completed_dt - jh.create_dt)*24*60),2))*nvl(("
							+"(nvl((select count(phd.label_id) from label_own.label_print_hist_delivery phd "
							+"where job_id = jh.job_id  and phd.LABEL_PCKG_TYPE_ID = 3),0))"
							+"/(nvl((select count(label_id) from label_own.label_print_hist_delivery where job_id = jh.job_id),0))),0)),4),0)) as device_time,"
//							+"w.warehouse_cd as whs_cd");//QC 47471 added warehouse code
							+"jh.SHIP_FROM_COMPANY_CD as whs_cd");//QC 49515 warehouse code table changed 
					//QC47682 end
//					FROM("label_own.job_hist jh, label_own.users u, label_own.warehouse w"); //QC 47471 added warehouse table to fetch warehouse code
					FROM("label_own.job_hist jh, label_own.users u"); //QC 49515 warehouse table removed

					
					WHERE("jh.completed_user_id = u.user_id");
//					WHERE("w.warehouse_id = u.warehouse_id"); //QC 47471 added this clause
					WHERE("jh.job_id in (select job_id from label_own.label_print_hist_delivery where job_id = jh.job_id)");
//					WHERE("phd.label_id = px.label_id");
//					WHERE("px.packaging_type_id = pt.packaging_type_id");
					
					if (searchFilter != null) {
//						if(searchFilter.getSearchPackageTypeId()!=null && !searchFilter.getSearchPackageTypeId().equalsIgnoreCase("ALL")) {
//							WHERE("pt.PACKAGING_TYPE_ID="+searchFilter.getSearchPackageTypeId());
//						}
						if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
							DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
							String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
							String toDate=dateFormat.format(searchFilter.getTodatepicker());
						//	WHERE("phd.create_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
							WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
						}
						//QC#52689 - Start - By C22916
						if(!searchFilter.getCmpltJobOnly().isEmpty() && searchFilter.getCmpltJobOnly().equalsIgnoreCase("Y")) {
							WHERE("jh.JOB_STATUS_ID = '1'");
						}
						//QC#52689 - End
					}
//					GROUP_BY("to_char(jh.completed_dt,'MM/DD/YYYY'), u.first_nm||' '||u.last_nm, w.warehouse_cd");//QC 47471 added warehouse code
					GROUP_BY("to_char(jh.completed_dt,'MM/DD/YYYY'), u.first_nm||' '||u.last_nm, jh.SHIP_FROM_COMPANY_CD");//QC 49515 warehouse table removed
					ORDER_BY("1, 2");
				}
			}.toString();
		}
		
	// DC : 41084
	public static String buildreportTwoSearch(final LabelReportSearchFilter searchFilter) {
		return new SQL() {
			{
				/*SELECT("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY') AS job_date, jh.shc_cd,pt.name_tx AS package_type,"
						+ "COUNT(phd.label_id) AS total_labels_printed, w.warehouse as whs_cd");//QC 47471 Added warehouse code
				 */
				SELECT("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY') AS job_date, jh.shc_cd,pt.name_tx AS package_type,"
						+ "COUNT(phd.label_id) AS total_labels_printed, jh.ship_from_company_cd as whs_cd");//QC 47471 Added warehouse code
				//QC 49515 warehouse code table changed

				/*
				 * FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label_packaging_xref px,"
				 * +
				 * "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"
				 * );
				 */ //QC 47471 Added users and warehouse table
				
				/* FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,"
				 *		+ "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"); //QC47682
				 */
				FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,"
						+ "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"); 
				
				WHERE("jh.job_id = phd.job_id");
				//QC47682
				//WHERE("phd.label_id = px.label_id");
				//WHERE("px.packaging_type_id = pt.packaging_type_id");
				WHERE("phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id"); 
				//QC47682 end
				//WHERE("phd.create_user_id = u.user_id"); //QC 47471 Added this clause
				//WHERE("u.warehouse_id = w.warehouse_id"); //QC 47471 Added this clause
				WHERE("jh.ship_from_company_cd = w.warehouse_cd"); //QC 49515 
				
				if (searchFilter != null) {
					if(searchFilter.getSearchPackageTypeId()!=null && !searchFilter.getSearchPackageTypeId().equalsIgnoreCase("ALL")) {
						WHERE("pt.PACKAGING_TYPE_ID="+searchFilter.getSearchPackageTypeId());
					}
					if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
						String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
						String toDate=dateFormat.format(searchFilter.getTodatepicker());
						WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
					}
					if(searchFilter.getShccode()!=null && !searchFilter.getShccode().equalsIgnoreCase("")) {
						WHERE("jh.shc_cd="+searchFilter.getShccode());
					}
					//QC 47471 Added below clause
					if(searchFilter.getSelectedWarehouses()!=null && !searchFilter.getSelectedWarehouses().equalsIgnoreCase("")) {
						WHERE("w.warehouse_id in ("+searchFilter.getSelectedWarehouses() +")");
							}
				}
				//GROUP_BY("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY'),jh.shc_cd,pt.name_tx, w.warehouse_cd "); //QC 47471 Added warehouse code
				GROUP_BY("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY'),jh.shc_cd,pt.name_tx, jh.ship_from_company_cd "); //QC 49515 removed warehouse
				ORDER_BY("1, 2, 3");
			}
		}.toString();
	}
	//QC #44840
	public static String buildreportTwoSearchNew(final LabelReportSearchFilter searchFilter) {
		return new SQL() {
			{
				SELECT("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY') AS job_date, jh.shc_cd,pt.name_tx AS package_type,"
						+ "sum(phd.LABEL_QT) AS total_labels_printed, jh.ship_from_company_cd as whs_cd ");//QC 47471 Added warehouse code
				//QC 49515 warehouse code table changed
				
				/*FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,"
				 *		+ "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"); //QC 47471 Added users and warehouse table
				 */
				/*
				 * FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd," +
				 * "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"
				 * ); //QC 49515 warehouse table removed
				 */
				FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,"
						+ "label_own.label_packaging_type pt, label_own.warehouse w"); //QC 49515 removed users table
				
				WHERE("jh.job_id = phd.job_id");
				//QC47682
				//WHERE("phd.label_id = px.label_id");
				//WHERE("px.packaging_type_id = pt.packaging_type_id");
				WHERE("phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id"); 
				//QC47682 end
				/*
				 * WHERE("phd.create_user_id = u.user_id"); //QC 47471 Added this clause
				 * WHERE("u.warehouse_id = w.warehouse_id"); //QC 47471 Added this clause
				 */
				WHERE("jh.ship_from_company_cd = w.warehouse_cd");//QC 49515 changed warehouse table where clause to compare to job history table
				
				if (searchFilter != null) {
					if(searchFilter.getSearchPackageTypeId()!=null && !searchFilter.getSearchPackageTypeId().equalsIgnoreCase("ALL")) {
						WHERE("pt.PACKAGING_TYPE_ID="+searchFilter.getSearchPackageTypeId());
					}
					if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
						String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
						String toDate=dateFormat.format(searchFilter.getTodatepicker());
						WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
					}
					if(searchFilter.getShccode()!=null && !searchFilter.getShccode().equalsIgnoreCase("")) {
						WHERE("jh.shc_cd="+searchFilter.getShccode());
					}
					//QC 47471 Added below clause
					if(searchFilter.getSelectedWarehouses()!=null && !searchFilter.getSelectedWarehouses().equalsIgnoreCase("")) {
						WHERE("w.warehouse_id in ("+searchFilter.getSelectedWarehouses() +")");
					}
				}
				GROUP_BY("TO_CHAR(jh.completed_dt, 'MM/DD/YYYY'),jh.shc_cd,pt.name_tx, jh.ship_from_company_cd "); //QC 47471 Added warehouse code
				//QC 49515 removed warehouse
				ORDER_BY("1, 2, 3");
			}
		}.toString();
	}
	
	// DC : 41084
	public static String buildreportThreeSearch(final LabelReportSearchFilter searchFilter) {
		String reportBuildQuery = new SQL() {
		 
			{
				/*
				SELECT("l.label_nm,pt.name_tx as package_type,jh.shc_cd,jh.delivery_no,jh.delivery_line_no,phd.bill_to_acct_no,"
						+ "phd.ship_to_acct_no,jh.job_id,to_char(jh.create_dt,'MM/DD/YYYY') AS job_start_dt,"
						+"to_char(jh.completed_dt,'MM/DD/YYYY')   AS job_completion_dt,round(((jh.completed_dt - jh.create_dt) *24 * 60), 2) AS job_total_time_minutes"
						+", count(l.label_nm) as qty_printed");
				*/
				SELECT("l.label_nm,pt.name_tx as package_type,jh.shc_cd,jh.delivery_no,jh.delivery_line_no,phd.bill_to_acct_no"
						+", phd.ship_to_acct_no,jh.job_id"
						+", to_char(FROM_TZ((CAST(jh.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_start_dt"
						+", to_char(FROM_TZ((CAST(jh.completed_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_completion_dt"
						+", round(((jh.completed_dt - jh.create_dt) *24 * 60), 2) AS job_total_time_minutes"
						+", count(l.label_nm) as qty_printed"
				//		+", w.warehouse_cd as whs_cd, phd.sold_to_acct_no"); //QC 47471 Added warehouse code and sold to account no
						+", jh.ship_from_company_cd as whs_cd, phd.sold_to_acct_no"); //QC 49515 warehouse code table changed
				
				
				/*
				 * FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label l,label_own.label_packaging_xref px,"
				 * +
				 * "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"
				 * );
				 */ //QC 47471 Added users and warehouse table
				
				 /* FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label l,"
				  *		+ "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"); //QC47682
				  */
				
				FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label l,"
						+ "label_own.label_packaging_type pt, label_own.users u"); //QC 49515 warehouse table removed
				
				WHERE("jh.job_id = phd.job_id");
				WHERE("phd.label_id = l.label_id");
				//QC47682
				//WHERE("l.label_id = px.label_id");
				//WHERE("px.packaging_type_id = pt.packaging_type_id");
				WHERE("phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id"); 
				// QC47682 end
				WHERE("phd.create_user_id = u.user_id"); //QC 47471 Added this clause
				//WHERE("u.warehouse_id = w.warehouse_id"); //QC 47471 Added this clause
				//QC 49515 removed this clause
				
				if (searchFilter != null) {
					if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
						String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
						String toDate=dateFormat.format(searchFilter.getTodatepicker());
						WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
					}
					if(searchFilter.getShccode()!=null && !searchFilter.getShccode().equalsIgnoreCase("")) {
						WHERE("jh.shc_cd="+searchFilter.getShccode());
					}
					if(searchFilter.getDeliveryNo()!=null && !searchFilter.getDeliveryNo().equalsIgnoreCase("")) {
						WHERE("jh.delivery_no="+searchFilter.getDeliveryNo());
					}
					if(searchFilter.getLblname()!=null && !searchFilter.getLblname().equalsIgnoreCase("")) {
						WHERE("l.label_nm like '%"+searchFilter.getLblname().toUpperCase()+"%'");
					}
				}
				GROUP_BY("jh.job_id, jh.delivery_no, jh.delivery_line_no, jh.shc_cd,"
						 +"phd.bill_to_acct_no, phd.ship_to_acct_no, jh.create_dt, jh.completed_dt"
						 +", round(((jh.completed_dt - jh.create_dt)*24*60),2), l.label_nm, pt.name_tx, jh.ship_from_company_cd,phd.sold_to_acct_no ");//QC 47471 Added warehouse code and sold to account no
				//qc49515 ship_from_company added to group by
				ORDER_BY("jh.job_id");
			}
		}.toString();
		return reportBuildQuery;
	}
	
	//QC #44840
	public static String buildreportThreeSearchNew(final LabelReportSearchFilter searchFilter) {
		String newReportQuery =  new SQL() {
			{
				/*
				SELECT("l.label_nm,pt.name_tx as package_type,jh.shc_cd,jh.delivery_no,jh.delivery_line_no,phd.bill_to_acct_no,"
						+ "phd.ship_to_acct_no,jh.job_id,to_char(jh.create_dt,'MM/DD/YYYY') AS job_start_dt,"
						+"to_char(jh.completed_dt,'MM/DD/YYYY')   AS job_completion_dt,round(((jh.completed_dt - jh.create_dt) *24 * 60), 2) AS job_total_time_minutes"
						+", count(l.label_nm) as qty_printed");
				*/
				SELECT("l.label_nm,pt.name_tx as package_type,jh.shc_cd,jh.delivery_no,jh.delivery_line_no,phd.bill_to_acct_no"
						+", phd.ship_to_acct_no,jh.job_id"
						+", to_char(FROM_TZ((CAST(jh.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_start_dt"
						+", to_char(FROM_TZ((CAST(jh.completed_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_completion_dt"
						+", round(((jh.completed_dt - jh.create_dt) *24 * 60), 2) AS job_total_time_minutes"
						+", phd.LABEL_QT as qty_printed "
						//+", w.warehouse_cd as whs_cd, phd.sold_to_acct_no"); //QC 47471 Added warehouse code and sold to account no
						+", jh.ship_from_company_cd as whs_cd, phd.sold_to_acct_no, lp.PRINTER_NM as printerName, " + 
						" pc.CATEGORY_NM as printerCategoryName, " + 
						" pt2.PRINTER_TYPE_NM as printerType, " + 
						" f.FACILITY_NM as facilityName, " + 
						" fs.STATION_NM as stationName "); //QC 49515 warehouse code table changed
				
				
				/*
				 * FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label l,label_own.label_packaging_xref px,"
				 * +
				 * "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w"
				 * );
				 */ //QC 47471 Added users and warehouse table
				
				/*FROM("label_own.job_hist jh,label_own.label_print_hist_delivery phd,label_own.label l,"
				 *		+ "label_own.label_packaging_type pt, label_own.users u, label_own.warehouse w");
				 */
				FROM(" label_own.job_hist jh "); //QC 49515 warehouse table removed
				INNER_JOIN(" label_own.label_print_hist_delivery phd ON jh.job_id = phd.job_id ");
				INNER_JOIN(" label_own.label l ON phd.label_id = l.label_id ");
				INNER_JOIN(" label_own.label_packaging_type pt ON phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id ");
				INNER_JOIN(" label_own.users u ON phd.create_user_id = u.user_id ");
				LEFT_OUTER_JOIN(" LABEL_OWN.LABEL_PRINTER lp ON phd.LABEL_PRINTER_ID = lp.LABEL_PRINTER_ID ");
				LEFT_OUTER_JOIN(" LABEL_OWN.PRINTER_CATEGORY pc ON lp.PRINTER_CATEGORY_ID = pc.PRINTER_CATEGORY_ID ");
				LEFT_OUTER_JOIN(" label_own.PRINTER_TYPE pt2 ON lp.PRINTER_TYPE_ID = pt2.PRINTER_TYPE_ID ");
				LEFT_OUTER_JOIN(" label_own.FACILITY f ON lp.FACILITY_ID = f.FACILITY_ID ");
				LEFT_OUTER_JOIN(" label_own.FACILITY_STATION fs ON lp.STATION_ID = fs.STATION_ID ");
				LEFT_OUTER_JOIN(" label_own.FACILITY_STATION_CATEGORY fsc ON fs.STATION_CATEGORY_ID = fsc.STATION_CATEGORY_ID ");
					
				//WHERE("jh.job_id = phd.job_id");
				//WHERE("phd.label_id = l.label_id");
				//QC47682
				//WHERE("l.label_id = px.label_id");
				//WHERE("px.packaging_type_id = pt.packaging_type_id");
				//WHERE("phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id"); 
				// QC47682 end
				//WHERE("phd.create_user_id = u.user_id"); //QC 47471 Added this clause
				//WHERE("u.warehouse_id = w.warehouse_id"); //QC 47471 Added this clause
				//QC 49515 removed this clause
				
				if (searchFilter != null) {
					if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
						String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
						String toDate=dateFormat.format(searchFilter.getTodatepicker());
						WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
					}
					if(searchFilter.getShccode()!=null && !searchFilter.getShccode().equalsIgnoreCase("")) {
						WHERE("jh.shc_cd="+searchFilter.getShccode());
					}
					if(searchFilter.getDeliveryNo()!=null && !searchFilter.getDeliveryNo().equalsIgnoreCase("")) {
						WHERE("jh.delivery_no="+searchFilter.getDeliveryNo());
					}
					if(searchFilter.getLblname()!=null && !searchFilter.getLblname().equalsIgnoreCase("")) {
						WHERE("l.label_nm like '%"+searchFilter.getLblname().toUpperCase()+"%'");
					}
				}
//				GROUP_BY("jh.job_id, jh.delivery_no, jh.delivery_line_no, jh.shc_cd,"
//						 +"phd.bill_to_acct_no, phd.ship_to_acct_no, jh.create_dt, jh.completed_dt"
//						 +", round(((jh.completed_dt - jh.create_dt)*24*60),2), l.label_nm, pt.name_tx");
				
				ORDER_BY("jh.job_id");
			}
		}.toString();
		return newReportQuery;
	}
	
	//QC #44840
	public static String buildreportFourSearchNew(final Date fromdate, final Date todate, final String selectedWarehouses) {
		return new SQL() {
			{
				SELECT("l.label_nm as label_name"
						+", max(to_char(FROM_TZ((CAST(phd.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI:SS AM')) as date_last_printed"
						+", sum(phd.label_qt) as total_times_printed, w.warehouse_cd as whs_cd "); //QC 47471 Added warehouse code
				
				
				FROM("label_own.label_print_hist_delivery phd, label_own.label l, label_own.users u, label_own.warehouse w"); //QC 47471 Added users and warehouse table
				
				WHERE("phd.label_id = l.label_id");
				WHERE("phd.create_user_id = u.user_id"); //QC 47471 Added this clause
				WHERE("u.warehouse_id = w.warehouse_id"); //QC 47471 Added this clause
				
				if(fromdate != null && todate!=null) {
					DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
					String fromDate=dateFormat.format(fromdate);
					String toDate=dateFormat.format(todate);
					WHERE("phd.create_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
				}
				//QC 47471 Added below clause
				if(selectedWarehouses!=null && !selectedWarehouses.equalsIgnoreCase("")) {
					WHERE("w.warehouse_id in ("+selectedWarehouses +")");
				}
				
				GROUP_BY("l.label_nm, w.warehouse_cd "); //QC 47471 Added warehouse code
				
				ORDER_BY("l.label_nm");
			}
		}.toString();
	}
	
	//QC 47471 Created this below method
	public static String buildreportFourSearch(final Date fromdate, final Date todate, final String selectedWarehouses) {
		return new SQL() {
			{
				SELECT("l.label_nm as label_name"
						+", max(to_char(FROM_TZ((CAST(phd.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI:SS AM')) as date_last_printed"
						+", count(phd.label_id) as total_times_printed, w.warehouse_cd as whs_cd "); 
				
				
				FROM("label_own.label_print_hist_delivery phd, label_own.label l, label_own.users u, label_own.warehouse w"); //QC 47471 Added users and warehouse table
				
				WHERE("phd.label_id = l.label_id");
				WHERE("phd.create_user_id = u.user_id"); 
				WHERE("u.warehouse_id = w.warehouse_id"); 
				
				if(fromdate != null && todate!=null) {
					DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
					String fromDate=dateFormat.format(fromdate);
					String toDate=dateFormat.format(todate);
					WHERE("phd.create_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
				}
				//QC 47471 Added below clause
				if(selectedWarehouses!=null && !selectedWarehouses.equalsIgnoreCase("")) {
					WHERE("w.warehouse_id in ("+selectedWarehouses +")");
				}
				
				GROUP_BY("l.label_nm, w.warehouse_cd "); 
				
				ORDER_BY("l.label_nm");
			}
		}.toString();
	}
	public static String buildLabelPrintHistDeliveryByLoadNo(String caseIdentifier, String deliveryNo, String deliveryLineNo) {
		return new SQL() {
			{
				SELECT("lphd.label_print_hist_delivery_id, lphd.label_qt, lphd.create_dt, lphd.serial_number , lpt.name_tx, l.label_nm"); 
				
				
				FROM("label_own.LABEL_PRINT_HIST_DELIVERY lphd"); 
				INNER_JOIN("label_own.label_packaging_type lpt\r\n" + 
						" ON lphd.label_pckg_type_id = lpt.packaging_type_id");
				INNER_JOIN("label_own.label l \r\n" + 
						" ON lphd.label_id = l.label_id");
				if(!caseIdentifier.equals("") || !caseIdentifier.isEmpty()) {
					WHERE("lphd.case_identifier='"+caseIdentifier+"'");
				}
				else {
					WHERE("lphd.DELIVERY_NO='"+deliveryNo+"' AND lphd.DELIVERY_LINE_NO='"+deliveryLineNo+"'");
				}
				ORDER_BY("lphd.CREATE_DT DESC");
			}
		}.toString();
	}
//	QC44423
	public static String buildAuditSearch(final JobProcessAuditSearch jobProcessAuditSearch) {
		return new SQL() {
			{
				SELECT("TO_CHAR(jpa.transaction_dt, 'MM/DD/YYYY') AS trans_date, jpa.process_audit_id,jpa.job_id,jpa.notes_tx,jh.LOAD_ID,jh.delivery_no,jpat.name_tx AS process_audit_type,"
						+ "u.first_nm||' '||u.last_nm as trans_user");
				
			
				FROM("label_own.job_process_audit jpa,label_own.job_hist jh,label_own.job_process_audit_type jpat,"
						+ "label_own.users u"); 
				
				WHERE("jh.job_id = jpa.job_id");
				WHERE("jpa.process_audit_type_id = jpat.process_audit_type_id"); 
				WHERE("jpa.transaction_user_id = u.user_id");
				WHERE("jpat.active_fl ='Y'");
				
				
				
				if (jobProcessAuditSearch != null) {
					if(jobProcessAuditSearch.getProcessAuditTypeID()!=null && !jobProcessAuditSearch.getProcessAuditTypeID().equalsIgnoreCase("ALL")) {
						WHERE("jpa.PROCESS_AUDIT_TYPE_ID="+jobProcessAuditSearch.getProcessAuditTypeID());
					}
					if(jobProcessAuditSearch.getFromdatepicker() != null && jobProcessAuditSearch.getTodatepicker()!=null) {
						DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
						String fromDate=dateFormat.format(jobProcessAuditSearch.getFromdatepicker());
						String toDate=dateFormat.format(jobProcessAuditSearch.getTodatepicker());
						WHERE("jpa.transaction_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
					}
					if(jobProcessAuditSearch.getLoadNumberSearch()!=null && !jobProcessAuditSearch.getLoadNumberSearch().equalsIgnoreCase("")) {
						WHERE("jh.LOAD_ID='"+jobProcessAuditSearch.getLoadNumberSearch()+"'");
					}
					
					if(jobProcessAuditSearch.getDoNumber()!=null && !jobProcessAuditSearch.getDoNumber().equalsIgnoreCase("")) {
						WHERE("jh.delivery_no="+jobProcessAuditSearch.getDoNumber());
					}
				}
			}
		}.toString();
	}
	
	public static String buildPrinterDetailsExport(final PrinterMaintainanceSearch printerMaintainanceSearch) {
		return new SQL() {
			{
				SELECT(" lp.label_printer_id as labelPrinterId, lp.printer_nm as printerNm," 
						+ " lp.network_nm as networkNm,"
						+ " lp.network_ip_addr as networkIpAddr, "
						+ " f.facility_nm as facility, "
						+ " fs.station_nm as stationName, "
						+ " pc.category_nm as printerCategory, "
						+ " lp.active_fl as activeFl, "
						+ " lp.notes_tx as notesTx, "
						+ " pt.printer_type_nm as printerType, "
						+ " lp.MAKE_NM as makeName, "
						+ " lp.MODEL_NM as modelName, "
						+ " lp.SERIAL_NUM as serialNumber ");
			
				FROM(" label_own.LABEL_PRINTER lp "); 
				LEFT_OUTER_JOIN(" label_own.facility f ON f.facility_id = lp.facility_id ");
				LEFT_OUTER_JOIN(" label_own.FACILITY_STATION fs ON fs.station_id = lp.station_id ");
				LEFT_OUTER_JOIN(" label_own.PRINTER_CATEGORY pc ON pc.printer_category_id = lp.printer_category_id "); 
				LEFT_OUTER_JOIN(" label_own.PRINTER_TYPE pt ON pt.printer_type_id = lp.printer_type_id ");
				/* WHERE(" lp.active_fl = 'Y' "); */
				ORDER_BY(" lp.label_printer_id ");
				
			}
		}.toString();
	}
	
	 public static String buildStatusSearch(final JobHistoryStatusSearch jobHistoryStatusSearch) {
			return new SQL() {
				{
					SELECT("TO_CHAR(jh.create_dt, 'yyyy-mm-dd hh:mm:ss') AS statuscreate_dt,jh.job_id, jh.load_id, jh.delivery_no, jh.delivery_line_no, jst.name_tx, u.first_nm||' '||u.last_nm as createuser_nm,"
							+ "u1.first_nm||' '||u1.last_nm as completeuser_nm, TO_CHAR(jh.completed_dt, 'yyyy-mm-dd hh:mm:ss') AS statuscompleted_dt");
					
				
					FROM("LABEL_OWN.JOB_HIST jh,LABEL_OWN.JOB_STATUS_TYPE jst,"
							+ "label_own.users u,label_own.users u1"); 
					
					WHERE("jh.JOB_STATUS_ID = jst.JOB_STATUS_ID");
					WHERE("jh.CREATE_USER_ID = u.USER_ID"); 
					WHERE("jh.COMPLETED_USER_ID = u1.USER_ID");
				
				if (jobHistoryStatusSearch != null) {
					if(jobHistoryStatusSearch.getLoadNmbrSearch()!=null && !jobHistoryStatusSearch.getLoadNmbrSearch().equalsIgnoreCase("")) {
						WHERE("jh.LOAD_ID='"+jobHistoryStatusSearch.getLoadNmbrSearch()+"'");
					}
				}ORDER_BY("jh.create_dt");
			}
		}.toString();
}
	// QC#49517 Start
	 public static String buildreportFiveSearch(final LabelReportSearchFilter searchFilter) {
			return new SQL() {
				{
					SELECT("l.label_nm,pt.name_tx as package_type,jh.shc_cd,jh.delivery_no,jh.delivery_line_no,phd.bill_to_acct_no"
							+", phd.ship_to_acct_no,jh.job_id"
							+", to_char(FROM_TZ((CAST(jh.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_start_dt"
							+", to_char(FROM_TZ((CAST(jh.completed_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS job_completion_dt"
							+", round(((jh.completed_dt - jh.create_dt) *24 * 60), 2) AS job_total_time_minutes"
							+", SUM(phd.LABEL_QT) as qty_printed "
							+", jh.ship_from_company_cd as whs_cd, phd.sold_to_acct_no"); 
					
					FROM("label_own.job_hist jh");
					JOIN("label_own.label_print_hist_delivery phd ON jh.job_id = phd.job_id");
					JOIN("label_own.label l ON phd.label_id = l.label_id");
					JOIN("label_own.label_packaging_type pt ON phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id");
					JOIN("label_own.WAREHOUSE w ON jh.ship_from_company_cd = w.warehouse_cd");
						
//					WHERE("jh.job_id = phd.job_id");
//					WHERE("phd.label_id = l.label_id");
//					WHERE("phd.LABEL_PCKG_TYPE_ID = pt.packaging_type_id"); 
					WHERE("phd.create_dt >= (sysdate - 60)");
					
					if (searchFilter != null) {
						if(searchFilter.getFromdatepicker() != null && searchFilter.getTodatepicker()!=null) {
							DateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy"); 
							String fromDate=dateFormat.format(searchFilter.getFromdatepicker());
							String toDate=dateFormat.format(searchFilter.getTodatepicker());
							WHERE("jh.completed_dt between TO_DATE('"+fromDate+" 00:00:01','MM/DD/YYYY HH24:MI:SS') AND TO_DATE('"+toDate+" 23:59:59','MM/DD/YYYY HH24:MI:SS') ");
						}
						if(searchFilter.getShccode()!=null && !searchFilter.getShccode().equalsIgnoreCase("")) {
							WHERE("jh.shc_cd="+searchFilter.getShccode());
						}
						if(searchFilter.getDeliveryNo()!=null && !searchFilter.getDeliveryNo().equalsIgnoreCase("")) {
							WHERE("jh.delivery_no="+searchFilter.getDeliveryNo());
						}
						if(searchFilter.getLblname()!=null && !searchFilter.getLblname().equalsIgnoreCase("")) {
							WHERE("l.label_nm like '%"+searchFilter.getLblname().toUpperCase()+"%'");
						}
						if(searchFilter.getSelectedWarehouses()!=null && !searchFilter.getSelectedWarehouses().equalsIgnoreCase("")) {
							WHERE("w.warehouse_id in ("+searchFilter.getSelectedWarehouses() +")");
						}
					}
					GROUP_BY("jh.job_id, jh.delivery_no, jh.delivery_line_no, jh.shc_cd,"
							 +"phd.bill_to_acct_no, phd.ship_to_acct_no, jh.create_dt, jh.completed_dt"
							 +", round(((jh.completed_dt - jh.create_dt)*24*60),2), l.label_nm, pt.name_tx, jh.ship_from_company_cd,phd.sold_to_acct_no ");
					ORDER_BY("jh.job_id");
				}
			}.toString();
		}
	 //QC#49517 End
}