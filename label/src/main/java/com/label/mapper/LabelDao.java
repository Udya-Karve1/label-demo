package com.label.mapper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.label.domain.ApprovedPart;
import com.label.domain.ApprovedPartType;
import com.label.domain.AvgCostPerLoad;
import com.label.domain.AvgCostXref;
import com.label.domain.CodeName;
import com.label.domain.Country;
import com.label.domain.CustomerSHC;
import com.label.domain.DateCodeStartDates;
import com.label.domain.EnvironmentProperty;
import com.label.domain.FacilityStation;
import com.label.domain.FacilityStationCategory;
import com.label.domain.FacilityStationCategoryType;
import com.label.domain.FacilityType;
import com.label.domain.Job;
import com.label.domain.JobAudit;
import com.label.domain.JobData;
import com.label.domain.JobHistoryStatus;
import com.label.domain.JobLoad;
import com.label.domain.JobLoadLabel;
import com.label.domain.JobProcessAuditType;
import com.label.domain.JobStatusType;
import com.label.domain.Label;
import com.label.domain.LabelFacility;
import com.label.domain.LabelField;
import com.label.domain.LabelMap;
import com.label.domain.LabelPackagingType;
import com.label.domain.LabelPrintAudit;
import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelPrinter;
import com.label.domain.LabelPrinterCategory;
import com.label.domain.LabelSerialNoAttrib;
import com.label.domain.LabelType;
import com.label.domain.LabelTypeField;
import com.label.domain.MoistureSensitivityLevel;
import com.label.domain.PrinterCategoryType;
import com.label.domain.PrinterMaintainanceDetails;
import com.label.domain.PrinterType;
import com.label.domain.ReportData;
import com.label.domain.SHCType;
import com.label.domain.StationType;
import com.label.domain.User;
import com.label.domain.UserPackTypePrinterXref;
import com.label.domain.Warehouse;
import com.label.domain.WmsType;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.LabelReportSearchFilter;
import com.label.form.PrintLabelSearch;
import com.label.form.PrinterMaintainanceSearch;
import com.label.form.UpdateLabelSearch;
import com.label.form.UpdateUserSearch;
import com.label.form.UpdateWarehouseSearch;
import com.label.model.PrintLabel;
import com.label.springconfig.YAMLConfig;
import com.label.domain.JobProcessAudit;
import com.label.form.JobHistoryStatusSearch;
import com.label.form.JobProcessAuditSearch;

//import oracle.net.aso.j;

@Component
public class LabelDao {

	private static final Log log = LogFactory.getLog(LabelDao.class);

	@Autowired
	LabelMapper labelMapper;
	
	@Autowired
	private YAMLConfig yamlConfig;

	public CodeName getUserRoleByCode(String code, Integer languageId) {
		return labelMapper.getUserRoleByCode(code, languageId);
	}

	public List<CodeName> getUserRoleList(Integer languageId) {
		return labelMapper.getUserRoleList(languageId);
	}

	public CodeName getLanguageByCode(String code) {
		return labelMapper.getLanguageByCode(code);
	}

	public List<CodeName> getLanguageList() {
		return labelMapper.getLanguageList();
	}

	public CodeName getManufacturerByCode(String code) {
		return labelMapper.getManufacturerByCode(code);
	}

	public List<CodeName> getManufacturerList() {
		return labelMapper.getManufacturerList();
	}

	public Warehouse getWarehouseByCode(String code) {
		return labelMapper.getWarehouseByCode(code);
	}

	public List<Warehouse> getWarehouseList() {
		return labelMapper.getWarehouseList();
	}
	//QC45708-ALPS - Add an Active_FL column to the warehouse table
	public List<Warehouse> getWarehouseListByActiveFlag() {
		return labelMapper.getWarehouseListByActiveFlag();
	}


	public MoistureSensitivityLevel getMoistureSensitivityLevelByCode(String code) {
		return labelMapper.getMoistureSensitivityLevelByCode(code);
	}

	public List<MoistureSensitivityLevel> getMoistureSensitivityLevelList() {
		return labelMapper.getMoistureSensitivityLevelList();
	}

	public Country getCountryByCode(String code) {
		return labelMapper.getCountryByCode(code);
	}

	public List<Country> getCountryList() {
		return labelMapper.getCountryList();
	}

	public LabelType getLabelTypeByCode(String code, Integer languageId) {
		return labelMapper.getLabelTypeByCode(code, languageId);
	}

	public List<LabelType> getLabelTypeList(Integer languageId) {
		return labelMapper.getLabelTypeList(languageId);
	}

	public CodeName getLabelMapTypeByCode(String code, Integer languageId) {
		return labelMapper.getLabelMapTypeByCode(code, languageId);
	}

	public List<CodeName> getLabelMapTypeList(Integer languageId) {
		return labelMapper.getLabelMapTypeList(languageId);
	}

	public List<CodeName> getOperationList(Integer languageId) {
		return labelMapper.getOperationList(languageId);
	}

	public List<LabelTypeField> getLabelTypeFieldList(Integer labelTypeId, Integer languageId) {
		return labelMapper.getLabelTypeFieldList(labelTypeId, languageId);
	}

	public User getAuthenticatedlUser() {
		try {
			return this.getUserByAvnetGlobalUserId(SecurityContextHolder.getContext().getAuthentication().getName(),
					CodeName.LANGUAGE_ENGLISH_ID);
		} catch (Exception e) {
			log.error("Problem getting authenticate user - " + e.getLocalizedMessage());
		}
		return null;
	}

	public User getUserByAvnetGlobalUserId(String avnetGlobalUserId, Integer languageId) {
		User user = labelMapper.getUserByAvnetGlobalUserId(avnetGlobalUserId, languageId);
		if (user != null) {
			user.setOperationList(labelMapper.getPermissionsByUserId(user.getId(), user.getLanguage().getId()));
		}
		return user;
	}

	public List<CodeName> getPermissionsByUserId(int id, Integer languageId) {
		return labelMapper.getPermissionsByUserId(id, languageId);
	}

	public void insertUser(User user) {
		labelMapper.insertUser(user);
		/* commented for QC44423
		 * if (user.getOperationList() != null) { for (CodeName operation :
		 * user.getOperationList()) { labelMapper.insertUserOperation(user.getId(),
		 * operation.getId(), user.getCreateUser().getId()); } }
		 */
	}

	public void updateUserSettings(User user) {
		labelMapper.updateUser(user);
	}

	public void updateUser(User user) {
		labelMapper.updateUser(user);
		/* commented for QC44423
		 * labelMapper.deleteAllUserOperations(user.getId()); if
		 * (user.getOperationList() != null) { for (CodeName operation :
		 * user.getOperationList()) { labelMapper.insertUserOperation(user.getId(),
		 * operation.getId(), user.getUpdateUser().getId()); } }
		 */
	}

	public void updateUserLstLoginDate(Integer id) {
		labelMapper.updateUserLstLoginDate(id);
	}

	public List<Label> searchLabels(UpdateLabelSearch updateLabelSearch) {
		return labelMapper.searchLabels(updateLabelSearch);
	}

