package com.label;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.LocaleResolver;

import com.label.springconfig.AppSessionLocaleResolver;

@SpringBootApplication
@EnableScheduling //QC53722 added schedule job
public class LabelApplication {

	private static final Log log = LogFactory.getLog(LabelApplication.class);
	
	public static void main(String[] args) {
		String tier = "local";
		log.info("--- LabelApplication Running Tier - " + tier);
		System.setProperty("spring.profiles.active", tier);
		SpringApplication.run(LabelApplication.class, args);
	}
	
	@Bean(name = "localeResolver")
	public LocaleResolver localeResolver() {
	    return new AppSessionLocaleResolver();
	}
}