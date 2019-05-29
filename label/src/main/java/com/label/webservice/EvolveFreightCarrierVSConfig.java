package com.label.webservice;

import org.apache.http.auth.UsernamePasswordCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

@Configuration
public class EvolveFreightCarrierVSConfig {
	@Value("${EvolveFreightCarrierVSURL}")
	private String defaultUri;

	@Value("${EvolveFreightCarrierVSUser}")
	private String userName;

	@Value("${EvolveFreightCarrierVSPassword}")
	private String userPassword;

	@Bean
	public Jaxb2Marshaller EvolveFreightCarrierVSMarshaller() {
		Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
		// this is the package name specified in the <generatePackage> specified in pom.xml
		marshaller.setContextPath("getEvolveFreightCarrierVS.wsdl");
		return marshaller;
	}

	@Bean
	public EvolveFreightCarrierVSClient EvolveFreightCarrierVSClient() {
		EvolveFreightCarrierVSClient webServiceTemplate = new EvolveFreightCarrierVSClient();
		webServiceTemplate.setMarshaller(EvolveFreightCarrierVSMarshaller());
		webServiceTemplate.setUnmarshaller(EvolveFreightCarrierVSMarshaller());
		webServiceTemplate.setDefaultUri(defaultUri);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(EvolveFreightCarrierVSHttpComponentsMessageSender());

		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender EvolveFreightCarrierVSHttpComponentsMessageSender() {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		httpComponentsMessageSender.setCredentials(EvolveFreightCarrierVSUsernamePasswordCredentials());
		return httpComponentsMessageSender;
	}

	@Bean
	public UsernamePasswordCredentials EvolveFreightCarrierVSUsernamePasswordCredentials() {
		// pass the user name and password to be used
		return new UsernamePasswordCredentials(userName, userPassword);
	}
}