	public void insertLabel(Label label) {
		labelMapper.insertLabel(label);
		if (label.getLabelFieldList() != null && label.getLabelFieldList().size() > 0) {
			for (LabelField labelField : label.getLabelFieldList()) {
				labelField.setCreateUser(label.getCreateUser());
				labelField.setLabel(label);
				labelMapper.insertLabelField(labelField);
			}
		}
		if (label.getPackagingTypeList() != null && label.getPackagingTypeList().size() > 0) {
			for (LabelPackagingType labelPackagingType : label.getPackagingTypeList()) {
				labelPackagingType.setCurrentLabel(label);
				labelPackagingType.setCreateUser(label.getCreateUser());
				labelMapper.insertLabelPackagingTypeRef(labelPackagingType.getId(), label.getId(),
						label.getCreateUser().getId());
			}
		}
	}

	public void updateLabel(Label label) {
		// Add diff logic for history
		// Label curLabel = this.getLabel(label.getId());

		labelMapper.updateLabel(label);
		List<Integer> fieldId = labelMapper.getLabelFieldId(label.getId());
		for(int field:fieldId) {
			labelMapper.deleteLabelFromAuditByLabelId(field);	
		}
		
		labelMapper.deleteLabelFieldsByLabelId(label.getId());
		labelMapper.deletePackagingTypeRef(label.getId());
		if (label.getLabelFieldList() != null && label.getLabelFieldList().size() > 0) {
			for (LabelField labelField : label.getLabelFieldList()) {
				labelField.setCreateUser(label.getUpdateUser());
				labelField.setLabel(label);
				labelMapper.insertLabelField(labelField);
			}
		}
		if (label.getPackagingTypeList() != null && label.getPackagingTypeList().size() > 0) {
			for (LabelPackagingType labelPackagingType : label.getPackagingTypeList()) {
				labelPackagingType.setCurrentLabel(label);
				labelPackagingType.setCreateUser(label.getUpdateUser());
				labelMapper.insertLabelPackagingTypeRef(labelPackagingType.getId(), label.getId(),
						label.getUpdateUser().getId());
			}
		}

	}

	public Label getLabel(Integer labelId, Integer languageId) {
		Label label = labelMapper.getLabel(labelId, languageId);
		if (label != null) {
			label.setLabelFieldList(labelMapper.getLabelFieldList(labelId, languageId));
			label.setPackagingTypeList(labelMapper.getPackagingTypesbyLabelId(labelId));
			label.setLabelMapList(labelMapper.getLabelMapList(labelId, languageId)); //QC53326
		}
		return label;
	}

	public List<LabelPackagingType> getPackagingTypesbyLabelId(Integer labelId) {
		return labelMapper.getPackagingTypesbyLabelId(labelId);
	}

	public List<LabelField> getLabelFieldListByLabelId(Integer labelId, Integer languageId) {
		return labelMapper.getLabelFieldList(labelId, languageId);
	}

	public List<LabelMap> getLabelMapList(Integer labelId, Integer languageId) {
		return labelMapper.getLabelMapList(labelId, languageId);
	}

	public Integer getLabelMapId(Integer labelId, Integer labelMapTypeId, String labelMapValueTx) {
		return labelMapper.getLabelMapId(labelId, labelMapTypeId, labelMapValueTx);
	}

	public void insertLabelMap(LabelMap labelMap) {
		labelMapper.insertLabelMap(labelMap);
	}

	public void deleteLabelMap(Integer labelMapId) {
		labelMapper.deleteLabelMap(labelMapId);
	}

	public void insertLabelPrintHistoryDelivery(LabelPrintHistDelivery labelPrintHistDelivery) {
		labelMapper.insertLabelPrintHistoryDelivery(labelPrintHistDelivery);
	}

	public List<LabelPrintHistDelivery> getLabelPrintHistDelivery(LabelPrintHistorySearch search) {
		return labelMapper.getLabelPrintHistDelivery(search);
	}

	public List<User> searchUsers(UpdateUserSearch updateUserSearch) {
		return labelMapper.searchUsers(updateUserSearch);
	}

	public List<Warehouse> searchWarehouse(UpdateWarehouseSearch updateWarehouseSearch) {
		return labelMapper.searchWarehouse(updateWarehouseSearch);
	}

	public void insertWarehouse(Warehouse warehouse) {
		
		labelMapper.insertWarehouse(warehouse);
	
	}
		public void insertAvgCostXref(Integer warehouseId, Integer packagingTypeId, Double averageCost,Integer userId) {
			
				labelMapper.insertAvgCostXref(warehouseId,packagingTypeId, averageCost,userId); 
				
		}
		public List<AvgCostXref> getavgXCostByWarehouseId(Integer id) {
			
			return labelMapper.getavgXCostByWarehouseId(id);
		}
	
	  public void updateWarehouse(Warehouse warehouse) {
	  labelMapper.updateWarehouse(warehouse);
	  
	  labelMapper. deleteAvgCostXref(warehouse.getId());
	  }

	/*
	 * public void insertAvgTable(Integer packagingTypeId, Double
	 * averageCost,Integer userId) {
	 * labelMapper.insertAvgTable(packagingTypeId,averageCost,userId,); }
	 */
	  public void updateAvgCostXref(Integer warehouseId, Integer packagingTypeId, Double averageCost)
	  {
		  
		  labelMapper.updateAvgCostXref(warehouseId, packagingTypeId, averageCost);
	  }
	 
	/* ALPS Enhancements: DAO methods for LABEL PACKAGING TYPE */
	public List<LabelPackagingType> getLabelPackagingTypes() {
		return labelMapper.getAllPackagingType();
	}

	public LabelPackagingType getLabelPackagingTypeById(Integer packagingTypeId) {
		return labelMapper.getPackagingTypebyId(packagingTypeId);
	}

	public void insertLabelPackagingType(LabelPackagingType labelPackagingType) {
		
		labelMapper.insertLabelPackagingType(labelPackagingType);
		Integer id = labelPackagingType.getId(); /*
						 * labelMapper.getLabelPackagingTypeId(labelPackagingType.getPackagingTypeName()
						 * ,labelPackagingType.getCreateUser().getId());
						 */
		
		labelMapper.insertAvgTable(labelPackagingType.getId(), labelPackagingType.getAverageCost(), labelPackagingType.getCreateUser().getId());
	}

	public void updateLabelPackagingType(LabelPackagingType labelPackagingType) {
		labelMapper.updateLabelPackagingType(labelPackagingType);
		//labelMapper.deleteAvgCost(labelPackagingType.getId());
		//System.out.println("la la la a la"+ labelPackagingType + "--" + labelPackagingType.getId() + labelPackagingType.getCreateUser().getId());
	//	labelMapper.insertAvgTable(labelPackagingType.getId(), labelPackagingType.getAverageCost(), labelPackagingType.getUpdateUser().getId());
	}

	public void deleteLabelPackagingType(Integer packagingTypeId) {
		labelMapper.deleteAvgCost(packagingTypeId);
		labelMapper.deletePackagingType(packagingTypeId);
	}

	public List<LabelPackagingType> getActiveLabelPackagingTypes() {
		return labelMapper.getActivePackagingType();
	}

	public List<Label> getLabelByPackagingType(Integer packagingTypeId) {
		return labelMapper.getLabelByPackagingType(packagingTypeId);
	}
	/* ALPS ENHANCEMENTS: DAO METHODS FOR LABEL JOB MAINTENANCE */

	 public List<Job> getJobList()
	 {
		 return labelMapper.getJobList();
	 } 
	 public void insertJob(Job job)
	 {  
		 labelMapper.insertJob(job);
	 }
	 public void updateJob(Job job) {
	 labelMapper.updateJob(job); }
	 
	 public void deleteJob(Integer jobId) {
	 labelMapper.deleteJob(jobId); }
	 
