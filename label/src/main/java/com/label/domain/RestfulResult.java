package com.label.domain;

import java.util.ArrayList;
import java.util.List;

import oracle.jdbc.driver.Message;


public class RestfulResult {

	
	 private Object result;
	    private Boolean checkFlag;
		private List<Message> messages = new ArrayList<Message>();
		
		public Boolean getCheckFlag() {
			return checkFlag;
	    }

		public void setCheckFlag(Boolean checkFlag) {
			this.checkFlag = checkFlag;
		}

	    public Object getResult() {
	        return result;
	    }

	    public void setResult(Object result) {
	        this.result = result;
	    }

	    public List<Message> getMessages() {
	        return messages;
	    }

	    public void setMessages(List<Message> messages) {
	        this.messages = messages;
	    }


	    public Message addMessage(Message message) {
	        messages.add(message);
	        return message;
	    }

}
