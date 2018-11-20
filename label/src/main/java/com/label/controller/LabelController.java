package com.label.controller;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.label.mapper.LabelMapper;
import com.label.springconfig.YAMLConfig;
import com.label.webservice.ECCShipLabelInstructionsVSClient;
import com.label.webservice.LdapPersonVSClient;

import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;

@Controller
public class LabelController {

	private static final Log log = LogFactory.getLog(LabelController.class);
	
	@Autowired
	private YAMLConfig yamlConfig;
	
	@Autowired
	ECCShipLabelInstructionsVSClient client;
	
	@Autowired
	LdapPersonVSClient ldapClient;

	@Autowired
	LabelMapper labelMapper;

	@RequestMapping(value = "/")
    public ModelAndView defaultLanding(Model model) {
		try {
			log.info("DD = principal " + SecurityContextHolder.getContext().getAuthentication().getPrincipal());
			log.info("DD = name " + SecurityContextHolder.getContext().getAuthentication().getName());
			log.info("DD = auths " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
		} catch (Exception e) {
			log.error(e);
		}
		
        Map<String, Object> params = new HashMap<>();
        return new ModelAndView("label/print", params);
    }
	
	@RequestMapping(value = "/label/print")
    public ModelAndView labelPrint(Model model) {
        Map<String, Object> params = new HashMap<>();
        return new ModelAndView("label/print", params);
    }
	
	@RequestMapping(value = "/label/history")
    public ModelAndView labelHistory(Model model) {
        Map<String, Object> params = new HashMap<>();
        return new ModelAndView("label/history", params);
    }
	
	@RequestMapping(value = "/admin/config")
    public ModelAndView greeting(Model model) {
		// Just a quick test
		try {
			ZLOG301ECCTOWBSSHPINSTResponse resp = client.call("8004797152", "10");
			log.info("==== " + resp.getEOUTPUT().getSHP2CITY());
		} catch (Exception e) {
			log.error(e);
		}
		try {
			log.info("==== users count " + labelMapper.getUserCount());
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

        Map<String, Object> params = new HashMap<>();
        params.put("yamlConfig", yamlConfig);
        return new ModelAndView("admin/config", params);
    }
}