	 public int getJobId(String deliveryNo,String deliveryLineNo,Integer user)
	 {
		
		 return labelMapper.getJobId(deliveryNo,deliveryLineNo,user);
	 }
	/* alps enhancement for label printer ***/
	 
	public List<LabelPrinter> getLabelPrinterList()
	{ 
		return labelMapper.getLabelPrinterList();
	} 
	//QC54847
	public List<LabelPrinterCategory> getLabelPrinterCategoryList()
	{ 
		return labelMapper.getLabelPrinterCategoryList();
	}
	
	public List<LabelFacility> getLabelFacilityList()
	{ 
		return labelMapper.getLabelFacilityList();
	}
	
	public List<FacilityStationCategory> getFacilityStationCategoryList()
	{ 
		return labelMapper.getFacilityStationCategoryList();
	}
	
	public List<FacilityStation> getFacilityStationList()
	{ 
		return labelMapper.getFacilityStationList();
	}
	
	public void insertLabelPrinter(LabelPrinter labelPrinter)
	{
		labelMapper.insertLabelPrinter(labelPrinter);
	}
	public LabelPrinter getLabelPrinterbyId(Integer labelPrinterId) {
		return labelMapper.getLabelPrinterbyId(labelPrinterId);
	}
	
	//QC#54847
	public LabelPrinterCategory getLabelPrinterCategoryById(Integer categoryId) {
		LabelPrinterCategory obj = labelMapper.getLabelPrinterbyCategoryId(categoryId);
		return obj;
	}
	
	//QC#54847
	public LabelFacility getFacilityById(Integer facilityId) {
		LabelFacility obj = labelMapper.getFacilityById(facilityId);
		return obj;
	}
	
	//QC#54847
	public FacilityStationCategory getFacilityStationCategoryRecordById(Integer facilityStnCtgId) {
		FacilityStationCategory obj = labelMapper.getFacilityStationCategoryRecordById(facilityStnCtgId);
		return obj;
	}
	
	//QC#54847
	public FacilityStation getFacilityStationRecordById(Integer facilityStnId) {
		FacilityStation obj = labelMapper.getFacilityStationRecordById(facilityStnId);
		return obj;
	}
	
//	QC#60794
	public LabelPrinter getLabelPrinterbyName(String printerName) {
		return labelMapper.getLabelPrinterbyName(printerName);
	}
//	QC#60794
	
	public List<LabelPrinter> getActiveLabelPrinter() {
		return labelMapper.getActiveLabelPrinter();
	}
	public void updateLabelPrinter(LabelPrinter labelPrinter) 
	{
	labelMapper.updateLabelPrinter(labelPrinter);
	}
	
//	 QC#60794
	public Integer checkLabelPrinterHistory(Integer labelPrinterId) {
		return labelMapper.checkLabelPrinterHistory(labelPrinterId);
	}
	
	public Integer checkLabelPrinter(Integer categoryId) {
		return labelMapper.checkInLabelPrinter(categoryId);
	}
	
	public Integer checkLabelPrinterFacilityColumn(Integer facilityId) {
		return labelMapper.checkInLabelPrinterFacility(facilityId);
	}
	
	public Integer checkLabelPrinterStationColumn(Integer stationId) {
		return labelMapper.checkInLabelPrinterStationId(stationId);
	}
	
	public Integer checkLabelPrinterStationCategory(Integer stationCategoryId) {
		return labelMapper.checkInLabelPrinterStationCtgId(stationCategoryId);
	}
	
	public void updateLabelPrinterActiveFlag(Integer labelPrinterId, String activeFl) {
		labelMapper.updateLabelPrinterActiveFlag(labelPrinterId, activeFl);
	}
	
	public void updatePrinterCategoryActiveFlag(Integer categoryId, String activeFl) {
		labelMapper.updatePrinterCategoryActiveFlag(categoryId, activeFl);
	}
	
	public void updateFacilityActiveFlag(Integer facilityId, String activeFl) {
		labelMapper.updateFacilityActiveFlag(facilityId, activeFl);
	}
	
	public void updateStationActiveFlag(Integer stationId, String activeFl) {
		labelMapper.updateStationActiveFlag(stationId, activeFl);
	}
	
	public void updateStationCategoryActiveFlag(Integer stationCategoryId, String activeFl) {
		labelMapper.updateStationCategoryActiveFlag(stationCategoryId, activeFl);
	}
	
	
//	 QC#60794
	
	public void deleteLabelPrinter(Integer labelPrinterId) 
	{
	labelMapper.deleteLabelPrinter(labelPrinterId);
	}
	
	public void deletePrinterCategory(Integer printerCategoryId) 
	{
	labelMapper.deletePrinterCategoryById(printerCategoryId);
	}
	
	public void deleteFacilityRecordById(Integer facilityId) 
	{
	labelMapper.deleteFacilityRecordById(facilityId);
	}
	
	public void deleteFacilityStationCtgRecord(Integer facilityStnCtgId) 
	{
	labelMapper.deleteFacilityStnCtgRecordById(facilityStnCtgId);
	}
	
	public void deleteFacilityStationRecord(Integer facilityStnId) 
	{
	labelMapper.deleteFacilityStnRecordById(facilityStnId);
	}
	
	
	
//	QC- 48067
	public void deleteWarehouse(Integer id) {
		labelMapper.deleteAvgCostXref(id);
		labelMapper.deleteWarehouse(id);
	}
//  QC 48067
	public Integer getUsersCountByWarehouseId(Integer id) {
		return labelMapper.getUsersCountByWarehouseId(id);
	}
	/*apls enhancement for label job history***/
	public List<Job> getJobHistList()
	{ 
		return labelMapper.getJobHistList();
	} 
//	public void insertJobHist(Job job)
//	{
//		
//		
//		int i =labelMapper.insertJobHist(job.getId(),job.getCreateUser().getId());
//		
//	}
	 
	// DD: 41527 start
	public void insertJobHist(Job job, Integer userId, String site)
	{
		int i =labelMapper.insertJobHist(job.getId(),job.getCreateUser().getId(),userId,site);
	}
	 
	public void insertJobAudit(JobAudit jobAudit)
	{
		Date date = new Date();
		if (jobAudit.getOrigCompDt()==null) {
			jobAudit.setOrigCompDt(date);
		}
		if (jobAudit.getNewCompDt()==null) {
			jobAudit.setNewCompDt(date);
		}
		int i =labelMapper.insertJobAudit(jobAudit);
	}
	
	public void updateJobHistCompDateSecDiff(Date newCompDt, Integer jobId) 
	{
	labelMapper.updateJobHistCompDateSecDiff(newCompDt,jobId);
	}
	// DD: 41527 end
	
	public void updateJobHist(Job Job) 
	{
	labelMapper.updateJobHist(Job);
	}
	 
	public void deleteLabelJobHist(Integer JobId) 
	{
	labelMapper.deleteJobHist(JobId); 
	}
	
	 public List<WmsType> getWMSTypeList()
	 {
		return labelMapper.getWMSTypeList();
	 }
	 public WmsType getWMSTypebyId(String wmsTypeCd) {
			return labelMapper.getWMSTypebyId(wmsTypeCd);
		}
	 
	 public int insertJobLoad(JobLoad jobLoad)
	 {
		 return labelMapper.insertJobLoad(jobLoad);  
	 }
	 public void insertJobLoadLabel(JobLoadLabel jobLoadLabel)
	 {
		 labelMapper.insertJobLoadLabel(jobLoadLabel);  
	 }
	 public Integer getJobLoadId(JobLoad jobLoad, Integer labelId)
	 {
		 return labelMapper.getJobLoadId(jobLoad,labelId);
	 }
	 
