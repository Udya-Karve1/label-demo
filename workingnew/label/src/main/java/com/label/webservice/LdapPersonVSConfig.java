package com.label.webservice;

import org.apache.http.auth.UsernamePasswordCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

@Configuration
public class LdapPersonVSConfig {

	@Value("${LdapPersonVSURL}")
	private String defaultUri;

	@Value("${LdapPersonVSUser}")
	private String userName;

	@Value("${LdapPersonVSPassword}")
	private String userPassword;

	@Bean
	public Jaxb2Marshaller LdapPersonVSMarshaller() {
		Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
		// this is the package name specified in the <generatePackage> specified in pom.xml
		marshaller.setContextPath("getLdapPersonVS.wsdl");
		return marshaller;
	}

	@Bean
	public LdapPersonVSClient LdapPersonVSClient() {
		LdapPersonVSClient webServiceTemplate = new LdapPersonVSClient();
		webServiceTemplate.setMarshaller(LdapPersonVSMarshaller());
		webServiceTemplate.setUnmarshaller(LdapPersonVSMarshaller());
		webServiceTemplate.setDefaultUri(defaultUri);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(LdapPersonVSHttpComponentsMessageSender());

		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender LdapPersonVSHttpComponentsMessageSender() {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		httpComponentsMessageSender.setCredentials(LdapPersonVSUsernamePasswordCredentials());
		return httpComponentsMessageSender;
	}

	@Bean
	public UsernamePasswordCredentials LdapPersonVSUsernamePasswordCredentials() {
		// pass the user name and password to be used
		return new UsernamePasswordCredentials(userName, userPassword);
	}
}
