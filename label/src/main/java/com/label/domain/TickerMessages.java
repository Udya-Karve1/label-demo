package com.label.domain;

import org.codehaus.jackson.annotate.JsonIgnoreProperties;
import org.codehaus.jackson.annotate.JsonProperty;

import com.fasterxml.jackson.annotation.JsonSetter;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TickerMessages {

	@JsonSetter("ID")
    private String id;

    @JsonSetter("APP_NAME")
    private String appName;

    @JsonSetter("URGENT")
    private String urgent;

    @JsonSetter("MESSAGE_SMRY")
    private String messageSummary;

    @JsonSetter("TIER")
    private String tier;

    @JsonSetter("MESSAGE_DESCR")
    private String messagedescription;

    @JsonSetter("CREATED_BY")
    private String createdBy;

    @JsonSetter("CREATED_BY_NAME")
    private String createdByName;

    @JsonSetter("UPDATED_BY")
    private String updatedBy;

    @JsonSetter("UPDATED_BY_NAME")
    private String updatedByName;

    @JsonSetter("START_TIME")
    private String startTime;

    @JsonSetter("END_TIME")
    private String endTime;

    @JsonSetter("CREATE_DATE")
    private String createDate;

    @JsonSetter("UPDATE_DATE")
    private String updatedate;
    
    
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAppName() {
		return appName;
	}
	public void setAppName(String appName) {
		this.appName = appName;
	}
	public String getUrgent() {
		return urgent;
	}
	public void setUrgent(String urgent) {
		this.urgent = urgent;
	}
	public String getMessageSummary() {
		return messageSummary;
	}
	public void setMessageSummary(String messageSummary) {
		this.messageSummary = messageSummary;
	}
	public String getTier() {
		return tier;
	}
	public void setTier(String tier) {
		this.tier = tier;
	}
	public String getMessagedescription() {
		return messagedescription;
	}
	public void setMessagedescription(String messagedescription) {
		this.messagedescription = messagedescription;
	}
	public String getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}
	public String getCreatedByName() {
		return createdByName;
	}
	public void setCreatedByName(String createdByName) {
		this.createdByName = createdByName;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	public String getUpdatedByName() {
		return updatedByName;
	}
	public void setUpdatedByName(String updatedByName) {
		this.updatedByName = updatedByName;
	}
	public String getStartTime() {
		return startTime;
	}
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	public String getEndTime() {
		return endTime;
	}
	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}
	public String getCreateDate() {
		return createDate;
	}
	public void setCreateDate(String createDate) {
		this.createDate = createDate;
	}
	public String getUpdatedate() {
		return updatedate;
	}
	public void setUpdatedate(String updatedate) {
		this.updatedate = updatedate;
	}
    
    
}