package com.label.mapper;

import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.label.domain.AvgCostXref;
import com.label.domain.CodeName;
import com.label.domain.Country;
import com.label.domain.Label;
import com.label.domain.LabelField;
import com.label.domain.Job;
import com.label.domain.JobLoad;
import com.label.domain.JobLoadLabel;
import com.label.domain.LabelMap;
import com.label.domain.LabelPackagingType;
import com.label.domain.LabelPrintAudit;
import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelPrinter;
import com.label.domain.LabelType;
import com.label.domain.LabelTypeField;
import com.label.domain.MoistureSensitivityLevel;
import com.label.domain.User;
import com.label.domain.Warehouse;
import com.label.domain.WmsType;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.UpdateLabelSearch;
import com.label.form.UpdateUserSearch;
import com.label.form.UpdateWarehouseSearch;

@Component
public class LabelDao {

	private static final Log log = LogFactory.getLog(LabelDao.class);

	@Autowired
	LabelMapper labelMapper;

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
		if (user.getOperationList() != null) {
			for (CodeName operation : user.getOperationList()) {
				labelMapper.insertUserOperation(user.getId(), operation.getId(), user.getCreateUser().getId());
			}
		}
	}

	public void updateUserSettings(User user) {
		labelMapper.updateUser(user);
	}

	public void updateUser(User user) {
		labelMapper.updateUser(user);
		labelMapper.deleteAllUserOperations(user.getId());
		if (user.getOperationList() != null) {
			for (CodeName operation : user.getOperationList()) {
				labelMapper.insertUserOperation(user.getId(), operation.getId(), user.getUpdateUser().getId());
			}
		}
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
		System.out.println("warehouse data"+warehouse);
		labelMapper.insertWarehouse(warehouse);
	//	System.out.println("VALUES -  -" +warehouse.getId()+"--"+warehouse.getPackagingType().getId()+"--"+ warehouse.getAverageLabelRate());
		/*if (warehouse.getPackagingType() != null) { 
			warehouse.getPackagingType().setCreateUser(warehouse.getCreateUser());
			labelMapper.insertAvgCostXref(warehouse.getId(),warehouse.getPackagingType().getId(), warehouse.getAverageLabelRate(),warehouse.getCreateUser().getId()); 
			}
		 
	}*/
	}
		public void insertAvgCostXref(Integer warehouseId, Integer packagingTypeId, Double averageCost,Integer userId) {
			
				labelMapper.insertAvgCostXref(warehouseId,packagingTypeId, averageCost,userId); 
				
		}
		public List<AvgCostXref> getavgXCostByWarehouseId(Integer id) {
			System.out.println("warehouse data"+id);
			return labelMapper.getavgXCostByWarehouseId(id);
		}
	
	  public void updateWarehouse(Warehouse warehouse) {
	  labelMapper.updateWarehouse(warehouse);
	  System.out.println("getting id - " + warehouse.getId());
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
		System.out.println("@@@@@@@@@@@@--INSERT ");
		labelMapper.insertLabelPackagingType(labelPackagingType);
		Integer id = labelPackagingType.getId(); /*
						 * labelMapper.getLabelPackagingTypeId(labelPackagingType.getPackagingTypeName()
						 * ,labelPackagingType.getCreateUser().getId());
						 */
		System.out.println("@@@@@@@@@@@@2 " + labelPackagingType.getActiveFl());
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
		// System.out.println("********************"+job);
		 return labelMapper.getJobId(deliveryNo,deliveryLineNo,user);
	 }
	/* alps enhancement for label printer ***/
	 
	public List<LabelPrinter> getLabelPrinterList()
	{ 
		return labelMapper.getLabelPrinterList();
	} 
	public void insertLabelPrinter(LabelPrinter labelPrinter)
	{
		labelMapper.insertLabelPrinter(labelPrinter);
	}
	public LabelPrinter getLabelPrinterbyId(Integer labelPrinterId) {
		return labelMapper.getLabelPrinterbyId(labelPrinterId);
	}
	public List<LabelPrinter> getActiveLabelPrinter() {
		return labelMapper.getActiveLabelPrinter();
	}
	public void updateLabelPrinter(LabelPrinter labelPrinter) 
	{
	labelMapper.updateLabelPrinter(labelPrinter);
	}
	 
	public void deleteLabelPrinter(Integer labelPrinterId) 
	{
	labelMapper.deleteLabelPrinter(labelPrinterId);
	}
	
	/*apls enhancement for label job history***/
	public List<Job> getJobHistList()
	{ 
		return labelMapper.getJobHistList();
	} 
	public void insertJobHist(Job job)
	{
		System.out.println("job dao" +job +"////" +job.getId());
		
		int i =labelMapper.insertJobHist(job.getId(),job.getCreateUser().getId());
		System.out.println("inside job hist dao" + i );
	}
	 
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
		 System.out.println("job load" +jobLoad);
		 return labelMapper.insertJobLoad(jobLoad);  
	 }
	 public void insertJobLoadLabel(JobLoadLabel jobLoadLabel)
	 {
		 System.out.println("in insertJobLoadLabel"+jobLoadLabel);
		 labelMapper.insertJobLoadLabel(jobLoadLabel);  
	 }
	 public Integer getJobLoadId(JobLoad jobLoad, Integer labelId)
	 {
		 System.out.println("getting l0oad id ------> ");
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
		 System.out.println("WAREHOUSE ID"+ warehouse.getId());
		 	return labelMapper.getPackagingTypesbyWarehouseId(warehouse.getId());
	 }
	 
	 public List<Double> getAvgRate(Integer packagingId, Integer warehouseId){
		 return labelMapper.getAvgRate(packagingId,warehouseId);
	 }

}