	 public Job getOpenJobByUser(User user) {
		 Job openJob = null;
		 List<Job> openJobs = labelMapper.getOpenJobByUser(user);
		 if(openJobs != null && openJobs.size() >0) {
			 openJob = openJobs.get(0);
			 List<JobLoad> jobLoads = labelMapper.getjobLoadByJob(openJob);
			 for(JobLoad jobLoad : jobLoads) {
				 List<JobLoadLabel> jobLoadLabels = labelMapper.getjobLoadLabelByJobLoad(jobLoad);
				 if(jobLoadLabels != null && jobLoadLabels.size() > 0) {
					 jobLoad.setJobLoadLabelList(jobLoadLabels); 
				 }
				 
			 }
			 if(jobLoads != null && jobLoads.size() > 0) {
				 openJob.setJobLoadList(jobLoads);
			 }
		 }
		 return openJob;
		 
	 }
	 // QC 41341
	 public List<JobLoadLabel> getPrintedLabelInfo(String deliveryNo) {
		 List<JobLoadLabel> printedLabels = labelMapper.getPrintedLabelInfo(deliveryNo);
		 if(null!=printedLabels && printedLabels.size()>0)
			 return printedLabels;
		 else return null;
		 
	 }
	// QC 41341
	 public List<JobLoadLabel> getPrintedLabelInfoByJob(String deliveryNo) {
		 List<JobLoadLabel> printedLabels = labelMapper.getPrintedLabelInfoByJob(deliveryNo);
		 if(null!=printedLabels && printedLabels.size()>0)
			 return printedLabels;
		 else return null;
		 
	 }
	 //pr:qc:42585
	 public List<JobLoad> getPrintedLoadInfo(String deliveryNo) {
		 List<JobLoad> printedLoads = labelMapper.getPrintedLoadInfo(deliveryNo);
		 if(null!=printedLoads && printedLoads.size()>0)
			 return printedLoads;
		 else return null;
		 
	 }
	 public List<JobLoad> getPrintedLoadInfoByJob(String deliveryNo) {
		 List<JobLoad> printedLoads = labelMapper.getPrintedLoadInfoByJob(deliveryNo);
		 if(null!=printedLoads && printedLoads.size()>0)
			 return printedLoads;
		 else return null;
		 
	 }
	 public List<Object> getJobData(Integer JobId, Integer JobLoadId)
	 {
		 return labelMapper.getJobData(JobId, JobLoadId);
		 
	 }

	 public List<JobLoad> getjobLoadByJob(Job job){
		 return labelMapper.getjobLoadByJob(job);
	 }
	 public List<JobLoadLabel> getjobLoadLabelByJobLoad(JobLoad jobLoad)
	 {
		 return labelMapper.getjobLoadLabelByJobLoad(jobLoad);
	}
	 public Integer saveLabelFieldAudit(LabelPrintAudit labelPrintAudit) {
		 return labelMapper.insertLabelFieldAudit(labelPrintAudit);
	 }
	 
	 public List<LabelPrintAudit> getLabelPrintAudits(){
		 return labelMapper.getLabelFieldAudits();
	}
	 public Integer deleteLabelPrintAuditByJob(Integer jobId) {
		 return labelMapper.deleteLabelPrintAuditByJob(jobId);
	 }
	
	 public void deleteJobLoad(Integer JobId) 
		{
		labelMapper.deleteJobLoad(JobId); 
		}
	 public void deleteJobLoadLabel(Integer JobLoadId) 
	{
		labelMapper.deleteJobLoadLabel(JobLoadId); 
		}
	 public List<JobLoad> getDublicateJobLoads(JobLoad jobLoad, Integer labelId)
	 {
		 return labelMapper.getDublicateJobLoads(jobLoad,labelId);
	 }
	 
	 public List<LabelTypeField> getLabelTypeFields(Integer languageId){
		 return labelMapper.getLabelTypeFields(languageId);
	 }
	 
	 public void insertLabelTypeField(LabelTypeField labelTypeField) {
			labelMapper.insertLabelTypeField(labelTypeField);
	}
	 public LabelTypeField getLabelTypeFieldById(Integer languageId,Integer labelTypeFieldId) {
			return labelMapper.getLabelTypeFieldById(languageId,labelTypeFieldId);
	}
	 public void updateLabelTypeField(LabelTypeField labelTypeField) {
			labelMapper.updateLabelTypeField(labelTypeField);
	}
	 public void deleteLabelTypeField(Integer labelTypeFieldId) {
			labelMapper.deleteLabelTypeField(labelTypeFieldId);
	}
	 public List<Label> getLabelByLabelTypeField(Integer labelTypeFieldId) {
			return labelMapper.getLabelByLabelTypeField(labelTypeFieldId);
		}
	 public List<LabelPackagingType> getPackagingTypesbyWarehouseId(Warehouse warehouse) {
		 	return labelMapper.getPackagingTypesbyWarehouseId(warehouse.getId());
	 }
	 
	 public List<Double> getAvgRate(Integer packagingId, Integer warehouseId){
		 return labelMapper.getAvgRate(packagingId,warehouseId);
	 }
	 public List<AvgCostPerLoad> getAvgCostLoadPerLabel(String loadId, Integer warehouseId,Integer jobId) {
		 return labelMapper.getAvgCostLoadPerLabel(loadId, warehouseId,jobId);
	 }
	
