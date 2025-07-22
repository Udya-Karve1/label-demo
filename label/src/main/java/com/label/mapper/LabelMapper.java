package com.label.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectKey;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;
import org.springframework.cache.annotation.CacheEvict;

import com.label.domain.ApprovedPart;
import com.label.domain.ApprovedPartType;
import com.label.domain.AvgCostPerLoad;
import com.label.domain.AvgCostXref;
import com.label.domain.CodeName;
import com.label.domain.Country;
import com.label.domain.CustomerSHC;
import com.label.domain.DateCodeStartDates;
import com.label.domain.EnvironmentProperty;
import com.label.domain.FacilityStation;
import com.label.domain.FacilityStationCategory;
import com.label.domain.FacilityStationCategoryType;
import com.label.domain.FacilityType;
import com.label.domain.Label;
import com.label.domain.LabelFacility;
import com.label.domain.LabelField;
import com.label.domain.LabelMap;
import com.label.domain.LabelPackagingType;
import com.label.domain.LabelPrintAudit;
import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelPrinter;
import com.label.domain.LabelPrinterCategory;
import com.label.domain.LabelSerialNoAttrib;
import com.label.domain.LabelType;
import com.label.domain.LabelTypeField;
import com.label.domain.MoistureSensitivityLevel;
import com.label.domain.PrinterCategoryType;
import com.label.domain.PrinterMaintainanceDetails;
import com.label.domain.PrinterType;
import com.label.domain.ReportData;
import com.label.domain.SHCType;
import com.label.domain.StationType;
import com.label.domain.User;
import com.label.domain.UserPackTypePrinterXref;
import com.label.domain.Job;
import com.label.domain.JobAudit;
import com.label.domain.JobData;
import com.label.domain.JobHistoryStatus;
import com.label.domain.JobLoad;
import com.label.domain.JobLoadLabel;
import com.label.domain.JobProcessAuditType;
import com.label.domain.JobStatusType;
import com.label.domain.Warehouse;
import com.label.domain.WmsType;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.LabelReportSearchFilter;
import com.label.form.PrintLabelSearch;
import com.label.form.PrinterMaintainanceSearch;
import com.label.form.UpdateLabelSearch;
import com.label.form.UpdateUserSearch;
import com.label.form.UpdateWarehouseSearch;
import com.label.model.PrintLabel;
import com.label.domain.JobProcessAudit;
import com.label.form.JobHistoryStatusSearch;
import com.label.form.JobProcessAuditSearch;

@Mapper
public interface LabelMapper {

	@Select("select ur.user_role_id as id, ur.user_role_cd as code, nvl(url.user_role_nm, ur.user_role_nm) as name "
			+ "from label_own.user_role ur "
			+ "left outer join label_own.user_role_lang url on url.user_role_id = ur.user_role_id and url.language_id = #{languageId} "
			+ "where ur.user_role_cd = #{code}")
	CodeName getUserRoleByCode(String code, Integer languageId);

	@Select("select ur.user_role_id as id, ur.user_role_cd as code, nvl(url.user_role_nm, ur.user_role_nm) as name "
			+ "from label_own.user_role ur "
			+ "left outer join label_own.user_role_lang url on url.user_role_id = ur.user_role_id and url.language_id = #{languageId} "
			+ "order by nvl(url.user_role_nm, ur.user_role_nm)")
	List<CodeName> getUserRoleList(Integer languageId);

	@Select("select language_id as id, language_cd as code, language_nm as name from label_own.language where language_cd = #{code}")
	CodeName getLanguageByCode(String code);

	@Select("select language_id as id, language_cd as code, language_nm as name from label_own.language order by language_nm")
	List<CodeName> getLanguageList();

	@Select("select manufacturer_id as id, manufacturer_cd as code, manufacturer_nm as name from label_own.manufacturer where manufacturer_cd = #{code}")
	CodeName getManufacturerByCode(String code);

	@Select("select manufacturer_id as id, manufacturer_cd as code, manufacturer_nm as name from label_own.manufacturer order by manufacturer_nm")
	List<CodeName> getManufacturerList();

	@Select("select warehouse_id as id, warehouse_cd as code, warehouse_nm as name, "
			+ "address_tx_01 as addressTx01, address_tx_02 as addressTx02, address_tx_03 as addressTx03, address_tx_04 as addressTx04, shc_url_tx as shcUrl, send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl, wms_type_cd as wmsTypeCd, average_label_rate as averageLabelRate,DISPLAY_FC_INFO_FL as freightCarrierInfo "
			+",active_fl as activeFlag "//QC45708-ALPS - Add an Active_FL column to the warehouse table
			+ "from label_own.warehouse where warehouse_cd = #{code}")
	Warehouse getWarehouseByCode(String code);

	@Select("select warehouse_id as id, warehouse_cd as code, warehouse_nm as name, "
			+ "address_tx_01 as addressTx01, address_tx_02 as addressTx02, address_tx_03 as addressTx03, address_tx_04 as addressTx04, shc_url_tx as shcUrl, send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl, wms_type_cd as wmsTypeCd, average_label_rate as averageLabelRate,DISPLAY_FC_INFO_FL as freightCarrierInfo "
			+ "from label_own.warehouse order by warehouse_cd")
	List<Warehouse> getWarehouseList();
	//QC45708-ALPS - Add an Active_FL column to the warehouse table
	@Select("select warehouse_id as id, warehouse_cd || '-' || warehouse_nm as code,warehouse_nm as name, "
			+ "address_tx_01 as addressTx01, address_tx_02 as addressTx02, address_tx_03 as addressTx03, address_tx_04 as addressTx04, shc_url_tx as shcUrl, send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl, wms_type_cd as wmsTypeCd, average_label_rate as averageLabelRate,DISPLAY_FC_INFO_FL as freightCarrierInfo "
			+ "from label_own.warehouse where active_fl='Y' order by warehouse_cd")
	List<Warehouse> getWarehouseListByActiveFlag();

	@Select("select moisture_sensitivity_level_id as id, moisture_sensitivity_level_cd as code, moisture_sensitivity_level_nm as name, max_expose_hours_am as maxExposeHoursAm "
			+ "from label_own.moisture_sensitivity_level where moisture_sensitivity_level_cd = #{code}")
	MoistureSensitivityLevel getMoistureSensitivityLevelByCode(String code);

//QC- 48067 - delete warehouse
	 @Delete("delete from LABEL_OWN.WAREHOUSE where WAREHOUSE_ID = #{id}") int deleteWarehouse(Integer id);
//QC 48067
	 @Select("SELECT count(*) FROM LABEL_OWN.USERS u WHERE WAREHOUSE_ID = #{id}") Integer getUsersCountByWarehouseId(Integer id);
	 
	@Select("select moisture_sensitivity_level_id as id, moisture_sensitivity_level_cd as code, moisture_sensitivity_level_nm as name, max_expose_hours_am as maxExposeHoursAm "
			+ "from label_own.moisture_sensitivity_level order by moisture_sensitivity_level_nm")
	List<MoistureSensitivityLevel> getMoistureSensitivityLevelList();

	@Select("select country_id as id, country_iso_alpha_2_cd as code, country_iso_alpha_2_cd as countryIsoAlpha2Code, country_iso_alpha_3_cd as countryIsoAlpha3Code, "
			+ "country_iso_no as countryIsoNo, country_nm as name "
			+ "from label_own.country where country_cd = #{code}")
	Country getCountryByCode(String code);

	@Select("select country_id as id, country_iso_alpha_2_cd as code, country_iso_alpha_2_cd as countryIsoAlpha2Code, country_iso_alpha_3_cd as countryIsoAlpha3Code, "
			+ "country_iso_no as countryIsoNo, country_nm as name " + "from label_own.country order by country_nm")
	List<Country> getCountryList();

	@Select("select lt.label_type_id as id, lt.label_type_cd as code, nvl(ltl.label_type_nm, lt.label_type_nm) as name, lt.directory_path_tx as directoryPathTx "
			+ "from label_own.label_type lt "
			+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
			+ "where label_type_cd = #{code}")
	LabelType getLabelTypeByCode(String code, Integer languageId);

	@Select("select lt.label_type_id as id, lt.label_type_cd as code, nvl(ltl.label_type_nm, lt.label_type_nm) as name, lt.directory_path_tx as directoryPathTx "
			+ "from label_own.label_type lt "
			+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
			+ "order by nvl(ltl.label_type_nm, lt.label_type_nm)")
	List<LabelType> getLabelTypeList(Integer languageId);

	@Select("select lmt.label_map_type_id as id, lmt.label_map_type_cd as code, nvl(lmtl.label_map_type_nm, lmt.label_map_type_nm) as name "
			+ "from label_own.label_map_type lmt "
			+ "left outer join label_own.label_map_type_lang lmtl on lmtl.label_map_type_id = lmt.label_map_type_id and lmtl.language_id = #{languageId} "
			+ "where lmt.label_map_type_cd = #{code}")
	CodeName getLabelMapTypeByCode(String code, Integer languageId);

	@Select("select lmt.label_map_type_id as id, lmt.label_map_type_cd as code, nvl(lmtl.label_map_type_nm, lmt.label_map_type_nm) as name "
			+ "from label_own.label_map_type lmt "
			+ "left outer join label_own.label_map_type_lang lmtl on lmtl.label_map_type_id = lmt.label_map_type_id and lmtl.language_id = #{languageId} "
			+ "order by nvl(lmtl.label_map_type_nm, lmt.label_map_type_nm)")
	List<CodeName> getLabelMapTypeList(Integer languageId);

	@Select("select uro.user_role_id as id, nvl(ol.operation_nm, o.operation_nm) as name "
            + "from label_own.operation o "
            + "inner join label_own.user_role_operation uro on uro.operation_id = o.operation_id "
            + "left outer join label_own.operation_lang ol on ol.operation_id = o.operation_id and ol.language_id = #{languageId} "
            + "order by nvl(ol.operation_nm, o.operation_nm)")
    List<CodeName> getOperationList(Integer languageId); //Edited for QC44423

	@Results(id = "labelTypeFieldResult", value = { @Result(property = "id", column = "label_type_field_id", id = true),
			@Result(property = "displayFieldNm", column = "display_field_nm"),
			@Result(property = "javaFieldNm", column = "java_method_nm"),
			@Result(property = "labelApplicationFieldNm", column = "label_application_field_nm"),
			@Result(property = "userInputRequiredFl", column = "user_input_required_fl"),
			@Result(property = "maximumOccurrenceFl", column = "maximum_occurrence_fl"),
			@Result(property = "displayFieldHelpTx", column = "DISPLAY_FIELD_HELP_TX"),
			@Result(property = "labelType.id", column = "label_type_id"),
			@Result(property = "labelType.code", column = "label_type_cd"),
			@Result(property = "labelType.name", column = "label_type_nm"),
			@Result(property = "labelType.directoryPathTx", column = "directory_path_tx") })
	@Select("select ltf.label_type_field_id, nvl(ltfl.display_field_nm, ltf.display_field_nm) as display_field_nm, ltf.java_method_nm, ltf.label_application_field_nm, ltf.user_input_required_fl, ltf.maximum_occurrence_fl, ltf.DISPLAY_FIELD_HELP_TX, "
			+ "lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, lt.directory_path_tx "
			+ "from label_own.label_type_field ltf "
			+ "inner join label_own.label_type lt on lt.label_type_id = ltf.label_type_id "
			+ "left outer join label_own.label_type_field_lang ltfl on ltfl.label_type_field_id = ltf.label_type_field_id and ltfl.language_id = #{languageId} "
			+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
			+ "where ltf.label_type_id = #{labelTypeId} " + "order by ltf.label_application_field_nm")
	List<LabelTypeField> getLabelTypeFieldList(Integer labelTypeId, Integer languageId);

	@Results(id = "userResult", value = { @Result(property = "id", column = "user_id", id = true),
			@Result(property = "activeFl", column = "active_fl"),
			@Result(property = "avnetGlobalUserId", column = "avnet_global_user_id"),
			@Result(property = "firstNm", column = "first_nm"), @Result(property = "lastNm", column = "last_nm"),
			@Result(property = "lastLoginDt", column = "last_login_dt"),
			@Result(property = "themeTx", column = "theme_tx"),
			@Result(property = "useDefaultPrinterFl", column = "use_default_printer_fl"),
			@Result(property = "userRole.id", column = "user_role_id"),
			@Result(property = "userRole.code", column = "user_role_cd"),
			@Result(property = "userRole.name", column = "user_role_nm"),
			@Result(property = "language.id", column = "language_id"),
			@Result(property = "language.code", column = "language_cd"),
			@Result(property = "language.name", column = "language_nm"),
			@Result(property = "warehouse.id", column = "warehouse_id"),
			@Result(property = "warehouse.code", column = "warehouse_cd"),
			@Result(property = "warehouse.name", column = "warehouse_nm"),
			@Result(property = "warehouse.addressTx01", column = "address_tx_01"),
			@Result(property = "warehouse.addressTx02", column = "address_tx_02"),
			@Result(property = "warehouse.addressTx03", column = "address_tx_03"),
			@Result(property = "warehouse.addressTx04", column = "address_tx_04"),
			@Result(property = "warehouse.shcUrl", column = "shc_url_tx"),
			@Result(property = "warehouse.sendToLscFl", column = "send_to_lsc_fl"),
			@Result(property = "warehouse.sendToWmsFl", column = "send_to_wms_fl"),
			@Result(property = "warehouse.wmsTypeCd", column = "wms_type_cd"),
			@Result(property = "warehouse.averageLabelRate", column = "average_label_rate"),
			@Result(property = "warehouse.freightCarrierInfo", column = "DISPLAY_FC_INFO_FL"),
			@Result(property = "labelPrinter.labelPrinterId", column = "label_printer_id"),
			@Result(property = "labelPrinter.printerNm", column = "printer_nm"),
			@Result(property = "labelPrinter.networkNm", column = "network_nm"),
			@Result(property = "labelPrinter.networkIpAddr", column = "network_ip_addr"),
			@Result(property = "labelPrinter.notesTx", column = "notes_tx"),})
	@Select("select * from (" + "select u.user_id, " + "u.active_fl, " + "u.avnet_global_user_id, " + "u.first_nm, "
			+ "u.last_nm, " + "u.last_login_dt, " + "u.theme_tx, " + "u.use_default_printer_fl, " + "ur.user_role_id, " + "ur.user_role_cd, "
			+ "nvl(url.user_role_nm, ur.user_role_nm) as user_role_nm, " + "l.language_id, " + "l.language_cd, "
			+ "l.language_nm, " + "w.warehouse_id, " + "w.warehouse_cd, " + "w.warehouse_nm, " + "w.address_tx_01, "
			+ "w.address_tx_02, " + "w.address_tx_03, " + "w.address_tx_04, " + "w.shc_url_tx, " + "w.send_to_lsc_fl, "
			+ "w.send_to_wms_fl, " + "w.wms_type_cd, " + "w.average_label_rate,w.DISPLAY_FC_INFO_FL, " 
			+"lp.label_printer_id, "+"lp.printer_nm, "+"lp.network_nm, "+"lp.network_ip_addr, "+"lp.notes_tx "
			+ "from label_own.users u "
			+ "inner join label_own.user_role ur on ur.user_role_id = u.user_role_id "
			+ "left outer join label_own.user_role_lang url on url.user_role_id = ur.user_role_id and url.language_id = #{languageId} "
			+ "inner join label_own.language l on l.language_id = u.language_id "
			+ "left outer join label_own.warehouse w on w.warehouse_id = u.warehouse_id "
			+ "left outer join label_own.label_printer lp on lp.label_printer_id = u.label_printer_id "
			+ "where avnet_global_user_id = #{avnetGlobalUserId}" + "order by u.user_id asc) where rownum = 1")
	// Because of timeout issues in WebSeal passing the user the the label app 2
	// requests for a user could hit the server withing milliseconds of each other.
	// If this is the first time a user has used the label app 2 user records will
	// be created.
	// the select rownum logic in the above sql is used to avoid errors when there
	// are 2 user records
	User getUserByAvnetGlobalUserId(String avnetGlobalUserId, Integer languageId);

	@Select("select o.operation_id as id, o.operation_cd as code, nvl(ol.operation_nm, o.operation_nm) as name "
            + "from label_own.users u "
            + "inner join label_own.user_role_operation uro on uro.user_role_id = u.user_role_id "
            + "inner join label_own.operation o on o.operation_id = uro.operation_id "
            + "left outer join label_own.operation_lang ol on ol.operation_id = o.operation_id and ol.language_id = #{languageId} "
            + "where u.user_id = #{id} ")
    List<CodeName> getPermissionsByUserId(int id, Integer languageId); //Edited for QC44423

