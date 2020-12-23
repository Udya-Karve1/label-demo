package com.label.webservice;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;

import getEvolveFreightCarrierVS.wsdl.ZPTPCARRIERFREIGHT;
import getEvolveFreightCarrierVS.wsdl.ZPTPCARRIERFREIGHTResponse;

public class EvolveFreightCarrierVSClient extends WebServiceGatewaySupport {
	
	private static final Log log = LogFactory.getLog(EvolveFreightCarrierVSClient.class);
	
	public ZPTPCARRIERFREIGHTResponse call(String deliveryNo) {
		System.out.println(" Inside evolve call to ZPTPCARRIERFREIGHTResponse...");
		try {
			ZPTPCARRIERFREIGHT request = new ZPTPCARRIERFREIGHT();
			request.setDELIVERY(deliveryNo);
			return (ZPTPCARRIERFREIGHTResponse) getWebServiceTemplate().marshalSendAndReceive(request);
		} catch (Exception e) {
			log.error("Problem getting Evolve freight for delivery " + deliveryNo, e);
		}
		return null;
	}
}