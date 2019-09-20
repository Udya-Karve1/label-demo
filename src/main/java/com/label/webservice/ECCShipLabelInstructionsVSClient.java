package com.label.webservice;

import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINST;
import getECCShipLabelInstructionsVS.wsdl.ZLOG301ECCTOWBSSHPINSTResponse;

public class ECCShipLabelInstructionsVSClient extends WebServiceGatewaySupport {

	public ZLOG301ECCTOWBSSHPINSTResponse call(String delivery, String line) {
		System.out.println("insisde ecc");
		ZLOG301ECCTOWBSSHPINST request = new ZLOG301ECCTOWBSSHPINST();
		request.setIVBELN(delivery);
		request.setIPOSNR(line);

		ZLOG301ECCTOWBSSHPINSTResponse response = (ZLOG301ECCTOWBSSHPINSTResponse) getWebServiceTemplate().marshalSendAndReceive(request);

		return response;
	}
}
