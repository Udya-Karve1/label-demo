package com.label.webservice;

import javax.xml.bind.JAXBElement;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import getLdapPersonVS.wsdl.GetLdapPerson;
import getLdapPersonVS.wsdl.GetLdapPersonRequest;
import getLdapPersonVS.wsdl.GetLdapPersonResponse;
import getLdapPersonVS.wsdl.Results;

public class LdapPersonVSClient extends WebServiceGatewaySupport {

	private static final Log log = LogFactory.getLog(LdapPersonVSClient.class);

	@SuppressWarnings("unchecked")
	public Results call(String employeeId) {
		GetLdapPerson ldapPerson = new GetLdapPerson();
		GetLdapPersonRequest request = new GetLdapPersonRequest();
		request.getId().add(employeeId);
		ldapPerson.setGetLdapPersonRequest(request);
		
		getLdapPersonVS.wsdl.ObjectFactory of = new getLdapPersonVS.wsdl.ObjectFactory();
		Results result = null;
		try {
			JAXBElement<GetLdapPersonResponse> obj = (JAXBElement<GetLdapPersonResponse>)getWebServiceTemplate().marshalSendAndReceive(of.createGetLdapPerson(ldapPerson));
			GetLdapPersonResponse response = (GetLdapPersonResponse)obj.getValue();
			result = response.getGetLdapPersonResponse().getValue().getResults().get(0);
		} catch (Exception e) {
			log.error("Problem getting LDAP user for " + employeeId, e);
		}

		return result;
	}
}
