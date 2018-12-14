package com.label.springconfig;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor
@Configuration
@EnableConfigurationProperties
@ConfigurationProperties
public class YAMLConfig {
	private String environment;
	private String ECCShipLabelInstructionsVSURL;
	private String ECCShipLabelInstructionsVSUSer;
	private String ECCShipLabelInstructionsVSPassword;
	private String LdapPersonVSURL;
	private String LdapPersonVSUSer;
	private String LdapPersonVSPassword;
	private String bartenderServer;
	private Integer bartenderServerPort;
	private Map<String, String> datasources;
}