	// DC : 41084 
	// Modified this method as a part of QC #44840
	public List<ReportData> getReportOne(LabelReportSearchFilter searchFilter) {
		
		//return labelMapper.getReportOne(searchFilter); 
		
		String tier =  yamlConfig.getEnvironment();
		//System.out.println("Env---->"+tier);
		
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "ReportDeployTime");
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yy HH:mm");
		Date checkDate;
		List<ReportData> reportData = new ArrayList<ReportData>();
		try {
			if (environmentProperty != null) {
					if (environmentProperty.getValue() != null || !environmentProperty.getValue().equals("")) {
					//System.out.println("ENVProp---->"+environmentProperty.getValue());
					checkDate = dateFormat.parse(environmentProperty.getValue());
					//System.out.println("date---->"+checkDate.toString());
		
					Date startDate = searchFilter.getFromdatepicker();
					Date endDate = searchFilter.getTodatepicker();
					
					
//					System.out.println("Start date---->"+startDate.toString());
//					System.out.println("End date---->"+endDate.toString());
					
					if (startDate.before(checkDate) && endDate.before(checkDate)) {
						//System.out.println("1st");
						return labelMapper.getReportOne(searchFilter); 
					}
					
					else if (startDate.after(checkDate) && endDate.after(checkDate)) {
						//System.out.println("2nd");
						return labelMapper.getReportOneNew(searchFilter);
					}
					
					else if (startDate.before(checkDate) && endDate.after(checkDate)) {
						
						//System.out.println("3rd");
						searchFilter.setTodatepicker(checkDate);
						reportData = labelMapper.getReportOne(searchFilter);
						
						searchFilter.setFromdatepicker(checkDate);
						searchFilter.setTodatepicker(endDate);
						reportData.addAll(labelMapper.getReportOneNew(searchFilter));
					}
				
				}
			}
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			log.error(e.getMessage());
			return reportData;
		}
		return reportData;
		
	}
	
	// DC : 41084 
	// Modified this method as a part of QC #44840
	public List<ReportData> getReportTwo(LabelReportSearchFilter searchFilter) {
		
		//return labelMapper.getReportTwo(searchFilter); 
		
		String tier =  yamlConfig.getEnvironment();
		//System.out.println("Env---->"+tier);
		
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "ReportDeployTime");
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yy HH:mm");
		Date checkDate;
		List<ReportData> reportData = new ArrayList<ReportData>();
		try {
			if (environmentProperty != null) {
					if (environmentProperty.getValue() != null || !environmentProperty.getValue().equals("")) {
					//System.out.println("ENVProp---->"+environmentProperty.getValue());
					checkDate = dateFormat.parse(environmentProperty.getValue());
					//System.out.println("date---->"+checkDate.toString());
		
					Date startDate = searchFilter.getFromdatepicker();
					Date endDate = searchFilter.getTodatepicker();
					
					
//					System.out.println("Start date---->"+startDate.toString());
//					System.out.println("End date---->"+endDate.toString());
					
					if (startDate.before(checkDate) && endDate.before(checkDate)) {
						//System.out.println("1st");
						return labelMapper.getReportTwo(searchFilter); 
					}
					
					else if (startDate.after(checkDate) && endDate.after(checkDate)) {
						//System.out.println("2nd");
						return labelMapper.getReportTwoNew(searchFilter);
					}
					
					else if (startDate.before(checkDate) && endDate.after(checkDate)) {
						
						//System.out.println("3rd");
						searchFilter.setTodatepicker(checkDate);
						reportData = labelMapper.getReportTwo(searchFilter);
						
						searchFilter.setFromdatepicker(checkDate);
						searchFilter.setTodatepicker(endDate);
						reportData.addAll(labelMapper.getReportTwoNew(searchFilter));
					}
				
				}
			}
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			log.error(e.getMessage());
			return reportData;
		}
		return reportData;
		
	}
	
	// DC : 41084 
	// Modified this method as a part of QC #44840
	public List<ReportData> getReportThree(LabelReportSearchFilter searchFilter) {
		
//		return labelMapper.getReportThree(searchFilter); 
		
		String tier =  yamlConfig.getEnvironment();
		//System.out.println("Env---->"+tier);
		
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "ReportDeployTime");
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yy HH:mm");
		Date checkDate;
		List<ReportData> reportData = new ArrayList<ReportData>();
		try {
			if (environmentProperty != null) {
					if (environmentProperty.getValue() != null || !environmentProperty.getValue().equals("")) {
			;		//System.out.println("ENVProp---->"+environmentProperty.getValue());
					checkDate = dateFormat.parse(environmentProperty.getValue());
					//System.out.println("date---->"+checkDate.toString());
		
					Date startDate = searchFilter.getFromdatepicker();
					Date endDate = searchFilter.getTodatepicker();
					
					
//					System.out.println("Start date---->"+startDate.toString());
//					System.out.println("End date---->"+endDate.toString());
					
					if (startDate.before(checkDate) && endDate.before(checkDate)) {
						//System.out.println("1st");
						return labelMapper.getReportThree(searchFilter); 
					}
					
					else if (startDate.after(checkDate) && endDate.after(checkDate)) {
						//System.out.println("2nd");
						return labelMapper.getReportThreeNew(searchFilter);
					}
					
					else if (startDate.before(checkDate) && endDate.after(checkDate)) {
						
						//System.out.println("3rd");
						searchFilter.setTodatepicker(checkDate);
						reportData = labelMapper.getReportThree(searchFilter);
						
						searchFilter.setFromdatepicker(checkDate);
						searchFilter.setTodatepicker(endDate);
						reportData.addAll(labelMapper.getReportThreeNew(searchFilter));
					}
				
				}
			}
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			log.error(e.getMessage());
			return reportData;
		}
		return reportData;
		
	} 
	
	// DC :41084 
	// Modified this method as a part of QC #44840
	public List<ReportData> getReportFour(Date fromdate,Date todate, String selectedWarehouses) {
		
		//return labelMapper.getReportFour(fromdate,todate); 
		
		String tier =  yamlConfig.getEnvironment();
		//System.out.println("Env---->"+tier);
		
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "ReportDeployTime");
		
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MMM-yy HH:mm");
		Date checkDate;
		List<ReportData> reportData = new ArrayList<ReportData>();
		try {
			if (environmentProperty != null) {
					if (environmentProperty.getValue() != null || !environmentProperty.getValue().equals("")) {
					//System.out.println("ENVProp---->"+environmentProperty.getValue());
					checkDate = simpleDateFormat.parse(environmentProperty.getValue());
					//System.out.println("date---->"+checkDate.toString());
		
					
					
//					System.out.println("Start date---->"+fromdate.toString());
//					System.out.println("End date---->"+todate.toString());
					
					if (fromdate.before(checkDate) && todate.before(checkDate)) {
						//System.out.println("1st");
						return labelMapper.getReportFour(fromdate,todate,selectedWarehouses); 
					}
					
					else if (fromdate.after(checkDate) && todate.after(checkDate)) {
						//System.out.println("2nd");
						
						return labelMapper.getReportFourNew(fromdate,todate,selectedWarehouses);
					}
					
					else if (fromdate.before(checkDate) && todate.after(checkDate)) {
						
						//System.out.println("3rd");
						reportData = labelMapper.getReportFour(fromdate,checkDate,selectedWarehouses);
						List<ReportData> newReportData = labelMapper.getReportFourNew(checkDate,todate,selectedWarehouses);
						if (reportData == null || reportData.size()<1) {
							reportData.addAll(newReportData);
							return reportData;
						}
						else if (newReportData == null || newReportData.size()<1) {
							return reportData;
						}
						else {
							final List<ReportData> reportDataFinalList = reportData;
							
							for (ReportData data : newReportData) {
								int index = IntStream.range(0, reportData.size()).filter(i -> reportDataFinalList.get(i).getLabelName().
										equalsIgnoreCase(data.getLabelName())).findFirst().orElse(-1);
								if (index != -1) {
									int totalPrintCount =Integer.parseInt(reportData.get(index).getTotalPrintCount()) + Integer.parseInt(data.getTotalPrintCount());
									reportData.get(index).setTotalPrintCount(Integer.toString(totalPrintCount));
									reportData.get(index).setLastPrintDate(data.getLastPrintDate());
								}
								else {
									reportData.add(data);
								}
								
							}
							
						}
						
					}
				
				}
			}
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			log.error(e.getMessage());
			return reportData;
		}
		return reportData;
	} 
	
	// DC : 41084 
	public List<ReportData> getLabelPackage() {
		return labelMapper.getLabelPackage(); 
	}
	 //pr :
	public List<Label> getshccode0000(String shcCode){
		return labelMapper.getshccode0000(shcCode);
	}
	
	//DD: 41527 start
	public List<JobData> getOpenJobsData() {
		return labelMapper.getOpenJobsData(); 
	} 
	 
	public Job getAllOpenJob(String jobId, String deliveryNo, String deliveryLineNo) {
		 Job openJob = null;
		 List<Job> openJobs = labelMapper.getAllOpenJob(jobId,deliveryNo,deliveryLineNo);
		 if(openJobs != null && openJobs.size() >0) {
			 openJob = openJobs.get(0);
			 List<JobLoad> jobLoads = labelMapper.getjobLoadByJob(openJob);
			 for(JobLoad jobLoad : jobLoads) {
				 List<JobLoadLabel> jobLoadLabels = labelMapper.getjobLoadLabelByJobLoad(jobLoad);
				 if(jobLoadLabels != null && jobLoadLabels.size() > 0) {
					 jobLoad.setJobLoadLabelList(jobLoadLabels); 
				 }
				 
			 }
			 if(jobLoads != null && jobLoads.size() > 0) {
				 openJob.setJobLoadList(jobLoads);
			 }
		 }
		 return openJob;
		 
	 }
	
	public List<JobData> getJobsOverXMin(Integer xMin) {
		return labelMapper.getJobsOverXMin(xMin); 
	}  
	
	public JobData getJobDataByJobId(Integer jobId) {
		return labelMapper.getJobDataByJobId(jobId); 
	} 
	
	public Job getJobById(Integer jobId) {
		return labelMapper.getJobById(jobId); 
	} 
	//DD: 41527 end
	
	// SNOW Automation Code Changes
	public String getServiceNowUrl() {
		String tier =  yamlConfig.getEnvironment();
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "SNOW-URL"); 
		return environmentProperty.getValue();
	}
	public String getServiceNowUserName() {
		String tier =  yamlConfig.getEnvironment();
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "SNOW-UserName"); 
		return environmentProperty.getValue();
	}
	public String getServiceNowPassword() {
		String tier =  yamlConfig.getEnvironment();
		EnvironmentProperty environmentProperty = labelMapper.getEnvPropByTierAndName(tier, "SNOW-Password"); 
		return environmentProperty.getValue();
	}
	
	public String getEnvPropByName(String property) {
		String tier =  yamlConfig.getEnvironment();
		log.info("Inside LabelDao.getEnvPropByName: tier: "+tier+": property name: "+property);
		EnvironmentProperty environmentProperty = null;
		String envPropertyVal = "";
		try {
			environmentProperty = labelMapper.getEnvPropByTierAndName(tier, property);
			if(null != environmentProperty) {
				envPropertyVal = environmentProperty.getValue();
			}
		} catch (Exception e) {
			log.error("Inside LabelDao.getEnvPropByName: Error when fetching value for environment property from db: "+e.getMessage());
		}
		log.info("Inside LabelDao.getEnvPropByName: property value: "+envPropertyVal);
		return envPropertyVal;
	}
	
	//QC49750 ALPS Ticker code
	public String getTickerEnvPropByName(String property) {
		String tier =  yamlConfig.getEnvironment();
		EnvironmentProperty environmentProperty = null;
		String envPropertyVal = "";
		try {
			environmentProperty = labelMapper.getEnvPropByTierAndName(tier, property);
			if(null != environmentProperty) {
				envPropertyVal = environmentProperty.getValue();
			}
		} catch (Exception e) {
			log.error("Inside LabelDao.getEnvPropByName: Error when fetching value for environment property from db: "+e.getMessage());
		}
		return envPropertyVal;
	}
	//QC49750 ALPS Ticker code
	
	//QC47469
	public List<EnvironmentProperty> getEnvProperty() {
		return labelMapper.getEnvProperty();
	}
	
	public void updateEnvProperty(EnvironmentProperty environmentProperty) {
		labelMapper.updateEnvProperty(environmentProperty);
	}
	
	public void insertEnvProperty(EnvironmentProperty environmentProperty) {
		labelMapper.insertEnvProperty(environmentProperty);
	}
	public EnvironmentProperty getEnvPropByTierAndName(String tier, String name) {
		return labelMapper.getEnvPropByTierAndName(tier, name);
	}
	//QC#49325
	public List<Label> getLabelWHS(String userWarehouse){
		return labelMapper.getLabelWHS(userWarehouse);
	}
	public Integer getWHSLabelId(String labelName){
		return labelMapper.getWHSLabelId(labelName);
	}
