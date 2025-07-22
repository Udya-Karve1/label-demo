package com.label.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.label.domain.ApprovedPart;
import com.label.domain.ApprovedPartType;
import com.label.domain.CodeName;
import com.label.domain.CustomerSHC;
import com.label.domain.DateCodeStartDates;
import com.label.domain.EnvironmentProperty;
import com.label.domain.FacilityStation;
import com.label.domain.FacilityStationCategory;
import com.label.domain.JobAudit;
import com.label.domain.JobData;
import com.label.domain.JobHistoryStatus;
import com.label.domain.JobProcessAuditType;
import com.label.domain.JobStatusType;
import com.label.domain.Label;
import com.label.domain.LabelFacility;
import com.label.domain.LabelField;
import com.label.domain.LabelMap;
import com.label.domain.LabelPackagingType;
import com.label.domain.LabelPrinter;
import com.label.domain.LabelPrinterCategory;
import com.label.domain.LabelSerialNoAttrib;
import com.label.domain.LabelTypeField;
import com.label.domain.PrinterMaintainanceDetails;
import com.label.domain.ReportData;
import com.label.domain.SHCType;
import com.label.domain.TickerResponse;
import com.label.domain.User;
import com.label.domain.UserPackTypePrinterXref;
import com.label.domain.Warehouse;
import com.label.form.UpdateLabelSearch;
import com.label.form.UpdateUserSearch;
import com.label.form.UpdateWarehouseSearch;
import com.label.mapper.LabelDao;
import com.label.model.PackagingPrinterDTO;
import com.label.service.ServerEnvironmentUtil;
import com.label.springconfig.YAMLConfig;
import com.label.webservice.ECCShipLabelInstructionsVSClient;
import com.label.webservice.LdapPersonVSClient;
import com.label.webservice.TickerConfiguration;

import java.io.IOException;
import org.springframework.ui.ModelMap;
import com.label.domain.JobProcessAudit;
import com.label.form.JobHistoryStatusSearch;
import com.label.form.JobProcessAuditSearch;
import com.label.form.LabelReportSearchFilter;
import com.label.form.PrinterMaintainanceSearch;
import com.opencsv.CSVWriter;



@Controller
public class AdminController {

	private static final Log log = LogFactory.getLog(AdminController.class);

	@Autowired
	private YAMLConfig yamlConfig;

	@Autowired
	ECCShipLabelInstructionsVSClient client;

	@Autowired
	LdapPersonVSClient ldapClient;

	@Autowired
	LabelDao labelDao;

	@Autowired
	MessageSource messageSource;
	
	@Autowired
	TickerConfiguration tickerConfiguration;

	@RequestMapping(value = "/accessDenied")
	public ModelAndView accessDenied(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("accessDenied", params);
	}

	@RequestMapping(value = "/getDatatableLanguage")
	public String getDatatableLanguage() {
		// FYI: the json file needs to save with UTF-8 encoding or special characters
		// will not display correctly.
		User user = labelDao.getAuthenticatedlUser();
		return "datatable_lang/" + user.getLanguage().getCode() + ".json";
	}

	/**
	 * This is just a TEST method / controller to the admin/test.html page. I'm just
	 * using this to test things.
	 * 
	 * @param model
	 * @return
	 */
	@RequestMapping(value = "/admin/test")
	@PreAuthorize("hasAuthority('SYSCN')")
	public ModelAndView test(Model model) {

		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("yamlConfig", yamlConfig);
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("admin/test", params);

	}

	/**
	 * This is just a TEST2 method / controller to the admin/test.html page. I'm
	 * just using this to test things.
	 * 
	 * @param model
	 * @return
	 */
	@RequestMapping(value = "/admin/test2")
	@PreAuthorize("hasAuthority('SYSCN')")
	public ModelAndView test2(Model model) {

		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("yamlConfig", yamlConfig);
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("admin/test2", params);

	}

	@RequestMapping(value = "/admin/config")
	@PreAuthorize("hasAuthority('SYSCN')")
	public ModelAndView greeting(Model model) {
		// Just a quick test
		/*
		 * try { ZLOG301ECCTOWBSSHPINSTResponse resp = client.call("8004797152", "10");
		 * log.info("==== " + resp.getEOUTPUT().getSHP2CITY()); } catch (Exception e) {
		 * log.error(e); } try { log.info("==== principal " +
		 * SecurityContextHolder.getContext().getAuthentication().getPrincipal());
		 * log.info("==== name " +
		 * SecurityContextHolder.getContext().getAuthentication().getName());
		 * log.info("==== auths " +
		 * SecurityContextHolder.getContext().getAuthentication().getAuthorities()); }
		 * catch (Exception e) { log.error(e); } // Just a quick test try {
		 * getLdapPersonVS.wsdl.Results results = ldapClient.call("019569");
		 * log.info("==== LDAP First Name " + results.getFirstName().getValue()); }
		 * catch (Exception e) { log.error(e); }
		 */

		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("serverName", ServerEnvironmentUtil.getServerName());
		params.put("bartenderServer", labelDao.getEnvPropByName("bartenderServer"));
		params.put("bartenderServerPort", labelDao.getEnvPropByName("bartenderServerPort"));
		params.put("eccShipLabelInstructionsUrl", labelDao.getEnvPropByName("getECCShipLabelInstructions.url"));
		params.put("evolveFreightCarrierUrl", labelDao.getEnvPropByName("getEvolveFreightCarrier.url"));
		params.put("ldapPersonUrl", labelDao.getEnvPropByName("getLdapPerson.url"));
		//QC48843 start: added RP credentials to environment properties
		params.put("redprairie2012Url", labelDao.getEnvPropByName("redprairie2012Url"));
		params.put("redprairie2012User", labelDao.getEnvPropByName("redprairie2012User"));
		params.put("redprairie2012Password", labelDao.getEnvPropByName("redprairie2012Password"));
		params.put("redprairie2009EVUrl", labelDao.getEnvPropByName("redprairie2009EVUrl"));
		params.put("redprairie2009EVUser", labelDao.getEnvPropByName("redprairie2009EVUser"));
		params.put("redprairie2009EVPassword", labelDao.getEnvPropByName("redprairie2009EVPassword"));
		//QC48843 end
		params.put("yamlConfig", yamlConfig);
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("admin/config", params);
	}

