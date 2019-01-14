package com.label.springconfig;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import com.label.domain.User;
import com.label.mapper.LabelDao;

@Configuration
public class AppSessionLocaleResolver extends SessionLocaleResolver {

	@Autowired
	private LabelDao labelDao;

	@Override
	public Locale resolveLocale(HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		if (user != null) {
			return user.getLocale();
		} else {
			return Locale.ENGLISH;
		}
	}
}