//	QC49345 start 
	public List<DateCodeStartDates> getDateCodeStartDatesList()
	{ 
		List<DateCodeStartDates> dateCodeStartDates = labelMapper.getDateCodeStartDatesList();
		for(DateCodeStartDates date: dateCodeStartDates ) {
			SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");
			date.setFormatDate(format.format(date.getStartingDate()));
		}
		return dateCodeStartDates;
	}
	public void insertDateCodeStartDate(DateCodeStartDates startDate)
	{
		labelMapper.insertDateCodeStartDate(startDate);
	}
	public void updateDateCodeStartDate(DateCodeStartDates startDate) 
	{
	labelMapper.updateDateCodeStartDate(startDate);
	}
	public DateCodeStartDates getDateCodeStartDateById(Integer id) {
		return labelMapper.getDateCodeStartDateById(id);
	}
	public DateCodeStartDates getDateCodeStartDateByYear(String year) {
		return labelMapper.getDateCodeStartDateByYear(year);
	}
	public void deleteDateCodeStartDate(Integer id) 
	{
		labelMapper.deleteDateCodeStartDate(id);
	}
//	QC49345 end 
//QC#49333 - Serialization
	public LabelSerialNoAttrib getLabelSerialNoAttrib(Integer labelId) {
		return labelMapper.getLabelSerialNoAttrib(labelId);
	}
	public void insertLabelSerialNoAttrib(LabelSerialNoAttrib serialNoAttrib)
	{
		labelMapper.insertLabelSerialNoAttrib(serialNoAttrib);
	}
	public void updateLabelSerialNoAttrib(LabelSerialNoAttrib serialNoAttrib) 
	{
	labelMapper.updateLabelSerialNoAttrib(serialNoAttrib);
	}
	
	public long getLabelSerialNoAttribSequence() 
	{
		return labelMapper.getLabelSerialNoAttribSequence();
	}

	// QC49333 Handling Re Print start
	public List<LabelPrintHistDelivery> getLabelPrintHistDeliveryList(String caseIdentifier, String deliveryNo, String deliveryLineNo) 
	{ 
		List<LabelPrintHistDelivery> labelPrintHistDelivery = labelMapper.getLabelPrintHistDeliveryList(caseIdentifier, deliveryNo, deliveryLineNo);
		for(LabelPrintHistDelivery printHistDelivery: labelPrintHistDelivery ) {
			SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss");
			printHistDelivery.setDateTime(format.format(printHistDelivery.getCreateDt()));
		}
		return labelPrintHistDelivery;
//		return labelMapper.getLabelPrintHistDeliveryByLoadNo(caseIdentifier, deliveryNo, deliveryLineNo); 
	}
	public LabelPrintHistDelivery getLabelPrintHistDeliveryById(Integer id) 
	{ 
		return labelMapper.getLabelPrintHistDeliveryById(id); 
	}
		// QC49333 Handling Re Print end
	//QC44423 start
		public List<ApprovedPart> getApprovedPartsList()
		{ 
			return labelMapper.getApprovedParts();
		} 
		public ApprovedPart getApprovedPartById(Integer approvedPartId) {
			return labelMapper.getApprovedPartById(approvedPartId);
		}
		public void insertApprovedPart(ApprovedPart approvedPart)
		{
			labelMapper.insertApprovedPart(approvedPart);
		}
		public void updateApprovedPart(ApprovedPart approvedPart) 
		{
		labelMapper.updateApprovedPart(approvedPart);
		}
		public void deleteApprovedPart(Integer approvedPart) 
		{
		labelMapper.deleteApprovedPart(approvedPart);
		}
		public List<JobProcessAuditType> getJobProcessAuditType()
		{ 
			return labelMapper.getJobProcessAuditType();
		}
		public JobProcessAuditType getAuditTypeById(Integer processAuditTypeId) {
			return labelMapper.getAuditTypeById(processAuditTypeId);
		}
		public void insertAuditType(JobProcessAuditType jobProcessAuditType)
		{
			labelMapper.insertAuditType(jobProcessAuditType);
		}
		public void updateAuditType(JobProcessAuditType jobProcessAuditType) 
		{
		labelMapper.updateAuditType(jobProcessAuditType);
		}
		public void deleteAuditType(Integer processAuditTypeId) 
		{
		labelMapper.deleteAuditType(processAuditTypeId);
		}
		public List<ApprovedPartType> getApprovedPartTypeList()
		{
		return labelMapper.getApprovedPartTypeList();
		}
		public void insertApprovedPartType(ApprovedPartType approvedPartType)
		{
		labelMapper.insertApprovedPartType(approvedPartType);
		}
		public void updateApprovedPartType(ApprovedPartType approvedPartType)
		{
		labelMapper.updateApprovedPartType(approvedPartType);
		}

		public void deleteApprovedPartType(Integer approvedPartTypeId)
		{
		labelMapper.deleteApprovedPartType(approvedPartTypeId);
		}
		public ApprovedPartType getApprovedbyId(Integer approvedPartTypeId) {
		return labelMapper.getApprovedbyId(approvedPartTypeId);
		}
