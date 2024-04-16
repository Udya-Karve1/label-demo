package com.label.domain;

import org.codehaus.jackson.annotate.JsonIgnoreProperties;
import org.codehaus.jackson.annotate.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TickerResponse {
	
	 @JsonProperty("sysNotifyDocResponse")
	    private SysNotifyDocResponse sysNotifyDocResponse;

	    public SysNotifyDocResponse getSysNotifyDocResponse() {
	        return sysNotifyDocResponse;
	    }

	    public void setSysNotifyDocResponse(SysNotifyDocResponse sysNotifyDocResponse) {
	        this.sysNotifyDocResponse = sysNotifyDocResponse;
	    }

}
