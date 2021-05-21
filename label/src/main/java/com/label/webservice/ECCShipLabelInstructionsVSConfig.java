package com.label.webservice;

import org.apache.http.auth.UsernamePasswordCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

@Configuration
public class ECCShipLabelInstructionsVSConfig {

	@Value("${ECCShipLabelInstructionsVSURL}")
	private String defaultUri;

	@Value("${ECCShipLabelInstructionsVSUser}")
	private String userName;

	@Value("${ECCShipLabelInstructionsVSPassword}")
	private String userPassword;

	@Bean
	public Jaxb2Marshaller marshaller() {
		Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
		// this is the package name specified in the <generatePackage> specified in pom.xml
		marshaller.setContextPath("getECCShipLabelInstructionsVS.wsdl");
		return marshaller;
	}

	@Bean
	public ECCShipLabelInstructionsVSClient ECCShipLabelInstructionsVSClient() {
		ECCShipLabelInstructionsVSClient webServiceTemplate = new ECCShipLabelInstructionsVSClient();
		webServiceTemplate.setMarshaller(marshaller());
		webServiceTemplate.setUnmarshaller(marshaller());
		webServiceTemplate.setDefaultUri(defaultUri);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(httpComponentsMessageSender());

		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender httpComponentsMessageSender() {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		httpComponentsMessageSender.setCredentials(usernamePasswordCredentials());
		return httpComponentsMessageSender;
	}

	@Bean
	public UsernamePasswordCredentials usernamePasswordCredentials() {
		// pass the user name and password to be used
		return new UsernamePasswordCredentials(userName, userPassword);
	}
}
