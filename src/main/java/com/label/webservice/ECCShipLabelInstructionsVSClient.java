package com.label.webservice;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINST;
import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;

public class ECCShipLabelInstructionsVSClient extends WebServiceGatewaySupport {
	
	private static final Log log = LogFactory.getLog(ECCShipLabelInstructionsVSClient.class);

	public ZLOG301ECCTOWBSSHPINSTResponse call(String delivery, String line) {
		log.info("Inside ECCShipLabelInstructionsVSClient.call");
		ZLOG301ECCTOWBSSHPINST request = new ZLOG301ECCTOWBSSHPINST();
		request.setIVBELN(delivery);
		request.setIPOSNR(line);
		ZLOG301ECCTOWBSSHPINSTResponse response = null;
		try {
			response = (ZLOG301ECCTOWBSSHPINSTResponse) getWebServiceTemplate().marshalSendAndReceive(request);
		} catch (Exception e) {
			log.error("Inside ECCShipLabelInstructionsVSClient.call error occurred for delivery "+delivery);
			e.printStackTrace();
		}
		return response;
	}
}
