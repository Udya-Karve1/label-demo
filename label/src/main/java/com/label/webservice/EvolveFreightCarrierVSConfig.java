package com.label.webservice;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

import com.label.SOAPMessageHandler;
import com.label.mapper.LabelDao;

@Configuration
public class EvolveFreightCarrierVSConfig  extends CustomSSLConfiguration{
	
	private static final Log log = LogFactory.getLog(EvolveFreightCarrierVSConfig.class);
	/*
	 * @Value("${EvolveFreightCarrierVSURL}") 
	 * private String defaultUri;
	 */
	@Autowired
	LabelDao labelDao;
	
	@Autowired
	SOAPMessageHandler soapMessageHandler;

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
	@RequestScope
	public EvolveFreightCarrierVSClient EvolveFreightCarrierVSClient() throws KeyManagementException, NoSuchAlgorithmException {
		EvolveFreightCarrierVSClient webServiceTemplate = new EvolveFreightCarrierVSClient();
		webServiceTemplate.setMarshaller(EvolveFreightCarrierVSMarshaller());
		webServiceTemplate.setUnmarshaller(EvolveFreightCarrierVSMarshaller());
		String url = labelDao.getEnvPropByName("getEvolveFreightCarrier.url");
		log.info("Inside EvolveFreightCarrierVSConfig: URL is "+url);
		webServiceTemplate.setDefaultUri(url);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(EvolveFreightCarrierVSHttpComponentsMessageSender());
		webServiceTemplate.setInterceptors(new ClientInterceptor[] {soapMessageHandler});
		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender EvolveFreightCarrierVSHttpComponentsMessageSender() throws KeyManagementException, NoSuchAlgorithmException {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		httpComponentsMessageSender.setHttpClient(customMWSSLConfiguration(userName, userPassword, null));
		return httpComponentsMessageSender;
	}

}