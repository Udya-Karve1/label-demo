package com.label;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.LocaleResolver;

import com.label.springconfig.AppSessionLocaleResolver;

public class ServletInitializer extends SpringBootServletInitializer {

	private static final Log log = LogFactory.getLog(ServletInitializer.class);
	
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		String tier = "local";
		try {
			Context ctx = new InitialContext();
			tier = (String) ctx.lookup("cell/persistent/tier");
		} catch (NamingException e) {
			// Running in Spring Tool Suite will always throw an error
			log.error("Problem getting the initial context " + e.getExplanation());
		}
		log.info("--- ServletInitializer Running Tier - " + tier);
		System.setProperty("spring.profiles.active", tier);
		return application.sources(LabelApplication.class);
	}
	
	@Bean(name = "localeResolver")
	public LocaleResolver localeResolver() {
	    return new AppSessionLocaleResolver();
	}
}