package com.label.controller;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.label.mapper.LabelDao;
import com.label.domain.User;

@Controller
public class LabelController {

	private static final Log log = LogFactory.getLog(LabelController.class);

	@Autowired
	LabelDao labelDao;

	@RequestMapping(value = "/")
    public ModelAndView defaultLanding(Model model) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null) {
			return new ModelAndView("redirect:/admin/userSettings");
		} else {
			return new ModelAndView("redirect:/label/print");
		}
    }
	
	@RequestMapping(value = "/label/print")
    public ModelAndView labelPrint(ModelMap model) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null) {
			// The user must have their warehouse set before they can print a label
			return new ModelAndView("redirect:../admin/userSettings");
		}

        Map<String, Object> params = new HashMap<>();
        params.put("labelTypeList", labelDao.getLabelTypeList());
        return new ModelAndView("label/print", params);
    }
	
	@RequestMapping(value = "/label/history")
    public ModelAndView labelHistory(Model model) {
        Map<String, Object> params = new HashMap<>();
        return new ModelAndView("label/history", params);
    }
}