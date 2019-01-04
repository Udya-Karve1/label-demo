package com.label.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelType;
import com.label.domain.User;
import com.label.form.LabelPrintHistorySearch;
import com.label.mapper.LabelDao;

@Controller
public class ReportController {

	@Autowired
	LabelDao labelDao;
	
	@Autowired 
	MessageSource messageSource;
	
	@RequestMapping(value = "/report/labelPrintHistory")
    public ModelAndView printHistory(ModelMap model) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
        Map<String, Object> params = new HashMap<>();
        params.put("labelTypeList", labelDao.getLabelTypeList(user.getLanguage().getId()));
        return new ModelAndView("report/labelPrintHistory", params);
    }

	@RequestMapping(value = "/report/getLabelPrintHistory")
	@ResponseBody
	public Map<String, Object> getPrintHistory(@ModelAttribute LabelPrintHistorySearch search) {
		User user = labelDao.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName());
		search.setLanguageId(user.getLanguage().getId());
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		
		if (LabelType.DELIVERY_BY_SHC.equals(search.getSearchLabelTypeCode())) {
			List<LabelPrintHistDelivery> historyList = labelDao.getLabelPrintHistDelivery(search);
			if (historyList != null && historyList.size() > 0) {
				map.put("historyList", labelDao.getLabelPrintHistDelivery(search));
			} else {
				errorMessages.add(messageSource.getMessage("error.no.label.print.history", null, user.getLocale()));
			}
		}
		
		if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
		return map;
	}
}
