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
public class LdapPersonVSConfig  extends CustomSSLConfiguration{
	
	private static final Log log = LogFactory.getLog(LdapPersonVSConfig.class);

	@Autowired
	LabelDao labelDao;
	
	@Autowired
	SOAPMessageHandler soapMessageHandler;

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
	@RequestScope
	public LdapPersonVSClient LdapPersonVSClient() throws KeyManagementException, NoSuchAlgorithmException {
		LdapPersonVSClient webServiceTemplate = new LdapPersonVSClient();
		webServiceTemplate.setMarshaller(LdapPersonVSMarshaller());
		webServiceTemplate.setUnmarshaller(LdapPersonVSMarshaller());
		String url = labelDao.getEnvPropByName("getLdapPerson.url");
		log.info("Inside LdapPersonVSConfig: URL is "+url);
		webServiceTemplate.setDefaultUri(url);
		// set a HttpComponentsMessageSender which provides support for basic authentication
		webServiceTemplate.setMessageSender(LdapPersonVSHttpComponentsMessageSender());
		webServiceTemplate.setInterceptors(new ClientInterceptor[] {soapMessageHandler});

		return webServiceTemplate;
	}

	@Bean
	public HttpComponentsMessageSender LdapPersonVSHttpComponentsMessageSender() throws KeyManagementException, NoSuchAlgorithmException {
		HttpComponentsMessageSender httpComponentsMessageSender = new HttpComponentsMessageSender();
		// set the basic authorization credentials
		httpComponentsMessageSender.setHttpClient(customMWSSLConfiguration(userName, userPassword, null));
		return httpComponentsMessageSender;
	}

}