//		QC44423 start SHC Type CRUD
		public List<SHCType> getSHCTypeList()
		{ 
			List<SHCType> shcTypeList = labelMapper.getSHCTypeList();
			ApprovedPartType approvedPartType = null;
			for(SHCType shcType: shcTypeList) {
				approvedPartType = null;
				if(shcType.getApprovedPartTypeId() != null) {
					approvedPartType = getApprovedbyId(shcType.getApprovedPartTypeId());
					if(approvedPartType != null) {
						shcType.setApprovedPartTypeNameTx(approvedPartType.getPartTypeName());
					}					
				} else {
					shcType.setApprovedPartTypeNameTx("");
				}				
			}
			return shcTypeList;
		}
		public void insertSHCType(SHCType shcType)
		{
			labelMapper.insertSHCType(shcType);
		}
		public void updateSHCType(SHCType shcType) 
		{
		labelMapper.updateSHCType(shcType);
		}
		public SHCType getSHCTypeById(Integer shcTypeId) {
			return labelMapper.getSHCTypeById(shcTypeId);
		}
		public void deleteSHCType(Integer shcTypeId) 
		{
		labelMapper.deleteSHCType(shcTypeId);
		}
//		QC44423 end SHC Type CRUD
//		QC44423 start Job Status Type CRUD
		public List<JobStatusType> getJobStatusTypeList()
		{ 
			return labelMapper.getJobStatusTypeList();
		}
		public void insertJobStatusType(JobStatusType jobStatusType)
		{
			labelMapper.insertJobStatusType(jobStatusType);
		}
		public void updateJobStatusType(JobStatusType jobStatusType) 
		{
		labelMapper.updateJobStatusType(jobStatusType);
		}
		public JobStatusType getJobStatusTypeById(Integer jobStatusId) {
			return labelMapper.getJobStatusTypeById(jobStatusId);
		}
		public void deleteJobStatusType(Integer jobStatusId) 
		{
		labelMapper.deleteJobStatusType(jobStatusId);
		}
		public List<CustomerSHC> getCustomerSHCsList()
	    {
	        return labelMapper.getCustomerSHCs();
	    }
	    public void updateCustomerSHC(CustomerSHC customerSHC)
	    {
	    labelMapper.updateCustomerSHC(customerSHC);
	    }
	    public CustomerSHC getCustomerSHCByID(Integer customerSHCID) {
	        return labelMapper.getCustomerSHCByID(customerSHCID);
	    }
	    public void insertCustomerSHC(CustomerSHC customerSHC)
	    {
	        labelMapper.insertCustomerSHC(customerSHC);
	    }
	    public void deleteCustomerSHC(Integer customerSHCID)
	    {
	    labelMapper.deleteCustomerSHC(customerSHCID);
	    }

	  //QC44423 end SHC Type CRUD
		
	    public int getJobIdLM(String deliveryNo,String loadNo,int userId,String labelType)
	    {
	   return labelMapper.getJobIdLM(deliveryNo,loadNo,userId,labelType);
	    }
	    public int getLabelIdLM(String labelName)
	    {
	   int labelTypeId= labelMapper.getLabelTypeIdLM(LabelType.LABELING_MACHINE);
	   return labelMapper.getLabelIdLM(labelName,labelTypeId);
	    }
	    public int getPackagingTypeIdLM(String packageName)
	    {
	   return labelMapper.getPackagingTypeIdLM(packageName);
	    }
	    public void insertPrintLabel(PrintLabel printLabel) {
			labelMapper.insertPrintLabel(printLabel);
		}
	    public void updatePrintLabel(PrintLabel printLabel) {
			labelMapper.updatePrintLabel(printLabel);
		}
	    public void insertPrintLabelWebsocket(PrintLabel printLabel) {
			labelMapper.insertPrintLabelWebsocket(printLabel);
		}
	    public List<Integer> getActiveApprovedPartTypeId()
	    {
	        return labelMapper.getActiveApprovedPartTypeId();
	    }
	    public List<ApprovedPartType> getAllApprovedPartType(){
	    	return labelMapper.getAllApprovedPartType();
	    }
	    public List<Integer> getActiveCustomerSHCId()
	    {
	        return labelMapper.getActiveCustomerSHCId();
	    }
	    public PrintLabel getAOIRecord(int id)
	    {
	        PrintLabel printLabel =  labelMapper.getAOIRecord(id);
	        return printLabel;
	        
	    }
	    //QC44423 JobProcess Audit
	    public List<JobProcessAuditType> getFullProcessAuditList() {
	        return labelMapper.getFullProcessAuditList();
	    }
	    public List<JobProcessAudit> getJobProcessAudittable(JobProcessAuditSearch jobProcessAuditSearch) {
	        return labelMapper.getJobProcessAudittable(jobProcessAuditSearch);
	        
	    }
	    
	    public List<PrinterMaintainanceDetails> getPrinterDetailsExporttocsv(PrinterMaintainanceSearch printerMaintainanceSearch) {
	        return labelMapper.getPrinterMaintanaceDetails(printerMaintainanceSearch);
	        
	    }
	    
	    
	    
	 /*   public List<LabelPrinter> getLabelPrinterList1()
		{ 
			return labelMapper.getLabelPrinterList();
		}
	    
	    public List<LabelPrinter> getPrinterMaintainsDetails(PrinterMaintainanceSearch printerMaintainanceSearch) {
	    	
	    	return labelMapper.getJobPrinterMaintainsDetails(printerMaintainanceSearch);
	    } */
	    
	    //QC44423 JobProcess Audit ends
	    //QC44423 Veoneer Part
	    public List<String> getCustomerSHCCode(String shcId)
	      {
	          return labelMapper.getCustomerSHCCode(shcId);
	      }
	    public ApprovedPart getVeoneerPartNumbers(String partNumber,String mfgCode, String customerPartNo,String supplierCode) //QC52909
		{ 
	 		return labelMapper.getVeoneerPartNumbers(partNumber,mfgCode,customerPartNo,supplierCode);
		} 
	  	public void insertJobHistory(Integer jobId,String loadId ,Integer jobStatusId,Integer userId,String site)
	  	{
	  		int i = labelMapper.insertJobHistory(jobId, loadId,jobStatusId,userId,site);
	  	}
	  	public void insertJobProcessAudit(Integer jobId, Integer userId,Integer processAudit,String notes)
	  	{
	  		int i = labelMapper.insertJobProcessAudit(jobId , userId, processAudit, notes);
	  	}
		//QC44423 Veoneer part ends
	  	
	  	//CR52095
	  	public List<PrintLabel> getLoadnoLabelRecord(String loadNo,String labelFormat, Integer labelType)
	      {
	          return labelMapper.getLoadnoLabelRecord(loadNo,labelFormat, labelType);
	      }
	  	public List<PrintLabel> getLoadnoLRecordTest(String loadNo)
	      {
	          return labelMapper.getLoadnoLRecordTest(loadNo);
	      }
	  	
	  //Job History Status
	  	 public List<JobHistoryStatus> getJobHistoryStatustable(JobHistoryStatusSearch jobHistoryStatusSearch) {
		        return labelMapper.getJobHistoryStatustable(jobHistoryStatusSearch);
		        }
	  	public void updateCurrentStatus(JobHistoryStatus jobHistoryStatus)
		{
		labelMapper.updateCurrentStatus(jobHistoryStatus);
		}
	  	public void insertCancelJobHist(int jobId, Integer userId, String site,int jobStatusId)
		{
			int i =labelMapper.insertCancelJobHist(jobId,userId,site,jobStatusId);
		}
		//QC44423 ends
	  //QC53749 start
	  	public List<ApprovedPart> getActiveApprovedPartList(String partTypeNameTx)
		{
	  		Integer approvedPartTypeId = null;
	  		ApprovedPartType approvedPartType = labelMapper.getApprovedbyPartTypeName(partTypeNameTx);
	  		if(approvedPartType != null) {
	  			approvedPartTypeId = approvedPartType.getApprovedPartTypeId();
	  		}
			return labelMapper.getActiveApprovedPartList(approvedPartTypeId);
		}
	  //QC53749 end
	  //QC#49517 Start
		public List<ReportData> getReportFive(LabelReportSearchFilter searchFilter) {
					return labelMapper.getReportFive(searchFilter); 
		}//QC#49517 End 

		//QC51303 start
		public List<Label> getManualWHSLabelList(String userWarehouseCd) {
			return labelMapper.getManualWHSLabelList(userWarehouseCd); 
		}
		//QC51303 end
		// Added as part of QC#56428 (Start)
		public List<ApprovedPart> getApprovedPartByApprovedPartTypeId(String partTypeNameTx) {
			Integer approvedPartTypeId = null;
			ApprovedPartType approvedPartType = getApprovedbyPartTypeName(partTypeNameTx);
			if (approvedPartType != null) {
				approvedPartTypeId = approvedPartType.getApprovedPartTypeId();
			}
			return labelMapper.getApprovedPartByApprovedPartTypeId(approvedPartTypeId);
		}
	
		public ApprovedPartType getApprovedbyPartTypeName(String partTypeName) {
			return labelMapper.getApprovedbyPartTypeName(partTypeName);
		}
	
		public Integer getLabelPrinterIdFromUserPackTypePrinterXrefTable(Integer userId, Integer packagingTypeId) {
			return labelMapper.getLabelPrinterIdFromUserPackTypePrinterXrefTable(userId, packagingTypeId);
		}

		public Map<String, String> getUserPackTypePrinterXrefList(Integer userId) {
			Map<String, String> map = new HashMap<>();
			List<UserPackTypePrinterXref> list = labelMapper.getUserPackTypePrinterXrefList(userId);
			for (UserPackTypePrinterXref xref : list) {
				LabelPackagingType packagingType = labelMapper.getPackagingTypebyId(xref.getLabelPackagingTypeId());
				LabelPrinter printer = labelMapper.getLabelPrinterbyId(xref.getLabelPrinterId());
				map.put(packagingType.getPackagingTypeName(), printer.getPrinterNm());
			}
			return map;
		}
		public void insertUserPackTypePrinterXref(UserPackTypePrinterXref uptpx) {
			labelMapper.insertUserPackTypePrinterXref(uptpx);
		}
		public void updateUserPackTypePrinterXref(UserPackTypePrinterXref uptpx) {
			labelMapper.updateUserPackTypePrinterXref(uptpx);
		}
		public UserPackTypePrinterXref getUserPackTypePrinterXref(Integer userId, Integer packagingTypeId) {
			return labelMapper.getUserPackTypePrinterXref(userId, packagingTypeId);
		}
		// Added as part of QC#56428 (End)
		//QC60148 start
		public int deletePrintLabelByLoadNo(String loadNumber) {
			return labelMapper.deletePrintLabelByLoadNo(loadNumber);
		}
		public void insertJobProcessAuditTable(Integer jobId, Integer userId,Integer processAudit,String notes)
	  	{
	  		int i = labelMapper.insertJobProcessAuditTable(jobId , userId, processAudit, notes);
	  	}
		//QC60148 end
