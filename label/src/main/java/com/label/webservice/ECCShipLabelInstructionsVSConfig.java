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
import com.label.domain.EnvironmentProperty;
import com.label.mapper.LabelDao;
import com.label.springconfig.YAMLConfig;

@Configuration
public class ECCShipLabelInstructionsVSConfig extends CustomSSLConfiguration{
	
	private static final Log log = LogFactory.getLog(ECCShipLabelInstructionsVSConfig.class);

	@Autowired
	LabelDao labelDao;
	
	@Autowired
	private YAMLConfig yamlConfig; //QC59903
	
	@Autowired
	SOAPMessageHandler soapMessageHandler;
	

	@Value("${ECCShipLabelInstructionsVSUser}") 
	private String userName;
	  
	@Value("${ECCShipLabelInstructionsVSPassword}") 
	private String userPassword;
	 
	
	@Bean
	public Jaxb2Marshaller marshaller() {
		Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
		// this is the package name specified in the <generatePackage> specified in pom.xml
		marshaller.setContextPath("getECCShipLabelInstructions.wsdl");
		return marshaller;
	}

	@Bean
	@RequestScope
	public ECCShipLabelInstructionsVSClient ECCShipLabelInstructionsVSClient() throws KeyManagementException, NoSuchAlgorithmException {
		ECCShipLabelInstructionsVSClient webServiceTemplate = new ECCShipLabelInstructionsVSClient();
		webServiceTemplate.setMarshaller(marshaller());
		webServiceTemplate.setUnmarshaller(marshaller());
		String url = labelDao.getEnvPropByName("getECCShipLabelInstructions.url");
		log.info("Inside ECCShipLabelInstructionsVSConfig: URL is "+url);
		webServiceTemplate.setDefaultUri(url);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(httpComponentsMessageSender());
		webServiceTemplate.setInterceptors(new ClientInterceptor[] {soapMessageHandler});
		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender httpComponentsMessageSender() throws KeyManagementException, NoSuchAlgorithmException {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		//QC59903 taking userName and Password from Environment Property table.
		String tier =  yamlConfig.getEnvironment();
		EnvironmentProperty userName = labelDao.getEnvPropByTierAndName(tier, "ECCShipLabelInstructionsVSUser");
		EnvironmentProperty userPassword = labelDao.getEnvPropByTierAndName(tier, "ECCShipLabelInstructionsVSPassword");
		httpComponentsMessageSender.setHttpClient(customMWSSLConfiguration(userName.getValue(), userPassword.getValue(), null));
		return httpComponentsMessageSender;
	}

}
