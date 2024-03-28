package com.label.domain;

import java.util.List;

import org.codehaus.jackson.annotate.JsonIgnoreProperties;
import org.codehaus.jackson.annotate.JsonSetter;

import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SysNotifyDocResponse {
	 @JsonProperty("Messages")
	 private List<TickerMessages> messages;
	 
	 @JsonSetter("Messages")
	    public void setMessages(List<TickerMessages> messages) {
	        this.messages = messages;
	    }

	    public List<TickerMessages> getMessages() {
	        return messages;
	    }

	   

}