//QC#60794
	public List<PrinterType> getPrinterTypeFields() {
		// TODO Auto-generated method stub
		return labelMapper.getPrinterTypeFields();
	}
	
	public List<FacilityType> getFacilityFields() {
		// TODO Auto-generated method stub
		return labelMapper.getFacilityFields();
	}
	
	public List<StationType> getStationFields() {
		// TODO Auto-generated method stub
		return labelMapper.getStationFields();
	}
	
	public List<StationType> getStationListByFacility(Integer facilityId) {
		// TODO Auto-generated method stub
		return labelMapper.getStationFieldsByFacility(facilityId);
	}
	
	public List<PrinterCategoryType> getprinterCategoryFields() {
		// TODO Auto-generated method stub
		return labelMapper.getprinterCategoryFields();
	}
	
	public List<FacilityStationCategoryType> getFacilityStnCategoryFields() {
		// TODO Auto-generated method stub
		return labelMapper.getFacilityStnCategoryFields();
	}
	
	//QC#54847
	/*
	 * public List<PrinterType> getPrinterCategoryFields() { // TODO Auto-generated
	 * method stub return labelMapper.getPrinterCategoryFields(); }
	 */
	
	public String getLabelPrinterLocation(Integer printerTypeId) {
		return labelMapper.getLabelPrinterLocation(printerTypeId);
	}
	
	//QC#54847
	public void insertPrinterCategory(LabelPrinterCategory printerCategory)
	{
		labelMapper.insertPrinterCategory(printerCategory);
	}
	public void updateLabelPrinterCategory(LabelPrinterCategory printerCategory) 
	{
		labelMapper.updateLabelPrinterCategory(printerCategory);
	}
	
	public void insertFacilityRecord(LabelFacility labelFacility)
	{
		labelMapper.insertFacilityRecord(labelFacility);
	}
	
	public void insertFacilityStnCtgRecord(FacilityStationCategory facilityStnCtg)
	{
		labelMapper.insertFacilityStnCtgRecord(facilityStnCtg);
	}
	
	public void insertFacilityStationRecord(FacilityStation facilityStn)
	{
		labelMapper.insertFacilityStationRecord(facilityStn);
	}
	
	public void updateFacilityRecord(LabelFacility labelFacility) 
	{
		labelMapper.updateFacilityRecord(labelFacility);
	}
	
	public void updateFacilityStationCtgRecord(FacilityStationCategory facilityStnCtg) 
	{
		labelMapper.updateFacilityStationCtgRecord(facilityStnCtg);
	}
	
	public void updateFacilityStationRecord(FacilityStation facilityStnCtg) 
	{
		labelMapper.updateFacilityStationRecord(facilityStnCtg);
	}
	
}
