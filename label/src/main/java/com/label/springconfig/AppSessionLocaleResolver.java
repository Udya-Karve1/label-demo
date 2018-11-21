package com.label.springconfig;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import com.label.mapper.LabelDao;
import com.label.model.User;

@Configuration
public class AppSessionLocaleResolver extends SessionLocaleResolver {

	@Autowired
	private LabelDao labelDao;

	@Override
	public Locale resolveLocale(HttpServletRequest request) {
		SecurityContext securityContext = SecurityContextHolder.getContext();
		String avnetGlobalUserId = securityContext.getAuthentication().getName();
		User user = labelDao.getUserByAvnetGlobalUserId(avnetGlobalUserId);
		Locale userLocale = Locale.forLanguageTag(user.getLanguage().getCode());
		return userLocale;
	}
}