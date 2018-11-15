package com.label.webservice;

import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import getLdapPersonVS.wsdl.GetLdapPersonRequest;
import getLdapPersonVS.wsdl.GetLdapPersonResponse;

public class LdapPersonVSClient extends WebServiceGatewaySupport {

	public GetLdapPersonResponse call(String url, String employeeId) {
		GetLdapPersonRequest request = new GetLdapPersonRequest();
		request.getId().add(employeeId);
		
		GetLdapPersonResponse response = (GetLdapPersonResponse) getWebServiceTemplate().marshalSendAndReceive(url, request);

		return response;
	}
}
