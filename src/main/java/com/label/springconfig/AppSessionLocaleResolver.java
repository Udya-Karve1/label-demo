package com.label.springconfig;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import com.label.mapper.LabelMapper;
import com.label.model.User;

@Configuration
public class AppSessionLocaleResolver extends SessionLocaleResolver {

	@Autowired
	private LabelMapper labelMapper;

	@Override
	public Locale resolveLocale(HttpServletRequest request) {
		SecurityContext securityContext = SecurityContextHolder.getContext();
		String avnetGlobalUserId = securityContext.getAuthentication().getName();
		User user = labelMapper.getUserByAvnetGlobalUserId(avnetGlobalUserId);
		Locale userLocale = Locale.forLanguageTag(user.getLanguage().getCode());
		return userLocale;
	}
}