	@RequestMapping(value = "/admin/userSettings")
	public ModelAndView userSettings(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		//QC51303 start
		Map<LabelPackagingType, LabelPrinter> map = new HashMap<>();
		List<LabelPackagingType> labelPackagingTypes = labelDao.getActiveLabelPackagingTypes();
		labelPackagingTypes.forEach(labelPackagingType -> {
			LabelPrinter labelPrinter = new LabelPrinter();
			Integer labelPrinterId = labelDao.getLabelPrinterIdFromUserPackTypePrinterXrefTable(user.getId(), labelPackagingType.getId());
			if(labelPrinterId == null) {
				labelPrinter = labelDao.getLabelPrinterbyId(0);
			}else {
				labelPrinter = labelDao.getLabelPrinterbyId(labelPrinterId);
			}
			map.put(labelPackagingType, labelPrinter);
		});
		//QC51303 end
		Map<String, Object> params = new HashMap<>();
		params.put("user", user);
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("languageList", labelDao.getLanguageList());
		params.put("warehouseList", labelDao.getWarehouseListByActiveFlag());// QC45708-ALPS - Add an Active_FL column
																				// to the warehouse table
		params.put("labelPrinterList", labelDao.getActiveLabelPrinter());
		params.put("packagingTypesList", labelPackagingTypes); //QC51303
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null) {
			params.put("infoMessage", messageSource.getMessage("set.warehouse.before.print", null, user.getLocale()));
		}
		params.put("dataMap", map);
		return new ModelAndView("admin/userSettings", params);
	}

	@RequestMapping(value = "/admin/userSettingsSave", method = RequestMethod.POST)
	public ModelAndView userSettingsSave(@ModelAttribute User formUser, @ModelAttribute PackagingPrinterDTO packagingPrinterDTO, @RequestParam(value = "useDefaultPrinterFl", required = false) String useDefaultPrinterFl) {
		//QC51303
		Integer printerId = null;
		UserPackTypePrinterXref uptpx = new UserPackTypePrinterXref();
		User user = labelDao.getAuthenticatedlUser();
		user.setWarehouse(formUser.getWarehouse());
		user.setLanguage(formUser.getLanguage());
		user.setThemeTx(formUser.getThemeTx());
		user.setLabelPrinter(formUser.getLabelPrinter());
		user.setUpdateUser(user);
		//QC51303 start
		user.setUseDefaultPrinterFl(useDefaultPrinterFl);
		if(useDefaultPrinterFl == null) {
			user.setUseDefaultPrinterFl("N");
			labelDao.updateUserSettings(user);
			for(int i = 0; i < packagingPrinterDTO.getPackagingTypes().size(); i++) {
				printerId = labelDao.getLabelPrinterIdFromUserPackTypePrinterXrefTable(user.getId(), packagingPrinterDTO.getPackagingTypes().get(i));
				if(printerId == null) {
					uptpx.setLabelPackagingTypeId(packagingPrinterDTO.getPackagingTypes().get(i));
					uptpx.setLabelPrinterId(packagingPrinterDTO.getPrinters().get(i));
					uptpx.setUserId(user.getId());
					uptpx.setCreateUser(user);
					labelDao.insertUserPackTypePrinterXref(uptpx);
				}else {
					uptpx = labelDao.getUserPackTypePrinterXref(user.getId(), packagingPrinterDTO.getPackagingTypes().get(i));
					uptpx.setLabelPrinterId(packagingPrinterDTO.getPrinters().get(i));
					uptpx.setUpdateUser(user);
					labelDao.updateUserPackTypePrinterXref(uptpx);
				}
			}
		}else {
			labelDao.updateUserSettings(user);
		}
		User user1 = labelDao.getAuthenticatedlUser();
		Map<LabelPackagingType, LabelPrinter> map = new HashMap<>();
		List<LabelPackagingType> labelPackagingTypes = labelDao.getActiveLabelPackagingTypes();
		labelPackagingTypes.forEach(labelPackagingType -> {
			LabelPrinter labelPrinter = new LabelPrinter();
			Integer labelPrinterId = labelDao.getLabelPrinterIdFromUserPackTypePrinterXrefTable(user1.getId(), labelPackagingType.getId());
			if(labelPrinterId == null) {
				labelPrinter = labelDao.getLabelPrinterbyId(0);
			}else {
				labelPrinter = labelDao.getLabelPrinterbyId(labelPrinterId);
			}
			map.put(labelPackagingType, labelPrinter);
		});
		//QC51303 end
		Map<String, Object> params = new HashMap<>();
		params.put("user", user1);
		params.put("themeTxPath", user1.getThemeTxPath());
		params.put("languageList", labelDao.getLanguageList());
		params.put("warehouseList", labelDao.getWarehouseListByActiveFlag());// QC45708-ALPS - Add an Active_FL column
																				// to the warehouse table
		params.put("labelPrinterList", labelDao.getLabelPrinterList());
		params.put("packagingTypesList", labelPackagingTypes); //QC51303
		params.put("dataMap", map); //QC51303
		params.put("successMessage", messageSource.getMessage("save.successful", null, user1.getLocale()));
		//QC51303 start
	    if (packagingPrinterDTO.getPackagingTypes() == null || packagingPrinterDTO.getPrinters() == null) {
	        throw new IllegalArgumentException("Required parameters are missing.");
	    }

	    if (packagingPrinterDTO.getPackagingTypes().size() != packagingPrinterDTO.getPrinters().size()) {
	        throw new IllegalArgumentException("Mismatch between number of packaging types and printers.");
	    } //QC51303 end

		return new ModelAndView("admin/userSettings", params);
	}

	@RequestMapping(value = "/admin/updateLabel")
	@PreAuthorize("hasAuthority('LM')") //QC44423
	public ModelAndView updateLabel(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("labelTypeList", labelDao.getLabelTypeList(user.getLanguage().getId()));
		params.put("labelMapTypeList", labelDao.getLabelMapTypeList(user.getLanguage().getId()));
		params.put("activePackagingTypeList", labelDao.getActiveLabelPackagingTypes());
		return new ModelAndView("admin/updateLabel", params);
	}

	@RequestMapping(value = "/admin/updateLabelSearch")
	@ResponseBody
	public Map<String, Object> updateLabelSearch(@ModelAttribute UpdateLabelSearch updateLabelSearch) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		updateLabelSearch.setLanguageId(user.getLanguage().getId());
		List<Label> labelList = labelDao.searchLabels(updateLabelSearch);
		for(Label label : labelList) {
			label.setLabelFieldList(labelDao.getLabelFieldListByLabelId(label.getId(), user.getLanguage().getId()));
		}
		map.put("labelList", labelList);

		successMessages.add("Got to controller " + labelList.size());

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/loadLabelTypeFields")
	@ResponseBody
	public Map<String, Object> loadLabelTypeFields(@RequestParam(name = "labelTypeId") Integer labelTypeId,
			Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		map.put("labelTypeFieldList", labelDao.getLabelTypeFieldList(labelTypeId, user.getLanguage().getId()));
		return map;
	}

	@RequestMapping(value = "/admin/getLabel")
	@ResponseBody
	public Map<String, Object> getLabel(@RequestParam(name = "labelId") Integer labelId, Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		Label label = labelDao.getLabel(labelId, user.getLanguage().getId());
		if (label != null) {
			map.put("label", label);
			map.put("labelTypeFieldList",
					labelDao.getLabelTypeFieldList(label.getLabelType().getId(), user.getLanguage().getId()));
			map.put("packagingTypes", labelDao.getActiveLabelPackagingTypes());
			map.put("labelMapList", labelDao.getLabelMapList(labelId, user.getLanguage().getId()));  //QC53326
		} else {
			List<String> errorMessages = new ArrayList<String>();
			errorMessages
					.add(messageSource.getMessage("error.label.not.found", new Object[] { labelId }, user.getLocale()));
			map.put("errorMessages", errorMessages);
		}
		return map;
	}

	@RequestMapping(value = "/admin/updateLabelSave")
	@ResponseBody
	public Map<String, Object> updateLabelSave(@ModelAttribute Label label, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		List<LabelField> labelFieldList = new ArrayList<LabelField>();
		label.setLabelFieldList(labelFieldList);
		List<LabelPackagingType> packagingTypeList = new ArrayList<LabelPackagingType>();
		String labelFieldListJSON = request.getParameter("labelFieldListJSON");
		String packagingTypeListJSON = request.getParameter("packagingTypeListJSON");
		if (StringUtils.isNotBlank(labelFieldListJSON)) {
			try {
				JSONArray labelFieldListArray = new JSONArray(labelFieldListJSON);
				for (int i = 0; i < labelFieldListArray.length(); i++) {
					JSONObject obj = labelFieldListArray.getJSONObject(i);
					LabelField labelField = new LabelField();

					labelField.setDataRequiredFl(obj.getString("dataRequiredFl"));
					labelField.setDisplayFieldHelpTx(obj.getString("displayFieldHelpTx"));
					/*
					 * for(LabelField labelFieldData : label.getLabelFieldList()) {
					 * System.out.println("LabelFieldData ---> " + label);
					 * labelField.setDisplayFieldHelpTx(labelFieldData.getDisplayFieldHelpTx()); }
					 */
					LabelTypeField labelTypeField = new LabelTypeField();
					labelField.setLabelTypeField(labelTypeField);
					labelTypeField.setId(obj.getInt("labelTypeField.id"));
					// if (StringUtils.isNumeric(obj.get("fieldMaximumOccurrenceQt").toString()))
					// labelField.setFieldMaximumOccurrenceQt(new
					// Integer(obj.getInt("fieldMaximumOccurrenceQt")));
					labelFieldList.add(labelField);
				}
			} catch (Exception e) {
				log.error("Problem parsing JSON string for label fields", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}
		}

		if (StringUtils.isNotBlank(packagingTypeListJSON)) {
			try {
				JSONArray packagingTypeListArray = new JSONArray(packagingTypeListJSON);
				for (int i = 0; i < packagingTypeListArray.length(); i++) {
					JSONObject obj = packagingTypeListArray.getJSONObject(i);
					LabelPackagingType labelPackagingType = new LabelPackagingType();
					labelPackagingType.setId(obj.getInt("id"));

					packagingTypeList.add(labelPackagingType);
				}
				label.setPackagingTypeList(packagingTypeList);
			} catch (Exception e) {
				log.error("Problem parsing JSON string for packagingType", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}
		} else {
			errorMessages.add(messageSource.getMessage("select.one.packaging.type", null, user.getLocale()));
		}

		if (errorMessages.isEmpty()) {
			if (label.getId() == null) {
				UpdateLabelSearch updateLabelSearch = new UpdateLabelSearch();
				updateLabelSearch.setSearchLabelTypeId(label.getLabelType().getId());
				updateLabelSearch.setSearchLabelName(label.getName());
				updateLabelSearch.setLanguageId(user.getLanguage().getId());
				List<Label> labelList = labelDao.searchLabels(updateLabelSearch);
				if (labelList != null && labelList.size() > 0) {
					errorMessages.add(messageSource.getMessage("error.label.already.exists",
							new Object[] { label.getName() }, user.getLocale()));
				} else {
					label.setCreateUser(user);

					labelDao.insertLabel(label);
					successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
				}
			} else {
				label.setUpdateUser(user);

				labelDao.updateLabel(label);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/getLabelMapList")
	@ResponseBody
	public Map<String, Object> getLabelMapList(@RequestParam(name = "labelId") Integer labelId, Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		map.put("labelMapList", labelDao.getLabelMapList(labelId, user.getLanguage().getId()));
		return map;
	}

	@RequestMapping(value = "/admin/insertLabelMap")
	@ResponseBody
	public Map<String, Object> insertLabelMap(@ModelAttribute LabelMap labelMap, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		Integer labelMapId = labelDao.getLabelMapId(labelMap.getLabel().getId(), labelMap.getLabelMapType().getId(),
				labelMap.getLabelMapValueTx());
		if (labelMapId != null) {
			errorMessages.add(messageSource.getMessage("error.label.map.already.exists", null, user.getLocale()));
		} else {
			labelMap.setCreateUser(user);
			labelDao.insertLabelMap(labelMap);
			map.put("labelMapList", labelDao.getLabelMapList(labelMap.getLabel().getId(), user.getLanguage().getId()));
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/deleteLabelMap")
	@ResponseBody
	public Map<String, Object> deleteLabelMap(@ModelAttribute LabelMap labelMap, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		labelDao.deleteLabelMap(labelMap.getId());
		map.put("labelMapList", labelDao.getLabelMapList(labelMap.getLabel().getId(), user.getLanguage().getId()));
		successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/updateUser")
	@PreAuthorize("hasAuthority('UM')") //QC44423
	public ModelAndView updateUser(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("userRoleList", labelDao.getUserRoleList(user.getLanguage().getId()));
		List<CodeName> operationList = labelDao.getOperationList(user.getLanguage().getId());
		JSONArray jsonArray = new JSONArray(operationList);
		params.put("operationListJSON", jsonArray.toString());
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("admin/updateUser", params);
	}

	@RequestMapping(value = "/admin/updateUserSearch")
	@ResponseBody
	public Map<String, Object> updateUserSearch(@ModelAttribute UpdateUserSearch updateUserSearch) {
		User user = labelDao.getAuthenticatedlUser();
		updateUserSearch.setLanguageId(user.getLanguage().getId());
		Map<String, Object> map = new HashMap<>();
		map.put("userList", labelDao.searchUsers(updateUserSearch));
		return map;
	}

	@RequestMapping(value = "/admin/getUser")
	@ResponseBody
	public Map<String, Object> getUser(@RequestParam(name = "avnetGlobalUserId") String avnetGlobalUserId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		map.put("user", labelDao.getUserByAvnetGlobalUserId(avnetGlobalUserId, user.getLanguage().getId()));
		return map;
	}

	@RequestMapping(value = "/admin/updateUserSave")
	@ResponseBody
	public Map<String, Object> updateUserSave(@ModelAttribute User saveUser, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		/* commented for QC44423
		 * List<CodeName> operationList = new ArrayList<CodeName>();
		 * saveUser.setOperationList(operationList); String userOperationIdListJSON =
		 * request.getParameter("userOperationIdListJSON"); if
		 * (StringUtils.isNotBlank(userOperationIdListJSON)) { try { JSONArray
		 * userOperationIdListArray = new JSONArray(userOperationIdListJSON); for (int i
		 * = 0; i < userOperationIdListArray.length(); i++) { CodeName operation = new
		 * CodeName(); operation.setId(userOperationIdListArray.getInt(i));
		 * operationList.add(operation); } } catch (Exception e) {
		 * log.error("Problem parsing JSON string for operation IDs", e);
		 * errorMessages.add(messageSource.getMessage("error.contact.support", null,
		 * user.getLocale())); errorMessages.add(e.toString()); } }
		 */

			User exisitngUser = labelDao.getUserByAvnetGlobalUserId(saveUser.getAvnetGlobalUserId(),
					user.getLanguage().getId());
			if (saveUser.getId() == null) {
				if (exisitngUser == null) {
					saveUser.setCreateUser(user);
					saveUser.setUpdateUser(user);
					saveUser.setLanguage(labelDao.getLanguageByCode(CodeName.LANGUAGE_ENGLISH_CD)); // Default the
																									// language to
																									// English and the
																									// user can change
																									// it on the user
																									// setting screen
					labelDao.insertUser(saveUser);
					successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
				} else {
					// QC 41648
					errorMessages.add(messageSource.getMessage("error.user.already.exists",
							new Object[] { saveUser.getAvnetGlobalUserId() }, user.getLocale()));
				}
			} else {
				saveUser.setUseDefaultPrinterFl(exisitngUser.getUseDefaultPrinterFl());
				saveUser.setUpdateUser(user);
				saveUser.setLanguage(exisitngUser.getLanguage()); // The user sets this value on the user setting screen
				if (exisitngUser.getWarehouse() == null) {
					saveUser.setWarehouse(new Warehouse());
				} else {
					saveUser.setWarehouse(exisitngUser.getWarehouse()); // The user sets this value on the user setting
																		// screen
				}
				labelDao.updateUser(saveUser);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/updateWarehouse")
	@PreAuthorize("hasAuthority('EDWAR')")
	@ResponseBody
	public ModelAndView updateWarehouse(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("wmsType", labelDao.getWMSTypeList());
		params.put("activePackagingTypeList", labelDao.getActiveLabelPackagingTypes());

		return new ModelAndView("admin/updateWarehouse", params);
	}

	@RequestMapping(value = "/admin/updatedWarehouse")
	@ResponseBody
	public Map<String, Object> updatedWarehouse(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("activePackagingTypeList", labelDao.getActiveLabelPackagingTypes());

		return params;
	}

	@RequestMapping(value = "/admin/updateWarehouseSearch")
	@ResponseBody
	public Map<String, Object> updateWarehouseSearch(@ModelAttribute UpdateWarehouseSearch updateWarehouseSearch) {
		Map<String, Object> map = new HashMap<>();
		map.put("warehouseList", labelDao.searchWarehouse(updateWarehouseSearch));
		return map;
	}

//	QC- 48067 start
	@RequestMapping(value = "/admin/deleteWarehouse")
	@ResponseBody
	public Map<String, Object> deleteWarehouse(@RequestParam(name = "id") Integer id) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		if (id == null) {
			errorMessages.add("Warehouse Id cannot be null");

		} else {
			Integer usersCount = labelDao.getUsersCountByWarehouseId(id);
			if (usersCount != null && usersCount > 0) {
				errorMessages
						.add("Warehouse can’t be deleted as there are valid user(s) associated with this Warehouse");
			} else {
				labelDao.deleteWarehouse(id);
				successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
			}

		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}// QC- 48067 end

	@RequestMapping(value = "/admin/getWarehouse")
	@ResponseBody
	public Map<String, Object> getWarehouse(@RequestParam(name = "warehouseCd") String warehouseCd) {
		Map<String, Object> map = new HashMap<>();
		List<Warehouse> warehouseList = new ArrayList<>();
		warehouseList.add(labelDao.getWarehouseByCode(warehouseCd));
		map.put("warehouse", labelDao.getWarehouseByCode(warehouseCd));
		for (Warehouse data : warehouseList) {

			map.put("packagingTypes", labelDao.getavgXCostByWarehouseId(data.getId()));
		}

		/* map.put("wmsType", labelDao.getWMSTypeListByCode(warehouseCd)); */

		return map;
	}

	@RequestMapping(value = "/admin/updateWarehouseSave")
	@ResponseBody
	public Map<String, Object> updateWarehouseSave(@ModelAttribute Warehouse warehouse, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		System.out.println("---fast values -- " + warehouse);
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		List<Double> avgCost = new ArrayList<Double>();
		String fieldListJSON = request.getParameter("fieldListJSON");
		// warehouse.setPackagingTypeList(labelDao.getPackagingTypesbyWarehouseId(warehouse));
		if (warehouse.getId() == null) {
			Warehouse exisitngWarehouse = labelDao.getWarehouseByCode(warehouse.getCode());
			if (exisitngWarehouse == null) {

				warehouse.setCreateUser(user);
				warehouse.setUpdateUser(user);
				labelDao.insertWarehouse(warehouse);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
				if (StringUtils.isNotBlank(fieldListJSON)) {
					try {
						JSONArray fieldListArray = new JSONArray(fieldListJSON);

						for (int i = 0; i < fieldListArray.length(); i++) {
							JSONObject obj = fieldListArray.getJSONObject(i);
							LabelPackagingType labelPackagingType = new LabelPackagingType();
							labelPackagingType.setId(obj.getInt("LabelPackagingType.id"));
							warehouse.setAverageLabelRate(obj.getDouble("averageCost"));
							warehouse.setPackagingType(labelPackagingType);

							if (warehouse.getPackagingType() != null) {
								warehouse.getPackagingType().setCreateUser(warehouse.getCreateUser());
								labelDao.insertAvgCostXref(warehouse.getId(), warehouse.getPackagingType().getId(),
										warehouse.getAverageLabelRate(), warehouse.getCreateUser().getId());
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			} else {

				errorMessages.add(messageSource.getMessage("error.warehouse.already.exists",
						new Object[] { warehouse.getCode() }, user.getLocale()));
			}

		} else {
			warehouse.setUpdateUser(user);
			warehouse.setCreateUser(user);
			labelDao.updateWarehouse(warehouse);

			if (StringUtils.isNotBlank(fieldListJSON)) {
				try {
					JSONArray fieldListArray = new JSONArray(fieldListJSON);

					for (int i = 0; i < fieldListArray.length(); i++) {
						JSONObject obj = fieldListArray.getJSONObject(i);
						LabelPackagingType labelPackagingType = new LabelPackagingType();
						labelPackagingType.setId(obj.getInt("LabelPackagingType.id"));
						warehouse.setAverageLabelRate(obj.getDouble("averageCost"));
						warehouse.setPackagingType(labelPackagingType);

						// System.out.println("- - - id - - - "+fieldListArray.length()+
						// warehouse.getId() + " " +warehouse.getPackagingType().getId()+"
						// "+warehouse.getAverageLabelRate()+" "+warehouse.getCreateUser().getId());

						if (warehouse.getPackagingType() != null) {
							warehouse.getPackagingType().setCreateUser(warehouse.getCreateUser());
							labelDao.insertAvgCostXref(warehouse.getId(), warehouse.getPackagingType().getId(),
									warehouse.getAverageLabelRate(), warehouse.getCreateUser().getId());
						}
					}
				} catch (Exception e) {
					e.printStackTrace();

				}
			}
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;

	}

	@RequestMapping(value = "/admin/getPackagingTypes")
	@PreAuthorize("hasAuthority('PTM')") //QC44423
	public ModelAndView getPackagingTypes(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("packagingTypes", labelDao.getLabelPackagingTypes());
		return new ModelAndView("admin/packagingmaintanace", params);
	}

	@RequestMapping(value = "/admin/getUpdatedPackagingTypes")
	@ResponseBody
	public Map<String, Object> getUpdatedPackagingTypes() {
		// User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<String, Object>();

		params.put("packagingTypes", labelDao.getLabelPackagingTypes());
		return params;
	}

	@RequestMapping(value = "/admin/savePackagingTypes")
	@ResponseBody
	public Map<String, Object> savePackagingTypes(@ModelAttribute LabelPackagingType labelPackagingType,
			HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		if (labelPackagingType.getPackagingTypeName() == null) {
			errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
		}

		if (labelPackagingType.getId() == null) {

			labelPackagingType.setCreateUser(user);
			labelPackagingType.setUpdateUser(user);
			labelDao.insertLabelPackagingType(labelPackagingType);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));

		} else {

			labelPackagingType.setUpdateUser(user);
			labelDao.updateLabelPackagingType(labelPackagingType);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/getPackagingTypeById")
	@ResponseBody
	public Map<String, Object> getPackagingTypeById(@RequestParam(name = "packagingTypeId") Integer packagingTypeId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		map.put("packagingType", labelDao.getLabelPackagingTypeById(packagingTypeId));
		return map;
	}

	@RequestMapping(value = "/admin/deletePackagingType")
	@ResponseBody
	public Map<String, Object> deletePackagingType(@RequestParam(name = "packagingTypeId") Integer packagingTypeId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		if (packagingTypeId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
			List<Label> associatedLabels = labelDao.getLabelByPackagingType(packagingTypeId);
			if (associatedLabels != null && associatedLabels.size() > 0) {
				errorMessages.add(
						"There are associated labels to the packaging type. Please remove the assocations to delete the packaging Type");

			} else {
				labelDao.deleteLabelPackagingType(packagingTypeId);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/getActivePackagingTypes")
	@ResponseBody
	public Map<String, Object> getActivePackagingTypes() {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		map.put("packagingTypes", labelDao.getActiveLabelPackagingTypes());
		return map;
	}

	@RequestMapping(value = "/admin/getlabelPrinter")
	@PreAuthorize("hasAuthority('PM')") //QC44423
	public ModelAndView getLabelPrinter(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());

		params.put("labelPrinters", labelDao.getLabelPrinterList());

		return new ModelAndView("admin/printerManagement", params);
	}

//	QC- 48067 start
	@RequestMapping(value = "/admin/getUpdatedWarehouses")
	@ResponseBody
	public Map<String, Object> getUpdatedWarehouse() {
		// User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<String, Object>();

		params.put("warehouse", labelDao.getWarehouseList());
		return params;
	}

//	QC- 48067 end
	@RequestMapping(value = "/admin/getUpdatedLabelPrinter")
	@ResponseBody
	public Map<String, Object> getUpdatedLabelPrinter() {
		// User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<String, Object>();

		params.put("labelPrinters", labelDao.getLabelPrinterList());
		return params;
	}

	@RequestMapping(value = "/admin/saveLabelPrinter")
	@ResponseBody
	public Map<String, Object> saveLabelPrinter(@ModelAttribute LabelPrinter labelPrinter, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		if (labelPrinter.getPrinterNm() == null) {
			errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
		}

		if (labelPrinter.getLabelPrinterId() == null) {
			labelPrinter.setCreateUser(user);
			labelPrinter.setUpdateUser(user);
			labelDao.insertLabelPrinter(labelPrinter);

			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		} else {

			labelPrinter.setUpdateUser(user);
			if(labelPrinter.getFacilityId() == null || labelPrinter.getPrinterCategoryId() == null || 
					labelPrinter.getStationId() == null || labelPrinter.getPrinterTypeId() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.mandatory.name", new Object[] {}, user.getLocale()));
			}else {
				labelDao.updateLabelPrinter(labelPrinter);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
			
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/getPrinterById")
	@ResponseBody
	public Map<String, Object> getPrinterById(@RequestParam(name = "labelPrinterId") Integer labelPrinterId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("labelPrinters", labelDao.getLabelPrinterbyId(labelPrinterId));

		return map;
	}
	
	//QC#54847
	@RequestMapping(value = "/admin/getPrinterCategoryById")
	@ResponseBody
	public Map<String, Object> getPrinterCategoryById(@RequestParam(name = "categoryId") Integer categoryId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("printerCategory", labelDao.getLabelPrinterCategoryById(categoryId));

		return map;
	}
	
	@RequestMapping(value = "/admin/getFacilityById")
	@ResponseBody
	public Map<String, Object> getFacilityById(@RequestParam(name = "facilityId") Integer facilityId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("labelFacility", labelDao.getFacilityById(facilityId));

		return map;
	}
	
	@RequestMapping(value = "/admin/getFacilityStationCtgById")
	@ResponseBody
	public Map<String, Object> getFacilityStationCategoryById(@RequestParam(name = "stationCategoryId") Integer facilityStnCtgId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("facilityStationCategory", labelDao.getFacilityStationCategoryRecordById(facilityStnCtgId));

		return map;
	}
	
	@RequestMapping(value = "/admin/getFacilityStationById")
	@ResponseBody
	public Map<String, Object> getFacilityStationById(@RequestParam(name = "stationId") Integer facilityStnId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("facilityStation", labelDao.getFacilityStationRecordById(facilityStnId));

		return map;
	}
	
	@RequestMapping(value = "/admin/getStationTypeByFacility")
	@ResponseBody
	public Map<String, Object> getStationListByFacility(@RequestParam(name = "facilityId") Integer facilityId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		map.put("facilityStations", labelDao.getStationListByFacility(facilityId));

		return map;
	}


	@RequestMapping(value = "/admin/deleteLabelPrinter")
	@ResponseBody
	public Map<String, Object> deleteLabelPrinter(@RequestParam(name = "labelPrinterId") Integer labelPrinterId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();		
		if (labelPrinterId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
//			QC#60794
			int count = labelDao.checkLabelPrinterHistory(labelPrinterId);
			if (count > 0) {
				errorMessages.add("There are records linked to this entry. Unable to delete");
				labelDao.updateLabelPrinterActiveFlag(labelPrinterId, "N");
			}
//			QC#60794
			else {
			labelDao.deleteLabelPrinter(labelPrinterId);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}
	//QC#54847
	@RequestMapping(value = "/admin/deletePrinterCategory")
	@ResponseBody
	public Map<String, Object> deletePrinterCategory(@RequestParam(name = "labelPrinterCategoryId") Integer categoryId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();		
		if (categoryId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
			int count = labelDao.checkLabelPrinter(categoryId);
			if (count > 0) {
				errorMessages.add("There are records linked to this entry. Unable to delete");
				labelDao.updatePrinterCategoryActiveFlag(categoryId, "N");
			}
			else { 
			labelDao.deletePrinterCategory(categoryId);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}
	
	//QC#54847
	@RequestMapping(value = "/admin/deleteFacilityStationCategory")
	@ResponseBody
	public Map<String, Object> deleteFacilityStnCategory(@RequestParam(name = "stationCategoryId") Integer stationCategoryId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();		
		if (stationCategoryId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
			int count = labelDao.checkLabelPrinterStationCategory(stationCategoryId);
				if (count > 0) {
					errorMessages.add("There are records linked to this entry. Unable to delete");
					labelDao.updateStationCategoryActiveFlag(stationCategoryId, "N");
				}
				else { 
			labelDao.deleteFacilityStationCtgRecord(stationCategoryId);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}
	
	//QC#54847
	@RequestMapping(value = "/admin/deleteFacilityStation")
	@ResponseBody
	public Map<String, Object> deleteFacilityStation(@RequestParam(name = "stationId") Integer stationId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();		
		if (stationId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
			int count = labelDao.checkLabelPrinterStationColumn(stationId);
				if (count > 0) {
					errorMessages.add("There are records linked to this entry. Unable to delete");
					labelDao.updateStationActiveFlag(stationId, "N");
				}
				else { 
					labelDao.deleteFacilityStationRecord(stationId);
					successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}
	
	@RequestMapping(value = "/admin/deleteFacility")
	@ResponseBody
	public Map<String, Object> deleteFacilityRecord(@RequestParam(name = "facilityId") Integer facilityId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();		
		if (facilityId == null) {
			errorMessages.add("Packaging Id cannot be null");

		} else {
			
			int count = labelDao.checkLabelPrinterFacilityColumn(facilityId);
			if (count > 0) {
				errorMessages.add("There are records linked to this entry. Unable to delete");
				labelDao.updateFacilityActiveFlag(facilityId, "N");
			}
			else { 
			labelDao.deleteFacilityRecordById(facilityId);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	/*
	 * @RequestMapping(value = "/admin/getLabelType") public ModelAndView
	 * getLabelTModel model) { User user = labelDao.getAuthenticatedlUser();
	 * Map<String, Object> params = new HashMap<>(); params.put("themeTxPath",
	 * user.getThemeTxPath()); System.out.println("before getting printers");
	 * params.put("labelPrinters", labelDao.getLabelPrinterList());
	 * System.out.println("before rendering"+params); return new
	 * ModelAndView("admin/labelFieldMaintenance", params); }
	 */
	/* Controller methods for Label field type */
	@RequestMapping(value = "/admin/getlabeltypefield")
	@PreAuthorize("hasAuthority('LFM')") //QC44423
	public ModelAndView getLabelFieldType(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("labelTypes", labelDao.getLabelTypeList(user.getLanguage().getId()));
		return new ModelAndView("admin/labelFieldMaintenance", params);
	}

	@RequestMapping(value = "/admin/getlabeltypefields")
	@ResponseBody
	public Map<String, Object> getLabelTypeFields() {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<String, Object>();

		params.put("labelTypeFields", labelDao.getLabelTypeFields(user.getLanguage().getId()));

		return params;
	}

	@RequestMapping(value = "/admin/saveLabelTypeField")
	@ResponseBody
	public Map<String, Object> saveLabelTypeField(@RequestBody LabelTypeField labelTypeField,
			HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		if (labelTypeField.getDisplayFieldNm() == null) {
			errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
		}
		if (labelTypeField.getId() == null) {
			labelTypeField.setCreateUser(user);
			labelTypeField.setUpdateUser(user);
			labelDao.insertLabelTypeField(labelTypeField);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		} else {
			labelTypeField.setUpdateUser(user);
			labelDao.updateLabelTypeField(labelTypeField);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/getLabelTypeFieldById")
	@ResponseBody
	public Map<String, Object> getLabelTypeFieldById(@RequestParam(name = "labelTypeFieldId") Integer labelTypeId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		map.put("labelTypeField", labelDao.getLabelTypeFieldById(user.getLanguage().getId(), labelTypeId));
		return map;
	}

	@RequestMapping(value = "/admin/deleteLabelTypeField")
	@ResponseBody
	public Map<String, Object> deleteLabelTypeField(@RequestParam(name = "labelTypeFieldId") Integer labelTypeFieldId) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();

		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();

		if (labelTypeFieldId == null) {
			errorMessages.add("labelTypeField Id cannot be null");

		} else {
			List<Label> associatedLabels = labelDao.getLabelByLabelTypeField(labelTypeFieldId);
			if (associatedLabels != null && associatedLabels.size() > 0) {
				errorMessages.add(
						"There are associated labels to the label type field. Please remove the assocations to delete the label type field");

			} else {
				labelDao.deleteLabelTypeField(labelTypeFieldId);
				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/updateJob")
	@PreAuthorize("hasAuthority('JOBMT')")
	@ResponseBody
	public ModelAndView updateJob(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("admin/updateJob", params);
	}

	@RequestMapping(value = "/admin/getopenJobs")
	@ResponseBody
	public Map<String, Object> getOpenJobsData(HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<JobData> jobDataList = labelDao.getOpenJobsData();
		if (null != jobDataList && jobDataList.size() > 0) {
			params.put("jobDataList", jobDataList);
		} else {
			errorMessages.add("No Open Jobs found!!");
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	}

	@RequestMapping(value = "/admin/getJobsOverXMin")
	@ResponseBody
	public Map<String, Object> getJobsOverXMin(@RequestParam(name = "xMin") Integer xMin,
			HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<JobData> jobDataList = labelDao.getJobsOverXMin(xMin);
		if (null != jobDataList && jobDataList.size() > 0) {
			params.put("jobDataList", jobDataList);
		} else {
			errorMessages.add("No Jobs found over " + xMin + " minutes!!");
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	}

	@RequestMapping(value = "/admin/saveUpdateJob")
	@ResponseBody
	public Map<String, Object> saveUpdateJob(@ModelAttribute JobAudit jobAudit, HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> successMessages = new ArrayList<String>();
		List<String> errorMessages = new ArrayList<String>();

		User user = labelDao.getAuthenticatedlUser();
		JobData jobData = labelDao.getJobDataByJobId(jobAudit.getJobId());
		jobAudit.setCreateUser(user);
		jobAudit.setJobCreatedByUserId(jobData.getCreateUser().getId());
		try {
			labelDao.updateJobHistCompDateSecDiff(jobAudit.getNewCompDt(), jobAudit.getJobId());
			labelDao.insertJobAudit(jobAudit);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		} catch (Exception e) {
			log.error(
					"Problem while updating completion time. Error on: AdminController.java file, Method: saveUpdateJob ",
					e);
			errorMessages.add(e.toString());
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			params.put("successMessages", successMessages);
		return params;
	}

	// QC47469
	@RequestMapping(value = "/admin/showEnvProperty")
	public ModelAndView showEnvProperty(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());

		// params.put("labelPrinters", labelDao.getLabelPrinterList());

		return new ModelAndView("admin/environmentProperty", params);
	}

	@RequestMapping(value = "/admin/getEnvProperty")
	@ResponseBody
	public Map<String, Object> getEnvProperty() {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("envpropertyrecord", labelDao.getEnvProperty());
		return params;
	}

	@RequestMapping(value = "/admin/updateEnvProperty")
	@ResponseBody
	public Map<String, Object> updateEnvProperty(HttpServletRequest request, HttpServletResponse response) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		String message = "";
		String errormessage = "";
		try {
			String id = request.getParameter("id");
			String tier = request.getParameter("tier");
			String name = request.getParameter("name");
			String value = request.getParameter("value");
			String comments = request.getParameter("comments");
			EnvironmentProperty environmentProperty = new EnvironmentProperty();
			environmentProperty.setId(Integer.parseInt(id));
			environmentProperty.setTier(tier);
			environmentProperty.setName(name);
			environmentProperty.setValue(value);
			environmentProperty.setComments(comments);
			environmentProperty.setUpdateUser(user);
			labelDao.updateEnvProperty(environmentProperty);
			message = "Record updated successfully";
			map.put("message", message);
		} catch (Exception e) {
			System.err.println("Error while updating ENVIRONMENT_PROPERTY table. Error: " + e.getMessage());
			errormessage = "Error while updating ENVIRONMENT_PROPERTY table.";
			map.put("errormessage", errormessage);
		}
		return map;
	}

	@RequestMapping(value = "/admin/insertEnvProperty")
	@ResponseBody
	public Map<String, Object> insertEnvProperty(HttpServletRequest request, HttpServletResponse response) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		EnvironmentProperty environmentProperty = null;
		String message = "";
		String errormessage = "";
		String[] tiers = new String[] { "local", "test", "stage", "dev", "prod" };
		try {
			String tier = request.getParameter("tier");
			String name = request.getParameter("name");
			String value = request.getParameter("value");
			String comments = request.getParameter("comments");
			if (tier.equals("All")) {
				String failedTiers = "";
				for (String envtier : tiers) {
					EnvironmentProperty property = labelDao.getEnvPropByTierAndName(envtier, name);
					if (property == null) {
						environmentProperty = new EnvironmentProperty();
						environmentProperty.setTier(envtier);
						environmentProperty.setName(name);
						environmentProperty.setValue(value);
						environmentProperty.setComments(comments);
						environmentProperty.setCreateUser(user);
						environmentProperty.setUpdateUser(user);
						labelDao.insertEnvProperty(environmentProperty);
					} else {
						if (StringUtils.isBlank(failedTiers)) {
							failedTiers = envtier;
						} else {
							failedTiers += "," + envtier;
						}
					}
				}
				if (StringUtils.isNotBlank(failedTiers)) {
					errormessage = "For tiers: \"" + failedTiers
							+ "\" Name and Tier combo already exists in the Environment Property table";
				} else {
					message = "Record added successfully";
				}

			} else {
				EnvironmentProperty property = labelDao.getEnvPropByTierAndName(tier, name);
				if (property == null) {
					environmentProperty = new EnvironmentProperty();
					environmentProperty.setTier(tier);
					environmentProperty.setName(name);
					environmentProperty.setValue(value);
					environmentProperty.setComments(comments);
					environmentProperty.setCreateUser(user);
					environmentProperty.setUpdateUser(user);
					labelDao.insertEnvProperty(environmentProperty);
					message = "Record added successfully";
				} else {
					errormessage = "Name and Tier combo already exists in the Environment Property table";
				}

			}

			map.put("message", message);
			map.put("errormessage", errormessage);
		} catch (Exception e) {
			System.err.println("Error while inserting to ENVIRONMENT_PROPERTY table. Error: " + e.getMessage());
			errormessage = "Error occured. Please contact support.";
			map.put("errormessage", errormessage);
		}
		return map;
	}

	// QC#49325 Added to fetch all warehouses
	@RequestMapping(value = "/admin/getAllWarehouses")
	@ResponseBody
	public Map<String, Object> getAllWarehouses() {
		Map<String, Object> params = new HashMap<String, Object>();
		List<Warehouse> warehouseList = labelDao.getWarehouseList();
		if (null != warehouseList && warehouseList.size() > 0) {
			params.put("warehouseList", warehouseList);
		}
		return params;
	}

	@RequestMapping(value = "/admin/getWHSLabelId")
	@ResponseBody
	public Map<String, Object> getWHSLabelId(HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		User user = labelDao.getAuthenticatedlUser();
		Integer staticWHSLabelId = labelDao.getWHSLabelId(request.getParameter("labelName"));
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		if (null != staticWHSLabelId) {
			map.put("staticWHSLabelId", staticWHSLabelId);
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		} else {
			errorMessages.add(messageSource.getMessage("error.label.id.notfound", null, user.getLocale()));
		}
		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	//QC49345 start
		@RequestMapping(value = "/admin/getDateCodeStartDates")
		@PreAuthorize("hasAuthority('DCSD')")
		public ModelAndView getDateCodeStartDates(Model model) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<>();
			params.put("themeTxPath", user.getThemeTxPath());

			params.put("startDates", labelDao.getDateCodeStartDatesList());

			return new ModelAndView("admin/dateCodeStartDates", params);
		}
		
		@RequestMapping(value = "/admin/getUpdatedDateCodeStartDates")
		@ResponseBody
		public Map<String, Object> getUpdatedDateCodeStartDates() {
			// User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("startDates", labelDao.getDateCodeStartDatesList());
			return params;
		}
		
		@RequestMapping(value = "/admin/saveDateCodeStartDate")
		@ResponseBody
		public Map<String,Object> saveDateCodeStartDate(@ModelAttribute DateCodeStartDates startDates,  HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			
			String errorMessages="";
			String successMessages="";
			
			try {
				if(startDates.getId() == null) {
					labelDao.insertDateCodeStartDate(startDates);
					
					successMessages = messageSource.getMessage("save.successful", null, user.getLocale());
				} else {
					
					labelDao.updateDateCodeStartDate(startDates);
					
					successMessages = messageSource.getMessage("update.successful", null, user.getLocale());
				}
			} catch(DataIntegrityViolationException e) {
				log.error("Start Date Already Exists",e);
				errorMessages = messageSource.getMessage("start.date.already.exists", null, user.getLocale());
			} 
			catch (Exception e) {
				log.error("Problem in saving Date Code start Date", e);
				errorMessages = messageSource.getMessage("error.contact.support", null, user.getLocale());
			}
			if (StringUtils.isNotBlank(errorMessages)) map.put("errorMessages", errorMessages);
			if (StringUtils.isNotBlank(successMessages)) map.put("successMessages", successMessages);
			return map;
		}
		@RequestMapping(value = "/admin/getDateCodeStartDateById")
		@ResponseBody
		public Map<String, Object> getDateCodeStartDateById(@RequestParam(name = "id") Integer id) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			String errorMessages="";
			try {
				map.put("startDate", labelDao.getDateCodeStartDateById(id));
			} catch (Exception e) {
				log.error("Problem in getting Date Code start Date", e);
				errorMessages = messageSource.getMessage("error.contact.support", null, user.getLocale());
			}
			if (StringUtils.isNotBlank(errorMessages))
				map.put("errorMessages", errorMessages);

			return map;
		}
		@RequestMapping(value = "/admin/deleteDateCodeStartDate")
		@ResponseBody
		public Map<String, Object> deleteDateCodeStartDate(@RequestParam(name = "id") Integer id) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();

			String errorMessages="";
			String successMessages="";
			try {
				if (id == null) {
					errorMessages="Start Date Id cannot be null";

				} else {
					labelDao.deleteDateCodeStartDate(id);
					successMessages = messageSource.getMessage("delete.successful", null, user.getLocale());
				}
			} catch (Exception e) {
				log.error("Problem in deleting Date Code Start Date", e);
				errorMessages = messageSource.getMessage("error.contact.support", null, user.getLocale());
			}

			if (StringUtils.isNotBlank(errorMessages)) map.put("errorMessages", errorMessages);
			if (StringUtils.isNotBlank(successMessages)) map.put("successMessages", successMessages);
			return map;
		}
//			QC49345 end 
//QC#49333 start
		@RequestMapping(value = "/admin/getLabelSerialNoAttrib")
		@ResponseBody
		public Map<String, Object> getLabelSerialNoAttrib(@RequestParam(name = "labelId") Integer labelId) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			String errorMessages="";
			try {
				LabelSerialNoAttrib serialNoAttrib = labelDao.getLabelSerialNoAttrib(labelId);
				map.put("labelSerialNoAttrib", serialNoAttrib);
				
			} catch (Exception e) {
				log.error("Problem in getting Date Code start Date", e);
				errorMessages = messageSource.getMessage("error.contact.support", null, user.getLocale());
			}
			if (StringUtils.isNotBlank(errorMessages))
				map.put("errorMessages", errorMessages);

			return map;
		}
		
		@RequestMapping(value = "/admin/saveLabelSerialNoAttrib")
		@ResponseBody
		public Map<String,Object> saveLabelSerialNoAttrib(@ModelAttribute LabelSerialNoAttrib serialNoAttrib,  HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			
			String errorMessages="";
			String successMessages="";
			
			try {
				if(serialNoAttrib.getId() == null) {
					System.out.println(serialNoAttrib.getLabelIdS());
					serialNoAttrib.setLabelId(Integer.parseInt(serialNoAttrib.getLabelIdS()));
					serialNoAttrib.setCreateUser(user);
					serialNoAttrib.setUpdateUser(user);
					labelDao.insertLabelSerialNoAttrib(serialNoAttrib);
					
					successMessages = messageSource.getMessage("save.successful", null, user.getLocale());
				} else {
					serialNoAttrib.setUpdateUser(user);
					labelDao.updateLabelSerialNoAttrib(serialNoAttrib);
					successMessages = messageSource.getMessage("update.successful", null, user.getLocale());
				}
			} 
			catch (Exception e) {
				log.error("Problem in saving Label Serial No Attrib", e);
				errorMessages = messageSource.getMessage("error.contact.support", null, user.getLocale());
			}
			if (StringUtils.isNotBlank(errorMessages)) map.put("errorMessages", errorMessages);
			if (StringUtils.isNotBlank(successMessages)) map.put("successMessages", successMessages);
			return map;
		}
		//QC#49333 end
		// QC44423 start
				@RequestMapping(value = "/admin/getApprovedPart")
				@PreAuthorize("hasAuthority('AEAP')")
				public ModelAndView getApprovedParts(@RequestParam(name = "partTypeNameTx") String partTypeNameTx, Model model) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<>();
					params.put("themeTxPath", user.getThemeTxPath());
					//params.put("approvedParts", labelDao.getApprovedPartsList());
					params.put("approvedParts", labelDao.getApprovedPartByApprovedPartTypeId(partTypeNameTx)); //QC56428
					params.put("partTypeNameTx", partTypeNameTx);  //QC56428 
					return new ModelAndView("admin/approvedPart", params);
				}

				@RequestMapping(value = "/admin/getUpdatedApprovedPart")
				@ResponseBody
				public Map<String, Object> getUpdatedApprovedPart(@RequestParam(name = "partTypeNameTx") String partTypeNameTx) {					
					// User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<String, Object>();
					//params.put("approvedParts", labelDao.getApprovedPartsList());
					params.put("approvedParts", labelDao.getApprovedPartByApprovedPartTypeId(partTypeNameTx)); //QC56428
				    params.put("activeApprovedPartTypeId", labelDao.getActiveApprovedPartTypeId());				    
					return params;
				}

				@RequestMapping(value = "/admin/getApprovedPartById")
				@ResponseBody
				public Map<String, Object> getApprovedPartById(@RequestParam(name = "approvedPartId") Integer approvedPartId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						map.put("approvedPart", labelDao.getApprovedPartById(approvedPartId));
					} catch (Exception e) {
						log.error("Problem in getting Approved Part", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);

					return map;
				}

				@RequestMapping(value = "/admin/saveApprovedPart")
				@ResponseBody
				public Map<String, Object> saveApprovedPart(@ModelAttribute ApprovedPart approvedPart, HttpServletRequest request) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					if (approvedPart.getPartNumber() == null || approvedPart.getApprovedPartTypeId() == null
							|| approvedPart.getCustPartNo() == null || approvedPart.getPartMfgId() == null
							|| approvedPart.getSupplierCode() == null) {
						errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
					}
					try {

						if (approvedPart.getApprovedPartId() == null) {
							approvedPart.setCreateUser(user);
							approvedPart.setUpdateUser(user);
							labelDao.insertApprovedPart(approvedPart);

							successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
						} else {

							approvedPart.setUpdateUser(user);
							labelDao.updateApprovedPart(approvedPart);

							successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in saving Approved Part", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}

				@RequestMapping(value = "/admin/deleteApprovedPart")
				@ResponseBody
				public Map<String, Object> deleteApprovedPart(@RequestParam(name = "approvedPartId") Integer approvedPartId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						if (approvedPartId == null) {
							errorMessages.add("ApprovedPart Id cannot be null");

						} else {
							labelDao.deleteApprovedPart(approvedPartId);
							  successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in deleting Approved Part", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}
				@RequestMapping(value = "/admin/getProcessAuditType")
				@PreAuthorize("hasAuthority('JPAT')")
				public ModelAndView getProcessAuditTypes(Model model) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<>();
					params.put("themeTxPath", user.getThemeTxPath());
					params.put("auditTypes", labelDao.getJobProcessAuditType());
					return new ModelAndView("admin/jobProcessAuditType", params);
				}
				@RequestMapping(value = "/admin/getUpdatedProcessAuditTypes")
				@ResponseBody
				public Map<String, Object> getUpdatedProcessAuditType() {
					// User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<String, Object>();
					params.put("auditTypes", labelDao.getJobProcessAuditType());
					return params;
				}
				@RequestMapping(value = "/admin/getAuditTypeById")
				@ResponseBody
				public Map<String, Object> getAuditTypeById(@RequestParam(name = "processAuditTypeId") Integer processAuditTypeId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						map.put("jobProcessAuditType", labelDao.getAuditTypeById(processAuditTypeId));
					} catch (Exception e) {
						log.error("Problem in getting Audit Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);

					return map;
				}
				@RequestMapping(value = "/admin/saveAuditType")
				@ResponseBody
				public Map<String, Object> saveAuditTypes(@ModelAttribute JobProcessAuditType jobProcessAuditType, HttpServletRequest request) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					if (jobProcessAuditType.getNameTx()==null) {
						errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
					}
					try {

						if (jobProcessAuditType.getProcessAuditTypeId() == null) {
							jobProcessAuditType.setCreateUser(user);
							jobProcessAuditType.setUpdateUser(user);
							labelDao.insertAuditType(jobProcessAuditType);

							successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
						} else {

							jobProcessAuditType.setUpdateUser(user);
							labelDao.updateAuditType(jobProcessAuditType);

							successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in saving Audit Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}
				@RequestMapping(value = "/admin/deleteAuditType")
				@ResponseBody
				public Map<String, Object> deleteAuditType(@RequestParam(name = "processAuditTypeId") Integer processAuditTypeId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						if (processAuditTypeId == null) {
							errorMessages.add("processAuditType Id cannot be null");

						} else {
							labelDao.deleteAuditType(processAuditTypeId);
							successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in deleting Audit Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}
				@RequestMapping(value = "/admin/getApprovedPartTypes")
				@PreAuthorize("hasAuthority('APT')")
				public ModelAndView getApprovedPartType(Model model) {
				User user = labelDao.getAuthenticatedlUser();
				Map<String, Object> params = new HashMap<>();
				params.put("themeTxPath", user.getThemeTxPath());

				params.put("approvedPartTypes", labelDao.getApprovedPartTypeList());

				return new ModelAndView("admin/ApprovedPartType", params);
				}
				@RequestMapping(value = "/admin/getUpdatedApprovedPartType")
				@ResponseBody
				public Map<String, Object> getUpdatedApprovedPartType() {
				//User user = labelDao.getAuthenticatedlUser();
				Map<String, Object> params = new HashMap<String,Object>();

				params.put("approvedPartTypes", labelDao.getApprovedPartTypeList());
				return params;
				}
				@RequestMapping(value = "/admin/saveApprovedPartType")
				@ResponseBody
				public Map<String,Object> saveApprovedPartType(@ModelAttribute ApprovedPartType approvedPartType, HttpServletRequest request) {
				User user = labelDao.getAuthenticatedlUser();
				Map<String, Object> map = new HashMap<>();

				List<String> errorMessages = new ArrayList<String>();
				List<String> successMessages = new ArrayList<String>();
				
				if(approvedPartType.getPartTypeName() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object []{}, user.getLocale()));
				}
				try {		
				if(approvedPartType.getApprovedPartTypeId() == null) {
				approvedPartType.setCreateUser(user);
				approvedPartType.setUpdateUser(user);
				labelDao.insertApprovedPartType(approvedPartType);
				successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
				} else {

				approvedPartType.setUpdateUser(user);
				labelDao.updateApprovedPartType(approvedPartType);

				successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
				}
				}
				 catch (Exception e) {
						log.error("Problem in saving Approved Part Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}


				if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
				if (!successMessages.isEmpty()) map.put("successMessages", successMessages);
				return map;
				}
				@RequestMapping(value = "/admin/getAllApprovedPartType")
				@ResponseBody
				public Map<String, Object> getAllApprovedPartType(@RequestParam(name = "partTypeNameTx") String partTypeNameTx) {				
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					ApprovedPartType approvedPartType=labelDao.getApprovedbyPartTypeName(partTypeNameTx);
					map.put("approvedPartType", approvedPartType);
	 
					return map;
				}
				@RequestMapping(value = "/admin/getApprovedById")
				@ResponseBody
				public Map<String, Object> getApprovedById(@RequestParam(name="approvedPartTypeId") Integer approvedPartTypeId) {
				User user = labelDao.getAuthenticatedlUser();
				Map<String, Object> map = new HashMap<>();

				map.put("approvedPartType", labelDao.getApprovedbyId(approvedPartTypeId));

				return map;
				}
				@RequestMapping(value = "/admin/deleteApprovedPartType")
				@ResponseBody
				public Map<String,Object> deleteApprovedPartType(@RequestParam(name="approvedPartTypeId") Integer approvedPartTypeId) {
				User user = labelDao.getAuthenticatedlUser();
				Map<String, Object> map = new HashMap<>();

				List<String> errorMessages = new ArrayList<String>();
				List<String> successMessages = new ArrayList<String>();
				try {
					if (approvedPartTypeId == null) {
						errorMessages.add("Packaging Id cannot be null");

					} else {
						labelDao.deleteApprovedPartType(approvedPartTypeId);
						successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
					}
				} catch (Exception e) {
					log.error("Problem in deleting Approved Part type", e);
					errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				}

				if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
				if (!successMessages.isEmpty()) map.put("successMessages", successMessages);
				return map;
				}

				// QC44423 end
//				QC44423 start SHC Type CRUD
				@RequestMapping(value = "/admin/getSHCTypeCode")
				@PreAuthorize("hasAuthority('SHCT')")
				public ModelAndView getVeoneerCode(Model model) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<>();
					params.put("themeTxPath", user.getThemeTxPath());
					
					params.put("shcTypes", labelDao.getSHCTypeList());
					params.put("approvedPartTypesList", labelDao.getApprovedPartTypeList()); //QC56428
					return new ModelAndView("admin/shcType", params);
				} 
				@RequestMapping(value = "/admin/getUpdatedSHCType")
				@ResponseBody
				public Map<String, Object> getUpdatedSHCType() {
					// User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<String, Object>();

					params.put("shcTypes", labelDao.getSHCTypeList());
					return params;
				}
				@RequestMapping(value = "/admin/saveSHCType")
				@ResponseBody
				public Map<String,Object> saveSHCType(@ModelAttribute SHCType shcType,  HttpServletRequest request) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					if(shcType.getNameTx() == null) {
						errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object []{}, user.getLocale()));
					}
					
					try {
						if(shcType.getShcTypeId() == null) {
							shcType.setCreateUser(user);
							shcType.setUpdateUser(user);
							labelDao.insertSHCType(shcType);
							
							successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
						} else {
							
							shcType.setUpdateUser(user);
							labelDao.updateSHCType(shcType);
							
							successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in saving SHC Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty()) map.put("successMessages", successMessages);
					return map;
				}
				@RequestMapping(value = "/admin/getSHCTypeById")
				@ResponseBody
				public Map<String, Object> getSHCTypeById(@RequestParam(name = "shcTypeId") Integer shcTypeId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						map.put("shcType", labelDao.getSHCTypeById(shcTypeId));
					} catch (Exception e) {
						log.error("Problem in getting SHC Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);

					return map;
				}
				@RequestMapping(value = "/admin/deleteSCHTpye")
				@ResponseBody
				public Map<String, Object> deleteSCHTpye(@RequestParam(name = "shcTypeId") Integer shcTypeId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						if (shcTypeId == null) {
							errorMessages.add("SHC Type Id cannot be null");

						} else {
							labelDao.deleteSHCType(shcTypeId);
							successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in deleting SHC Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}
//					QC44423 end SHC Type CRUD
				
//				QC44423 start Job Status Type CRUD
				@RequestMapping(value = "/admin/getJobStatusType")
				@PreAuthorize("hasAuthority('JSTY')")
				public ModelAndView getJobStatusType(Model model) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<>();
					params.put("themeTxPath", user.getThemeTxPath());
					
					params.put("jobStatusTypes", labelDao.getJobStatusTypeList());
					
					return new ModelAndView("admin/jobStatusType", params);
				} 
				@RequestMapping(value = "/admin/getUpdatedJobStatusType")
				@ResponseBody
				public Map<String, Object> getUpdatedJobStatusType() {
					// User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> params = new HashMap<String, Object>();

					params.put("jobStatusTypes", labelDao.getJobStatusTypeList());
					return params;
				}
				@RequestMapping(value = "/admin/saveJobStatusType")
				@ResponseBody
				public Map<String,Object> saveJobStatusType(@ModelAttribute JobStatusType jobStatusType,  HttpServletRequest request) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					if(jobStatusType.getNameTx() == null) {
						errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object []{}, user.getLocale()));
					}
					
					try {
						if(jobStatusType.getJobStatusId() == null) {
							jobStatusType.setCreateUser(user);
							jobStatusType.setUpdateUser(user);
							labelDao.insertJobStatusType(jobStatusType);
							
							successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
						} else {
							
							jobStatusType.setUpdateUser(user);
							labelDao.updateJobStatusType(jobStatusType);
							
							successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in saving Job Status Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty()) map.put("successMessages", successMessages);
					return map;
				}
				@RequestMapping(value = "/admin/getJobStatusTypeById")
				@ResponseBody
				public Map<String, Object> getJobStatusTypeById(@RequestParam(name = "jobStatusId") Integer jobStatusId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();
					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						map.put("jobStatusType", labelDao.getJobStatusTypeById(jobStatusId));
					} catch (Exception e) {
						log.error("Problem in getting Job Status Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}
					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);

					return map;
				}
				@RequestMapping(value = "/admin/deleteJobStatusTpye")
				@ResponseBody
				public Map<String, Object> deleteJobStatusTpye(@RequestParam(name = "jobStatusId") Integer jobStatusId) {
					User user = labelDao.getAuthenticatedlUser();
					Map<String, Object> map = new HashMap<>();

					List<String> errorMessages = new ArrayList<String>();
					List<String> successMessages = new ArrayList<String>();
					try {
						if (jobStatusId == null) {
							errorMessages.add("Job Status Id cannot be null");

						} else {
							labelDao.deleteJobStatusType(jobStatusId);
							successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
						}
					} catch (Exception e) {
						log.error("Problem in deleting Job Status Type", e);
						errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
					}

					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);
					return map;
				}
//					QC44423 end Job Status Type CRUD
				 @RequestMapping(value = "/admin/getcustomerSHC")
				 @PreAuthorize("hasAuthority('VSHCM')")
			        public ModelAndView getCustomerSHCs(Model model) {
			            User user = labelDao.getAuthenticatedlUser();
			            Map<String, Object> params = new HashMap<>();
			            params.put("themeTxPath", user.getThemeTxPath());
			            params.put("customerSHCs", labelDao.getCustomerSHCsList());
			            return new ModelAndView("admin/customerSHC", params);
			        }
			        @RequestMapping(value = "/admin/getUpdatedCustomerSHC")
			        @ResponseBody
			        public Map<String, Object> getUpdatedCustomerSHC() {
			            // User user = labelDao.getAuthenticatedlUser();
			            Map<String, Object> params = new HashMap<String, Object>();
			            params.put("customerSHCs", labelDao.getCustomerSHCsList());
			            params.put("activeCustomerSHCId", labelDao.getActiveCustomerSHCId());
			            return params;
			        }
			        @RequestMapping(value = "/admin/getCustomerSHCByID")
			        @ResponseBody
			        public Map<String, Object> getCustomerSHCByID(@RequestParam(name = "customerSHCID") Integer customerSHCID) {
			            User user = labelDao.getAuthenticatedlUser();
			            Map<String, Object> map = new HashMap<>();
			            List<String> errorMessages = new ArrayList<String>();
			            List<String> successMessages = new ArrayList<String>();
			            try {
			                map.put("customerSHC", labelDao.getCustomerSHCByID(customerSHCID));
			            } catch (Exception e) {
			                log.error("Problem in getting Customer SHC", e);
			                errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			            }
			            if (!errorMessages.isEmpty())
			                map.put("errorMessages", errorMessages);
			            if (!successMessages.isEmpty())
			                map.put("successMessages", successMessages);

			            return map;
			        }
			        @RequestMapping(value = "/admin/saveCustomerSHC")
			        @ResponseBody
			        public Map<String, Object> saveCustomerSHC(@ModelAttribute CustomerSHC customerSHC, HttpServletRequest request) {
			            User user = labelDao.getAuthenticatedlUser();
			            Map<String, Object> map = new HashMap<>();

			            List<String> errorMessages = new ArrayList<String>();
			            List<String> successMessages = new ArrayList<String>();
			            if (customerSHC.getCustomerSHCCode() == null || customerSHC.getCustomerSHCTypeID() == null) {
			                errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
			            }
			            try {

			                if (customerSHC.getCustomerSHCID() == null) {
			                    customerSHC.setCreateUser(user);
			                    customerSHC.setUpdateUser(user);
			                    labelDao.insertCustomerSHC(customerSHC);

			                    successMessages.add(messageSource.getMessage("add.successful", null, user.getLocale()));
			                } else {

			                    customerSHC.setUpdateUser(user);
			                    labelDao.updateCustomerSHC(customerSHC);

			                    successMessages.add(messageSource.getMessage("update.successful", null, user.getLocale()));
			                }
			            } catch (Exception e) {
			                log.error("Problem in saving Customer SHC", e);
			                errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			            }

			            if (!errorMessages.isEmpty())
			                map.put("errorMessages", errorMessages);
			            if (!successMessages.isEmpty())
			                map.put("successMessages", successMessages);
			            return map;
			        }
			        @RequestMapping(value = "/admin/deleteCustomerSHC")
			        @ResponseBody
			        public Map<String, Object> deleteCustomerSHC(@RequestParam(name = "customerSHCID") Integer customerSHCID) {
			            User user = labelDao.getAuthenticatedlUser();
			            Map<String, Object> map = new HashMap<>();

			            List<String> errorMessages = new ArrayList<String>();
			            List<String> successMessages = new ArrayList<String>();
			            try {
			                if (customerSHCID == null) {
			                    errorMessages.add("CustomerSHC ID cannot be null");

			                } else {
			                    labelDao.deleteCustomerSHC(customerSHCID);
			                    successMessages.add(messageSource.getMessage("delete.successful", null, user.getLocale()));
			                }
			            } catch (Exception e) {
			                log.error("Problem in deleting Customer SHC", e);
			                errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			            }

			            if (!errorMessages.isEmpty())
			                map.put("errorMessages", errorMessages);
			            if (!successMessages.isEmpty())
			                map.put("successMessages", successMessages);
			            return map;
			        }
//		          QC44423 JobprocessAudit
		          @RequestMapping(value = "/admin/getJobProcessAudit")
		          @PreAuthorize("hasAuthority('JPA')")
		          public ModelAndView getJobProcessAudit(Model model) {
		            User user = labelDao.getAuthenticatedlUser();
		            Map<String, Object> params = new HashMap<>();
		            params.put("fullProcessAuditList", labelDao.getFullProcessAuditList());
		            params.put("themeTxPath", user.getThemeTxPath());
		            return new ModelAndView("admin/jobProcessAudit", params);
		          }
		         @RequestMapping(value = "/admin/getJobProcessAudittable")
		          @ResponseBody public Map<String, Object> JobProcessAudittable(@ModelAttribute JobProcessAuditSearch jobProcessAuditSearch, HttpServletResponse response) {
		            Map<String, Object> params = new HashMap<String, Object>();
		            List<String> errorMessages = new ArrayList<String>();
		            List<JobProcessAudit> jobProcessAuditList = labelDao.getJobProcessAudittable(jobProcessAuditSearch);
		            if (null != jobProcessAuditList && jobProcessAuditList.size() > 0) {
		                params.put("audit", jobProcessAuditList);
		            } else {
		                errorMessages.add("Job Information did not found");
		            }
		            if (!errorMessages.isEmpty())
		                params.put("errorMessages", errorMessages);
		            return params;
		          }
		         @RequestMapping(value = "/admin/getexporttocsv")
		          public void exporttocsv(@ModelAttribute JobProcessAuditSearch jobProcessAuditSearch, HttpServletResponse response) throws IOException{
		                  response.setContentType("text/csv");
		                String auditName = "Job Process Audit.csv";
		                response.setHeader("Content-disposition", "attachment;filename=" + auditName);
		                List<JobProcessAudit> jobProcessAuditList = labelDao.getJobProcessAudittable(jobProcessAuditSearch);
		                CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
		                        CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
		                String[] CSV_HEADER = { "ID", "Trans Date", "Trans User", "Job ID", "DO","Load No","Type","Notes"};
		                csvWriter.writeNext(CSV_HEADER);
		                for (JobProcessAudit user : jobProcessAuditList) {
		                    String[] data = { user.getProcessAuditId().toString(),String.valueOf(user.getTransactionDt()),user.getTransactionUser(), user.getJobId().toString(), user.getDoNo(),user.getLoadNo(),user.getNameTx(),
		                                      user.getNotesTx()};
		                    csvWriter.writeNext(data);
		                }
		                csvWriter.close();
		          }
		         
		         @RequestMapping(value = "/admin/printerexporttocsv")
		          public void printerexporttocsv(@ModelAttribute PrinterMaintainanceSearch printerMaintainanceSearch, HttpServletResponse response) throws IOException{
		        	 response.setContentType("text/csv");
		        	 String printerDetails = "Printer Maintainance.csv";
		        	 response.setHeader("Content-disposition", "attachment;filename=" + printerDetails);
		        	 List<PrinterMaintainanceDetails> printerDetailsList = labelDao.getPrinterDetailsExporttocsv(printerMaintainanceSearch);
		        	 CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
		                        CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
		        	 String[] CSV_HEADER = { "ID", "Printer Name", "Network Name", "IP Address", "Facility", "Station Name", "Printer Category", 
		        			 "Active Fl","Notes", "Printer Type", "Make Name", "Model Name", "Serial Number" };
		        	 csvWriter.writeNext(CSV_HEADER);
		        	 for (PrinterMaintainanceDetails printerData : printerDetailsList) {
		                    String[] data = { printerData.getPrinterId().toString(),printerData.getPrinterName(),
		                    		printerData.getNetworkName(), printerData.getIpAddress(), printerData.getFacility(), 
		                    		printerData.getStationName(), printerData.getPrinterCategory(),
		                    		printerData.getActiveFlag(), printerData.getNotesText(),
		                    		printerData.getPrinterType(), printerData.getMakeName(),
		                    		printerData.getModelName(), printerData.getSerialNumber()};
		                    csvWriter.writeNext(data);
		                }
		                csvWriter.close();
		        	
		         }
	
		         
         //QC44423 JOB PROCESS AUDIT ENDS
         //QC44423 Job History Status starts
         @RequestMapping(value = "/admin/getJobHistoryStatus")
         @PreAuthorize("hasAuthority('JHS')")
          public ModelAndView getJobHistoryStatus(Model model) {
            User user = labelDao.getAuthenticatedlUser();
            Map<String, Object> params = new HashMap<>();
            params.put("themeTxPath", user.getThemeTxPath());
            return new ModelAndView("admin/jobHistoryStatus", params);
          }
     @RequestMapping(value = "/admin/getJobHistoryStatustable")
      @ResponseBody public Map<String, Object> JobHistoryStatustable(@ModelAttribute JobHistoryStatusSearch jobHistoryStatusSearch, HttpServletResponse response) {
        Map<String, Object> params = new HashMap<String, Object>();
        List<String> errorMessages = new ArrayList<String>();
        List<JobHistoryStatus> jobHistoryStatus = labelDao.getJobHistoryStatustable(jobHistoryStatusSearch);
        if (null != jobHistoryStatus && jobHistoryStatus.size() > 0) {
            params.put("status", jobHistoryStatus);
        } else {
            errorMessages.add("Job Information did not found");
        }
        if (!errorMessages.isEmpty())
            params.put("errorMessages", errorMessages);
        return params;
      }
     @RequestMapping(value = "/admin/changeStatus")
		@ResponseBody
		public Map<String, Object> changeStatus(JobHistoryStatus jobHistoryStatus) {
			Map<String, Object> params = new HashMap<String, Object>();
			labelDao.updateCurrentStatus(jobHistoryStatus);
			return params;
		}
	 //QC44423 ends
		
		//QC 53052	
	@RequestMapping(value = "/admin/getServerName")
	@ResponseBody
	public Map<String, Object> addAttributes(Model model) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("serverName", ServerEnvironmentUtil.getServerName());
		return params;
	}
	
	//QC53749 start
	  @RequestMapping(value = "/admin/getActiveApprovedPartCSV") 
	  public void getActiveApprovedPartCSV(@RequestParam(name = "partTypeNameTx") String partTypeNameTx, HttpServletResponse response) throws IOException {		
			response.setContentType("text/csv");
			String reportName = "Active Approved Parts.csv";
			response.setHeader("Content-disposition", "attachment;filename=" + reportName);
			//List<ApprovedPart> approvedPartList = labelDao.getActiveApprovedPartList();
			List<ApprovedPart> approvedPartList = labelDao.getActiveApprovedPartList(partTypeNameTx);
			CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
					CSVWriter.DEFAULT_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
			String[] CSV_HEADER = { "Part Number", "Part MFG Id", "Cust Part No", "Supplier Code", "Last Updated", "Last Updated By"}; 
			csvWriter.writeNext(CSV_HEADER);
			for (ApprovedPart part : approvedPartList) {
				String[] data = { part.getPartNumber(), part.getPartMfgId(), part.getCustPartNo(), part.getSupplierCode(),
						part.getUpdateDt().toString(), part.getUpdateUser().getFirstNm()};
				csvWriter.writeNext(data);
			}
			csvWriter.close();
		  }
	  //QC53749 end

	
	//QC49750 ALPS Ticker code
		@RequestMapping(value = "/admin/getTickerData")
		@ResponseBody
		public Map<String, Object> getTickerData() {
			Map<String, Object> params = new HashMap<String, Object>();
			try {
				TickerResponse tickerResponse = tickerConfiguration.getTickerData();
				params.put("tickerResponse", tickerResponse);
			}
			 catch (Exception e) {
		            log.error("Error in notification API: ", e);
			 }
			return params;
		}	
		
		@RequestMapping(value = "/admin/getTickerNotificationDetails")
		@ResponseBody
		public Map<String, Object> getTickerNotificationDetails() {
			Map<String, Object> params = new HashMap<String, Object>();
			try {
				final String TICKER_NOTI_FREQ = labelDao.getTickerEnvPropByName("Ticker_Notification_Freq_Change_Seconds");
				final String TICKER_API_FREQ = labelDao.getTickerEnvPropByName("Ticker_API_Freq_Call_Minutes");
				params.put("tickerNotiFreq", TICKER_NOTI_FREQ);
				params.put("tickerAPIFreq", TICKER_API_FREQ);
			}
			 catch (Exception e) {
		            log.error("Error in fetching details: ", e);
			 }
			return params;
		}	
		//QC49750 ALPS Ticker code
		
//		QC60794 getPrinterType
		@RequestMapping(value = "/admin/getPrinterType")
		@ResponseBody
		public Map<String, Object> getPrinterTypeFields() {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("printerTypeFields", labelDao.getPrinterTypeFields());

			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getFacilityType")
		@ResponseBody
		public Map<String, Object> getFacilityFields() {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("facilityFields", labelDao.getFacilityFields());

			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getStationType")
		@ResponseBody
		public Map<String, Object> getFacilityStationFields() {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("stationFields", labelDao.getStationFields());

			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getPrinterCategoryType")
		@ResponseBody
		public Map<String, Object> getPrinterCategoryFields() {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("printerCategoryFields", labelDao.getprinterCategoryFields());

			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getFacilityStationCtgType")
		@ResponseBody
		public Map<String, Object> getFacilityStationCategoryFields() {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("facilityStnCategoryFields", labelDao.getFacilityStnCategoryFields());

			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getlabelPrinterCategory")
		@PreAuthorize("hasAuthority('PM')") //QC44423
		public ModelAndView getLabelPrinterCetory(Model model) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<>();
			params.put("themeTxPath", user.getThemeTxPath());

			params.put("labelPrinterCategory", labelDao.getLabelPrinterCategoryList());

			return new ModelAndView("admin/printerCategory", params);
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getlabelFacility")
		@PreAuthorize("hasAuthority('PM')")
		public ModelAndView getLabelFacility(Model model) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<>();
			params.put("themeTxPath", user.getThemeTxPath());

			params.put("labelFacility", labelDao.getLabelFacilityList());

			return new ModelAndView("admin/labelFacility", params);
		}
		
		//QC54847
		@RequestMapping(value = "/admin/savePrinterCategory")
		@ResponseBody
		public Map<String, Object> savePrinterCategory(@ModelAttribute LabelPrinterCategory printerCategory, HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();

			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			if (printerCategory.getCategoryName() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
			}

			if (printerCategory.getLabelPrinterCategoryId() == null) {
				printerCategory.setCreateUser(user);
				printerCategory.setUpdateUser(user);
				labelDao.insertPrinterCategory(printerCategory);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			} else {

				printerCategory.setUpdateUser(user);
				labelDao.updateLabelPrinterCategory(printerCategory);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}
		
		@RequestMapping(value = "/admin/getUpdatedPrinterCategory")
		@ResponseBody
		public Map<String, Object> getUpdatedPrinterCategory() {
			// User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("labelPrinterCategory", labelDao.getLabelPrinterCategoryList());
			return params;
		} 
		
		@RequestMapping(value = "/admin/saveLabelFacility")
		@ResponseBody
		public Map<String, Object> saveFacility(@ModelAttribute LabelFacility labelFacility, HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();

			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			if (labelFacility.getFacilityName() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
			}

			if (labelFacility.getFacilityId() == null) {
				labelFacility.setCreateUser(user);
				labelFacility.setUpdateUser(user);
				labelDao.insertFacilityRecord(labelFacility);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			} else {

				labelFacility.setUpdateUser(user);
				labelDao.updateFacilityRecord(labelFacility);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}
		
		@RequestMapping(value = "/admin/saveFacilityStationCategory")
		@ResponseBody
		public Map<String, Object> saveFacilityStationCategory(@ModelAttribute FacilityStationCategory facilityStnCtg, HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();

			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			if (facilityStnCtg.getStationCategoryNm() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
			}

			if (facilityStnCtg.getStationCategoryId() == null) {
				facilityStnCtg.setCreateUser(user);
				facilityStnCtg.setUpdateUser(user);
				labelDao.insertFacilityStnCtgRecord(facilityStnCtg);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			} else {

				facilityStnCtg.setUpdateUser(user);
				labelDao.updateFacilityStationCtgRecord(facilityStnCtg);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}
		
		@RequestMapping(value = "/admin/saveFacilityStation")
		@ResponseBody
		public Map<String, Object> saveFacilityStation(@ModelAttribute FacilityStation facilityStn, HttpServletRequest request) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();

			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			if (facilityStn.getStationName() == null) {
				errorMessages.add(messageSource.getMessage("blank.empty.package.name", new Object[] {}, user.getLocale()));
			}

			if (facilityStn.getStationId() == null) {
				facilityStn.setCreateUser(user);
				facilityStn.setUpdateUser(user);
				labelDao.insertFacilityStationRecord(facilityStn);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			} else {

				facilityStn.setUpdateUser(user);
				labelDao.updateFacilityStationRecord(facilityStn);

				successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
			}

			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}
		
		@RequestMapping(value = "/admin/getUpdatedFacility")
		@ResponseBody
		public Map<String, Object> getFacilty() {
			// User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("labelFacility", labelDao.getLabelFacilityList());
			return params;
		}
		
		@RequestMapping(value = "/admin/getUpdatedFacilityStationCategory")
		@ResponseBody
		public Map<String, Object> getUpdatedFaciltyCategoryList() {
			// User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("facilityStationCategory", labelDao.getFacilityStationCategoryList());
			return params;
		}
		
		@RequestMapping(value = "/admin/getUpdatedFacilityStation")
		@ResponseBody
		public Map<String, Object> getUpdatedFaciltyList() {
			// User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("facilityStation", labelDao.getFacilityStationList());
			return params;
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getFacilityStationCategory")
		@PreAuthorize("hasAuthority('PM')")
		public ModelAndView getFacilityStationCategory(Model model) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<>();
			params.put("themeTxPath", user.getThemeTxPath());

			params.put("facilityStationCategory", labelDao.getFacilityStationCategoryList());

			return new ModelAndView("admin/facilityStationCategory", params);
		}
		
		//QC54847
		@RequestMapping(value = "/admin/getFacilityStation")
		@PreAuthorize("hasAuthority('PM')")
		public ModelAndView getFacilityStation(Model model) {
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> params = new HashMap<>();
			params.put("themeTxPath", user.getThemeTxPath());

			params.put("facilityStation", labelDao.getFacilityStationList());

			return new ModelAndView("admin/facilityStation", params);
		}
		
		
}

