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

import com.label.mapper.LabelDao;

@Controller
public class LabelController {

	private static final Log log = LogFactory.getLog(LabelController.class);

	@Autowired
	LabelDao labelDao;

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
}