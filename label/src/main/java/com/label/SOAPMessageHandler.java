package com.label;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.WebServiceClientException;
import org.springframework.ws.client.support.interceptor.ClientInterceptor;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.transport.context.TransportContext;
import org.springframework.ws.transport.context.TransportContextHolder;
import org.springframework.ws.transport.http.HttpComponentsConnection;

import com.label.mapper.LabelDao;

@Component
public class SOAPMessageHandler  implements ClientInterceptor {
	
	private static final Log log = LogFactory.getLog(SOAPMessageHandler.class);
	
	@Autowired
	LabelDao labelDao;
	
	@Override
	public boolean handleRequest(MessageContext messageContext) throws WebServiceClientException {
		
		log.info("Entering SOAPMessageHandler.handleRequest");
		TransportContext context = TransportContextHolder.getTransportContext();
	    HttpComponentsConnection connection =(HttpComponentsConnection) context.getConnection();
	    String subscriptionKeyNm = labelDao.getEnvPropByName("apim.subscription.key.headerName");
	    String subscriptionKeyValue = labelDao.getEnvPropByName("apim.subscription.key.headerValue");
	    log.info("Inside SOAPMessageHandler.handleRequest, subscriptionKeyNm: "+subscriptionKeyNm+" : subscriptionKeyValue: "+subscriptionKeyValue);
	    try {
	    	log.info("Inside SOAPMessageHandler.handleRequest, url : "+connection.getUri().getPath());
	 		String[] pathArray = connection.getUri().getPath().split("/");
	 		String path = pathArray[pathArray.length-1];
	 		if(StringUtils.isNotBlank(subscriptionKeyNm) && StringUtils.isNotBlank(subscriptionKeyValue)) {
	 			log.info("Inside SOAPMessageHandler.handleRequest, relativePath: "+path);
	 			connection.addRequestHeader(subscriptionKeyNm, subscriptionKeyValue);
	 		}
	    	String soapAction = labelDao.getEnvPropByName(path+".soapaction");
	    	if(StringUtils.isNotBlank(soapAction)){
	    		log.info("Inside SOAPMessageHandler.handleRequest, soapAction: "+soapAction);
	    		connection.addRequestHeader("SOAPAction", soapAction);
	    	}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}

	@Override
	public boolean handleResponse(MessageContext messageContext) throws WebServiceClientException {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean handleFault(MessageContext messageContext) throws WebServiceClientException {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void afterCompletion(MessageContext messageContext, Exception ex) throws WebServiceClientException {
		// TODO Auto-generated method stub

	}

}
