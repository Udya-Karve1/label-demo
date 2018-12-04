package com.label.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.label.domain.Label;
import com.label.domain.User;
import com.label.form.UpdateLabelSearch;
import com.label.mapper.LabelDao;
import com.label.springconfig.YAMLConfig;
import com.label.webservice.ECCShipLabelInstructionsVSClient;
import com.label.webservice.LdapPersonVSClient;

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
	
	@RequestMapping(value = "/admin/config")
	public ModelAndView greeting(Model model) {
		// Just a quick test
		/*
		try {
			ZLOG301ECCTOWBSSHPINSTResponse resp = client.call("8004797152", "10");
			log.info("==== " + resp.getEOUTPUT().getSHP2CITY());
		} catch (Exception e) {
			log.error(e);
		}
		try {
			log.info("==== principal " + SecurityContextHolder.getContext().getAuthentication().getPrincipal());
			log.info("==== name " + SecurityContextHolder.getContext().getAuthentication().getName());
			log.info("==== auths " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
		} catch (Exception e) {
			log.error(e);
		}
		// Just a quick test
		try {
			getLdapPersonVS.wsdl.Results results = ldapClient.call("031465");
			log.info("==== LDAP First Name " + results.getFirstName().getValue());
		} catch (Exception e) {
			log.error(e);
		}
		*/

		Map<String, Object> params = new HashMap<>();
		params.put("yamlConfig", yamlConfig);
		return new ModelAndView("admin/config", params);
	}

	@RequestMapping(value = "/admin/userSettings")
	public ModelAndView userSettings(Model model) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		
		Map<String, Object> params = new HashMap<>();
		params.put("user", user);
		params.put("languageList", labelDao.getLanguageList());
		params.put("warehouseList", labelDao.getWarehouseList());
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null) {
			params.put("infoMessage", messageSource.getMessage("set.warehouse.before.print", null, user.getLocale()));
		}
		return new ModelAndView("/admin/userSettings", params);
	}
	
	@RequestMapping(value = "/admin/userSettingsSave")
	public ModelAndView userSettingsSave(@ModelAttribute User formUser) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		user.setWarehouse(formUser.getWarehouse());
		user.setLanguage(formUser.getLanguage());
		user.setUpdateUser(user);
		labelDao.updatetUser(user);
		
		user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		Map<String, Object> params = new HashMap<>();
		params.put("user", user);
		params.put("languageList", labelDao.getLanguageList());
		params.put("warehouseList", labelDao.getWarehouseList());
		params.put("successMessage", messageSource.getMessage("save.successful", null, user.getLocale()));
		return new ModelAndView("/admin/userSettings", params);
	}

	@RequestMapping(value = "/admin/updateLabel")
	public ModelAndView updateLabel(Model model) {
		Map<String, Object> params = new HashMap<>();
		params.put("labelTypeList", labelDao.getLabelTypeList());
		params.put("labelMapTypeList", labelDao.getLabelMapTypeList());
		return new ModelAndView("/admin/updateLabel", params);
	}
	
	@RequestMapping(value = "/admin/updateLabelSearch")
	@ResponseBody
	public Map<String, Object> updateLabelSearch(@ModelAttribute UpdateLabelSearch updateLabelSearch) {
		log.info("------- go to updateLabelSearch " + updateLabelSearch.toString());
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		
		List<Label> labelList = labelDao.searchLabels(updateLabelSearch);
		map.put("labelList", labelList);
		
		successMessages.add("Got to controller " + labelList.size());
		
		if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty()) map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/admin/loadLabelTypeFields")
	@ResponseBody
	public Map<String, Object> loadLabelTypeFields(@RequestParam(name="labelTypeId") Integer labelTypeId, Model model) {
		Map<String, Object> map = new HashMap<>();
		map.put("labelTypeFieldList", labelDao.getLabelTypeFieldList(labelTypeId));
		return map;
	}

	@RequestMapping(value = "/admin/updateUser")
	public ModelAndView updateUser(Model model) {
		Map<String, Object> params = new HashMap<>();
		return new ModelAndView("/admin/updateUser", params);
	}
}
