/**
 * 
 */
package com.label.webservice;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

import javax.net.ssl.SSLContext;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.HttpClient;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContexts;
import org.springframework.ws.transport.http.HttpComponentsMessageSender.RemoveSoapHeadersInterceptor;

/**
 * This class is for configuring any custom specifications
 * for making call to MW services.
 * In order to configure another SSL for making calls to 
 * another service, the existing method should be configured 
 * in a generic manner to  
 *
 */
public class CustomSSLConfiguration {
	
	private static final Log log = LogFactory.getLog(CustomSSLConfiguration.class);
	
	private static String[] MW_AZURE_TLS_VERSIONS = {"TLSv1.2", "TLSv1.1", "TLSv1"};
	
	public static HttpClient customMWSSLConfiguration(String userName, String userPassword, String[] tls) throws KeyManagementException, NoSuchAlgorithmException {
		
		log.info("Inside CustomSSLConfiguration.customMWSSLConfiguration");
		
		SSLContext sslContext = SSLContexts.custom().build();
		
		if(null == tls || tls.length == 0) {
			tls = MW_AZURE_TLS_VERSIONS;
		}
        SSLConnectionSocketFactory sslConnectionSocketFactory = new SSLConnectionSocketFactory(sslContext,
                        tls, null, SSLConnectionSocketFactory.getDefaultHostnameVerifier());
        
        RemoveSoapHeadersInterceptor removeSoapHeaderInterceptor = new RemoveSoapHeadersInterceptor();
        
        CloseableHttpClient httpClient = HttpClients
						                .custom()
						                .setSSLSocketFactory(sslConnectionSocketFactory)
						                .addInterceptorFirst(removeSoapHeaderInterceptor)
						                .setDefaultCredentialsProvider(credentialsProvider(userName, userPassword))
						                .disableContentCompression()
						                .build();
		return httpClient;
	}
	
	public static BasicCredentialsProvider credentialsProvider(String userName, String userPassword) {
		
		BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
		credentialsProvider.setCredentials(AuthScope.ANY, usernamePasswordCredentials(userName, userPassword));
		
		return credentialsProvider;
	}
	
	public static UsernamePasswordCredentials usernamePasswordCredentials(String userName, String userPassword) {
		// pass the user name and password to be used
		return new UsernamePasswordCredentials(userName, userPassword);
	}
	

}