	@Insert("insert into label_own.users "
			+ "(user_id, active_fl, avnet_global_user_id, user_role_id, first_nm, last_nm, language_id, create_user_id, create_dt, update_user_id, update_dt) "
			+ "values "
			+ "(#{id}, #{activeFl}, #{avnetGlobalUserId}, #{userRole.id}, #{firstNm}, #{lastNm}, #{language.id}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE))")
	@SelectKey(statement = "select label_own.user_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertUser(User user);

	@Update("update label_own.users "
			+ "set active_fl = #{activeFl}, user_role_id = #{userRole.id}, language_id = #{language.id}, warehouse_id = #{warehouse.id,javaType=int,jdbcType=NUMERIC},label_printer_id = #{labelPrinter.labelPrinterId,javaType=int,jdbcType=NUMERIC}, theme_tx = #{themeTx,javaType=String,jdbcType=VARCHAR}, "
			+ "avnet_global_user_id = #{avnetGlobalUserId}, first_nm = #{firstNm}, last_nm = #{lastNm}, "
			+ "update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE), use_default_printer_fl = #{useDefaultPrinterFl, jdbcType=VARCHAR} "
			+ "where user_id = #{id} ")
	void updateUser(User user);

	@Update("update label_own.users " + "set last_login_dt = cast(sys_extract_utc(systimestamp) as DATE) "
			+ "where user_id = #{id} ")
	void updateUserLstLoginDate(Integer id);

	@Results(id = "searchLabelResult", value = { @Result(property = "id", column = "label_id", id = true),
			@Result(property = "name", column = "label_nm"),
			@Result(property = "defaultLabelFl", column = "default_label_fl"),
			@Result(property = "labelType.id", column = "label_type_id"),
			@Result(property = "labelType.code", column = "label_type_cd"),
			@Result(property = "labelType.name", column = "label_type_nm") })
	@SelectProvider(type = UserSqlBuilder.class, method = "buildLabelSearch")
	List<Label> searchLabels(UpdateLabelSearch updateLabelSearch);

	@Insert("insert into label_own.label "
			+ "(label_id, default_label_fl, label_nm, label_type_id, create_user_id, create_dt, update_user_id, update_dt) "
			+ "values " + "(#{id}, #{defaultLabelFl}, #{name}, #{labelType.id}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE))")
	@SelectKey(statement = "select label_own.label_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertLabel(Label label);

	@Update("update label_own.label "
			+ "set default_label_fl = #{defaultLabelFl}, label_nm = #{name}, label_type_id = #{labelType.id}, "
			+ "update_user_id =  #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE) "
			+ "where label_id =  #{id}")
	int updateLabel(Label label);

	@Insert("insert into label_own.label_field "
			+ "(label_field_id, label_id, label_type_field_id,FIELD_MAXIMUM_OCCURRENCE_QT, data_required_fl, create_user_id, create_dt, update_user_id, update_dt, DISPLAY_FIELD_HELP_TX) "
			+ "values "
			+ "(#{id}, #{label.id}, #{labelTypeField.id},'1', #{dataRequiredFl}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{displayFieldHelpTx,jdbcType=VARCHAR})")
	@SelectKey(statement = "select label_own.label_field_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertLabelField(LabelField labelField);

	@Select("select LABEL_FIELD_ID from LABEL_OWN.label_field WHERE label_id = #{labelId,jdbcType=INTEGER}")
	List<Integer> getLabelFieldId(Integer labelId);
	
	@Delete("delete from label_own.LABEL_PRINT_AUDIT where LABEL_FIELD_ID = #{fieldId}")
	int deleteLabelFromAuditByLabelId(Integer fieldId);
	@Delete("delete from label_own.label_field where label_id = #{labelId}")
	int deleteLabelFieldsByLabelId(Integer labelId);

	@Results(id = "labelResult", value = { @Result(property = "id", column = "label_id", id = true),
			@Result(property = "name", column = "label_nm"),
			@Result(property = "defaultLabelFl", column = "default_label_fl"),
			@Result(property = "labelType.id", column = "label_type_id"),
			@Result(property = "labelType.code", column = "label_type_cd"),
			@Result(property = "labelType.name", column = "label_type_nm"),
			@Result(property = "labelType.directoryPathTx", column = "directory_path_tx") })
	@Select("select l.label_id, l.label_nm, l.default_label_fl, "
			+ "lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, lt.directory_path_tx "
			+ "from label_own.label l " + "inner join label_own.label_type lt on lt.label_type_id = l.label_type_id "
			+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
			+ "where l.label_id = #{labelId}")
	Label getLabel(Integer labelId, Integer languageId);

	@Results(id = "labelFieldResult", value = { @Result(property = "id", column = "label_field_id", id = true),
			@Result(property = "label.id", column = "label_id"),
			@Result(property = "fieldMaximumOccurrenceQt", column = "field_maximum_occurrence_qt"),
			@Result(property = "dataRequiredFl", column = "data_required_fl"),
			@Result(property = "labelTypeField.id", column = "label_type_field_id"),
			@Result(property = "labelTypeField.displayFieldNm", column = "display_field_nm"),
			@Result(property = "labelTypeField.javaFieldNm", column = "java_method_nm"),
			@Result(property = "labelTypeField.labelApplicationFieldNm", column = "label_application_field_nm"),
			@Result(property = "labelTypeField.userInputRequiredFl", column = "user_input_required_fl"),
			@Result(property = "labelTypeField.displayFieldHelpTx", column = "DISPLAY_FIELD_HELP_TX"),
			@Result(property = "displayFieldHelpTx", column = "DISPLAY_FIELD_HELP_TX"),
			@Result(property = "labelTypeField.maximumOccurrenceFl", column = "maximum_occurrence_fl"),
			@Result(property = "labelTypeField.labelType.id", column = "label_type_id"),
			@Result(property = "labelTypeField.labelType.code", column = "label_type_cd"),
			@Result(property = "labelTypeField.labelType.name", column = "label_type_nm"),
			@Result(property = "labelTypeField.labelType.directoryPathTx", column = "directory_path_tx") })
	@Select("select lf.label_field_id, lf.label_id, lf.field_maximum_occurrence_qt, lf.data_required_fl,lf.DISPLAY_FIELD_HELP_TX, "
			+ "ltf.label_type_field_id, nvl(ltfl.display_field_nm, ltf.display_field_nm) as display_field_nm, ltf.java_method_nm, ltf.label_application_field_nm, ltf.user_input_required_fl, ltf.DISPLAY_FIELD_HELP_TX, ltf.maximum_occurrence_fl, "
			+ "lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, lt.directory_path_tx "
			+ "from label_own.label_field lf "
			+ "inner join label_own.label_type_field ltf on ltf.label_type_field_id = lf.label_type_field_id "
			+ "left outer join label_own.label_type_field_lang ltfl on ltfl.label_type_field_id = ltf.label_type_field_id and ltfl.language_id = #{languageId} "
			+ "inner join label_own.label_type lt on lt.label_type_id = ltf.label_type_id "
			+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
			+ "where lf.label_id = #{labelId}")
	List<LabelField> getLabelFieldList(Integer labelId, Integer languageId);

	@Results(id = "labelMapResult", value = { @Result(property = "id", column = "label_map_id", id = true),
			@Result(property = "labelMapValueTx", column = "label_map_value_tx"),
			@Result(property = "labelMapType.id", column = "label_map_type_id"),
			@Result(property = "labelMapType.code", column = "label_map_type_cd"),
			@Result(property = "labelMapType.name", column = "label_map_type_nm") })
	@Select("select lm.label_map_id, lm.label_map_value_tx, "
			+ "lmt.label_map_type_id, lmt.label_map_type_cd, nvl(lmtl.label_map_type_nm, lmt.label_map_type_nm) as label_map_type_nm "
			+ "from label_own.label_map lm "
			+ "inner join label_own.label_map_type lmt on lmt.label_map_type_id = lm.label_map_type_id "
			+ "left outer join label_own.label_map_type_lang lmtl on lmtl.label_map_type_id = lmt.label_map_type_id and lmtl.language_id = #{languageId} "
			+ "where lm.label_id = #{labelId} " + "order by lmt.label_map_type_nm, lm.label_map_value_tx")
	List<LabelMap> getLabelMapList(Integer labelId, Integer languageId);

	@Select("select lm.label_map_id " + "from label_own.label_map lm " + "where lm.label_id = #{labelId} "
			+ "and lm.label_map_type_id = #{labelMapTypeId} " + "and lm.label_map_value_tx = #{labelMapValueTx}")
	Integer getLabelMapId(Integer labelId, Integer labelMapTypeId, String labelMapValueTx);

	@Insert("insert into label_own.label_map "
			+ "(label_map_id, label_id, label_map_type_id, label_map_value_tx, create_user_id, create_dt, update_user_id, update_dt) "
			+ "values " + "(#{id}, #{label.id}, #{labelMapType.id}, #{labelMapValueTx}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE))")
	@SelectKey(statement = "select label_own.label_map_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertLabelMap(LabelMap labelMap);

	@Delete("delete from label_own.label_map where label_map_id = #{labelMapId}")
	int deleteLabelMap(Integer labelMapId);

	//QC47600
	//QC#47682 - Added new column Label_Pckg_Type_Id
	//QC49333 Added new column REPRINT_FL and SERIAL_NUMBER
	@Insert("insert into label_own.label_print_hist_delivery "
			+ "(label_print_hist_delivery_id, delivery_no, delivery_line_no, label_id, create_user_id, create_dt, CASE_IDENTIFIER, PIECE_IDENTIFIER, JOB_ID, LABEL_QT, LABEL_XML, bill_to_acct_no, ship_to_acct_no, PROC_STRATEGY_CD, SOLD_TO_ACCT_NO, VENDOR_PART_NO, LABEL_PCKG_TYPE_ID, REPRINT_FL, SERIAL_NUMBER, PRINTED_FROM, LABEL_PRINTER_ID) "
			+ "values "
			+ "(#{id}, #{deliveryNo, jdbcType=VARCHAR}, #{deliveryLineNo, jdbcType=VARCHAR}, #{label.id}, #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE),#{caseIdentifier, jdbcType=VARCHAR},#{pieceIdentifier, jdbcType=VARCHAR},#{jobId, jdbcType=INTEGER},#{labelQty},#{xml}, #{billToCustomer, jdbcType=VARCHAR}, #{shipToCustomer, jdbcType=VARCHAR}, #{procStrategyCd, jdbcType=VARCHAR}, #{soldToAccNo, jdbcType=VARCHAR}, #{vendorPartNo, jdbcType=VARCHAR}, #{labelPckgTypeId, jdbcType=INTEGER}, #{rePrintFl, jdbcType=VARCHAR}, #{serialNumber, jdbcType=VARCHAR}, #{printedFrom}, #{labelPrinterId})")
	@SelectKey(statement = "select label_own.label_print_hist_delivery_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertLabelPrintHistoryDelivery(LabelPrintHistDelivery labelPrintHistDelivery);
	
	@Results(id = "getLabelPrintHistDeliveryResult", value = {
			@Result(property = "id", column = "label_print_hist_delivery_id", id = true),
			@Result(property = "deliveryNo", column = "delivery_no"),
			@Result(property = "deliveryLineNo", column = "delivery_line_no"),
			@Result(property = "label.name", column = "label_nm"),
			@Result(property = "label.labelType.id", column = "label_type_id"),
			@Result(property = "label.labelType.code", column = "label_type_cd"),
			@Result(property = "label.labelType.name", column = "label_type_nm"),
			@Result(property = "createDt", column = "create_dt"),
			@Result(property = "createUser.avnetGlobalUserId", column = "avnet_global_user_id"),
			@Result(property = "createUser.firstNm", column = "first_nm"),
			@Result(property = "createUser.lastNm", column = "last_nm"),
			@Result(property = "createUser.warehouse.code", column = "whs_cd")}) //QC 47471 - Added Warehouse Code
	@SelectProvider(type = UserSqlBuilder.class, method = "buildLabelPrintHistDeliverySearch")
	List<LabelPrintHistDelivery> getLabelPrintHistDelivery(LabelPrintHistorySearch search);

	@Results(id = "searchUserResult", value = { @Result(property = "id", column = "user_id", id = true),
			@Result(property = "activeFl", column = "active_fl"),
			@Result(property = "avnetGlobalUserId", column = "avnet_global_user_id"),
			@Result(property = "firstNm", column = "first_nm"), @Result(property = "lastNm", column = "last_nm"),
			@Result(property = "lastLoginDt", column = "last_login_dt"),
			@Result(property = "userRole.id", column = "user_role_id"),
			@Result(property = "userRole.code", column = "user_role_cd"),
			@Result(property = "userRole.name", column = "user_role_nm") })
	@SelectProvider(type = UserSqlBuilder.class, method = "buildUserSearch")
	List<User> searchUsers(UpdateUserSearch updateUserSearch);

	/* commented for QC44423
	 * @Delete("delete from label_own.user_operation where user_id = #{userId}") int
	 * deleteAllUserOperations(Integer userId);
	 * 
	 * @Insert("insert into label_own.user_operation " +
	 * "(user_operation_id, user_id, operation_id, create_user_id, create_dt, update_user_id, update_dt) "
	 * + "values " +
	 * "(label_own.user_operation_id.nextval, #{forUserId}, #{operationId}, #{saveUserId}, cast(sys_extract_utc(systimestamp) as DATE), #{saveUserId}, cast(sys_extract_utc(systimestamp) as DATE))"
	 * ) int insertUserOperation(Integer forUserId, Integer operationId, Integer
	 * saveUserId);
	 */

	@SelectProvider(type = UserSqlBuilder.class, method = "buildWarehouseSearch")
	List<Warehouse> searchWarehouse(UpdateWarehouseSearch updateWarehouseSearch);
	//QC45708-ALPS - Add an Active_FL column to the warehouse table
	@Insert("insert into label_own.warehouse "
			+ "(warehouse_id, warehouse_cd, warehouse_nm, address_tx_01, address_tx_02, address_tx_03, address_tx_04, shc_url_tx, send_to_lsc_fl, send_to_wms_fl, wms_type_cd, average_label_rate, create_user_id, create_dt, update_user_id, update_dt, DISPLAY_FC_INFO_FL,active_fl) "
			+ "values "
			+ "(#{id}, #{code}, #{name}, #{addressTx01}, #{addressTx02}, #{addressTx03}, #{addressTx04}, #{shcUrl}, #{sendToLscFl}, #{sendToWmsFl}, #{wmsTypeCd}, #{averageLabelRate,jdbcType=DOUBLE}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{freightCarrierInfo},#{activeFlag})")
	@SelectKey(statement = "select label_own.warehouse_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertWarehouse(Warehouse warehouse);

	@Update("update label_own.warehouse "
			+ "set warehouse_cd = #{code}, warehouse_nm = #{name}, address_tx_01 = #{addressTx01}, address_tx_02 = #{addressTx02}, address_tx_03 = #{addressTx03}, address_tx_04 = #{addressTx04}, "
			+ "shc_url_tx = #{shcUrl}, send_to_lsc_fl = #{sendToLscFl}, send_to_wms_fl = #{sendToWmsFl}, wms_type_cd = #{wmsTypeCd}, update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE),DISPLAY_FC_INFO_FL = #{freightCarrierInfo} "
			+ " ,active_fl=#{activeFlag} where warehouse_id = #{id}") 
	void updateWarehouse(Warehouse warehouse);

	/* ALPS Enhancements: query for getting all packaging types */
	@Results(id = "packagingTypeResults", value = { @Result(property = "id", column = "PACKAGING_TYPE_ID", id = true),
			@Result(property = "packagingTypeName", column = "NAME_TX"),
			@Result(property = "activeFl", column = "ACTIVE_FL"),
			@Result(property = "averageCost", column = "AVERAGE_COST"),
			@Result(property = "aoiLabelTypeID", column = "AOI_LABEL_TYPE_ID"), //QC#44423
			@Result(property = "createUser.id", column = "CREATE_USER_ID"),
			@Result(property = "createUser.avnetGlobalUserId", column = "CREATE_USER_AVNETID"),
			@Result(property = "createUser.firstNm", column = "CREATE_USER_FIRSTNAME"),
			@Result(property = "createUser.lastNm", column = "CREATE_USER_LASTNAME"),
			@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
			@Result(property = "updateUser.avnetGlobalUserId", column = "UPDATE_USER_AVNETID"),
			@Result(property = "updateUser.firstNm", column = "UPDATE_USER_FIRSTNAME"),
			@Result(property = "updateUser.lastNm", column = "UPDATE_USER_LASTNAME"),
			@Result(property = "createDt", column = "CREATE_DT"),
			@Result(property = "updateDt", column = "UPDATE_DT") })
	@Select("select lpt.PACKAGING_TYPE_ID, lpt.NAME_TX, lpt.ACTIVE_FL, lpt.AVERAGE_COST,lpt.AOI_LABEL_TYPE_ID, lpt.CREATE_DT, lpt.CREATE_USER_ID, cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",lpt.UPDATE_USER_ID,lpt.UPDATE_DT,uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.LABEL_PACKAGING_TYPE lpt left outer join LABEL_OWN.USERS cusr on lpt.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on lpt.UPDATE_USER_ID = uusr.USER_ID")
	List<LabelPackagingType> getAllPackagingType();

	@Results(id = "activePackagingTypeResults", value = {
			@Result(property = "id", column = "PACKAGING_TYPE_ID", id = true),
			@Result(property = "packagingTypeName", column = "NAME_TX"),
			@Result(property = "activeFl", column = "ACTIVE_FL"),
			@Result(property = "averageCost", column = "AVERAGE_COST"),
			@Result(property = "aoiLabelTypeID", column = "AOI_LABEL_TYPE_ID"), //QC#44423
			@Result(property = "createUser.id", column = "CREATE_USER_ID"),
			@Result(property = "createUser.avnetGlobalUserId", column = "CREATE_USER_AVNETID"),
			@Result(property = "createUser.firstNm", column = "CREATE_USER_FIRSTNAME"),
			@Result(property = "createUser.lastNm", column = "CREATE_USER_LASTNAME"),
			@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
			@Result(property = "updateUser.avnetGlobalUserId", column = "UPDATE_USER_AVNETID"),
			@Result(property = "updateUser.firstNm", column = "UPDATE_USER_FIRSTNAME"),
			@Result(property = "updateUser.lastNm", column = "UPDATE_USER_LASTNAME"),
			@Result(property = "createDt", column = "CREATE_DT"),
			@Result(property = "updateDt", column = "UPDATE_DT") })
	@Select("select lpt.PACKAGING_TYPE_ID, lpt.NAME_TX, lpt.ACTIVE_FL, lpt.AVERAGE_COST,lpt.AOI_LABEL_TYPE_ID, lpt.CREATE_DT, lpt.CREATE_USER_ID, cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",lpt.UPDATE_USER_ID,lpt.UPDATE_DT,uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.LABEL_PACKAGING_TYPE lpt left outer join LABEL_OWN.USERS cusr on lpt.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on lpt.UPDATE_USER_ID = uusr.USER_ID where lpt.ACTIVE_FL = 'Y'")
	List<LabelPackagingType> getActivePackagingType();

	@Results(id = "packagingTypeByIdResult", value = {
			@Result(property = "id", column = "PACKAGING_TYPE_ID", id = true),
			@Result(property = "packagingTypeName", column = "NAME_TX"),
			@Result(property = "activeFl", column = "ACTIVE_FL"),
			@Result(property = "averageCost", column = "AVERAGE_COST"),
			@Result(property = "aoiLabelTypeID", column = "AOI_LABEL_TYPE_ID"), //QC#44423
			@Result(property = "createUser.id", column = "CREATE_USER_ID"),
			@Result(property = "createUser.avnetGlobalUserId", column = "CREATE_USER_AVNETID"),
			@Result(property = "createUser.firstNm", column = "CREATE_USER_FIRSTNAME"),
			@Result(property = "createUser.lastNm", column = "CREATE_USER_LASTNAME"),
			@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
			@Result(property = "updateUser.avnetGlobalUserId", column = "UPDATE_USER_AVNETID"),
			@Result(property = "updateUser.firstNm", column = "UPDATE_USER_FIRSTNAME"),
			@Result(property = "updateUser.lastNm", column = "UPDATE_USER_LASTNAME"),
			@Result(property = "createDt", column = "CREATE_DT"),
			@Result(property = "updateDt", column = "UPDATE_DT") })
	@Select("select lpt.PACKAGING_TYPE_ID, lpt.NAME_TX, lpt.ACTIVE_FL, lpt.AVERAGE_COST,lpt.AOI_LABEL_TYPE_ID, lpt.CREATE_DT, lpt.CREATE_USER_ID, cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",lpt.UPDATE_USER_ID,lpt.UPDATE_DT,uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.LABEL_PACKAGING_TYPE lpt left outer join LABEL_OWN.USERS cusr on lpt.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on lpt.UPDATE_USER_ID = uusr.USER_ID where lpt.PACKAGING_TYPE_ID = #{packagingTypeId}")
	LabelPackagingType getPackagingTypebyId(Integer packagingTypeId);

	/* ALPS Enhancements: Add new packaging type */
	@Insert("insert into LABEL_OWN.LABEL_PACKAGING_TYPE(NAME_TX,ACTIVE_FL,AVERAGE_COST,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID,AOI_LABEL_TYPE_ID) values(#{packagingTypeName},#{activeFl},#{averageCost},cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id},cast(sys_extract_utc(systimestamp) as DATE),#{createUser.id},#{aoiLabelTypeID,jdbcType=INTEGER})") //QC#44423 aoiLabelTypeID
	@SelectKey(statement = "select max(PACKAGING_TYPE_ID) from LABEL_OWN.LABEL_PACKAGING_TYPE", keyProperty = "id", resultType = int.class, before = false)
	int insertLabelPackagingType(LabelPackagingType labelPackagingType);
	
	 @Select("select PACKAGING_TYPE_ID as packagingTypeId "
			 + "from label_own.LABEL_PACKAGING_TYPE where NAME_TX=#{name} and CREATE_USER_ID=#{userId}") Integer getLabelPackagingTypeId(String name,Integer userId);
	/* ALPS Enhancements: update packaging type */
	@Update("UPDATE LABEL_OWN.LABEL_PACKAGING_TYPE SET NAME_TX = #{packagingTypeName}, ACTIVE_FL = #{activeFl},AVERAGE_COST = #{averageCost}, UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE),AOI_LABEL_TYPE_ID=#{aoiLabelTypeID,jdbcType=INTEGER} where PACKAGING_TYPE_ID = #{id}") //QC#44423 aoiLabelTypeID
	void updateLabelPackagingType(LabelPackagingType labelPackagingType);

	/* ALPS Enhancements: Delete packaging type */
	@Delete("delete from LABEL_OWN.LABEL_PACKAGING_TYPE where PACKAGING_TYPE_ID = #{packagingTypeId}")
	int deletePackagingType(Integer packagingTypeId);

	/* ALPS Enhancements: Add mapping for label and packaging type */
	@Insert("insert into LABEL_OWN.LABEL_PACKAGING_XREF" + "(PACKAGING_TYPE_ID, LABEL_ID, CREATE_DT,CREATE_USER_ID) "
			+ "values " + "(#{packagingTypeId}, #{labelId}, cast(sys_extract_utc(systimestamp) as DATE),  #{userId}) ")

	@SelectKey(statement = "select max(XREF_ID) from LABEL_OWN.LABEL_PACKAGING_XREF", keyProperty = "id", before = true, resultType = int.class)
	int insertLabelPackagingTypeRef(Integer packagingTypeId, Integer labelId, Integer userId);

	@Delete("delete from LABEL_OWN.LABEL_PACKAGING_XREF where LABEL_ID = #{labelId}")
	int deletePackagingTypeRef(Integer labelId);

	@Results(id = "packagingTypeByLabelIdResult", value = {
			@Result(property = "id", column = "PACKAGING_TYPE_ID", id = true),
			@Result(property = "packagingTypeName", column = "NAME_TX"),
			@Result(property = "activeFl", column = "ACTIVE_FL"),
			@Result(property = "averageCost", column = "AVERAGE_COST"),
			@Result(property = "aoiLabelTypeID", column = "AOI_LABEL_TYPE_ID"), //QC#44423
			@Result(property = "createUser.id", column = "CREATE_USER_ID"),
			@Result(property = "createUser.avnetGlobalUserId", column = "CREATE_USER_AVNETID"),
			@Result(property = "createUser.firstNm", column = "CREATE_USER_FIRSTNAME"),
			@Result(property = "createUser.lastNm", column = "CREATE_USER_LASTNAME"),
			@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
			@Result(property = "updateUser.avnetGlobalUserId", column = "UPDATE_USER_AVNETID"),
			@Result(property = "updateUser.firstNm", column = "UPDATE_USER_FIRSTNAME"),
			@Result(property = "updateUser.lastNm", column = "UPDATE_USER_LASTNAME"),
			@Result(property = "createDt", column = "CREATE_DT"),
			@Result(property = "updateDt", column = "UPDATE_DT") })
	@Select("select lpt.PACKAGING_TYPE_ID, lpt.NAME_TX,  lpt.ACTIVE_FL,lpt.AVERAGE_COST,lpt.AOI_LABEL_TYPE_ID, lpt.CREATE_DT, lpt.CREATE_USER_ID, cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\", cusr.LAST_NM as \"CREATE_USER_LASTNAME\", lpt.UPDATE_USER_ID,lpt.UPDATE_DT, uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\", uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.LABEL_PACKAGING_TYPE lpt	 Inner join LABEL_OWN.LABEL_PACKAGING_XREF lpx on lpx.PACKAGING_TYPE_ID = lpt.PACKAGING_TYPE_ID	left outer join LABEL_OWN.USERS cusr on lpt.CREATE_USER_ID = cusr.USER_ID	left outer join LABEL_OWN.USERS uusr on lpt.UPDATE_USER_ID = uusr.USER_ID	where lpx.LABEL_ID = #{labelId} and lpt.ACTIVE_FL = 'Y'")
	List<LabelPackagingType> getPackagingTypesbyLabelId(Integer labelId);

	@Results(id = "labelByPkgIdResult", value = { @Result(property = "id", column = "label_id", id = true),
			@Result(property = "name", column = "label_nm") })
	@Select("select lbl.label_id,lbl.label_nm from label_own.label_packaging_xref lpx inner join label_own.label lbl on lpx.label_id = lbl.label_id where lpx.packaging_type_id=#{packagingTypeId}")
	List<Label> getLabelByPackagingType(Integer packagingTypeId);

	/* * APLS ENHANCEMENT TO GET ALL JOBS *****/
	/*** get the job list *****/
	
	 @Select("select job_id as jobId, delivery_no as deliveryNo ,delivery_line_no as deliveryLineNo ,bill_to_acct_no as billToAcctNo, ship_to_acct_no as shipToAcctNo,send_to_lsc_fl as sendToLscFl, send_to_wms_fl as sendToWmsFl,label_type as labelType,case_Identifier as loadNo "
	 + "from label_own.job order by job_id") List<Job>
	 getJobList();  // Added columns for QC44423
	 
	 /*** insert into job ******/
	 /** get job id if delivery num is given***/
	 @Select("select job_id as jobId "
			  + "from label_own.job where delivery_no = #{deliveryNo} and delivery_line_no = #{deliveryLineNo} and create_user_id = #{user}")
			  Integer getJobId(String deliveryNo,String deliveryLineNo,Object user);
	 
	  
	  @Insert("insert into label_own.job" +
	  "(delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, create_dt, create_user_id,case_identifier,shc_cd,label_type ) "
	  + "values " +
	  "(#{deliveryNo}, #{deliveryLineNo}, #{billToAcctNo, jdbcType=VARCHAR}, #{shipToAcctNo, jdbcType=VARCHAR}, "
	  +
	  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id},#{loadNo, jdbcType=VARCHAR},#{shcCode,jdbcType=VARCHAR},#{labelType, jdbcType=VARCHAR})"
	  )
	  
	  @SelectKey(statement="select max(job_id) from label_own.job",
	  keyProperty="id", before=true, resultType=int.class) int
	  insertJob(Job Job); //Added new columns for QC44423
	  
	/** update into job ***/
 
	 @Update("update label_own.job " + "set delivery_no = #{deliveryNo}, delivery_line_no = #{deliveryLineNo}, bill_to_acct_no = #{billToAcctNo}, ship_to_acct_no = #{shipToAcctNo}, sent_to_lsc_fl = #{sentToLscFl}, sent_to_wms_fl = #{sentToWmsFl} "
	 + "where job_id = #{id}") void updateJob(Job Job);
	 
	 /** delete from label_job ***/
	
	  @Delete("delete from label_own.job where job_id = #{id}") int deleteJob(Integer jobId);
	  
	 /** alps enhancements for job hist ****/
	
	/*** get the job list *****/
	
	  @Select("select job_id as jobId, delivery_no as deliveryNo ,delivery_line_no as deliveryLineNo ,bill_to_acct_no as billToAcctNo ,ship_to_acct_no as shipToAcctNo, sent_to_lsc_fl as sendToLscFl, sent_to_wms_fl as sendToWmsFl, seconds_diff as secondsDiff,label_type as labelType,load_id as loadNo "
	  + "from label_own.job_hist order by job_id") List<Job>
	  getJobHistList(); //Added new columns for QC44423
	  
	 /*** insert into label job hist******/
	/*
	 * @Insert("insert into label_own.job_hist" +
	 * "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, create_dt, create_user_id, completed_dt, completed_user_id ) "
	 * + "values " +
	 * "(#{jobid},#{deliveryNo}, #{deliveryLineNo}, #{billToAcctNo, jdbcType=VARCHAR}, #{shipToAcctNo, jdbcType=VARCHAR}, #{sent_to_lsc_fl}, #{sent_to_wms_fl}, #{(SYSDATE - create_dt)*24*60*60 AS DIFF}, "
	 * +
	 * "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}) "
	 * )
	 * 
	 * @SelectKey(statement="select max(job_id) from label_own.job_hist",
	 * keyProperty="jobId", before=true, resultType=int.class) int insertJobHist(Job
	 * Job);
	 */

		 /**insert job from job to job_hist**/
	
//	 @Insert("insert into label_own.job_hist" +
//	  "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, "
//	  + "create_dt, create_user_id, completed_dt, completed_user_id,shc_cd) "
//	  + "select" +
//	 " job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, (cast(sys_extract_utc(systimestamp) as DATE) - create_dt)*24*60*60 AS DIFF,"
//	 + " create_dt, create_user_id,cast(sys_extract_utc(systimestamp) as DATE), #{createUserId,jdbcType=INTEGER}, shc_cd "
//	  +" from label_own.job where job_id = #{jobId,jdbcType=INTEGER}" )
//	  @SelectKey(statement="select max(job_id) from label_own.job_hist",
//	  keyProperty="id", before=true, resultType=int.class) int insertJobHist(int jobId, int createUserId);
	 
	 // DD: 41527
	 @Insert("insert into label_own.job_hist" +
			  "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, "
			  + "create_dt, create_user_id, completed_dt, completed_user_id,shc_cd,ship_from_company_cd,load_id,label_type) "
			  + "select" +
			 " job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, (cast(sys_extract_utc(systimestamp) as DATE) - create_dt)*24*60*60 AS DIFF,"
			 + " create_dt, create_user_id,cast(sys_extract_utc(systimestamp) as DATE), #{userId,jdbcType=INTEGER}, shc_cd,#{site,jdbcType=VARCHAR},case_identifier,label_type "
			  +" from label_own.job where job_id = #{jobId,jdbcType=INTEGER}" )
			  @SelectKey(statement="select max(job_id) from label_own.job_hist",
			  keyProperty="id", before=true, resultType=int.class) int insertJobHist(int jobId, int createUserId, int userId,String site); //Added new columns for QC44423
	 
		
	 /** update into label job ***/
 
	@Update("update label_own.job_hist " +
	"set job_id = #{jobId}, delivery_no = #{deliveryNo}, delivery_line_no = #{deliveryLineNo}, bill_to_acct_no = #{billToAcctNo}, ship_to_acct_no = #{shipToAcctNo}, sent_to_lsc_fl = #{sentToLscFl}, sent_to_wms_fl = #{sentToWmsFl}, seconds_diff = #{secondsDiff} "
	 + "where label_jobs_id = #{JobId}") void updateJobHist(Job Job);
	 
	// DD: 41527
	@Update("update label_own.job_hist " +
			" set COMPLETED_DT = cast(sys_extract_utc(#{newCompDt}) as DATE), seconds_diff = (cast(sys_extract_utc(#{newCompDt}) as DATE) - create_dt)*24*60*60 "
			 + " where JOB_ID = #{jobId}") void updateJobHistCompDateSecDiff(Date newCompDt, Integer jobId);
	
	/** delete from label_job ***/
	@Delete("delete from label_own.job_hist where job_id = #{jobId}") int deleteJobHist(Integer JobId);
	
	/***delete from label_job_load****/
	@Delete("delete from label_own.job_load where job_id = #{jobId}") int deleteJobLoad(Integer JobId);
	
	/***delete from job_load_label****/
	@Delete("delete from label_own.job_load_label where JOB_LOAD_ID = #{JobLoadId}") int deleteJobLoadLabel(Integer JobLoadId);
	/****apls enhancement for label printer******/
	/*** get the printer list *****/

	 @Select(" select lp.label_printer_id as labelPrinterId, " + 
		 		" lp.printer_nm as printerNm, " + 
		 		" lp.network_nm as networkNm, " + 
		 		" lp.network_ip_addr as networkIpAddr, " + 
		 		" f.FACILITY_NM  as facilityName, " + 
		 		" fs.station_nm as stationName, " +
		 		" pc.category_nm as categoryName, " +
		 		" lp.active_fl as activeFl, " + 
		 		" lp.notes_tx as notesTx, " + 
		 		" lp.MAKE_NM as makeName, " +
				" lp.MODEL_NM as modelName, " +
				" lp.SERIAL_NUM as serialNumber " +
	 		" from label_own.LABEL_PRINTER lp " + 
	 			" LEFT JOIN LABEL_OWN.FACILITY f ON  f.FACILITY_ID = lp.FACILITY_ID " + 
	 			" LEFT JOIN LABEL_OWN.FACILITY_STATION fs ON  fs.station_id = lp.station_id " + 
	 			" LEFT JOIN LABEL_OWN.PRINTER_CATEGORY pc ON  pc.printer_category_id = lp.printer_category_id " +
	 		" order by labelPrinterId") List<LabelPrinter>
	 getLabelPrinterList();
	 
	 //QC54847
	 @Select("select pc.PRINTER_CATEGORY_ID as labelPrinterCategoryId, pc.CATEGORY_NM as categoryName, pc.ACTIVE_FL as activeFl "
			 + "from label_own.PRINTER_CATEGORY pc ORDER BY pc.PRINTER_CATEGORY_ID ") 
	 List<LabelPrinterCategory> getLabelPrinterCategoryList();
	 
	 @Select("select f.Facility_Id as facilityId, f.Facility_NM as facilityName, f.ACTIVE_FL as activeFl "
			 + "from label_own.FACILITY f ORDER BY f.Facility_Id ") 
	 List<LabelFacility> getLabelFacilityList();
	 
	 @Select("select fsc.STATION_CATEGORY_ID as stationCategoryId, fsc.STATION_CATEGORY_NM as stationCategoryNm, fsc.ACTIVE_FL as activeFl "
			 + "from label_own.FACILITY_STATION_CATEGORY fsc ORDER BY fsc.STATION_CATEGORY_ID ") 
	 List<FacilityStationCategory> getFacilityStationCategoryList();
	 
	 @Select("SELECT fs.STATION_ID AS stationId, " + 
			 "	fs.STATION_NM AS stationName, " + 
			 "	fs.FACILITY_Id AS facilityId, " +
	 		"	f.FACILITY_NM  AS facilityName, " + 
	 		 "	fs.STATION_CATEGORY_ID AS sationCategoryId, " +
	 		"	fsc.STATION_CATEGORY_NM AS stationCategoryName, " + 
	 		"	fs.ACTIVE_FL AS activeFl " + 
	 		"	FROM LABEL_OWN.FACILITY_STATION fs " + 
	 		"	left outer JOIN LABEL_OWN.FACILITY f ON  f.FACILITY_ID = fs.FACILITY_ID " + 
	 		"	left outer JOIN LABEL_OWN.FACILITY_STATION_CATEGORY fsc ON fsc.STATION_CATEGORY_ID = fs.STATION_CATEGORY_ID " + 
	 		"	ORDER BY STATION_ID ") 
	 List<FacilityStation> getFacilityStationList();
	 
	 /*** insert into printer ******/
	
	  
	  @Insert("insert into label_own.LABEL_PRINTER " +
	  "(printer_nm, network_nm, network_ip_addr, active_fl, notes_tx, create_dt, create_user_id, update_dt, update_user_id, "
	  + " printer_type_id, make_nm, model_nm, serial_num, facility_id, station_id, printer_category_id) "
	  + "values " +
	  "(#{printerNm}, #{networkNm}, #{networkIpAddr}, #{activeFl}, #{notesTx}, "
	  +" cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, "
	  + " #{printerTypeId}, #{makeName}, #{modelName}, #{serialNumber}, #{facilityId}, #{stationId}, #{printerCategoryId})"
	  )
	  @SelectKey(statement="select MAX(LABEL_PRINTER_ID) from LABEL_OWN.LABEL_PRINTER",
	  keyProperty="labelPrinterId", before=true, resultType=int.class) 
	  int insertLabelPrinter(LabelPrinter labelPrinter);
	  
	  //QC#54847
	  @Insert("insert into label_own.PRINTER_CATEGORY " +
			  "(CATEGORY_NM, ACTIVE_FL, CREATE_DT, CREATE_USER_ID, UPDATE_DT, UPDATE_USER_ID) "
			  + "values " +
			  "(#{categoryName}, #{activeFl}, "
			  +
			  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
			  )
	  @SelectKey(statement="select MAX(PRINTER_CATEGORY_ID) from LABEL_OWN.PRINTER_CATEGORY",
	  keyProperty="labelPrinterCategoryId", before=true, resultType=int.class) 
	  int insertPrinterCategory(LabelPrinterCategory printerCategory);
	  
	  //QC#54847
	  @Insert("insert into label_own.FACILITY " +
			  "(FACILITY_NM, ACTIVE_FL, CREATE_DT, CREATE_USER_ID, UPDATE_DT, UPDATE_USER_ID) "
			  + "values " +
			  "(#{facilityName}, #{activeFl}, "
			  +
			  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
			  )
	  @SelectKey(statement="select MAX(FACILITY_ID) from LABEL_OWN.FACILITY",
	  keyProperty="facilityId", before=true, resultType=int.class) 
	  int insertFacilityRecord(LabelFacility labelFacility);
	  
	//QC#54847
	  @Insert("insert into label_own.FACILITY_STATION_CATEGORY " +
			  "(STATION_CATEGORY_NM, ACTIVE_FL, CREATE_DT, CREATE_USER_ID, UPDATE_DT, UPDATE_USER_ID) "
			  + "values " +
			  "(#{stationCategoryNm}, #{activeFl}, "
			  +
			  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
			  )
	  @SelectKey(statement="select MAX(STATION_CATEGORY_ID) from LABEL_OWN.FACILITY_STATION_CATEGORY",
	  keyProperty="stationCategoryId", before=true, resultType=int.class) 
	  int insertFacilityStnCtgRecord(FacilityStationCategory facilityStationCategory);
	  
	  @Insert("insert into label_own.FACILITY_STATION " +
			  "(FACILITY_ID, STATION_NM, STATION_CATEGORY_ID, ACTIVE_FL, CREATE_DT, CREATE_USER_ID, UPDATE_DT, UPDATE_USER_ID) "
			  + "values " +
			  "(#{facilityId}, #{stationName}, #{stationCategoryId}, #{activeFl}, "
			  +
			  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
			  )
	  @SelectKey(statement="select MAX(STATION_ID) from LABEL_OWN.FACILITY_STATION",
	  keyProperty="stationId", before=true, resultType=int.class) 
	  int insertFacilityStationRecord(FacilityStation facilityStation);
	  
	  
	  
	/** update into job ***/

	 @Update("update label_own.LABEL_PRINTER " 
	 + " set printer_nm = #{printerNm}, network_nm = #{networkNm}, network_ip_addr = #{networkIpAddr}, active_fl = #{activeFl}, notes_tx = #{notesTx}, "
	 + " printer_type_id = #{printerTypeId}, make_nm =#{makeName}, model_nm = #{modelName}, serial_num= #{serialNumber}, "
	 + " facility_id = #{facilityId}, station_Id = #{stationId}, printer_category_id = #{printerCategoryId} "
	 + " where label_printer_id = #{labelPrinterId}") 
	 void updateLabelPrinter(LabelPrinter labelPrinter);
	
	 @Update("update label_own.PRINTER_CATEGORY " + "set CATEGORY_NM = #{categoryName}, active_fl = #{activeFl} "
			 + "where PRINTER_CATEGORY_ID = #{labelPrinterCategoryId}")
	 void updateLabelPrinterCategory(LabelPrinterCategory printerCategory);
	 
	 @Update("update label_own.FACILITY " + "set FACILITY_NM = #{facilityName}, active_fl = #{activeFl} "
			 + "where Facility_Id = #{facilityId}")
	 void updateFacilityRecord(LabelFacility LabelFacility);
	 
	 @Update("update label_own.FACILITY_STATION_CATEGORY " + "set STATION_CATEGORY_NM = #{stationCategoryNm}, active_fl = #{activeFl} "
			 + "where STATION_CATEGORY_ID = #{stationCategoryId}")
	 void updateFacilityStationCtgRecord(FacilityStationCategory facilityStationCategory);
	 
	 @Update("update label_own.FACILITY_STATION " + "set FACILITY_ID = #{facilityId}, STATION_NM = #{stationName}, STATION_CATEGORY_ID = #{stationCategoryId}, active_fl = #{activeFl} "
			 + "where STATION_ID = #{stationId}")
	 void updateFacilityStationRecord(FacilityStation facilityStation);
	 
	 

	  @Results(id = "printerByIdResult", value = {
	  @Result(property = "labelPrinterId", column = "label_printer_id", id = true),
	  @Result(property = "printerNm", column = "printer_nm"),
	  @Result(property = "networkNm", column = "network_nm"),
	  @Result(property = "networkIpAddr", column = "network_ip_addr"),
	  @Result(property = "facilityId", column = "facility_id"),
	  @Result(property = "facilityName", column = "facility_nm"),
	  @Result(property = "activeFl", column = "active_fl"),
	  @Result(property = "notesTx", column = "notes_tx"),
//	  QC#60794
	  @Result(property = "printerTypeId", column = "printer_type_id"),
	  @Result(property = "stationId", column = "STATION_ID"),
	  @Result(property = "stationName", column = "STATION_NM"),
	  @Result(property = "printerCategoryId", column = "printer_category_id"),
	  @Result(property = "categoryName", column = "CATEGORY_NM"),
	  @Result(property = "createUser.id", column = "CREATE_USER_ID"),
	  @Result(property = "createUser.avnetGlobalUserId", column ="CREATE_USER_AVNETID"),
	  @Result(property = "createUser.firstNm", column = "CREATE_USER_FIRSTNAME"),
	  @Result(property = "createUser.lastNm", column = "CREATE_USER_LASTNAME"),
	  @Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
	  @Result(property = "updateUser.avnetGlobalUserId", column ="UPDATE_USER_AVNETID"),
	  @Result(property = "updateUser.firstNm", column = "UPDATE_USER_FIRSTNAME"),
	  @Result(property = "updateUser.lastNm", column = "UPDATE_USER_LASTNAME"),
	  @Result(property = "createDt", column = "CREATE_DT"),
	  @Result(property = "updateDt", column = "UPDATE_DT") })
	  
	 @Select("select lp.label_printer_id, lp.printer_nm,lp.network_nm, lp.network_ip_addr, "
	 		+ " f.facility_id, f.facility_nm , lp.active_fl, "
	 		+ " lp.notes_tx, lp.STATION_ID, fs.STATION_NM,"
	 		+ " lp.printer_category_id, pc.CATEGORY_NM,"
	 		+ " lp.CREATE_DT, lp.CREATE_USER_ID, "
	 		+ " lp.MAKE_NM as makeName, "
			+ " lp.MODEL_NM as modelName, "
			+ " lp.SERIAL_NUM as serialNumber, "
	 		+ " cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\","
	 		+ " cusr.LAST_NM as \"CREATE_USER_LASTNAME\",lp.UPDATE_USER_ID,lp.UPDATE_DT,"
	 		+ " uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", "
	 		+ " uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\", "
	 		+ " lp.printer_type_id from LABEL_OWN.LABEL_PRINTER lp "
	 		+ " left outer join LABEL_OWN.FACILITY f on f.facility_Id = lp.facility_id "
	 		+ " left outer join LABEL_OWN.FACILITY_STATION fs on fs.STATION_ID = lp.STATION_ID "
	 		+ " left outer join LABEL_OWN.PRINTER_CATEGORY pc on pc.printer_category_id = lp.printer_category_id "
	 		+ " left outer join LABEL_OWN.USERS cusr on lp.CREATE_USER_ID = cusr.USER_ID "
	 		+ " left outer join LABEL_OWN.USERS uusr on lp.UPDATE_USER_ID = uusr.USER_ID "
	 		+ " where lp.label_printer_id = #{labelPrinterId}"
	 ) LabelPrinter getLabelPrinterbyId(Integer labelPrinterId);
	 
//	QC#60794
	  @Results(id = "printerByNameResult", value = {
			  
	  @Result(property = "labelPrinterId", column = "label_printer_id", id = true),
	  @Result(property = "printerTypeId", column = "printer_type_id")})
	  @Select("select lp.label_printer_id, lp.printer_type_id from LABEL_OWN.LABEL_PRINTER lp where lp.printer_nm = #{printerName}"
				 ) LabelPrinter getLabelPrinterbyName(String printerName);

	  @Select ("select count(*) from LABEL_OWN.LABEL_PRINT_HIST_DELIVERY lphd where lphd.label_printer_id = #{labelPrinterId}"
			  )Integer checkLabelPrinterHistory (Integer labelPrinterId);
	  
	 @Select("select label_printer_id as labelPrinterId, printer_nm as printerNm, network_nm as networkNm ,network_ip_addr as networkIpAddr ,active_fl as activeFl, notes_tx as notesTx "
	  + "from label_own.LABEL_PRINTER where ACTIVE_FL = 'Y' ORDER BY  upper(printer_nm)") //QC#50485 
	 List<LabelPrinter> getActiveLabelPrinter();
	 
	 @Update("update label_own.LABEL_PRINTER lp " + "set ACTIVE_FL = #{activeFl} "
			 + "where lp.label_printer_id = #{labelPrinterId}") void updateLabelPrinterActiveFlag(Integer labelPrinterId, String activeFl);

//	QC#60794	 
	 /** delete from printer ***/
	
	  @Delete("delete from label_own.LABEL_PRINTER where label_printer_id = #{labelPrinterId}") int deleteLabelPrinter(Integer labelPrinterId);
	  
	  //QC#54847
	  @Delete("delete from label_own.PRINTER_CATEGORY where PRINTER_CATEGORY_ID = #{labelPrinterCategoryId}") 
	  int deletePrinterCategoryById(Integer labelPrinterCategoryId);
	  
	//QC#54847
	  @Delete("delete from label_own.FACILITY where FACILITY_ID = #{facilityId}") 
	  int deleteFacilityRecordById(Integer facilityId);
	  
	//QC#54847
	  @Delete("delete from label_own.FACILITY_STATION_CATEGORY where STATION_CATEGORY_ID = #{facilityStnCtgId}") 
	  int deleteFacilityStnCtgRecordById(Integer facilityStnCtgId);
	  
	  @Delete("delete from label_own.FACILITY_STATION where station_id = #{facilityStnId}") 
	  int deleteFacilityStnRecordById(Integer facilityStnId);

	  /** get data from wms table**/

		 @Select("select WMS_TYPE_CD as wmsTypeCd, NAME_TX as nameTx, ACTIVE_FL as active "
		 + "from label_own.WMS_TYPE order by wmsTypeCd") List<WmsType>
		 getWMSTypeList();
		 @Select("select WMS_TYPE_CD as wmsTypeCd, NAME_TX as nameTx, ACTIVE_FL as active "
				  + "from label_own.WMS_TYPE where WMS_TYPE_CD = 'wmsTypeCd'") WmsType getWMSTypebyId(String wmsTypeCd);
		 
	/**insert data in jobLoad table*****/
		 @Insert("insert into label_own.JOB_LOAD " +
				  "(JOB_ID, LOAD_ID,PIECE_IDENTIFIER_CD, create_dt, create_user_id,CASE_IDENTIFIER,SHIP_LINE_ID ) "
				  + "values " +
				  "(#{job.id,jdbcType=INTEGER}, #{loadId},#{pieceIdentifierCd,jdbcType=VARCHAR}, "
				  +
				  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id,jdbcType=INTEGER},#{caseIdentifierCd,jdbcType=VARCHAR},#{shipLineIdCd,jdbcType=VARCHAR})"
				  )
				  @SelectKey(statement="select MAX(JOB_LOAD_ID) from LABEL_OWN.JOB_LOAD",
				  keyProperty="id", before=true, resultType=int.class) 
				  int insertJobLoad(JobLoad jobLoad);
		 
		 /****insert into jobLoadLabel*****/
		 @Insert("insert into label_own.JOB_LOAD_LABEL " +
				  "(JOB_LOAD_ID,LABEL_ID, LABEL_QT, create_dt, create_user_id ) "
				  + "values " +
				  "(#{jobLoadId,jdbcType=INTEGER}, #{labelId,jdbcType=INTEGER}, #{labelQt,jdbcType=INTEGER}, "
				  +
				  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id,jdbcType=INTEGER})"
				  )
				  @SelectKey(statement="select MAX(JOB_LOAD_LABEL_ID) from LABEL_OWN.JOB_LOAD_LABEL",
				  keyProperty="id", before=true, resultType=int.class) 
				  int insertJobLoadLabel(JobLoadLabel jobLoadLabel);
		 
		 //DD: 41527
		 /*** insert into Job_Audit ******/
		  
		  @Insert("insert into label_own.JOB_AUDIT " +
		  "(JOB_ID, DELIVERY_NO, DELIVERY_LINE_NO, ORIG_COMP_DT, NEW_COMP_DT, JOB_CREATED_BY_USER_ID, CHANGE_REASON_TX, CREATE_DT, CREATE_USER_ID ) "
		  + "values " +
		  "(#{jobId}, #{deliveryNo}, #{deliveryLineNo}, cast(sys_extract_utc(#{origCompDt}) as DATE), cast(sys_extract_utc(#{newCompDt}) as DATE), "
		  +
		  " #{jobCreatedByUserId}, #{changeRsn}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
		  )
		  @SelectKey(statement="select MAX(JOB_AUDIT_ID) from LABEL_OWN.JOB_AUDIT",
		  keyProperty="jobAuditId", before=false, resultType=int.class) 
		  int insertJobAudit(JobAudit jobAudit);
		 
		/***GET THE JOB LOAD ID*****/

		 
		 @Select("select jl.JOB_LOAD_ID as jobLoadId "
				  + "from label_own.JOB_LOAD jl  where jl.JOB_ID = #{jobLoad.job.id}  and jl.CREATE_USER_ID = #{jobLoad.createUser.id,jdbcType=INTEGER} and jl.LOAD_ID=#{jobLoad.loadId,jdbcType=VARCHAR} and jl.PIECE_IDENTIFIER_CD = #{jobLoad.pieceIdentifierCd,jdbcType=VARCHAR}")
				  Integer getJobLoadId(JobLoad jobLoad, Integer labelId);
		 
		 @Select("select LOAD_ID as loadId, JOB_LOAD_ID as jobLoadId "
				  + "from label_own.JOB_LOAD where JOB_ID = #{job.id} and CREATE_USER_ID = #{createUser.id}")
				 List<Object> getJobLoadData(JobLoad jobLoad);
		 
		 @Results(id = "jobsByUser", value = {
					@Result(property = "id", column = "JOB_ID", id = true),
					@Result(property = "deliveryNo", column = "DELIVERY_NO"),
					@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
					@Result(property = "billToAcctNo", column = "BILL_TO_ACCT_NO"),
					@Result(property = "shipToAcctNo", column = "SHIP_TO_ACCT_NO"),
					@Result(property = "sentToLscFl", column = "SENT_TO_LSC_FL"),
					@Result(property = "sentToWmsFl", column = "SENT_TO_WMS_FL"),
					@Result(property = "createUser.id", column = "CREATE_USER_ID"),
					@Result(property = "createDt", column = "CREATE_DT"),
					@Result(property = "labelType", column = "LABEL_TYPE"),
					@Result(property = "loadNo", column = "CASE_IDENTIFIER")})
		@Select("select JOB_ID, DELIVERY_NO,DELIVERY_LINE_NO,BILL_TO_ACCT_NO,SHIP_TO_ACCT_NO,SENT_TO_LSC_FL,SENT_TO_WMS_FL,CREATE_USER_ID,CREATE_DT,CASE_IDENTIFIER,LABEL_TYPE from LABEL_OWN.JOB WHERE CREATE_USER_ID=#{id}")
		List<Job> getOpenJobByUser(User user); //Added new columns for QC44423
		
		 @Select("select jl.LOAD_ID as loadId, jll.LABEL_QT as labelQt from label_own.job j LEFT OUTER join label_own.job_load jl on j.JOB_ID = jl.JOB_ID LEFT OUTER join label_own.job_load_label jll on jl.JOB_LOAD_ID = jll.JOB_LOAD_ID")
	
		 List<Object> getJobData(Integer JobId,Integer JobLoadId);
		 
		 @Results(id = "jobLoadByJob", value = {
					@Result(property = "id", column = "JOB_LOAD_ID", id = true),
					@Result(property = "loadId", column = "LOAD_ID"),
					@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD"),
					@Result(property = "createUser.id", column = "CREATE_USER_ID"),
					@Result(property = "createDt", column = "CREATE_DT"),
					@Result(property = "caseIdentifierCd", column = "CASE_IDENTIFIER")})
			@Select("select JOB_LOAD_ID, LOAD_ID,PIECE_IDENTIFIER_CD, CREATE_USER_ID, CREATE_DT,CASE_IDENTIFIER from LABEL_OWN.JOB_LOAD where JOB_ID = #{id,jdbcType=NUMERIC}")

		List<JobLoad> getjobLoadByJob(Job job);
		 
		 @Results(id = "jobLoadLabelByJobLoad", value = {
					@Result(property = "id", column = "JOB_LOAD_LABEL_ID", id = true),
					@Result(property = "labelId", column = "LABEL_ID"),
					@Result(property = "labelQt", column = "LABEL_QT"),
					@Result(property = "createUser.id", column = "CREATE_USER_ID"),
					@Result(property = "createDt", column = "CREATE_DT") })
			@Select("select JOB_LOAD_LABEL_ID, LABEL_ID, LABEL_QT, CREATE_USER_ID, CREATE_DT from LABEL_OWN.JOB_LOAD_LABEL where JOB_LOAD_ID = #{id,jdbcType=NUMERIC}")

		List<JobLoadLabel> getjobLoadLabelByJobLoad(JobLoad jobLoad);
		 
		 @Insert("insert into label_own.LABEL_PRINT_AUDIT " +
				  "(JOB_ID, LOAD_ID, PIECE_IDENTIFIER_CD, LABEL_FIELD_ID,"
				  + "ORIGINAL_VALUE_TX, NEW_VALUE_TX, CREATE_DT, CREATE_USER_ID ) "
				  + "values " +
				  "(#{jobId,jdbcType=INTEGER}, #{loadId,jdbcType=VARCHAR}, #{pieceIdentifierCD,jdbcType=VARCHAR}, "
				  +"#{labelField.id,jdbcType=INTEGER},#{originalValueTx,jdbcType=VARCHAR},#{newValueTx,jdbcType=VARCHAR},"
				  +
				  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id,jdbcType=INTEGER})"
				  )
				  @SelectKey(statement="select MAX(LABEL_PRINT_AUDIT_ID) from LABEL_OWN.LABEL_PRINT_AUDIT",
				  keyProperty="id", before=false, resultType=int.class) 
				  int insertLabelFieldAudit(LabelPrintAudit labelPrintAudit);
		 @Results(id = "labelFieldAuditResults", value = {
					@Result(property = "id", column = "LABEL_PRINT_AUDIT_ID", id = true),
					@Result(property = "jobId", column = "JOB_ID"),
					@Result(property = "loadId", column = "LOAD_ID"),
					@Result(property = "pieceIdentifierCD", column = "PIECE_IDENTIFIER_CD"),
					@Result(property = "labelField.id", column = "LABEL_FIELD_ID"),
					@Result(property = "createUser.id", column = "CREATE_USER_ID"),
					@Result(property = "createDt", column = "CREATE_DT") })
			@Select("select LABEL_PRINT_AUDIT_ID,JOB_ID, LOAD_ID, PIECE_IDENTIFIER_CD, LABEL_FIELD_ID, ORIGINAL_VALUE_TX, NEW_VALUE_TX, CREATE_DT, CREATE_USER_ID from  LABEL_OWN.LABEL_PRINT_AUDIT")

		List<LabelPrintAudit> getLabelFieldAudits();
		
		 @Delete("delete from label_own.label_print_audit where job_id = #{jobId}")
			int deleteLabelPrintAuditByJob(Integer jobId);
		 
		 @Results(id = "jobsLoadsByUser", value = {
					@Result(property = "id", column = "JOB_ID", id = true),
					@Result(property = "loadId", column = "LOAD_ID"),
					@Result(property = "createUser.id", column = "CREATE_USER_ID"),
					@Result(property = "createDt", column = "CREATE_DT"),
					@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD")})
		//@Select("select jl.JOB_ID, jl.LOAD_ID,jl.CREATE_USER_ID,jl.CREATE_DT,jl.PIECE_IDENTIFIER_CD from LABEL_OWN.JOB_LOAD jl INNER JOIN LABEL_OWN.JOB_LOAD_LABEL jll on jl.JOB_LOAD_ID = jll.JOB_LOAD_ID   WHERE JOB_ID = #{jobLoad.job.id}  and jl.CREATE_USER_ID = #{jobLoad.createUser.id,jdbcType=INTEGER} and jl.LOAD_ID=#{jobLoad.loadId,jdbcType=VARCHAR} and jl.PIECE_IDENTIFIER_CD = #{jobLoad.pieceIdentifierCd,jdbcType=VARCHAR} and jll.label_id = #{labelId,jdbcType=INTEGER}")
		 @Select("select jl.JOB_ID, jl.LOAD_ID,jl.CREATE_USER_ID,jl.CREATE_DT,jl.PIECE_IDENTIFIER_CD from LABEL_OWN.JOB_LOAD jl WHERE JOB_ID = #{jobLoad.job.id}  and jl.CREATE_USER_ID = #{jobLoad.createUser.id,jdbcType=INTEGER} and jl.LOAD_ID=#{jobLoad.loadId,jdbcType=VARCHAR} and jl.PIECE_IDENTIFIER_CD = #{jobLoad.pieceIdentifierCd,jdbcType=VARCHAR}")
		List<JobLoad> getDublicateJobLoads(JobLoad jobLoad,Integer labelId);
		 
		 @Results(id = "getLabelTypeFields", value = { @Result(property = "id", column = "label_type_field_id", id = true),
					@Result(property = "displayFieldNm", column = "display_field_nm"),
					@Result(property = "javaFieldNm", column = "java_method_nm"),
					@Result(property = "labelApplicationFieldNm", column = "label_application_field_nm"),
					@Result(property = "userInputRequiredFl", column = "user_input_required_fl"),
					@Result(property = "maximumOccurrenceFl", column = "maximum_occurrence_fl"),
					@Result(property = "labelType.id", column = "label_type_id"),
					@Result(property = "labelType.code", column = "label_type_cd"),
					@Result(property = "labelType.name", column = "label_type_nm"),
					@Result(property = "displayFieldHelpTx", column = "display_field_help_tx"),
					@Result(property = "labelType.directoryPathTx", column = "directory_path_tx") })
			@Select("select ltf.label_type_field_id, nvl(ltfl.display_field_nm, ltf.display_field_nm) as display_field_nm, ltf.java_method_nm, ltf.label_application_field_nm, ltf.user_input_required_fl, ltf.maximum_occurrence_fl, "
					+ "lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, lt.directory_path_tx,ltf.display_field_help_tx "
					+ "from label_own.label_type_field ltf "
					+ "inner join label_own.label_type lt on lt.label_type_id = ltf.label_type_id "
					+ "left outer join label_own.label_type_field_lang ltfl on ltfl.label_type_field_id = ltf.label_type_field_id and ltfl.language_id = #{languageId} "
					+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
					+  " order by ltf.label_application_field_nm")
			List<LabelTypeField> getLabelTypeFields(Integer languageId);
		
		 	@Insert("insert into LABEL_OWN.LABEL_TYPE_FIELD(LABEL_TYPE_FIELD_ID,LABEL_TYPE_ID,DISPLAY_FIELD_NM,JAVA_METHOD_NM,LABEL_APPLICATION_FIELD_NM,USER_INPUT_REQUIRED_FL,MAXIMUM_OCCURRENCE_FL,DISPLAY_FIELD_HELP_TX,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID) values(#{id},#{labelType.id},#{displayFieldNm},#{javaFieldNm},#{labelApplicationFieldNm},#{userInputRequiredFl},#{maximumOccurrenceFl},#{displayFieldHelpTx},cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id},cast(sys_extract_utc(systimestamp) as DATE),#{createUser.id})")
		 	@SelectKey(statement = "select label_own.label_type_field_id.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
			int insertLabelTypeField(LabelTypeField labelTypeField);
		 	
		 	@Results(id = "getLabelTypeFieldById", value = { @Result(property = "id", column = "label_type_field_id", id = true),
					@Result(property = "displayFieldNm", column = "display_field_nm"),
					@Result(property = "javaFieldNm", column = "java_method_nm"),
					@Result(property = "labelApplicationFieldNm", column = "label_application_field_nm"),
					@Result(property = "userInputRequiredFl", column = "user_input_required_fl"),
					@Result(property = "maximumOccurrenceFl", column = "maximum_occurrence_fl"),
					@Result(property = "labelType.id", column = "label_type_id"),
					@Result(property = "labelType.code", column = "label_type_cd"),
					@Result(property = "labelType.name", column = "label_type_nm"),
					@Result(property = "displayFieldHelpTx", column = "display_field_help_tx"),
					@Result(property = "labelType.directoryPathTx", column = "directory_path_tx") })
			@Select("select ltf.label_type_field_id, nvl(ltfl.display_field_nm, ltf.display_field_nm) as display_field_nm, ltf.java_method_nm, ltf.label_application_field_nm, ltf.user_input_required_fl, ltf.maximum_occurrence_fl, "
					+ "lt.label_type_id, lt.label_type_cd, nvl(ltl.label_type_nm, lt.label_type_nm) as label_type_nm, lt.directory_path_tx,ltf.display_field_help_tx "
					+ "from label_own.label_type_field ltf "
					+ "inner join label_own.label_type lt on lt.label_type_id = ltf.label_type_id "
					+ "left outer join label_own.label_type_field_lang ltfl on ltfl.label_type_field_id = ltf.label_type_field_id and ltfl.language_id = #{languageId} "
					+ "left outer join label_own.label_type_lang ltl on ltl.label_type_id = lt.label_type_id and ltl.language_id = #{languageId} "
					+"where ltf.label_type_field_id = #{labelTypeFieldId} "
					+ " order by ltf.label_application_field_nm")
			LabelTypeField getLabelTypeFieldById(Integer languageId,Integer labelTypeFieldId);
		 	
		 	@Update("UPDATE LABEL_OWN.LABEL_TYPE_FIELD SET display_field_nm = #{displayFieldNm}, java_method_nm = #{javaFieldNm},label_application_field_nm = #{labelApplicationFieldNm},user_input_required_fl = #{userInputRequiredFl}, MAXIMUM_OCCURRENCE_FL= #{maximumOccurrenceFl},display_field_help_tx = #{displayFieldHelpTx},label_type_id = #{labelType.id}, UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) where label_type_field_id = #{id}")
			void updateLabelTypeField(LabelTypeField labelTypeField);
		 	
		 	@Delete("delete from LABEL_OWN.LABEL_TYPE_FIELD where LABEL_TYPE_FIELD_ID = #{labelTypeFieldId}")
			int deleteLabelTypeField(Integer labelTypeFieldId);
		 	
		 	@Results(id = "labelByltfIdResult", value = { @Result(property = "id", column = "label_id", id = true),
					@Result(property = "name", column = "label_nm") })
			@Select("select lbl.label_id,lbl.label_nm from label_own.label_field lf inner join label_own.label lbl on lf.label_id = lbl.label_id where lf.label_type_field_id=#{labelTypeFieldId}")
			List<Label> getLabelByLabelTypeField(Integer labelTypeFieldId);
		 	
		 	/*****ADD WAREHOUSE AND LABEL_PACKAGING MAPPING***/
		 	/* ALPS Enhancements: Add mapping for label and packaging type */
			@Insert("insert into LABEL_OWN.AVG_COST_XREF" + "(WAREHOUSE_ID, PACKAGING_TYPE_ID,AVERAGE_COST,CREATE_DT,CREATE_USER_ID) "
					+ "values " + "(#{warehouseId}, #{packagingTypeId}, #{averageCost}, cast(sys_extract_utc(systimestamp) as DATE),  #{userId}) ")

			@SelectKey(statement = "select max(AVG_COST_ID) from LABEL_OWN.AVG_COST_XREF", keyProperty = "id", before = true, resultType = int.class)
			int insertAvgCostXref(Integer warehouseId, Integer packagingTypeId, Double averageCost,Integer userId);
			
			@Delete("delete from LABEL_OWN.AVG_COST_XREF where WAREHOUSE_ID = #{warehouseId}")
			int deleteAvgCostXref(Integer warehouseId);
			
			@Results(id = "avgXCostByWarehouseIdResult", value = {
					@Result(property = "id", column = "AVG_COST_ID", id = true),
					@Result(property = "packagingType.id", column = "PACKAGING_TYPE_ID"),
					@Result(property = "packagingType.packagingTypeName", column = "NAME_TX"),
					@Result(property = "warehouse.id", column = "WAREHOUSE_ID"),
					@Result(property = "averageCost", column = "AVERAGE_COST")})
			
			@Select("select acx.PACKAGING_TYPE_ID, lp.NAME_TX, acx.WAREHOUSE_ID, acx.AVERAGE_COST from LABEL_OWN.AVG_COST_XREF acx Inner join LABEL_OWN.LABEL_PACKAGING_TYPE lp on acx.PACKAGING_TYPE_ID = lp.PACKAGING_TYPE_ID where acx.WAREHOUSE_ID = #{warehouseId} and lp.ACTIVE_FL = 'Y'")
			List<AvgCostXref> getavgXCostByWarehouseId(Integer warehouseId);
			
			@Results(id = "packagingTypeByWarehouseIdResult", value = {
					@Result(property = "id", column = "PACKAGING_TYPE_ID", id = true),
					@Result(property = "packagingTypeName", column = "NAME_TX"),
					@Result(property = "activeFl", column = "ACTIVE_FL"),
					@Result(property = "averageCost", column = "AVERAGE_COST")})
			@Select("select lpt.PACKAGING_TYPE_ID, lpt.NAME_TX,  lpt.ACTIVE_FL,lpt.AVERAGE_COST from LABEL_OWN.LABEL_PACKAGING_TYPE lpt Inner join LABEL_OWN.AVG_COST_XREF acx on lpt.PACKAGING_TYPE_ID = acx.PACKAGING_TYPE_ID	where acx.WAREHOUSE_ID = #{warehouseId} and lpt.ACTIVE_FL = 'Y'")
			List<LabelPackagingType> getPackagingTypesbyWarehouseId(Integer warehouseId);

			@Results(id = "warehouseByPkgIdResult", value = { @Result(property = "id", column = "warehouse_id", id = true), 
					@Result(property = "name", column = "WAREHOUSE_NM") })
			@Select("select W.WAREHOUSE_ID,W.WAREHOUSE_NM from LABEL_OWN.AVG_COST_XREF acx inner join label_own.WAREHOUSE W on acx.WAREHOUSE_ID = W.WAREHOUSE_ID where acx.packaging_type_id=#{packagingTypeId}")
			List<Label> getWarehouseByPackagingType(Integer packagingTypeId);

			@Update("update LABEL_OWN.AVG_COST_XREF " + "set WAREHOUSE_ID = #{warehouseId}, PACKAGING_TYPE_ID = #{packagingTypeId}, AVERAGE_COST = #{averageCost} "
					 + "where WAREHOUSE_ID = #{warehouseId}") void updateAvgCostXref(Integer warehouseId,Integer packagingTypeId,Double averageCost);
			 @Insert("insert into LABEL_OWN.AVG_COST_XREF" +
					  "(WAREHOUSE_ID, PACKAGING_TYPE_ID,AVERAGE_COST,CREATE_DT,CREATE_USER_ID) "
					  + "select" +
					 " WAREHOUSE_ID, #{packagingTypeId}, #{averageCost},cast(sys_extract_utc(systimestamp) as DATE),  #{userId}"
					  +" from label_own.warehouse")
			 @SelectKey(statement = "select max(AVG_COST_ID) from LABEL_OWN.AVG_COST_XREF", keyProperty = "id", before = true, resultType = int.class)
					  int insertAvgTable(int packagingTypeId, double averageCost, Integer userId);
				
			 @Delete("delete from LABEL_OWN.AVG_COST_XREF where PACKAGING_TYPE_ID = #{packagingTypeId}")
				int deleteAvgCost(Integer packagingTypeId);
			 @Select("select AVERAGE_COST as averageCost from LABEL_OWN.AVG_COST_XREF where packaging_type_id=#{packagingTypeId} and WAREHOUSE_ID=#{warehouseId}")
				List<Double> getAvgRate(Integer packagingTypeId,Integer warehouseId); 	
			 
			 @Select("select max(jl.job_id) as jobId,max(jll.label_qt) as labelQty, max(jl.load_id) as loadId, max(jll.label_id) as labelId,max(acx.packaging_type_id) as packagingTypeId ,max(acx.average_cost) as averageCost,sum(jll.label_qt) as cnt, max(jl.CASE_IDENTIFIER) as caseIdentifier , max(jl.ship_line_id) as shipLineId"
					 +" from LABEL_OWN.job_load jl "
					 +"inner join label_own.job_load_label jll on jll.job_load_id = jl.job_load_id "
					 +"inner join label_own.label_packaging_xref lpt on jll.label_id = lpt.label_id "
					 +"inner join label_own.avg_cost_xref acx on acx.packaging_type_id = lpt.packaging_type_id "
					 +"where jl.load_ID = #{loadId,jdbcType=VARCHAR} and acx.warehouse_id = #{warehouseId,javaType=int,jdbcType=NUMERIC} "
					 + " and jl.job_id = #{jobId,jdbcType=INTEGER} "
					 +"group by jl.load_id, acx.packaging_type_id")
			 List<AvgCostPerLoad> getAvgCostLoadPerLabel(String loadId,Integer warehouseId,Integer jobId);
	
			  // DC : 41084
			  @Results(id = "searchReport1", value = {
			  @Result(property = "jobDate", column = "job_date"),
			  @Result(property = "userName", column = "user_name"),
			  //@Result(property = "packageType", column = "package_type"),
			  //@Result(property = "totalJobCompleted", column = "total_jobs_completed"),
			  @Result(property = "totalLabelPrinted", column = "total_labels_printed"),
			  @Result(property = "totalTimeInminutes", column = "total_time_minutes"),
			  @Result(property = "totalInnerLabels", column = "total_Inner_Labels"),
			  @Result(property = "totalOuterLabels", column = "total_Outer_Labels"),
			  @Result(property = "totalDeviceLabel", column = "total_Device_Labels"),
			  @Result(property = "innerTime", column = "inner_time"),
			  @Result(property = "outterTime", column = "outer_time"),
			  @Result(property = "deviceTime", column = "device_time"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportOneSearch")
			  List<ReportData> getReportOne(LabelReportSearchFilter searchFilter); 
			  
			// QC #44840
			  @Results(id = "searchReport1New", value = {
			  @Result(property = "jobDate", column = "job_date"),
			  @Result(property = "userName", column = "user_name"),
			  //@Result(property = "packageType", column = "package_type"),
			  //@Result(property = "totalJobCompleted", column = "total_jobs_completed"),
			  @Result(property = "totalLabelPrinted", column = "total_labels_printed"),
			  @Result(property = "totalTimeInminutes", column = "total_time_minutes"),
			  @Result(property = "totalInnerLabels", column = "total_Inner_Labels"),
			  @Result(property = "totalOuterLabels", column = "total_Outer_Labels"),
			  @Result(property = "totalDeviceLabel", column = "total_Device_Labels"),
			  @Result(property = "innerTime", column = "inner_time"),
			  @Result(property = "outterTime", column = "outer_time"),
			  @Result(property = "deviceTime", column = "device_time"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportOneSearchNew")
			  List<ReportData> getReportOneNew(LabelReportSearchFilter searchFilter); 
			  
			  // DC : 41084
			  @Results(id = "searchReport2", value = {
			  @Result(property = "jobDate", column = "job_date"),
			  @Result(property = "shcCode", column = "shc_cd"),
			  @Result(property = "packageType", column = "package_type"),
			  @Result(property = "totalLabelPrinted", column = "total_labels_printed"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportTwoSearch")
			  List<ReportData> getReportTwo(LabelReportSearchFilter searchFilter);
			  
			 // QC #44840
			  @Results(id = "searchReport2New", value = {
			  @Result(property = "jobDate", column = "job_date"),
			  @Result(property = "shcCode", column = "shc_cd"),
			  @Result(property = "packageType", column = "package_type"),
			  @Result(property = "totalLabelPrinted", column = "total_labels_printed"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportTwoSearchNew")
			  List<ReportData> getReportTwoNew(LabelReportSearchFilter searchFilter);
			  
			// DC : 41084
			  @Results(id = "searchReport3", value = {
			  @Result(property = "labelName", column = "label_nm"),
			  @Result(property = "shcCode", column = "shc_cd"),
			  @Result(property = "packageType", column = "package_type"),
			  @Result(property = "deliveryNo", column = "delivery_no"),
			  @Result(property = "deliveryLineNo", column = "delivery_line_no"),
			  @Result(property = "billToAccNo", column = "bill_to_acct_no"),
			  @Result(property = "shipToAccNo", column = "ship_to_acct_no"),
			  @Result(property = "jobId", column = "job_id"),
			  @Result(property = "jobStartDate", column = "job_start_dt"),
			  @Result(property = "jobCompleteDate", column = "job_completion_dt"),
			  @Result(property = "qtyPrinted", column = "qty_printed"),
			  @Result(property = "totalJobMinute", column = "job_total_time_minutes"),
			  @Result(property = "whsCd", column = "whs_cd"), //QC 47471 Added warehouse code 
			  @Result(property = "soldToAccNo", column = "sold_to_acct_no")}) //QC 47471 Added sold to account no
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportThreeSearch")
			  List<ReportData> getReportThree(LabelReportSearchFilter searchFilter);
			  
			  //QC #44840
			  @Results(id = "searchReport3New", value = {
			  @Result(property = "labelName", column = "label_nm"),
			  @Result(property = "shcCode", column = "shc_cd"),
			  @Result(property = "packageType", column = "package_type"),
			  @Result(property = "deliveryNo", column = "delivery_no"),
			  @Result(property = "deliveryLineNo", column = "delivery_line_no"),
			  @Result(property = "billToAccNo", column = "bill_to_acct_no"),
			  @Result(property = "shipToAccNo", column = "ship_to_acct_no"),
			  @Result(property = "jobId", column = "job_id"),
			  @Result(property = "jobStartDate", column = "job_start_dt"),
			  @Result(property = "jobCompleteDate", column = "job_completion_dt"),
			  @Result(property = "qtyPrinted", column = "qty_printed"),
			  @Result(property = "totalJobMinute", column = "job_total_time_minutes"),
			  @Result(property = "whsCd", column = "whs_cd"), //QC 47471 Added warehouse code 
			  @Result(property = "soldToAccNo", column = "sold_to_acct_no"),
			  @Result(property = "printerName", column = "printerName"),
			  @Result(property = "printerCategoryName", column = "printerCategoryName"),
			  @Result(property = "printerType", column = "printerType"),
			  @Result(property = "facilityName", column = "facilityName"),
			  @Result(property = "stationName", column = "stationName")}) //QC 47471 Added sold to account no
			  
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportThreeSearchNew")
			  List<ReportData> getReportThreeNew(LabelReportSearchFilter searchFilter);
			  
			  // DC : 41084
			  @Results(id = "searchReport4", value = {
			  @Result(property = "labelName", column = "label_name"),
			  @Result(property = "lastPrintDate", column = "date_last_printed"),
			  @Result(property = "totalPrintCount", column = "total_times_printed"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code 
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportFourSearch")
				/* QC 47471 Moved the query on UserSqlBuilder
				 * @Select("select l.label_nm as label_name" //
				 * +" , max(to_char(phd.create_dt,'MM/DD/YYYY')) as date_last_printed"
				 * +" , max(to_char(FROM_TZ((CAST(phd.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI:SS AM')) as date_last_printed"
				 * +" , count(phd.label_id) as total_times_printed"
				 * +" from label_own.label_print_hist_delivery phd, label_own.label l"
				 * +" where phd.label_id = l.label_id"
				 * +" and phd.create_dt between #{fromdate} AND #{todate}"
				 * +" group by l.label_nm order by 1")
				 */

			  List<ReportData> getReportFour(Date fromdate, Date todate, String selectedWarehouses);
			  
			  //QC #44840
			  @Results(id = "searchReport4New", value = {
			  @Result(property = "labelName", column = "label_name"),
			  @Result(property = "lastPrintDate", column = "date_last_printed"),
			  @Result(property = "totalPrintCount", column = "total_times_printed"),
			  @Result(property = "whsCd", column = "whs_cd")}) //QC 47471 Added warehouse code 
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportFourSearchNew")
			  List<ReportData> getReportFourNew(Date fromdate, Date todate, String selectedWarehouses);
			  //QC#49517 Start
			  @Results(id = "searchReport5", value = {
			  @Result(property = "labelName", column = "label_nm"),
			  @Result(property = "shcCode", column = "shc_cd"),
			  @Result(property = "packageType", column = "package_type"),
			  @Result(property = "deliveryNo", column = "delivery_no"),
			  @Result(property = "deliveryLineNo", column = "delivery_line_no"),
			  @Result(property = "billToAccNo", column = "bill_to_acct_no"),
			  @Result(property = "shipToAccNo", column = "ship_to_acct_no"),
			  @Result(property = "jobId", column = "job_id"),
			  @Result(property = "jobStartDate", column = "job_start_dt"),
			  @Result(property = "jobCompleteDate", column = "job_completion_dt"),
			  @Result(property = "qtyPrinted", column = "qty_printed"),
			  @Result(property = "totalJobMinute", column = "job_total_time_minutes"),
			  @Result(property = "whsCd", column = "whs_cd"), 
			  @Result(property = "soldToAccNo", column = "sold_to_acct_no")}) 
			  @SelectProvider(type = UserSqlBuilder.class, method = "buildreportFiveSearch")
			  List<ReportData> getReportFive(LabelReportSearchFilter searchFilter);
			//QC#49517 End
			  
			  // DC : 41084
			  @Results(id = "getPackageName", value = {
			  @Result(property = "packageTypeId", column = "PACKAGING_TYPE_ID"),
			  @Result(property = "packageName", column = "NAME_TX")})
			  @Select("select PACKAGING_TYPE_ID,NAME_TX from label_own.label_packaging_type" ) 
			  List<ReportData> getLabelPackage();
			  // DC : 41341
			  @Results(id = "printedLabelInfo", value = {
						@Result(property = "labelId", column = "LABEL_ID"),
						@Result(property = "caseIdentifierCd", column = "CASE_IDENTIFIER"),
						@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD")})
			  @Select("SELECT DISTINCT ( jl.case_identifier ),jll.label_id,jl.piece_identifier_cd from label_own.job_hist jh,label_own.job_load jl,label_own.job_load_label jll "
						+ "WHERE jh.job_id = jl.job_id AND jl.job_load_id =jll.job_load_id AND jh.delivery_no =#{deliveryNo}")
			  List<JobLoadLabel> getPrintedLabelInfo(String deliveryNo);
			// DC : 41341
			  @Results(id = "printedLabelInfoByJob", value = {
						@Result(property = "labelId", column = "LABEL_ID"),
						@Result(property = "caseIdentifierCd", column = "CASE_IDENTIFIER"),
						@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD")})
			  @Select("SELECT DISTINCT ( jl.case_identifier ),jll.label_id,jl.piece_identifier_cd from label_own.job j,label_own.job_load jl,label_own.job_load_label jll "
						+ "WHERE j.job_id = jl.job_id AND jl.job_load_id =jll.job_load_id AND j.delivery_no =#{deliveryNo}")
			  List<JobLoadLabel> getPrintedLabelInfoByJob(String deliveryNo);
	 //pr:42585
			  @Results(id = "printedLoadInfo", value = {
					  	@Result(property = "loadId", column = "LOAD_ID"),
						@Result(property = "caseIdentifierCd", column = "CASE_IDENTIFIER"),
						@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD")})
			  @Select("SELECT DISTINCT ( jl.case_identifier ),jl.LOAD_ID,jl.piece_identifier_cd from label_own.job_hist jh,label_own.job_load jl "
						/*+ "WHERE jh.job_id = jl.job_id AND jh.delivery_no =#{deliveryNo} AND not exists ( select null from label_own.job_load_label jll where jl.job_load_id =jll.job_load_id)")*/
					  + "WHERE jh.job_id = jl.job_id AND jh.delivery_no =#{deliveryNo} ") //QC#47682
			  List<JobLoad> getPrintedLoadInfo(String deliveryNo);
			
			  @Results(id = "printedLoadInfoByJob", value = {
					  	@Result(property = "loadId", column = "LOAD_ID"),
						@Result(property = "caseIdentifierCd", column = "CASE_IDENTIFIER"),
						@Result(property = "pieceIdentifierCd", column = "PIECE_IDENTIFIER_CD")})
			  @Select("SELECT DISTINCT ( jl.case_identifier ),jl.piece_identifier_cd,jl.LOAD_ID from label_own.job j,label_own.job_load jl "
						/*+ "WHERE j.job_id = jl.job_id AND j.delivery_no =#{deliveryNo} AND not exists ( select null from label_own.job_load_label jll where jl.job_load_id =jll.job_load_id)")*/
					  + "WHERE j.job_id = jl.job_id AND j.delivery_no =#{deliveryNo} ") //QC#47682
			  List<JobLoad> getPrintedLoadInfoByJob(String deliveryNo);
			  //PR : 41345
			   @Results(id = "shccode0000", value = {
					   	@Result(property = "labelMapValueTx", column = "label_map_value_tx"),
					   	@Result(property = "id", column = "label_id", id = true),
					   	@Result(property = "name", column = "label_nm") })
			   @Select("select lm.label_id, l.label_nm, lm.label_map_value_tx " + "from label_own.label_map lm " + "inner join label_own.label l on l.label_id = lm.label_id "
						+ "where lm.labelMapValueTx = #{shcCode}")
						List<Label> getshccode0000(String shcCode);
			   
			   //DD: 41527 start
			   @Results(id = "openJobsData", value = {
						@Result(property = "jobId", column = "JOB_ID"),
						@Result(property = "deliveryNo", column = "DELIVERY_NO"),
						@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
						@Result(property = "userName", column = "USER_NM"),
						@Result(property = "startDate", column = "START_DT"),
						@Result(property = "minutesOpen", column = "MINUTES_OPEN")})
			  @Select("select j.job_id, j.delivery_no, j.delivery_line_no, concat(concat(u.FIRST_NM,' '),u.LAST_NM) as user_nm,\r\n" + 
			  		"to_char(FROM_TZ((CAST(j.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS start_dt,\r\n" + 
			  		"round(((cast(sys_extract_utc(systimestamp) as DATE) - j.create_dt) *24 * 60), 2) AS minutes_open\r\n" + 
			  		"from label_own.job j \r\n" + 
			  		"left outer join label_own.users u on j.CREATE_USER_ID=u.USER_ID")
			  List<JobData> getOpenJobsData();
			 
			  @Results(id = "allOpenJobs", value = {
						@Result(property = "id", column = "JOB_ID", id = true),
						@Result(property = "deliveryNo", column = "DELIVERY_NO"),
						@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
						@Result(property = "billToAcctNo", column = "BILL_TO_ACCT_NO"),
						@Result(property = "shipToAcctNo", column = "SHIP_TO_ACCT_NO"),
						@Result(property = "sentToLscFl", column = "SENT_TO_LSC_FL"),
						@Result(property = "sentToWmsFl", column = "SENT_TO_WMS_FL"),
						@Result(property = "createUser.id", column = "CREATE_USER_ID"),
						@Result(property = "createDt", column = "CREATE_DT"),
						@Result(property = "labelType", column = "LABEL_TYPE"),
						@Result(property = "loadNo", column = "CASE_IDENTIFIER")})
			@Select("select JOB_ID, DELIVERY_NO,DELIVERY_LINE_NO,BILL_TO_ACCT_NO,SHIP_TO_ACCT_NO,SENT_TO_LSC_FL,SENT_TO_WMS_FL,CREATE_USER_ID,CREATE_DT,CASE_IDENTIFIER,LABEL_TYPE from LABEL_OWN.JOB "
					+ "WHERE JOB_ID=#{jobId} and DELIVERY_NO=#{deliveryNo} and DELIVERY_LINE_NO=#{deliveryLineNo}")
			List<Job> getAllOpenJob(String jobId, String deliveryNo, String deliveryLineNo); //Added new columns for QC44423
			  
			  @Results(id = "jobsOverXMin", value = {
						@Result(property = "jobId", column = "JOB_ID"),
						@Result(property = "deliveryNo", column = "DELIVERY_NO"),
						@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
						@Result(property = "userName", column = "USER_NM"),
						@Result(property = "startDate", column = "START_DT"),
						@Result(property = "completionDate", column = "COMPLETION_DT"),
						@Result(property = "minDiff", column = "MIN_DIFF")})
			  @Select("select jh.job_id, jh.delivery_no, jh.delivery_line_no, concat(concat(u.FIRST_NM,' '),u.LAST_NM) as user_nm,\r\n" + 
			  		"to_char(FROM_TZ((CAST(jh.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS start_dt, \r\n" + 
			  		"to_char(FROM_TZ((CAST(jh.COMPLETED_DT AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS completion_dt,\r\n" + 
			  		"round((jh.SECONDS_DIFF / 60), 2) AS min_diff\r\n" + 
			  		"from label_own.job_hist jh\r\n" + 
			  		"left outer join label_own.users u on jh.CREATE_USER_ID=u.USER_ID\r\n" +
			  		"where round((jh.SECONDS_DIFF / 60), 2) >= #{xMin}")
			  List<JobData> getJobsOverXMin(Integer xMin);
			  
			  @Results(id = "jobDataByJobId", value = {
					  	@Result(property = "createUser.id", column = "CREATE_USER_ID"),
						@Result(property = "jobId", column = "JOB_ID"),
						@Result(property = "deliveryNo", column = "DELIVERY_NO"),
						@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
						@Result(property = "userName", column = "USER_NM"),
						@Result(property = "startDate", column = "START_DT"),
						@Result(property = "completionDate", column = "COMPLETION_DT")})
			  @Select("select jh.CREATE_USER_ID, jh.job_id, jh.delivery_no, jh.delivery_line_no, concat(concat(u.FIRST_NM,' '),u.LAST_NM) as user_nm,\r\n" + 
			  		"to_char(FROM_TZ((CAST(jh.create_dt AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS start_dt, \r\n" + 
			  		"to_char(FROM_TZ((CAST(jh.COMPLETED_DT AS TIMESTAMP)), 'UTC') AT TIME ZONE 'America/Phoenix','MM/DD/YYYY HH:MI AM') AS completion_dt\r\n" + 
			  		"from label_own.job_hist jh\r\n" + 
			  		"left outer join label_own.users u on jh.CREATE_USER_ID=u.USER_ID\r\n" +
			  		"where jh.job_id= #{jobId}")
			  JobData getJobDataByJobId(Integer jobId);
			  
			  @Results(id = "jobById", value = {
						@Result(property = "id", column = "JOB_ID"),
						@Result(property = "deliveryNo", column = "DELIVERY_NO"),
						@Result(property = "deliveryLineNo", column = "DELIVERY_LINE_NO"),
						@Result(property = "billToAcctNo", column = "bill_to_acct_no"),
						@Result(property = "shipToAcctNo", column = "ship_to_acct_no"),
						@Result(property = "sentToLscFl", column = "sent_to_lsc_fl"),
						@Result(property = "sentToLscFl", column = "SENT_TO_WMS_FL"),
						@Result(property = "createUser.id", column = "CREATE_USER_ID"),
						@Result(property = "labelType", column = "LABEL_TYPE"),
						@Result(property = "loadNo", column = "CASE_IDENTIFIER")})
			  @Select("select j.job_id, j.delivery_no, j.delivery_line_no, j.bill_to_acct_no, "
			  		+ "j.ship_to_acct_no, j.sent_to_lsc_fl, j.sent_to_wms_fl, j.CREATE_USER_ID ,j.CASE_IDENTIFIER,j.LABEL_TYPE" + 
			  		" from label_own.job j " +
			  		"where job_id= #{jobId}")
			  Job getJobById(Integer jobId); //Added new columns for QC44423
			  
			//DD: 41527 end
			  
			  //QC #44840
			  @Results(id = "envPropByTierAndName", value = {
						@Result(property = "id", column = "EP_ID"),
						@Result(property = "tier", column = "TIER_TX"),
						@Result(property = "name", column = "NAME_TX"),
						@Result(property = "value", column = "VALUE_TX"),
						@Result(property = "createDt", column = "CREATE_DT"),
						@Result(property = "updateDt", column = "UPDATE_DT"),
						@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
						@Result(property = "createUser.id", column = "CREATE_USER_ID")})
			  @Select("select ep.EP_ID, ep.TIER_TX, ep.NAME_TX, ep.VALUE_TX, ep.CREATE_DT, "
			  		+ "ep.UPDATE_DT, ep.UPDATE_USER_ID, ep.CREATE_USER_ID " + 
			  		" from label_own.ENVIRONMENT_PROPERTY ep " +
			  		"where ep.TIER_TX= #{tier} and ep.NAME_TX= #{name}")
			  EnvironmentProperty getEnvPropByTierAndName(String tier, String name);
			  
			  //QC47469-EnvProperty CRUD
			  @Results(id = "getEnvProperty", value = {
						@Result(property = "id", column = "EP_ID"),
						@Result(property = "tier", column = "TIER_TX"),
						@Result(property = "name", column = "NAME_TX"),
						@Result(property = "value", column = "VALUE_TX"),
						@Result(property = "createDt", column = "CREATE_DT"),
						@Result(property = "updateDt", column = "UPDATE_DT"),
						@Result(property = "comments", column = "COMMENTS"),
						@Result(property = "updateUser.id", column = "UPDATE_USER_ID"),
						@Result(property = "createUser.id", column = "CREATE_USER_ID"),
						@Result(property = "createUserName", column = "CREATE_USER_NM"),
						@Result(property = "updateUserName", column = "UPDATE_USER_NM")})
			  @Select("select ep.EP_ID, ep.TIER_TX, ep.NAME_TX, ep.VALUE_TX, ep.CREATE_DT, "
			  		+ "ep.UPDATE_DT, ep.UPDATE_USER_ID, ep.CREATE_USER_ID, ep.COMMENTS," + 
					  "concat(concat(u1.FIRST_NM,' '),u1.LAST_NM) as CREATE_USER_NM ,concat(concat(u2.FIRST_NM,' '),u2.LAST_NM) as UPDATE_USER_NM" +
			  		" from label_own.ENVIRONMENT_PROPERTY ep "+ 
			  		"left outer join label_own.users u1 on ep.CREATE_USER_ID=u1.USER_ID\r\n" +
					"left outer join label_own.users u2 on u2.user_id = ep.UPDATE_USER_ID order by ep.EP_ID")
			  List<EnvironmentProperty> getEnvProperty();
			  
	
			  @Update("update label_own.ENVIRONMENT_PROPERTY " +
					  "set TIER_TX = #{tier}, NAME_TX = #{name}, VALUE_TX = #{value}, " +
					  "UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) ,COMMENTS = #{comments} "
					  + "where EP_ID = #{id} ")
			  	void updateEnvProperty(EnvironmentProperty environmentProperty);
					  
				@Insert("insert into label_own.ENVIRONMENT_PROPERTY "
						+ "(TIER_TX, NAME_TX, VALUE_TX,COMMENTS, CREATE_DT,CREATE_USER_ID, UPDATE_DT, UPDATE_USER_ID) "
						+ "values "
						+ "(#{tier}, #{name}, #{value},#{comments},  "
						+ "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE),#{updateUser.id})")
				@SelectKey(statement="select MAX(EP_ID) from LABEL_OWN.ENVIRONMENT_PROPERTY",keyProperty="id", before=false, resultType=int.class) 
				int insertEnvProperty(EnvironmentProperty environmentProperty);
				
				//QC#49325
				@Results(id = "getLabelWHSId", value = { @Result(property = "id", column = "label_id", id = true),
						@Result(property = "name", column = "label_nm"),						
						@Result(property = "id", column = "LABEL_ID")})
				@Select("SELECT DISTINCT label_nm,lm.LABEL_ID FROM LABEL_OWN.LABEL l INNER JOIN LABEL_OWN.LABEL_MAP lm ON lm.LABEL_ID =l.LABEL_ID "
						+ "WHERE l.LABEL_TYPE_ID = '41' AND lm.LABEL_MAP_TYPE_ID='2' AND lm.LABEL_MAP_VALUE_TX =#{userWarehouse} ORDER BY UPPER(label_nm)") //QC#50485
				List<Label> getLabelWHS( String userWarehouse);
				
				@Select("SELECT label_id FROM LABEL_OWN.LABEL l WHERE l.LABEL_NM  =#{labelName}")
				int getWHSLabelId(String labelName);
				
//				QC49345 start
				 @Results(id = "dateCodeStartDatesId", value = {
							@Result(property = "id", column = "ID"),
							@Result(property = "year", column = "YEAR"),
							@Result(property = "startingDate", column = "STARTING_DATE") })
				@Select("SELECT ID,YEAR,STARTING_DATE"
						+ " FROM LABEL_OWN.DATE_CODE_START_DATES") List<DateCodeStartDates>
				 getDateCodeStartDatesList();
				 
				 @Insert("insert into LABEL_OWN.DATE_CODE_START_DATES " +
						  "(ID,YEAR, STARTING_DATE) "
						  + "values " +
						  "(#{id}, #{year}, #{startingDate}) "
						  )
						  @SelectKey(statement="select label_own.id.nextval from dual",
						  keyProperty="id", before=true, resultType=int.class) 
						  int insertDateCodeStartDate(DateCodeStartDates startDate);
				 
				 @Update("update LABEL_OWN.DATE_CODE_START_DATES set YEAR = #{year}, STARTING_DATE = #{startingDate} "
						 + "where ID = #{id}") void updateDateCodeStartDate(DateCodeStartDates startDate);
				 
				 @Results(id = "dateCodeStartDateById", value = {
							@Result(property = "id", column = "ID"),
							@Result(property = "year", column = "YEAR"),
							@Result(property = "startingDate", column = "STARTING_DATE") })						  
						 @Select(" SELECT ID,YEAR,STARTING_DATE FROM LABEL_OWN.DATE_CODE_START_DATES where ID = #{id} "
						 ) DateCodeStartDates getDateCodeStartDateById(Integer id);
				 
				 @Results(id = "dateCodeStartDateByYear", value = {
							@Result(property = "id", column = "ID"),
							@Result(property = "year", column = "YEAR"),
							@Result(property = "startingDate", column = "STARTING_DATE") })						  
						 @Select(" SELECT ID,YEAR,STARTING_DATE FROM LABEL_OWN.DATE_CODE_START_DATES where YEAR LIKE #{year} "
						 ) DateCodeStartDates getDateCodeStartDateByYear(String year);
				 
				 @Delete("delete from LABEL_OWN.DATE_CODE_START_DATES where ID = #{id}") int deleteDateCodeStartDate(Integer id);
				//QC49345 end
				//QC49333 Handling Re-Print start
                 @Results(id = "labelPrintHistDeliveryId", value = {
                		 @Result(property = "id", column = "label_print_hist_delivery_id", id = true),
             			@Result(property = "deliveryNo", column = "delivery_no"),
             			@Result(property = "deliveryLineNo", column = "delivery_line_no"),
             			@Result(property = "label.name", column = "label_nm"),
             			@Result(property = "labelQt", column = "label_qt"),
             			@Result(property = "serialNumber", column = "serial_number"),
             			@Result(property = "label.labelType.id", column = "label_type_id"),
             			@Result(property = "label.labelType.code", column = "label_type_cd"),
             			@Result(property = "label.labelType.name", column = "label_type_nm"),
             			@Result(property = "createDt", column = "create_dt"),
             			@Result(property = "createUser.avnetGlobalUserId", column = "avnet_global_user_id"),
             			@Result(property = "createUser.firstNm", column = "first_nm"),
             			@Result(property = "createUser.lastNm", column = "last_nm"),
             			@Result(property = "createUser.warehouse.code", column = "whs_cd"),
             			@Result(property = "labelName", column = "label_nm"),
             			@Result(property = "labelPackageTypeName", column = "name_tx"),
             			@Result(property = "caseIdentifier", column = "case_identifier")})
                 		@SelectProvider(type = UserSqlBuilder.class, method = "buildLabelPrintHistDeliveryByLoadNo")
						List<LabelPrintHistDelivery> getLabelPrintHistDeliveryList(String caseIdentifier, String deliveryNo, String deliveryLineNo);
						
                 
                 @Results(id = "getLabelPrintHistDeliveryById", value = {
             			@Result(property = "id", column = "label_print_hist_delivery_id", id = true),
             			@Result(property = "deliveryNo", column = "delivery_no"),
             			@Result(property = "deliveryLineNo", column = "delivery_line_no"),
             			@Result(property = "label.id", column = "label_id"),
             			@Result(property = "xml", column = "LABEL_XML"),
             			@Result(property = "createDt", column = "create_dt"),
             			@Result(property = "procStrategyCd", column = "PROC_STRATEGY_CD"),
             			@Result(property = "soldToAccNo", column = "SOLD_TO_ACCT_NO"),
             			@Result(property = "vendorPartNo", column = "VENDOR_PART_NO"),
             			@Result(property = "caseIdentifier", column = "CASE_IDENTIFIER"),
             			@Result(property = "pieceIdentifier", column = "PIECE_IDENTIFIER"),
             			@Result(property = "jobId", column = "JOB_ID"),
             			@Result(property = "labelQty", column = "LABEL_QT"),
             			@Result(property = "billToCustomer", column = "bill_to_acct_no"),
             			@Result(property = "shipToCustomer", column = "ship_to_acct_no"),
             			@Result(property = "labelPckgTypeId", column = "LABEL_PCKG_TYPE_ID"),
             			@Result(property = "labelPackageTypeName", column = "name_tx"),
             			@Result(property = "createUser.avnetGlobalUserId", column = "create_user_id"),
             			@Result(property = "rePrintFl", column = "REPRINT_FL")})                       
                 @Select(" SELECT lphd.label_print_hist_delivery_id, lphd.delivery_no, lphd.delivery_line_no, lphd.label_id, lphd.create_user_id, lphd.create_dt,"
                		 + " lphd.CASE_IDENTIFIER, lphd.PIECE_IDENTIFIER, lphd.JOB_ID, lphd.LABEL_QT, lphd.LABEL_XML, lphd.bill_to_acct_no, lphd.ship_to_acct_no, "
                         + "lphd.PROC_STRATEGY_CD, lphd.SOLD_TO_ACCT_NO, lphd.VENDOR_PART_NO, lphd.LABEL_PCKG_TYPE_ID, lphd.REPRINT_FL, lpt.name_tx"
                         + " from LABEL_OWN.LABEL_PRINT_HIST_DELIVERY lphd INNER JOIN LABEL_OWN.LABEL_PACKAGING_TYPE lpt ON lphd.LABEL_PCKG_TYPE_ID = lpt.PACKAGING_TYPE_ID WHERE label_print_hist_delivery_id = #{id}"
                         ) LabelPrintHistDelivery getLabelPrintHistDeliveryById(Integer id);
               //QC49333 Handling Re-Print end
				 
               //QC#49333 Start
				 @Results(id = "serialNoByLabelId", value = {
							@Result(property = "id", column = "ID"),
							@Result(property = "labelId", column = "LABEL_ID"),
							@Result(property = "useAlphaPrefix", column = "USE_ALPHA_PREFIX"),
							@Result(property = "maxSizeOfSn", column = "MAX_SIZE_OF_SN"),
							@Result(property = "nextAlphaToUse", column = "NEXT_ALPHA_TO_USE"),
							@Result(property = "labelNm", column = "LABEL_NM")})						  
						 @Select(" SELECT LSNA.ID,LSNA.LABEL_ID,LSNA.USE_ALPHA_PREFIX, LSNA.MAX_SIZE_OF_SN, LSNA.NEXT_ALPHA_TO_USE, L.LABEL_NM FROM LABEL_OWN.LABEL_SERIAL_NO_ATTRIB LSNA INNER JOIN LABEL_OWN.LABEL L ON LSNA.LABEL_ID=L.LABEL_ID WHERE LSNA.LABEL_ID = #{labelId} "
						 ) LabelSerialNoAttrib getLabelSerialNoAttrib(Integer labelId);
				 
				 @Insert("insert into label_own.label_serial_no_attrib " +
						  "(id, label_id, max_size_of_sn, use_alpha_prefix, next_alpha_to_use, insert_dt, insert_user_id, update_dt, update_user_id ) "
						  + "values " +
						  "(#{id}, #{labelId}, #{maxSizeOfSn}, #{useAlphaPrefix}, #{nextAlphaToUse}, "
						  +
						  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
						  )
						  @SelectKey(statement="select label_own.label_serial_no_attrib_id.nextval from dual",
						  keyProperty="id", before=true, resultType=int.class) 
						  int insertLabelSerialNoAttrib(LabelSerialNoAttrib serialNoAttrib);
				 
				 @Select("select label_own.label_serial_no_attrib_id.nextval from dual"
						 ) long getLabelSerialNoAttribSequence();
				 
				 @Update("update label_own.label_serial_no_attrib set  max_size_of_sn = #{maxSizeOfSn}, use_alpha_prefix = #{useAlphaPrefix}, next_alpha_to_use = #{nextAlphaToUse}, update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE) "
						 + "where id = #{id}") void updateLabelSerialNoAttrib(LabelSerialNoAttrib serialNoAttrib);
				 
				//QC#49333 End
				//QC44423 start
				 @Results(id = "approvedPartsId", value = {
							@Result(property = "approvedPartId", column = "APPROVED_PART_ID"),
							@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
							@Result(property = "partNumber", column = "PART_NUMBER"),
							@Result(property = "partMfgId", column = "PART_MFG_ID"),
							@Result(property = "custPartNo", column = "CUST_PART_NO"),
							@Result(property = "supplierCode", column = "SUPPLIER_CODE"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })
				@Select("SELECT APPROVED_PART_ID,APPROVED_PART_TYPE_ID,PART_NUMBER,PART_MFG_ID,CUST_PART_NO,SUPPLIER_CODE,ACTIVE_FL"
						+ " FROM LABEL_OWN.APPROVED_PART") List<ApprovedPart>
						 getApprovedParts();
				 
				 @Results(id = "approvedPartsById", value = {
							@Result(property = "approvedPartId", column = "APPROVED_PART_ID"),
							@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
							@Result(property = "partNumber", column = "PART_NUMBER"),
							@Result(property = "partMfgId", column = "PART_MFG_ID"),
							@Result(property = "custPartNo", column = "CUST_PART_NO"),
							@Result(property = "supplierCode", column = "SUPPLIER_CODE"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })						  
						 @Select(" SELECT APPROVED_PART_ID,APPROVED_PART_TYPE_ID,PART_NUMBER,PART_MFG_ID,CUST_PART_NO,SUPPLIER_CODE,ACTIVE_FL FROM LABEL_OWN.APPROVED_PART where APPROVED_PART_ID = #{approvedPartId} "
						 ) ApprovedPart getApprovedPartById(Integer approvedPartId);
				 
				// Added as part of QC#56428 (Start)				 
				 @Results(id = "approvedPartsByApprovedPartTypeId", value = {
							@Result(property = "approvedPartId", column = "APPROVED_PART_ID"),
							@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
							@Result(property = "partNumber", column = "PART_NUMBER"),
							@Result(property = "partMfgId", column = "PART_MFG_ID"),
							@Result(property = "custPartNo", column = "CUST_PART_NO"),
							@Result(property = "supplierCode", column = "SUPPLIER_CODE"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })						  
						 @Select(" SELECT APPROVED_PART_ID,APPROVED_PART_TYPE_ID,PART_NUMBER,PART_MFG_ID,CUST_PART_NO,SUPPLIER_CODE,ACTIVE_FL FROM LABEL_OWN.APPROVED_PART where APPROVED_PART_TYPE_ID = #{approvedPartTypeId} "
						 ) List<ApprovedPart> getApprovedPartByApprovedPartTypeId(Integer approvedPartTypeId);				 
				 // Added as part of QC#56428 (End)
				 
				 @Insert("insert into LABEL_OWN.APPROVED_PART " +
						  "(APPROVED_PART_ID,APPROVED_PART_TYPE_ID,PART_NUMBER,PART_MFG_ID,CUST_PART_NO,SUPPLIER_CODE,ACTIVE_FL,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID) "
						  + "values " +
						  "(#{approvedPartId}, #{approvedPartTypeId}, #{partNumber}, #{partMfgId},#{custPartNo},#{supplierCode}, #{activeFl}, "
						  +
						  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
						  )
				 @SelectKey(statement="select LABEL_OWN.APPROVED_PART_ID.nextval from dual",
						  keyProperty="approvedPartId", before=true, resultType=int.class) 
						  int insertApprovedPart(ApprovedPart approvedPart);
				 
				 @Update("update label_own.APPROVED_PART set APPROVED_PART_TYPE_ID = #{approvedPartTypeId}, PART_NUMBER = #{partNumber}, PART_MFG_ID = #{partMfgId}, CUST_PART_NO = #{custPartNo},SUPPLIER_CODE = #{supplierCode}, active_fl = #{activeFl}, "
						 + "UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) where APPROVED_PART_ID = #{approvedPartId}") void updateApprovedPart(ApprovedPart approvedPart);
				 @Update("update label_own.APPROVED_PART set active_fl ='N' where APPROVED_PART_ID = #{approvedPartId}") void deleteApprovedPart(Integer approvedPartId);
				
				 @Results(id = "JobProcessAuditTypeIds", value = {
							@Result(property = "processAuditTypeId", column = "PROCESS_AUDIT_TYPE_ID"),
							@Result(property = "nameTx", column = "NAME_TX"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })
				@Select("SELECT PROCESS_AUDIT_TYPE_ID,NAME_TX,ACTIVE_FL"
						+ " FROM LABEL_OWN.JOB_PROCESS_AUDIT_TYPE") List<JobProcessAuditType>
						 getJobProcessAuditType();
				 
				 @Results(id = "JobProcessAuditTypeById", value = {
							@Result(property = "processAuditTypeId", column = "PROCESS_AUDIT_TYPE_ID"),
							@Result(property = "nameTx", column = "NAME_TX"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })						  
						 @Select(" SELECT PROCESS_AUDIT_TYPE_ID,NAME_TX,ACTIVE_FL FROM LABEL_OWN.JOB_PROCESS_AUDIT_TYPE where PROCESS_AUDIT_TYPE_ID = #{processAuditTypeId} "
						 ) JobProcessAuditType getAuditTypeById(Integer processAuditTypeId);
				 
				 @Insert("insert into LABEL_OWN.JOB_PROCESS_AUDIT_TYPE " +
						  "(PROCESS_AUDIT_TYPE_ID,NAME_TX,ACTIVE_FL,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID) "
						  + "values " +
						  "(#{processAuditTypeId}, #{nameTx}, #{activeFl}, "
						  +
						  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
						  )
				 @SelectKey(statement="select LABEL_OWN.PROCESS_AUDIT_TYPE_ID.nextval from dual",
						  keyProperty="processAuditTypeId", before=true, resultType=int.class) 
						  int insertAuditType(JobProcessAuditType jobProcessAuditType);
				 
				 @Update("update label_own.JOB_PROCESS_AUDIT_TYPE set PROCESS_AUDIT_TYPE_ID = #{processAuditTypeId}, NAME_TX =  #{nameTx}, active_fl = #{activeFl},UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) "
						 + " where PROCESS_AUDIT_TYPE_ID = #{processAuditTypeId} ") void updateAuditType(JobProcessAuditType jobProcessAuditType);
				 
				 @Delete("delete from LABEL_OWN.JOB_PROCESS_AUDIT_TYPE where PROCESS_AUDIT_TYPE_ID = #{processAuditTypeId}") int deleteAuditType(Integer id);
				 
				//QC 44423
				 @Results(id = "ApprovedPartTypeIds", value = {
				 @Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
				 @Result(property = "partTypeName", column = "NAME_TX"),
				 @Result(property = "activeFl", column = "ACTIVE_FL")
				 })
				 @Select("SELECT APPROVED_PART_TYPE_ID,NAME_TX,ACTIVE_FL"
				 + " FROM LABEL_OWN.APPROVED_PART_TYPE") List<ApprovedPartType>
				 getApprovedPartTypeList();


				 @Results(id = "ApprovedPartTypeResult", value = {
				 @Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
				 @Result(property = "partTypeName", column = "NAME_TX"),
				 @Result(property = "activeFl", column = "ACTIVE_FL")
				 })
				 @Select("SELECT APPROVED_PART_TYPE_ID,NAME_TX,ACTIVE_FL"
				 + " FROM LABEL_OWN.APPROVED_PART_TYPE where APPROVED_PART_TYPE_ID = #{approvedPartTypeId}")
				 ApprovedPartType getApprovedbyId(Integer approvedPartTypeId);
				 
				// Added as part of QC#56428 (Start)
				 @Results(id = "ApprovedPartTypeResultByNameTx", value = {
				 @Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
				 @Result(property = "partTypeName", column = "NAME_TX"),
				 @Result(property = "activeFl", column = "ACTIVE_FL")
				 })
				 @Select("SELECT APPROVED_PART_TYPE_ID,NAME_TX,ACTIVE_FL"
				 + " FROM LABEL_OWN.APPROVED_PART_TYPE where NAME_TX = #{partTypeName}")
				 ApprovedPartType getApprovedbyPartTypeName(String partTypeName);
				 // Added as part of QC#56428 (End)
				 
				 @Results(id = "approvedPartTypeList", value = {
							@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID"),
							@Result(property = "partTypeName", column = "NAME_TX"),
							@Result(property = "activeFl", column = "ACTIVE_FL") })
				 @Select("SELECT APPROVED_PART_TYPE_ID,NAME_TX,ACTIVE_FL"
						 + " FROM LABEL_OWN.APPROVED_PART_TYPE where ACTIVE_FL ='Y'")
						 List<ApprovedPartType> getAllApprovedPartType();

				 @Update("update label_own.APPROVED_PART_TYPE set NAME_TX = #{partTypeName}, active_fl = #{activeFl},UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) "
				 + "where APPROVED_PART_TYPE_ID = #{approvedPartTypeId}") void updateApprovedPartType(ApprovedPartType approvedPartType);

				 @Delete("delete from label_own.APPROVED_PART_TYPE where APPROVED_PART_TYPE_ID = #{approvedPartTypeId}") void deleteApprovedPartType(Integer approvedPartTypeId);

				 @Insert("insert into LABEL_OWN.APPROVED_PART_TYPE " +
				 "(APPROVED_PART_TYPE_ID,NAME_TX,ACTIVE_FL,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID) "
				 + "values " +
				 "(#{approvedPartTypeId},#{partTypeName}, #{activeFl}, "
				 +
				 "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
				 )
				 @SelectKey(statement="select LABEL_OWN.APPROVED_PART_TYPE_ID.nextval from dual",
				 keyProperty="approvedPartTypeId", before=true, resultType=int.class)
				 int insertApprovedPartType(ApprovedPartType approvedPartType);
				 
//					QC44423 Job Status Type
					 @Results(id = "jobStatusTypesId", value = {
								@Result(property = "jobStatusId", column = "JOB_STATUS_ID"),
								@Result(property = "nameTx", column = "NAME_TX"),
								@Result(property = "activeFl", column = "ACTIVE_FL") })
					@Select("SELECT JOB_STATUS_ID,NAME_TX,ACTIVE_FL"
							+ " FROM LABEL_OWN.JOB_STATUS_TYPE") List<JobStatusType>
					 getJobStatusTypeList();
					 
					 @Insert("insert into label_own.JOB_STATUS_TYPE " +
							  "(job_status_id,name_tx, active_fl, create_dt, create_user_id, update_dt, update_user_id ) "
							  + "values " +
							  "(#{jobStatusId}, #{nameTx}, #{activeFl}, "
							  +
							  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
							  )
							  @SelectKey(statement="select LABEL_OWN.JOB_STATUS_ID.nextval from dual",
							  keyProperty="jobStatusId", before=true, resultType=int.class) 
							  int insertJobStatusType(JobStatusType jobStatusType);
					 
					 @Update("update label_own.JOB_STATUS_TYPE set name_tx = #{nameTx}, active_fl = #{activeFl}, update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE) "
							 + "where job_status_id = #{jobStatusId}") void updateJobStatusType(JobStatusType jobStatusType);
					 
					 @Results(id = "jobStatusTypesById", value = {
								@Result(property = "jobStatusId", column = "JOB_STATUS_ID"),
								@Result(property = "nameTx", column = "NAME_TX"),
								@Result(property = "activeFl", column = "ACTIVE_FL") })						  
							 @Select(" SELECT JOB_STATUS_ID,NAME_TX,ACTIVE_FL FROM LABEL_OWN.JOB_STATUS_TYPE where JOB_STATUS_ID = #{jobStatusId} "
							 ) JobStatusType getJobStatusTypeById(Integer jobStatusId);
					 
					 @Delete("delete from LABEL_OWN.JOB_STATUS_TYPE where JOB_STATUS_ID = #{jobStatusId}") int deleteJobStatusType(Integer jobStatusId);
					 
//						QC44423 SHC Type
					 @Results(id = "shcTypesId", value = {
								@Result(property = "shcTypeId", column = "SHC_TYPE_ID"),
								@Result(property = "nameTx", column = "NAME_TX"),
								@Result(property = "activeFl", column = "ACTIVE_FL"),
								@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID") })
					@Select("SELECT SHC_TYPE_ID,NAME_TX,ACTIVE_FL,APPROVED_PART_TYPE_ID"
							+ " FROM LABEL_OWN.SHC_TYPE") List<SHCType>
					 getSHCTypeList();
						 
						 @Insert("insert into label_own.SHC_TYPE " +
								 "(shc_type_id,name_tx, active_fl, create_dt, create_user_id, update_dt, update_user_id, approved_part_type_id ) "
								  + "values " +
								  "(#{shcTypeId}, #{nameTx}, #{activeFl}, "
								  +
								  "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, #{approvedPartTypeId,jdbcType=INTEGER})"
								  )
								  @SelectKey(statement="select LABEL_OWN.SHC_TYPE_ID.nextval from dual",
								  keyProperty="shcTypeId", before=true, resultType=int.class) 
								  int insertSHCType(SHCType shcType);
						 
						 @Update("update label_own.SHC_TYPE set name_tx = #{nameTx}, active_fl = #{activeFl}, update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE), approved_part_type_id = #{approvedPartTypeId,jdbcType=INTEGER} "
								 + "where shc_type_id = #{shcTypeId}") void updateSHCType(SHCType shcType);
						 
						 @Results(id = "shcTypesById", value = {
									@Result(property = "shcTypeId", column = "SHC_TYPE_ID"),
									@Result(property = "nameTx", column = "NAME_TX"),
									@Result(property = "activeFl", column = "ACTIVE_FL"),
									@Result(property = "approvedPartTypeId", column = "APPROVED_PART_TYPE_ID") })						  
								 @Select(" SELECT SHC_TYPE_ID,NAME_TX,ACTIVE_FL,APPROVED_PART_TYPE_ID FROM LABEL_OWN.SHC_TYPE where SHC_TYPE_ID = #{shcTypeId} "
								 ) SHCType getSHCTypeById(Integer shcTypeId);
						 
						 @Delete("delete from LABEL_OWN.SHC_TYPE where SHC_TYPE_ID = #{shcTypeId}") int deleteSHCType(Integer shcTypeId);
						 
						//#QC44423 CustomerSHC
		                 @Results(id = "CustomerSHCId", value = {
		                            @Result(property = "customerSHCID", column = "SHC_ID"),
		                            @Result(property = "customerSHCTypeID", column = "SHC_TYPE_ID"),
		                            @Result(property = "customerSHCCode", column = "SHC_CODE") })
		                @Select("SELECT SHC_ID,SHC_TYPE_ID,SHC_CODE"
		                        + " FROM LABEL_OWN.CUSTOMER_SHC") List<CustomerSHC>
		                         getCustomerSHCs();

		                 @Update("update label_own.CUSTOMER_SHC set SHC_TYPE_ID = #{customerSHCTypeID}, SHC_CODE = #{customerSHCCode},UPDATE_USER_ID = #{updateUser.id}, UPDATE_DT = cast(sys_extract_utc(systimestamp) as DATE) "
		                         + "where SHC_ID = #{customerSHCID}") void updateCustomerSHC(CustomerSHC customerSHC);

		                 @Results(id = "customerSHCsById", value = {
		                            @Result(property = "customerSHCID", column = "SHC_ID"),
		                            @Result(property = "customerSHCTypeID", column = "SHC_TYPE_ID"),
		                            @Result(property = "customerSHCCode", column = "SHC_CODE") })                        
		                         @Select(" SELECT SHC_ID,SHC_TYPE_ID,SHC_CODE FROM LABEL_OWN.CUSTOMER_SHC where SHC_ID = #{customerSHCID} "
		                         ) CustomerSHC getCustomerSHCByID(Integer customerSHCID);

		                 @Insert("insert into LABEL_OWN.CUSTOMER_SHC " +
		                          "(SHC_ID,SHC_TYPE_ID,SHC_CODE,CREATE_DT,CREATE_USER_ID,UPDATE_DT,UPDATE_USER_ID) "
		                          + "values " +
		                          "(#{customerSHCID}, #{customerSHCTypeID}, #{customerSHCCode}, "
		                          +
		                          "cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id}, cast(sys_extract_utc(systimestamp) as DATE), #{createUser.id})"
		                          )
		                 @SelectKey(statement="select LABEL_OWN.SHC_ID.nextval from dual",
		                          keyProperty="customerSHCID", before=true, resultType=int.class)
		                          int insertCustomerSHC(CustomerSHC customerSHC);
		                 @Delete("delete from label_own.CUSTOMER_SHC where SHC_ID = #{customerSHCID}") void deleteCustomerSHC(Integer customerSHCID);
		                
		                 @Select("SELECT JOB_ID FROM LABEL_OWN.JOB j WHERE DELIVERY_NO =#{deliveryNo} AND CASE_IDENTIFIER =#{loadNo} AND CREATE_USER_ID =#{userId} AND LABEL_TYPE =#{labelType}")
		                       	  int getJobIdLM(String deliveryNo,String loadNo,int userId,String labelType);
		                 @Select("SELECT label_type_id FROM LABEL_OWN.LABEL_TYPE lt WHERE LABEL_TYPE_CD =#{labelTypeCd}")
                     	  int getLabelTypeIdLM(String labelTypeCd);
		                 @Select("SELECT label_id FROM LABEL_OWN.LABEL l WHERE LABEL_NM =#{labelName} and LABEL_TYPE_ID=#{labelTypeId}")
                      	  int getLabelIdLM(String labelName,int labelTypeId);
		                 @Select("SELECT AOI_LABEL_TYPE_ID FROM LABEL_OWN.LABEL_PACKAGING_TYPE lpt WHERE NAME_TX=#{packageName}")
                     	  int getPackagingTypeIdLM(String packageName);
		                 
		                 @Insert("INSERT INTO AOI_OWN.PRINT_LABEL (ID,PRINTCUSTLABELID,DO,LABELCODE,LABELFORMAT,CPN,APN,PN,DC,LOT,DOQTY,LABELTYPE,PRINTNUM,LABELPRINTQTY,NOOFSETS,SETID,CREATEDON,ISUPDATEDLINE)" 
		                 		+"values"
		             			+ "(#{id}, #{printCustLabelId}, #{DO}, #{labelCode, jdbcType=VARCHAR},#{labelFormat, jdbcType=VARCHAR},#{cpn, jdbcType=VARCHAR},#{apn, jdbcType=VARCHAR},#{pn},#{dc, jdbcType=VARCHAR},#{Lot, jdbcType=VARCHAR},#{DoQty, jdbcType=NUMERIC}, #{labelType},#{printNum},0,#{noOfSets},#{setId},cast(sys_extract_utc(systimestamp) as DATE),#{isUpdatedLine})") //QC52910
		             	@SelectKey(statement = "select AOI_OWN.S_PRINT_LABEL.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
		             	int insertPrintLabel(PrintLabel printLabel);

		                 @Update("UPDATE AOI_OWN.PRINT_LABEL SET PRINTCUSTLABELID = #{printCustLabelId}, DO = #{DO}, LABELCODE = #{labelCode, jdbcType=VARCHAR}, LABELFORMAT = #{labelFormat, jdbcType=VARCHAR}, CPN = #{cpn, jdbcType=VARCHAR}, " 
			                 		+"APN = #{apn, jdbcType=VARCHAR}, PN = #{pn}, DC = #{dc, jdbcType=VARCHAR}, LOT = #{Lot, jdbcType=VARCHAR}, DOQTY = #{DoQty, jdbcType=NUMERIC}, LABELTYPE = #{labelType}, PRINTNUM = #{printNum}, LABELPRINTQTY = 0, "
			             			+ "NOOFSETS = #{noOfSets}, SETID = #{setId}, CREATEDON = cast(sys_extract_utc(systimestamp) as DATE), ISUPDATEDLINE = #{isUpdatedLine} WHERE ID = #{id}")
			             int updatePrintLabel(PrintLabel printLabel);
		                 
		                 @Insert("INSERT INTO AOI_OWN.PRINT_LABEL (ID,PRINTCUSTLABELID,DO,LABELCODE,CPN,APN,PN,DC,LOT,DOQTY,LABELTYPE,PRINTNUM,LABELPRINTQTY,NOOFSETS,SETID,CREATEDON,ISUPDATEDLINE)" 
			                 		+"values"
			             			+ "(#{id}, #{printCustLabelId}, #{DO}, #{labelCode, jdbcType=VARCHAR},#{cpn, jdbcType=VARCHAR},#{apn, jdbcType=VARCHAR},#{pn},#{dc, jdbcType=VARCHAR},#{Lot, jdbcType=VARCHAR},#{DoQty, jdbcType=NUMERIC}, #{labelType},#{printNum},0,#{noOfSets},#{setId},cast(sys_extract_utc(systimestamp) as DATE),#{isUpdatedLine})") //QC52910
			             	@SelectKey(statement = "select AOI_OWN.S_PRINT_LABEL.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
			             	int insertPrintLabelWebsocket(PrintLabel printLabel);

			                 @Select("select APPROVED_PART_TYPE_ID from LABEL_OWN.APPROVED_PART_TYPE where ACTIVE_FL ='N' " )
                             List<Integer>getActiveApprovedPartTypeId();
			                 @Select("select SHC_TYPE_ID from LABEL_OWN.SHC_TYPE where ACTIVE_FL ='N' " )
			                    List<Integer>getActiveCustomerSHCId();
			                 //QC44423  JobProcessAudit
	                         @Results(id = "getProcessAuditName", value = {
	                                 @Result(property = "processAuditTypeId", column = "PROCESS_AUDIT_TYPE_ID"),
	                                 @Result(property = "nameTx", column = "NAME_TX")})
	                                 @Select("select PROCESS_AUDIT_TYPE_ID,NAME_TX from LABEL_OWN.JOB_PROCESS_AUDIT_TYPE where ACTIVE_FL ='Y' " )
	                                 List<JobProcessAuditType>getFullProcessAuditList();
	                         
	                               @Results(id = "searchAudit", value = {
	                                 @Result(property = "processAuditId", column = "process_audit_id"),
	                                 @Result(property = "transactionDt", column = "trans_date"),
	                                 @Result(property = "transactionUser", column = "trans_user"),
	                                 @Result(property = "jobId", column = "job_id"),
	                                 @Result(property = "doNo", column = "delivery_no"),
	                                 @Result(property = "loadNo", column = "LOAD_ID"),
	                                 @Result(property = "nameTx", column = "process_audit_type"),
	                                 @Result(property = "notesTx", column = "notes_tx")})
	                                 @SelectProvider(type = UserSqlBuilder.class, method = "buildAuditSearch")
	                                 List<JobProcessAudit> getJobProcessAudittable(JobProcessAuditSearch jobProcessAuditSearch); 
	                               
	                               
	                               
	                               @Results(id = "getPrintLabelById", value = {
		   			             			@Result(property = "id", column = "ID", id = true),
		   			             			@Result(property = "printCustLabelId", column = "PRINTCUSTLABELID"),
		   			             			@Result(property = "DO", column = "DO"),
		   			             			@Result(property = "labelCode", column = "LABELCODE"),
		   			             			@Result(property = "labelFormat", column = "LABELFORMAT"),
		   			             			@Result(property = "cpn", column = "CPN"),
		   			             			@Result(property = "apn", column = "APN"),
		   			             			@Result(property = "pn", column = "PN"),
		   			             			@Result(property = "dc", column = "DC"),
		   			             			@Result(property = "lot", column = "LOT"),
		   			             			@Result(property = "DoQty", column = "DOQTY"),
		   			             			@Result(property = "labelType", column = "LABELTYPE"),
		   			             			@Result(property = "printNum", column = "PRINTNUM"),
		   			             			@Result(property = "labelPrintQty", column = "LABELPRINTQTY"),
		   			             			@Result(property = "noOfSets", column = "NOOFSETS"),
		   			             			@Result(property = "setId", column = "SETID"),
		   			             			@Result(property = "vendorLot", column = "VENDORLOT"),
		   			             			@Result(property = "attribute1", column = "ATTRIBUTE1"),
		   			             			@Result(property = "attribute2", column = "ATTRIBUTE2"),
		   			             			@Result(property = "attribute3", column = "ATTRIBUTE3"),
		   			             			@Result(property = "attribute4", column = "ATTRIBUTE4"),
		   			             			@Result(property = "attribute5", column = "ATTRIBUTE5"),
		   			             			@Result(property = "createdOn", column = "CREATEDON"),
		   			             			@Result(property = "isUpdatedLine", column = "ISUPDATEDLINE"),
		   			             			@Result(property = "validationResult", column = "VALIDATIONRESULT"),
		   			             			@Result(property = "failureReason", column = "FAILUREREASON")})
		                               @Select("select pl.ID,pl.PRINTCUSTLABELID,pl.DO,pl.LABELCODE,pl.LABELFORMAT,pl.CPN,pl.APN,pl.PN,pl.DC,pl.LOT,pl.DOQTY,pl.LABELTYPE,pl.PRINTNUM,"
		                               		+ "pl.LABELPRINTQTY,pl.NOOFSETS,pl.SETID,pl.VENDORLOT,pl.ATTRIBUTE1,pl.ATTRIBUTE2,pl.ATTRIBUTE3,pl.ATTRIBUTE4,pl.ATTRIBUTE5,"
		                               		+ "pl.CREATEDON,pl.ISUPDATEDLINE,pl.VALIDATIONRESULT,pl.FAILUREREASON from AOI_OWN.PRINT_LABEL pl where pl.id = #{aoiIid}")
		                               PrintLabel getAOIRecord(Integer aoiIid);
	                               	   
	                               	   @Results(id = "printerExport", value = {
		  	                                 @Result(property = "printerId", column = "labelPrinterId"),
		  	                                 @Result(property = "printerName", column = "printerNm"),
		  	                                 @Result(property = "networkName", column = "networkNm"),
		  	                                 @Result(property = "ipAddress", column = "networkIpAddr"),
		  	                                 @Result(property = "facility", column = "facility"),
		  	                                 @Result(property = "stationName", column = "stationName"),
		  	                                 @Result(property = "printerCategory", column = "printerCategory"),
		  	                                 @Result(property = "activeFlag", column = "activeFl"),
		  	                                 @Result(property = "notesText", column = "notesTx"),
		  	                                 @Result(property = "printerType", column = "printerType"),
		  	                                 @Result(property = "makeName", column = "makeName"),
		  	                                 @Result(property = "modelName", column = "modelName"),
		  	                                 @Result(property = "serialNumber", column = "serialNumber")})
	                               	   @SelectProvider(type = UserSqlBuilder.class, method = "buildPrinterDetailsExport")
		                               List<PrinterMaintainanceDetails> getPrinterMaintanaceDetails(PrinterMaintainanceSearch printerMaintainanceSearch);
	                               	   
	                               
	                               
	                            //QC44423 Veoneer Part
	                               
	                               @Select("SELECT SHC_ID"
	   	   		                        + " FROM LABEL_OWN.CUSTOMER_SHC" +  " WHERE SHC_CODE=#{shcId}") 
	   	   		                List<String> getCustomerSHCCode(String shcId);
	                               
	                               @Results(id = "getApprovedPartByPartNo", value = {
		   			             			@Result(property = "approvedPartId", column = "APPROVED_PART_ID", id = true),
		   			             			@Result(property = "partNumber", column = "PART_NUMBER"),		 	             			
		   			             			@Result(property = "partMfgId", column = "PART_MFG_ID"),
		   			             			@Result(property = "custPartNo", column = "CUST_PART_NO"),
		   			             			@Result(property = "supplierCode", column = "SUPPLIER_CODE")})   
	   	   		             @Select("SELECT APPROVED_PART_ID,PART_NUMBER,PART_MFG_ID,CUST_PART_NO,SUPPLIER_CODE"
	            						+ " FROM LABEL_OWN.APPROVED_PART" + " WHERE ACTIVE_FL = 'Y' AND PART_NUMBER=#{partNumber,jdbcType=VARCHAR} AND PART_MFG_ID=#{mfgCode,jdbcType=VARCHAR} AND CUST_PART_NO=#{customerPartNo,jdbcType=VARCHAR} AND SUPPLIER_CODE=#{supplierCode,jdbcType=VARCHAR}")
	                               ApprovedPart getVeoneerPartNumbers(String partNumber,String mfgCode, String customerPartNo,String supplierCode); //QC52909
	   	                               
	                          	 @Insert("insert into label_own.job_hist" +
	                       			  "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, "
	                       			  + "create_dt, create_user_id, completed_dt, completed_user_id,shc_cd,ship_from_company_cd,job_status_id,load_id,label_type) "
	                       			  + "select" +
	                       			 " job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, (cast(sys_extract_utc(systimestamp) as DATE) - create_dt)*24*60*60 AS DIFF,"
	                       			 + " create_dt, create_user_id,cast(sys_extract_utc(systimestamp) as DATE), #{userId,jdbcType=INTEGER}, shc_cd,#{site,jdbcType=VARCHAR},#{jobStatusId,jdbcType=INTEGER}, #{loadId,jdbcType=VARCHAR},label_type "
	                       			  +" from label_own.job where job_id = #{jobId,jdbcType=INTEGER}" )
	                       			  @SelectKey(statement="select max(job_id) from label_own.job_hist",
	                       			  keyProperty="id", before=true, resultType=int.class) int insertJobHistory(int jobId ,String loadId,int jobStatusId, int userId,String site);
	                          	 
	                          	 @Insert("insert into label_own.job_process_audit" +
		                       			  "(PROCESS_AUDIT_ID,job_id, PROCESS_AUDIT_TYPE_ID, TRANSACTION_USER_ID, TRANSACTION_DT, NOTES_TX, CREATE_DT, CREATE_USER_ID) "
		                       			  + "select" +
		                       			 "#{id},job_id,#{processAudit,jdbcType=INTEGER}, #{userId,jdbcType=INTEGER}, cast(sys_extract_utc(systimestamp) as DATE), #{notes,jdbcType=VARCHAR}, create_dt, create_user_id "
		                       			  +" from label_own.job_hist where job_id = #{jobId,jdbcType=INTEGER}" )
	                          	@SelectKey(statement = "select LABEL_OWN.PROCESS_AUDIT_ID.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
		                          	int insertJobProcessAudit(int jobId , int userId, int processAudit, String notes);
	                          	
//	                          	 QC44423 Veoneer part ends      
	                          	
	                          	//CR52095
	                          	 //QC56428 added AND LABELTYPE 
	                          	@Select("SELECT * FROM AOI_OWN.print_label WHERE DO=#{loadNo} AND LABELFORMAT =#{labelFormat} AND LABELTYPE = #{labelType}")
	                          	List<PrintLabel> getLoadnoLabelRecord(String loadNo,String labelFormat, Integer labelType);
	                          	@Select("SELECT * FROM AOI_OWN.print_label WHERE DO=#{loadNo}")
	                     		List<PrintLabel> getLoadnoLRecordTest(String loadNo);
	                          	
	                          //Job History Status
	                          	 @Results(id = "searchStatus", value = {
		                                 @Result(property = "jobId", column = "job_id"),
		                                 @Result(property = "loadNmbr", column = "load_id"),
		                                 @Result(property = "dlvryNo", column = "delivery_no"),
		                                 @Result(property = "dlvryLnNo", column = "delivery_line_no"),
		                                 @Result(property = "currentStatus", column = "name_tx"),
		                                 @Result(property = "createUserNm", column = "createuser_nm"),
		                                 @Result(property = "createDt", column = "statuscreate_dt"),
		                                 @Result(property = "completeUserNm", column = "completeuser_nm"),
		                                 @Result(property = "completeDt", column = "statuscompleted_dt")})
	                          	 		@SelectProvider(type = UserSqlBuilder.class, method = "buildStatusSearch")
		                                  List<JobHistoryStatus> getJobHistoryStatustable(JobHistoryStatusSearch jobHistoryStatusSearch);
	                          	 
	                          	 @Update("update label_own.JOB_HIST set job_status_id = #{statuschangeId} "
	        							 + "where job_id = #{jobId}") void updateCurrentStatus(JobHistoryStatus jobHistoryStatus);
	                          	 
	                          	 @Insert("insert into label_own.job_hist" +
	                       			  "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, "
	                       			  + "create_dt, create_user_id, completed_dt, completed_user_id,shc_cd,load_id,label_type) "
	                       			  + "select" +
	                       			 " job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, (cast(sys_extract_utc(systimestamp) as DATE) - create_dt)*24*60*60 AS DIFF,"
	                       			 + " create_dt, create_user_id,cast(sys_extract_utc(systimestamp) as DATE), #{userId,jdbcType=INTEGER}, shc_cd,case_identifier,label_type "
	                       			  +" from label_own.job where job_id = #{jobId,jdbcType=INTEGER}" )
	                       			  @SelectKey(statement="select max(job_id) from label_own.job_hist",
	                       			  keyProperty="id", before=true, resultType=int.class) int insertJobHistLm(int jobId, int createUserId, int userId); //Added new columns for QC44423
	                          	 
	                          	 @Insert("insert into label_own.job_hist" +
	                       			  "(job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, seconds_diff, "
	                       			  + "create_dt, create_user_id, completed_dt, completed_user_id,shc_cd,ship_from_company_cd,load_id,label_type,job_status_id) "
	                       			  + "select" +
	                       			 " job_id, delivery_no, delivery_line_no, bill_to_acct_no, ship_to_acct_no, sent_to_lsc_fl, sent_to_wms_fl, (cast(sys_extract_utc(systimestamp) as DATE) - create_dt)*24*60*60 AS DIFF,"
	                       			 + " create_dt, create_user_id,cast(sys_extract_utc(systimestamp) as DATE), #{userId,jdbcType=INTEGER}, shc_cd,#{site,jdbcType=VARCHAR},case_identifier,label_type,#{jobStatusId,jdbcType=INTEGER} "
	                       			  +" from label_own.job where job_id = #{jobId,jdbcType=INTEGER}" )
	                       			  @SelectKey(statement="select max(job_id) from label_own.job_hist",
	                       			  keyProperty="id", before=true, resultType=int.class) int insertCancelJobHist(int jobId, int userId,String site,int jobStatusId); //Added new columns for QC44423
	                          	//QC#44423 end
	                          	//QC53749 start
	                          	@Results(id = "getActiveApprovedParts", value = {
	    								@Result(property = "partNumber", column = "part_number"),
	    								@Result(property = "partMfgId", column = "part_mfg_id"),
	    								@Result(property = "custPartNo", column = "cust_part_no"),
	    								@Result(property = "supplierCode", column = "supplier_code"),
	    								@Result(property = "updateDt", column = "last_updated"),
	    								@Result(property = "updateUser.firstNm", column = "last_updated_by"),
	    								@Result(property = "approvedPartTypeId", column = "approved_part_type_id")})
	    					@Select("select ap.part_number, ap.part_mfg_id, ap.cust_part_no, ap.supplier_code\r\n" + 
	    							", to_char(ap.update_dt,'YYYY-MM-DD HH:MM:SS') as last_updated, u.first_nm||' '||u.last_nm as last_updated_by\r\n" + 
	    							"from label_own.approved_part ap, label_own.users u\r\n" + 
	    							"where ap.update_user_id = u.user_id\r\n" + 
	    							"and ap.active_fl = 'Y'\r\n" +
	    							"and ap.approved_part_type_id = #{approvedPartTypeId}\r\n" +
	    							"") List<ApprovedPart>
	                          	getActiveApprovedPartList(Integer approvedPartTypeId);
	                          //QC53749 end
	             
	 //QC51303 start
	@Results(id = "manualWHSLabelList", value = { @Result(property = "id", column = "label_id", id = true),
			@Result(property = "name", column = "label_nm") })
	@Select("SELECT DISTINCT l.LABEL_ID, l.LABEL_NM FROM LABEL_OWN.LABEL l INNER JOIN LABEL_OWN.LABEL_MAP lm ON l.LABEL_ID = lm.LABEL_ID WHERE l.LABEL_TYPE_ID =43 AND lm.LABEL_MAP_VALUE_TX =#{userWarehouseCd}")
	List<Label> getManualWHSLabelList(String userWarehouseCd);
	//QC51303 end
	//QC56428 start
	@Insert("insert into label_own.user_pack_type_printer_xref "
			+ "(pack_type_print_xref_id, user_id, packaging_type_id, label_printer_id, create_user_id, create_dt) "
			+ "values "
			+ "(#{packTypePrintXrefId}, #{userId}, #{labelPackagingTypeId}, #{labelPrinterId}, #{createUser.id}, "
			+ "cast(sys_extract_utc(systimestamp) as DATE))")
	@SelectKey(statement = "select label_own.pack_type_print_xref_id.nextval from dual", keyProperty = "packTypePrintXrefId", before = true, resultType = int.class)
	int insertUserPackTypePrinterXref(UserPackTypePrinterXref uptpx);

	@Update("update label_own.user_pack_type_printer_xref "
			+ "set label_printer_id = #{labelPrinterId}, "
			+ "update_user_id = #{updateUser.id}, update_dt = cast(sys_extract_utc(systimestamp) as DATE) "
			+ "where pack_type_print_xref_id = #{packTypePrintXrefId} ")
	void updateUserPackTypePrinterXref(UserPackTypePrinterXref uptpx);
	
	 @Results(id = "getUserPackTypePrinterXref", value = {
     			@Result(property = "packTypePrintXrefId", column = "pack_type_print_xref_id", id = true),
     			@Result(property = "userId", column = "user_id"),		 	             			
     			@Result(property = "labelPackagingTypeId", column = "packaging_type_id"),
     			@Result(property = "labelPrinterId", column = "label_printer_id")})   
	 @Select("SELECT pack_type_print_xref_id, user_id, packaging_type_id, label_printer_id " +
	            "FROM label_own.user_pack_type_printer_xref " +
	            "WHERE user_id = #{userId} AND packaging_type_id = #{packagingTypeId}")
    UserPackTypePrinterXref getUserPackTypePrinterXref(Integer userId, Integer packagingTypeId);
	 
	 @Results(id = "getUserPackTypePrinterXrefList", value = {
			 		@Result(property = "packTypePrintXrefId", column = "pack_type_print_xref_id", id = true),
			 			@Result(property = "userId", column = "user_id"),		 	             			
			 			@Result(property = "labelPackagingTypeId", column = "packaging_type_id"),
			 			@Result(property = "labelPrinterId", column = "label_printer_id")})   
			  @Select("SELECT pack_type_print_xref_id, user_id, packaging_type_id, label_printer_id " +
			            "FROM label_own.user_pack_type_printer_xref " +
			            "WHERE user_id = #{userId}")
			 List<UserPackTypePrinterXref> getUserPackTypePrinterXrefList(Integer userId);
	
@Select("SELECT LABEL_PRINTER_ID FROM LABEL_OWN.USER_PACK_TYPE_PRINTER_XREF uptpx WHERE USER_ID =#{userId} AND PACKAGING_TYPE_ID =#{packagingTypeId}")
Integer getLabelPrinterIdFromUserPackTypePrinterXrefTable(Integer userId, Integer packagingTypeId);
//QC56428 end
//QC60148 start
@Delete("DELETE FROM AOI_OWN.PRINT_LABEL WHERE DO =#{loadNumber}")
int deletePrintLabelByLoadNo(String loadNumber);

@Insert("insert into label_own.job_process_audit" +
			  "(PROCESS_AUDIT_ID,job_id, PROCESS_AUDIT_TYPE_ID, TRANSACTION_USER_ID, TRANSACTION_DT, NOTES_TX, CREATE_DT, CREATE_USER_ID) VALUES "+
			 " (#{id},#{jobId},#{processAudit,jdbcType=INTEGER}, #{userId,jdbcType=INTEGER}, cast(sys_extract_utc(systimestamp) as DATE), #{notes,jdbcType=VARCHAR}, cast(sys_extract_utc(systimestamp) as DATE), #{userId,jdbcType=INTEGER} )")
@SelectKey(statement = "select LABEL_OWN.PROCESS_AUDIT_ID.nextval from dual", keyProperty = "id", before = true, resultType = int.class)
	int insertJobProcessAuditTable(int jobId , int userId, int processAudit, String notes);
//QC60148 end
	 
//	 QC#60794
	 @Results(id = "printerTypeList", value = {
				@Result(property = "printerTypeId", column = "PRINTER_TYPE_ID"),
				@Result(property = "printertypeName", column = "PRINTER_TYPE_NM"),
				@Result(property = "labelFolderLocation", column = "LABEL_FOLDER_LOCATION"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT PT.PRINTER_TYPE_ID, PT.PRINTER_TYPE_NM, PT.LABEL_FOLDER_LOCATION, PT.ACTIVE_FL, PT.CREATE_USER_ID, "
			+ "PT.UPDATE_USER_ID, PT.CREATE_DT, PT.UPDATE_DT FROM LABEL_OWN.PRINTER_TYPE PT order by PRINTER_TYPE_NM")
	 		List<PrinterType> getPrinterTypeFields();
	 
	//QC#54847
	 @Results(id = "facilityList", value = {
				@Result(property = "facilityId", column = "FACILITY_ID"),
				@Result(property = "facilityName", column = "FACILITY_NM"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT f.FACILITY_ID , f.FACILITY_NM, f.ACTIVE_FL, f.CREATE_USER_ID, f.UPDATE_USER_ID, f.CREATE_DT, "
			+ "f.UPDATE_DT FROM LABEL_OWN.FACILITY f where f.ACTIVE_FL = 'Y' order by facility_nm")
	 		List<FacilityType> getFacilityFields();
	 
	//QC#54847
	 @Results(id = "stationList", value = {
				@Result(property = "stationId", column = "STATION_ID"),
				@Result(property = "stationName", column = "STATION_NM"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT fs.STATION_ID , fs.STATION_NM, fs.ACTIVE_FL, fs.CREATE_USER_ID, fs.UPDATE_USER_ID, "
			+ "fs.CREATE_DT, fs.UPDATE_DT FROM LABEL_OWN.FACILITY_STATION fs where fs.ACTIVE_FL = 'Y' order by STATION_NM")
	 		List<StationType> getStationFields();
	 
//QC#54847
	 @Results(id = "stationListByFacility", value = {
				@Result(property = "stationId", column = "STATION_ID"),
				@Result(property = "stationName", column = "STATION_NM"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT fs.STATION_ID , fs.STATION_NM, fs.ACTIVE_FL, fs.CREATE_USER_ID, "
			+ " fs.UPDATE_USER_ID, fs.CREATE_DT, fs.UPDATE_DT FROM LABEL_OWN.FACILITY_STATION fs "
			+ " where  FACILITY_ID = #{facilityId} AND fs.ACTIVE_FL = 'Y' order by STATION_NM ")
	 		List<StationType> getStationFieldsByFacility(Integer facilityId);
	 
	 
	//QC#54847
	 @Results(id = "printerCategoryList", value = {
				@Result(property = "printerCategoryId", column = "PRINTER_CATEGORY_ID"),
				@Result(property = "categoryName", column = "CATEGORY_NM"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT pc.PRINTER_CATEGORY_ID , pc.CATEGORY_NM, pc.ACTIVE_FL, pc.CREATE_USER_ID, pc.UPDATE_USER_ID, "
			+ "pc.CREATE_DT, pc.UPDATE_DT FROM LABEL_OWN.PRINTER_CATEGORY pc where pc.ACTIVE_FL = 'Y' order by CATEGORY_NM")
	 		List<PrinterCategoryType> getprinterCategoryFields();
	 
	//QC#54847
	 @Results(id = "facilityStnCategoryList", value = {
				@Result(property = "stationCategoryId", column = "STATION_CATEGORY_ID"),
				@Result(property = "stationCategoryName", column = "STATION_CATEGORY_NM"),
				@Result(property = "activeFlag", column = "ACTIVE_FL"),
				@Result(property = "createUser", column = "CREATE_USER_ID"),
				@Result(property = "createDt", column = "CREATE_DT"),
				@Result(property = "updateUser", column = "UPDATE_USER_ID"),
				@Result(property = "updateDt", column = "UPDATE_DT")})
	@Select("SELECT fsc.STATION_CATEGORY_ID , fsc.STATION_CATEGORY_NM, fsc.ACTIVE_FL, fsc.CREATE_USER_ID, "
			+ "fsc.UPDATE_USER_ID, fsc.CREATE_DT, fsc.UPDATE_DT FROM LABEL_OWN.FACILITY_STATION_CATEGORY fsc where fsc.ACTIVE_FL = 'Y' order by STATION_CATEGORY_NM")
	 		List<FacilityStationCategoryType> getFacilityStnCategoryFields();
	 
//	QC#60794 

	 @Select ("select pt.LABEL_FOLDER_LOCATION from LABEL_OWN.PRINTER_TYPE pt where pt.PRINTER_TYPE_ID = #{printerTypeId}")
	String getLabelPrinterLocation(Integer printerTypeId);
	 
	 //QC#54847
	  @Select("select pc.PRINTER_CATEGORY_ID as labelPrinterCategoryId, pc.CATEGORY_NM as categoryName, pc.active_fl as activeFl, pc.CREATE_DT, pc.CREATE_USER_ID, "
	  		+ " cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",pc.UPDATE_USER_ID,pc.UPDATE_DT,"
	  		+ " uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.PRINTER_CATEGORY pc "
	  		+ " left outer join LABEL_OWN.USERS cusr on pc.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on pc.UPDATE_USER_ID = uusr.USER_ID where pc.PRINTER_CATEGORY_ID = #{categoryId}"
	  ) LabelPrinterCategory getLabelPrinterbyCategoryId(Integer categoryId);
	  
	  //QC#54847
	  @Select("select f.facility_id as facilityId, f.FACILITY_NM as facilityName, f.active_fl as activeFl, f.CREATE_DT, f.CREATE_USER_ID, "
	  		+ " cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",f.UPDATE_USER_ID,f.UPDATE_DT,"
	  		+ " uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.FACILITY f "
	  		+ " left outer join LABEL_OWN.USERS cusr on f.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on f.UPDATE_USER_ID = uusr.USER_ID where f.FACILITY_ID = #{facilityId}"
	  ) LabelFacility getFacilityById(Integer facilityId);
	  
	//QC#54847
	  @Select("select fsc.Station_Category_id as stationCategoryId, fsc.Station_Category_NM as stationCategoryNm, fsc.active_fl as activeFl, fsc.CREATE_DT, fsc.CREATE_USER_ID, "
	  		+ " cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",fsc.UPDATE_USER_ID,fsc.UPDATE_DT,"
	  		+ " uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.FACILITY_STATION_CATEGORY fsc "
	  		+ " left outer join LABEL_OWN.USERS cusr on fsc.CREATE_USER_ID = cusr.USER_ID left outer join LABEL_OWN.USERS uusr on fsc.UPDATE_USER_ID = uusr.USER_ID where fsc.Station_Category_id = #{facilityStnCtgId}"
	  ) FacilityStationCategory getFacilityStationCategoryRecordById(Integer facilityStnCtgId);
	  
	//QC#54847
	  @Select("select fs.Station_id as stationId, fs.station_nm as stationName, fs.facility_Id as facilityId, f.facility_nm as facilityName, "
	  		+ " fs.station_category_id as stationCategoryId, fsc.station_category_nm as stationCategoryName, "
	  		+ " fs.active_fl as activeFl, fs.CREATE_DT, fs.CREATE_USER_ID, "
	  		+ " cusr.AVNET_GLOBAL_USER_ID as \"CREATE_USER_AVNETID\", cusr.FIRST_NM as \"CREATE_USER_FIRSTNAME\",cusr.LAST_NM as \"CREATE_USER_LASTNAME\",fs.UPDATE_USER_ID,fs.UPDATE_DT,"
	  		+ " uusr.AVNET_GLOBAL_USER_ID as \"UPDATE_USER_AVNETID\", uusr.FIRST_NM as \"UPDATE_USER_FIRSTNAME\",uusr.LAST_NM as \"UPDATE_USER_LASTNAME\" from LABEL_OWN.FACILITY_STATION fs "
	  		+ " left outer join LABEL_OWN.FACILITY f ON f.facility_id = fs.facility_Id "
	  		+ " left outer join LABEL_OWN.FACILITY_STATION_CATEGORY fsc ON fsc.station_category_id = fs.station_category_id "
	  		+ " left outer join LABEL_OWN.USERS cusr on fs.CREATE_USER_ID = cusr.USER_ID "
	  		+ " left outer join LABEL_OWN.USERS uusr on fs.UPDATE_USER_ID = uusr.USER_ID where fs.Station_id = #{stationId}"
	  ) FacilityStation getFacilityStationRecordById(Integer facilityStnId);
	  
	  @Select ("select count(*) from LABEL_OWN.LABEL_PRINTER lp where lp.printer_category_id = #{categoryId}")
	  Integer checkInLabelPrinter(Integer categoryId);
	  
	  @Select ("select count(*) from LABEL_OWN.LABEL_PRINTER lp  where lp.facility_id = #{facility}")
	  Integer checkInLabelPrinterFacility(Integer facility);
	  
	  @Select ("select count(*) from LABEL_OWN.LABEL_PRINTER lp  where lp.station_id = #{stationId}")
	  Integer checkInLabelPrinterStationId(Integer stationId);
	  
	  @Select ("select count(*) from LABEL_OWN.LABEL_PRINTER lp  where lp.station_category_id = #{stationCategoryId}")
	  Integer checkInLabelPrinterStationCtgId(Integer stationCategoryId);
	  
	  @Update("update label_own.PRINTER_CATEGORY pc " + "set pc.ACTIVE_FL = #{activeFl} "
				 + "where pc.printer_category_id = #{categoryId}") 
		 void updatePrinterCategoryActiveFlag(Integer categoryId, String activeFl);
		 
		 @Update("update label_own.facility f " + "set f.ACTIVE_FL = #{activeFl} "
				 + "where f.facility_id = #{facilityId}") 
		 void updateFacilityActiveFlag(Integer facilityId, String activeFl);
		 
		 @Update("update label_own.FACILITY_STATION fs " + "set fs.ACTIVE_FL = #{activeFl} "
				 + "where fs.station_id = #{stationId}") 
		 void updateStationActiveFlag(Integer stationId, String activeFl);
		 
		 @Update("update label_own.FACILITY_STATION_CATEGORY fsc " + "set fsc.ACTIVE_FL = #{activeFl} "
				 + "where fsc.station_category_id = #{stationCategoryId}") 
		 void updateStationCategoryActiveFlag(Integer stationCategoryId, String activeFl);

	  
}
