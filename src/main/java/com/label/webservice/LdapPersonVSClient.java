package com.label.webservice;

import java.io.IOException;

import javax.xml.bind.JAXBElement;
import javax.xml.soap.MimeHeaders;
import javax.xml.transform.TransformerException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.client.core.WebServiceMessageCallback;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.saaj.SaajSoapMessage;
import org.springframework.ws.transport.TransportConstants;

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
			JAXBElement<GetLdapPersonResponse> obj = (JAXBElement<GetLdapPersonResponse>)getWebServiceTemplate().marshalSendAndReceive(of.createGetLdapPerson(ldapPerson), new WebServiceMessageCallback() {
				
				@Override
				public void doWithMessage(WebServiceMessage message) throws IOException, TransformerException {
					SaajSoapMessage soapMsg = (SaajSoapMessage)message;
					MimeHeaders headers = soapMsg.getSaajMessage().getMimeHeaders();
					if (!ObjectUtils.isEmpty(headers.getHeader(TransportConstants.HEADER_SOAP_ACTION))) {
						headers.removeHeader(TransportConstants.HEADER_SOAP_ACTION);;
					}
					
				}
			});
			GetLdapPersonResponse response = (GetLdapPersonResponse)obj.getValue();
			result = response.getGetLdapPersonResponse().getValue().getResults().get(0);
		} catch (Exception e) {
			log.error("Inside LdapPersonVSClient.call error occurred for employee " + employeeId);
			e.printStackTrace();
		}

		return result;
	}
}
