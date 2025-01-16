package com.label.controller;

import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;
import com.label.fileUpload.FtpHelper;
import com.label.domain.ApprovedPart;
import com.label.domain.ApprovedPartType;
import com.label.domain.AvgCostPerLoad;
import com.label.domain.CodeName;
import com.label.domain.Country;
import com.label.domain.EnvironmentProperty;
import com.label.domain.Job;
import com.label.domain.JobAudit;
import com.label.domain.JobLoad;
import com.label.domain.JobLoadLabel;
import com.label.domain.JobRequest;
import com.label.domain.Label;
import com.label.domain.LabelField;
import com.label.domain.LabelNote;
import com.label.domain.LabelPackagingType;
import com.label.domain.LabelPrintAudit;
import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelPrinter;
import com.label.domain.LabelSerialNoAttrib;
import com.label.domain.LabelType;
import com.label.domain.LabelTypeField;
import com.label.domain.SHCType;
import com.label.domain.User;
import com.label.domain.Job;
import com.label.domain.JobAudit;
import com.label.domain.JobLoad;
import com.label.domain.JobLoadLabel;
import com.label.domain.JobRequest;
import com.label.fileUpload.FtpHelper;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.PrintLabelSearch;
import com.label.form.UpdateLabelSearch;
import com.label.mapper.LabelDao;
import com.label.model.DateCode;
import com.label.model.LabelPrintData;
import com.label.model.LabelRequest;
import com.label.model.LabelResponse;
import com.label.model.PackageData;
import com.label.model.PrintLabel;
import com.label.service.BartenderLabelService;
import com.label.service.DeliveryDataService;
import com.label.service.RedPrairieService;
import com.label.springconfig.YAMLConfig;

@Controller
public class LabelController {

	private static final Log log = LogFactory.getLog(LabelController.class);

	@Autowired
	LabelDao labelDao;

	@Autowired
	DeliveryDataService deliveryDataService;

	@Autowired
	MessageSource messageSource;

	@Autowired
	FtpHelper FtpHelper;

	@Autowired
	BartenderLabelService bartenderLabelService;

	@Autowired
	private YAMLConfig yamlConfig;

	@Autowired
	RedPrairieService redPrairieService;

	@RequestMapping(value = "/")
	public ModelAndView defaultLanding(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null || user.getLabelPrinter() == null
				|| user.getLabelPrinter().getLabelPrinterId() == null) {
			return new ModelAndView("redirect:/admin/userSettings");
		} else {
			return new ModelAndView("redirect:/label/printScreen");
		}
	}

	@RequestMapping(value = "/label/history")
	public ModelAndView labelHistory(Model model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("label/history", params);
	}

	// QC48068 start
	@RequestMapping(value = "/label/getUserWarehouseCode")
	@ResponseBody
	public Map<String, String> getUserWarehouseCode() {
		Map<String, String> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		map.put("warehouseCode", user.getWarehouse().getWmsTypeCd());
		return map;
	}

	// QC48068 end
	@RequestMapping(value = "/label/printScreen")
	public ModelAndView printScreen(ModelMap model) {
		User user = labelDao.getAuthenticatedlUser();
		if (user.getWarehouse() == null || user.getWarehouse().getId() == null || user.getLabelPrinter() == null
				|| user.getLabelPrinter().getLabelPrinterId() == null) {
			// The user must have their warehouse set before they can print a label
			return new ModelAndView("redirect:../admin/userSettings");
		}

		Map<String, Object> params = new HashMap<>();
		params.put("labelTypeList", labelDao.getLabelTypeList(user.getLanguage().getId()));
		params.put("manualWHSLabelList", labelDao.getManualWHSLabelList(user.getWarehouse().getCode()));//QC51303
		params.put("themeTxPath", user.getThemeTxPath());
		params.put("labelPrinterList", labelDao.getActiveLabelPrinter());

		params.put("printerName", user.getLabelPrinter().getPrinterNm());
		params.put("printer", user.getLabelPrinter().getLabelPrinterId());

		if (!StringUtils.equals(yamlConfig.getEnvironment(), "prod")) {
			// makes testing easier so i don't have to enter a value each time
			/*
			 * params.put("delivery", "8008590248"); params.put("deliveryLine", "420");
			 */
		}
		return new ModelAndView("label/print", params);
	}

	@RequestMapping(value = "/label/getCooList")
	@ResponseBody
	public Map<String, Object> getCooList() {
		Map<String, Object> map = new HashMap<>();
		List<Country> countryList = labelDao.getCountryList();
		List<String> countryStringList = new ArrayList<String>();
		for (Country country : countryList) {
			countryStringList.add(country.getName() + " (" + country.getCountryIsoAlpha2Code() + ")");
		}
		map.put("cooList", countryStringList);
		return map;
	}

	@RequestMapping(value = "/label/printSearch")
	@ResponseBody
	public Map<String, Object> printSearch(@ModelAttribute PrintLabelSearch printLabelSearch) {
		System.out.println("printLabelSearch before call:" + printLabelSearch);
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		boolean existingJob = false;
		/*
		 * List<JobLoadLabel> printedLabels=null; List<JobLoadLabel>
		 * printedLabels1=null; List<JobLoadLabel> printedLabels2=new ArrayList<>();
		 */
		List<JobLoad> printedLoads = null;
		List<JobLoad> printedLoads1 = null;
		List<JobLoad> printedLoads2 = new ArrayList<>();
		String tier = yamlConfig.getEnvironment();  //QC53722 
		// QC48068 start
		if (StringUtils.isNotBlank(printLabelSearch.getLoadNumber())){
//				&& !StringUtils.isNotBlank(printLabelSearch.getDelivery())
//				&& !StringUtils.isNotBlank(printLabelSearch.getDeliveryLine())) {//QC49516 removed these 2 conditions so Load Number search always takes precedence
			Map<String, String> doMap = new HashMap<>();
			String delivery = null;
			String line = null;
			doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
			if (doMap.isEmpty()) {
				printLabelSearch.setDelivery("");
				printLabelSearch.setDeliveryLine("");
			} else {
				delivery = doMap.get("do");
				line = doMap.get("line");
				printLabelSearch.setDelivery(delivery);
				printLabelSearch.setDeliveryLine(line);

			}

			map.put("deliveryNumber", delivery);
			map.put("deliveryLineNumber", line);
			map.put("loadNo", printLabelSearch.getLoadNumber()); // QC44423
		}
		// QC48068 end
		System.out.println("printLabelSearch final:" + printLabelSearch);
		if (LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode())
				|| LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())) { // QC44423
			Job openJob = labelDao.getOpenJobByUser(user);
			// Edited for QC44423
			boolean match = true; 
			boolean invalidDOShc=false;
			boolean differentOpenJob=false; //QC52909
			boolean partExists = false;   //QC53722
			LabelPrintData labelPrintData = deliveryDataService.getData(printLabelSearch.getDelivery(),
					printLabelSearch.getDeliveryLine(), user);
			if (labelPrintData == null) {
				errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
						new Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine() },
						user.getLocale()));
			} else {
				// QC#44423
				
				List<String> CustomerSHCId = labelDao.getCustomerSHCCode(labelPrintData.getSpecialHandlingCode()); // QC#44423 VeoneerPart
				// Added as part of QC#56428 (Start)
				SHCType shcType = null;
				String custSHCId = null;
				boolean doSHCHasApprovedPartsList = false;
				if(!CustomerSHCId.isEmpty()) {
					custSHCId = CustomerSHCId.get(0);
					shcType = labelDao.getSHCTypeById(new Integer(custSHCId));
					if(shcType != null) {
						if(shcType.getApprovedPartTypeId() != null) {
							doSHCHasApprovedPartsList = true;
							map.put("approvedPartTypeId", shcType.getApprovedPartTypeId());  //QC53722
						}
					}
				}
				// Added as part of QC#56428 (End)
				
				String veoneerSHCFlag = labelDao.getEnvPropByName("VeoneerSHCFlag");
				System.out.println("DO SHC HAS APPROVED PART LIST : "+doSHCHasApprovedPartsList);
			if (StringUtils.isNotBlank(veoneerSHCFlag) && LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())
						&& (!CustomerSHCId.isEmpty()) && doSHCHasApprovedPartsList) { // CR52789 veoneerSHCFlag
					ApprovedPart approvedPart = new ApprovedPart();
					if (StringUtils.isNotBlank(labelPrintData.getMfgPartNumber())
							&& StringUtils.isNotBlank(labelPrintData.getMfgCode())
							&& StringUtils.isNotBlank(labelPrintData.getCustomerPartNumber())
							&& StringUtils.isNotBlank(labelPrintData.getPoNumber())) { //QC52909
						approvedPart = labelDao.getVeoneerPartNumbers(labelPrintData.getMfgPartNumber(),
								labelPrintData.getMfgCode(), labelPrintData.getCustomerPartNumber(),
								labelPrintData.getPoNumber());
						if (approvedPart != null) {
							//QC53722 start
							partExists = true;
							map.put("approvedPart", approvedPart);
							if(!StringUtils.isBlank(approvedPart.getApprovedPartCd()) && (approvedPart.getApprovedPartCd().equals("A") || approvedPart.getApprovedPartCd().equals("O")) && approvedPart.getActiveFl().equals("Y")) {
								match = true;
								EnvironmentProperty lastXdaysToShow = labelDao.getEnvPropByTierAndName(tier, "LastXDaysToShow");
								EnvironmentProperty refreshRate = labelDao.getEnvPropByTierAndName(tier, "refreshRateForApprovedPartQueueList");
								map.put("approvedPartQueueList", true);
								map.put("lastXdaysToShow", lastXdaysToShow.getValue());
								map.put("shcCode", labelPrintData.getSpecialHandlingCode());
								map.put("refreshRate", refreshRate.getValue());
							}else {
								match = false;
							}
						}else {
							match = false;
							ApprovedPart approvedPart1 = new ApprovedPart();
							approvedPart1.setPartNumber(labelPrintData.getMfgPartNumber());
							approvedPart1.setPartMfgId(labelPrintData.getMfgCode());
							approvedPart1.setCustPartNo(labelPrintData.getCustomerPartNumber());
							approvedPart1.setSupplierCode(labelPrintData.getPoNumber());
							approvedPart1.setActiveFl("N");
							map.put("approvedPart", approvedPart1);
						}
						map.put("partExists", partExists);
						//QC53722 end
					} else {
						match = false;
						ApprovedPart approvedPart2 = new ApprovedPart();
						approvedPart2.setPartNumber(labelPrintData.getMfgPartNumber());
						approvedPart2.setPartMfgId(labelPrintData.getMfgCode());
						approvedPart2.setCustPartNo(labelPrintData.getCustomerPartNumber());
						approvedPart2.setSupplierCode(labelPrintData.getPoNumber());
						approvedPart2.setActiveFl("N");
						map.put("approvedPart", approvedPart2);
					}
				}
			else if(StringUtils.isNotBlank(veoneerSHCFlag) && StringUtils.equalsIgnoreCase("Y", veoneerSHCFlag) && LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode()) 	&& (!CustomerSHCId.isEmpty())) {
				invalidDOShc=true;
				errorMessages.add(messageSource.getMessage("shc.invalid", null, user.getLocale()));
			} //CR52789 veoneerSHCFlag
				// QC44423 Veoneer Part end
			if(openJob !=null && openJob.getLabelType() != null && printLabelSearch.getSearchLabelTypeCode() != null ) { //QC52909
				if(!openJob.getLabelType().equals(printLabelSearch.getSearchLabelTypeCode()))
					differentOpenJob=true;
				else if(openJob.getLabelType().equals(LabelType.DELIVERY_BY_SHC) && 
					LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode())
					&& openJob.getDeliveryNo()!=null && printLabelSearch.getDelivery()!=null  && !openJob.getDeliveryNo().equals(printLabelSearch.getDelivery()))
					differentOpenJob=true;
				else if(openJob.getLabelType().equals(LabelType.LABELING_MACHINE) && LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode()) 
						&& openJob.getLoadNo()!=null && printLabelSearch.getLoadNumber()!=null && !openJob.getLoadNo().equals(printLabelSearch.getLoadNumber()))
					differentOpenJob=true;
					
			}
			if ( differentOpenJob && !invalidDOShc) {// QC#44423
					// Labeling
					// condition
					// added
					// errorMessages.add(messageSource.getMessage("error.open.job.found",
					// new Object[] { openJob.getDeliveryNo(), openJob.getDeliveryLineNo() },
					// user.getLocale()));
					// QC#44423 start
					List<String> caseIdentifiers = new ArrayList<String>();
					// Job job = labelDao.getOpenJobByUser(user);
					// DD: 41527 start

					// DD: 41527 end
					List<String> loadIds = new ArrayList<String>();
					Map<String, List<AvgCostPerLoad>> avgCostloadperLabel = new HashMap<String, List<AvgCostPerLoad>>();
					if (openJob.getJobLoadList() != null) {
						for (JobLoad jl : openJob.getJobLoadList()) {
							// if(!avgCostloadperLabel.get(jl.getLoadId()).equals(jl.getLoadId())) {
							if (!avgCostloadperLabel.containsKey(jl.getLoadId())) {
								loadIds.add(jl.getLoadId());
								caseIdentifiers.add(jl.getCaseIdentifierCd());
								avgCostloadperLabel.put(jl.getLoadId(), labelDao.getAvgCostLoadPerLabel(jl.getLoadId(),
										user.getWarehouse().getId(), openJob.getId()));
							} else {
								System.out.println(" | load already exists");
							}
						}
					}
					try {
						LabelType labelType = labelDao.getLabelTypeByCode(printLabelSearch.getSearchLabelTypeCode(),
								user.getLanguage().getId());
						CodeName labelMapType = labelDao.getLabelMapTypeByCode(CodeName.LABEL_MAP_TYPE_SHC_CD,
								user.getLanguage().getId());
						UpdateLabelSearch updateLabelSearch = new UpdateLabelSearch();
						updateLabelSearch.setSearchLabelTypeId(labelType.getId());
						updateLabelSearch.setSearchLabelMapTypeId(labelMapType.getId());
						updateLabelSearch.setSearchLabelMapTypeValue(openJob.getShcCode());
						updateLabelSearch.setLanguageId(user.getLanguage().getId());
						List<Label> labelList = null;
						if (StringUtils.isNotBlank(openJob.getShcCode())) {
							labelList = labelDao.searchLabels(updateLabelSearch);
							// System.out.println(" | jobReq.getNoLabel(): " + openJob.getNoLabel());
							// LabelPrintData labelPrintData =
							// deliveryDataService.getData(printLabelSearch.getDelivery(),
							// printLabelSearch.getDeliveryLine(), user);
							if (labelList == null
									|| labelList.size() == 0 && (labelPrintData.getWarehouse().getWmsTypeCd() != null
											&& labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2012"))) {
								// QC#47682 - Commenting LSC FTP process
								/*
								 * if(user.getWarehouse().getSendToLscFl() != null &&
								 * user.getWarehouse().getSendToLscFl().equals("Y") &&
								 * user.getWarehouse().getWmsTypeCd().equals("RP2012")) {
								 * FtpHelper.createFile(mapData,avgCostloadperLabel); }
								 */
								if (user.getWarehouse().getSendToWmsFl() != null
										&& user.getWarehouse().getSendToWmsFl().equals("Y")
										&& user.getWarehouse().getWmsTypeCd().equals("RP2012")) {
									// deliveryDataService.updateWMS(loadIds, user.getWarehouse().getName());
									// deliveryDataService.updateWMS(caseIdentifiers, "USMC");
									// deliveryDataService.updateWMS(loadIds, "USMC");
									// ME: 02/27/2020 - When RP change is made or needs testing, uncomment the line
									// below and comment out the line above.
									System.out.println(" | getNoLabel = N - B4 RP call...");
									deliveryDataService.updateWMS3(loadIds, "USMC", user);
								}
							} else {
								String jobLoadListJSON = openJob.getJobLoadList().get(0).toString();
								if (StringUtils.isNotBlank(jobLoadListJSON)) {
									try {
										JSONArray jobLoadListArray = new JSONArray(jobLoadListJSON);
										System.out.println("json val " + jobLoadListArray);
										//
										// ME: 05/26/2020 - loadIds is set up above based on open job. This one is based
										// on, I'm assuming,
										// the items selected by the user (checkbox) So you need to clear the previously
										// set loadIds List
										// so this processes only those loads that were selected.
										loadIds = new ArrayList<String>();
										for (int i = 0; i < jobLoadListArray.length(); i++) {
											JSONObject obj = jobLoadListArray.getJSONObject(i);
											System.out.println("json onj " + obj);
											loadIds.add(obj.getString("loadId"));
										}
									} catch (Exception e) {
										e.printStackTrace();
									}
								}
								System.out.println(" | getNoLabel = Y - B4 RP call...");
								deliveryDataService.updateWMS3(loadIds, "USMC", user);
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					// labelDao.insertJobHist(job);
					// DD; 41527

					labelDao.insertJobHist(openJob, user.getId(),labelPrintData.getShipFromCompany());
					/*
					 * if(job.getJobLoadList() != null) { labelDao.deleteJobLoad(job.getId());
					 * for(JobLoad val:job.getJobLoadList()) {
					 * labelDao.deleteJobLoadLabel(val.getId()); }
					 * 
					 * }
					 */

					// labelDao.deleteJobLoadLabel(job.getJobLoadList().get);
					deletePrintJob(openJob);
					successMessages.add("Label job history added successfully");
					if (!errorMessages.isEmpty())
						map.put("errorMessages", errorMessages);
					if (!successMessages.isEmpty())
						map.put("successMessages", successMessages);

					// QC#44423 end
				}
				// QC44423 Veoneer Part
				if (!match &&  !invalidDOShc) {
					int jobId=0;
					map.put("labelType", printLabelSearch.getSearchLabelTypeCode());
					map.put("shc", labelPrintData.getSpecialHandlingCode());
					Job openJob1 = labelDao.getOpenJobByUser(user);
					if (openJob1 == null) {
						
						savePrintJob(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(), user, map);
						jobId = labelDao.getJobId(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(),user.getId());
					}
					else {
						jobId = labelDao.getJobId(openJob1.getDeliveryNo(), openJob1.getDeliveryLineNo(),
								user.getId());
					}
					
					int userId = user.getId();
					String notes = ("Part " + labelPrintData.getMfgPartNumber()
							+ " was not found in the approved parts list.Job was automatically cancelled");
					int processAudit = 1;
					int jobStatusId = 2;
					String loadId = printLabelSearch.getLoadNumber();
					labelDao.insertJobHistory(jobId, loadId, jobStatusId, userId,labelPrintData.getShipFromCompany());
					labelDao.deleteJob(jobId);
					labelDao.insertJobProcessAudit(jobId, userId, processAudit, notes);
					errorMessages.add(messageSource.getMessage("veoneerpart.errmsg", null, user.getLocale()));
				}
				// QC44423 Veoneer Part ends
				if(openJob !=null && openJob.getLabelType() != null && printLabelSearch.getSearchLabelTypeCode() != null 
						&& openJob.getLabelType().equals(printLabelSearch.getSearchLabelTypeCode()) && match &&  !invalidDOShc) { //QC52909
					if(openJob.getLabelType().equals(LabelType.DELIVERY_BY_SHC) && 
						LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode())
						&& openJob.getDeliveryNo()!=null && printLabelSearch.getDelivery()!=null  && openJob.getDeliveryNo().equals(printLabelSearch.getDelivery()))
						existingJob=true;
					else if(openJob.getLabelType().equals(LabelType.LABELING_MACHINE) && LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode()) 
							&& openJob.getLoadNo()!=null && printLabelSearch.getLoadNumber()!=null && openJob.getLoadNo().equals(printLabelSearch.getLoadNumber()))
						existingJob=true;
						
				}
//				if (openJob != null && openJob.getDeliveryNo().equals(printLabelSearch.getDelivery())
//						&& openJob.getLabelType().equals(printLabelSearch.getSearchLabelTypeCode()) && match &&  !invalidDOShc) { // QC44423 type
//																										// added
//					existingJob = true;
//				}//QC52909
				if (openJob != null) {
					map.put("openJob", openJob);
					// QC 41341
					/*
					 * printedLabels=labelDao.getPrintedLabelInfoByJob(printLabelSearch.getDelivery(
					 * ));
					 * printedLabels1=labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
					 * if(printedLabels1!=null && printedLabels1.size()>0) {
					 * printedLabels2.addAll(printedLabels1); } if(printedLabels != null &&
					 * printedLabels.size()>0) { printedLabels2.addAll(printedLabels);
					 * map.put("printedLabels",printedLabels2); }else {
					 * printedLabels=labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
					 * if(printedLabels != null && printedLabels.size()>0) {
					 * map.put("printedLabels",printedLabels); } }
					 */
					printedLoads = labelDao.getPrintedLoadInfoByJob(printLabelSearch.getDelivery());
					printedLoads1 = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
					if (printedLoads1 != null && printedLoads1.size() > 0) {
						printedLoads2.addAll(printedLoads1);
					}
					if (printedLoads != null && printedLoads.size() > 0) {
						printedLoads2.addAll(printedLoads);
						map.put("printedLoads", printedLoads2);
					} else {
						printedLoads = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
						if (printedLoads != null && printedLoads.size() > 0) {
							map.put("printedLoads", printedLoads);
						}
					}
				} else {
					// QC 41341
					/*
					 * printedLabels=labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
					 * if(printedLabels != null) { map.put("printedLabels",printedLabels); }
					 */
					// pr:qc:42585
					printedLoads = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
					if (printedLoads != null) {
						map.put("printedLoads", printedLoads);
					}
				}

				/*
				 * commented for QC44423 if (openJob != null &&
				 * !openJob.getDeliveryLineNo().equals(printLabelSearch.getDeliveryLine())) {//
				 * QC#44423 // Labeling // condition // added) {
				 * errorMessages.add(messageSource.getMessage("error.open.job.found", new
				 * Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine()
				 * }, user.getLocale())); }
				 */ // QC44423 start
				/*
				 * else if
				 * (LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())
				 * && openJob != null &&
				 * !openJob.getDeliveryLineNo().equals(printLabelSearch.getDeliveryLine())) {
				 * errorMessages.add(messageSource.getMessage("error.open.job.LM", new Object[]
				 * { openJob.getJobLoadList().get(0).getCaseIdentifierCd() },
				 * user.getLocale())); }
				 */
				// QC44423 end

				// ME: 01/13/2020 - method now returns a boolean so if DO is NOT found it will
				// not save the job.
				if ( match && !invalidDOShc) { // QC44423
					boolean saveJob = this.printSearchDeliveryBySHC(user, map, errorMessages, successMessages,
							printLabelSearch);
					if (!existingJob && map.size() > 0) {
						if (saveJob) {
							// QC#44423 start
							map.put("labelType", printLabelSearch.getSearchLabelTypeCode());
							savePrintJob(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(), user, map);

						}
					}

				}
			}
		}

		else if (LabelType.RECEIVING_WAYBILL.equals(printLabelSearch.getSearchLabelTypeCode())) {
			this.printSearchReceivingWaybill(user, map, errorMessages, successMessages, printLabelSearch);
		} else if (LabelType.INBOND_LABEL.equals(printLabelSearch.getSearchLabelTypeCode())) {
			this.printSearchInBondLabel(user, map, errorMessages, successMessages, printLabelSearch);
		} else {
			errorMessages.add("Label type " + printLabelSearch.getSearchLabelTypeCode() + " not ready.");
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())

			map.put("successMessages", successMessages);
		return map;
	}

	// ME: 01/13/2020 - Method will now return a boolean. boolean will be false if
	// DO is not found.
//	private void printSearchDeliveryBySHC(User user, Map<String, Object> map, List<String> errorMessages, List<String> successMessages, PrintLabelSearch printLabelSearch) {
	private boolean printSearchDeliveryBySHC(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch) {
		int dbug = 0;
		int lineNoteCount = 0; // QC49891
		List<LabelNote> lineLabelNote = new ArrayList<>(); // QC49891
		List<LabelNote> headerLineNote = new ArrayList<>(); // QC49891
		boolean retval = true;
		try {
			LabelPrintData labelPrintData = deliveryDataService.getData(printLabelSearch.getDelivery(),
					printLabelSearch.getDeliveryLine(), user);
			if (labelPrintData == null) {
				dbug = 1;
				errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
						new Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine() },
						user.getLocale()));
				retval = false;
			} else {
				dbug = 2;

				LabelType labelType = labelDao.getLabelTypeByCode(printLabelSearch.getSearchLabelTypeCode(),
						user.getLanguage().getId());
				CodeName labelMapType = labelDao.getLabelMapTypeByCode(CodeName.LABEL_MAP_TYPE_SHC_CD,
						user.getLanguage().getId());
				UpdateLabelSearch updateLabelSearch = new UpdateLabelSearch();
				updateLabelSearch.setSearchLabelTypeId(labelType.getId());
				updateLabelSearch.setSearchLabelMapTypeId(labelMapType.getId());
				updateLabelSearch.setSearchLabelMapTypeValue(labelPrintData.getSpecialHandlingCode());
				updateLabelSearch.setLanguageId(user.getLanguage().getId());
				List<Label> labelList = null;
				dbug = 3;
				if (StringUtils.isNotBlank(labelPrintData.getSpecialHandlingCode())) {
					labelList = labelDao.searchLabels(updateLabelSearch);
					// QC 41345
					map.put("defaultLabelAlrt", "N");
				}
				dbug = 4;
				// pr :qc: 42585 - shc donot have any label associated then donot search for
				// default label
				if (labelList == null || labelList.size() == 0 && (labelPrintData.getWarehouse().getWmsTypeCd() != null
						&& !(labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2012")))) {
					// Look for default labels
					updateLabelSearch.setSearchLabelMapTypeId(null);
					updateLabelSearch.setSearchLabelMapTypeValue(null);
					updateLabelSearch.setDefaultLabelFl("Y");
					labelList = labelDao.searchLabels(updateLabelSearch);
					// QC 41345
					map.put("defaultLabelAlrt", "Y");
					map.put("defaultLabelAlrtSHC", labelPrintData.getSpecialHandlingCode());
				}
				dbug = 5;
				if (labelList == null || labelList.size() == 0 && (labelPrintData.getWarehouse().getWmsTypeCd() != null
						&& !(labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2012")))) {
					dbug = 6;
					// labelList = labelDao.getshccode0000("00000");
					System.out.println("getting data : " + labelList);
					errorMessages.add(messageSource.getMessage("error.no.labels.found.shc",
							new Object[] { labelPrintData.getSpecialHandlingCode() }, user.getLocale()));
				} else if (labelList == null
						|| labelList.size() == 0 && (labelPrintData.getWarehouse().getWmsTypeCd() != null
								&& labelPrintData.getWarehouse().getWmsTypeCd().equals("RP2012"))) {
					map.put("noLabel", "Y");
					dbug = 7;
					map.put("shc", labelPrintData.getSpecialHandlingCode());
					dbug = 71;
					map.put("shcUrl", user.getWarehouse().getShcUrl());
					dbug = 72;
					if (labelPrintData.getWarehouse().getWmsTypeCd() != null
							&& !"RP2012".equalsIgnoreCase(labelPrintData.getWarehouse().getWmsTypeCd())) {
						dbug = 8;
						if (labelPrintData.getSpecialHandlingTextList() != null
								&& labelPrintData.getSpecialHandlingTextList().size() > 0)
							map.put("specialHandlingTextList", labelPrintData.getSpecialHandlingTextList());
						if (StringUtils.isNotBlank(labelPrintData.getSpecialInstructions()))
							map.put("specialInstructions", labelPrintData.getSpecialInstructions());
						if (StringUtils.isNotBlank(user.getWarehouse().getFreightCarrierInfo())) {
							map.put("freightCarrierInfo", user.getWarehouse().getFreightCarrierInfo());
						}
					} else {
						dbug = 9;

						if (labelPrintData.getLabelNoteList() != null && labelPrintData.getLabelNoteList().size() > 0) {
							for (LabelNote ln : labelPrintData.getLabelNoteList()) {
								if (ln.getNoteText() != null && !ln.getNoteText().isEmpty()
										&& ln.getNoteText().startsWith("(L)")) {
									lineNoteCount++;
									lineLabelNote.add(ln);
								}
							}
							if (lineNoteCount > 0) {
								map.put("labelNoteList", lineLabelNote);
							} else {
								map.put("labelNoteList", labelPrintData.getLabelNoteList());
							}
						}
					}
					map.put("totalQuantity", labelPrintData.getDeliveryQty());
					map.put("rpmOrderFl", labelPrintData.isRpmOrderFl());
					List<String> ciiList = new ArrayList<String>();
					// Search through the SHC test for CII=. The next 5 digits will be the CII.
					// There can be multiple CII= on each line.
					dbug = 10;
					// ME: 11/01/2019 - Modified to account for a list that is not null but has NO
					// records. Was failing at .get(0)!
					if (labelPrintData.getSpecialHandlingTextList() != null
							&& labelPrintData.getSpecialHandlingTextList().size() > 0) {
						// if (labelPrintData.getSpecialHandlingTextList() != null) {
						// System.out.println(" | Here1 size of
						// labelPrintData.getSpecialHandlingTextList().size():
						// "+labelPrintData.getSpecialHandlingTextList().size());
						dbug = 11;
						int idx = -1;
//						String text=labelPrintData.getSpecialHandlingTextList().get(0);
						for (String text : labelPrintData.getSpecialHandlingTextList()) {
							dbug = 12;
							idx = StringUtils.indexOf(text, "CII-");
							while (idx > -1) {
								dbug = 13;
								try {
									// System.out.println(" | LabelController - cii value???: "+text.substring(idx +
									// 4, idx + 9));
									ciiList.add(text.substring(idx + 4, idx + 9));
									idx = StringUtils.indexOf(text, "CII-", idx + 9);
								} catch (Exception e) {
									idx = -1;
								}
							}
						}
					}
					//
					// ME: 11/08/2019 - code to handle getting the CII out of the data coming from
					// RP12
					if (labelPrintData.getLabelNoteList() != null && labelPrintData.getLabelNoteList().size() > 0) {
						// System.out.println(" | Here1 size of
						// labelPrintData.getLabelNoteList().size():
						// "+labelPrintData.getLabelNoteList().size());
						dbug = 11;
						int idx = -1;
						int lenTxt = 0;
						String noteText = "", cii = "";
						for (LabelNote ln : labelPrintData.getLabelNoteList()) {
							dbug = 12;
							noteText = ln.getNoteText();
							// System.out.println(" | noteText: "+noteText);
							if (noteText != null && !"".equalsIgnoreCase(noteText.trim())) {
								lenTxt = noteText.length();
								//
								idx = StringUtils.indexOf(noteText, "CII-");
								// System.out.println(" | idx: "+idx);
								while (idx > -1) {
									dbug = 13;
									cii = "";
									try {
										if ((idx + 9) > lenTxt) {
											// System.out.println(" | LabelController - note text cii value: lenTxt:
											// "+lenTxt+" | cii value: "+noteText.substring(idx + 4, lenTxt));
											cii = noteText.substring(idx + 4, lenTxt);
										} else {
											// System.out.println(" | LabelController - note text cii value: idx+9:
											// "+(idx + 9)+" | cii value: "+noteText.substring(idx + 4, idx + 9));
											cii = noteText.substring(idx + 4, idx + 9);
											lenTxt = (idx + 9);
										}
										ciiList.add(cii);
										idx = StringUtils.indexOf(noteText, "CII-", lenTxt);
									} catch (Exception e) {
										idx = -1;
									}
								}
							}
						}
					}
					//
					map.put("ciiList", ciiList);
					dbug = 14;
					boolean packageWeightRequired = false;
					boolean mslData = false;
					boolean dcPerPackage = false;
					Map<String, LabelField> userInputFieldLMap = new HashMap<String, LabelField>();
					Map<String, List<LabelField>> labelFieldsByLabel = new HashMap<String, List<LabelField>>();
					// Find fields that require user input
					dbug = 15;
					map.put("packageWeightRequired", packageWeightRequired);
					map.put("dcPerPackage", dcPerPackage);
					if (labelPrintData.getDateCodeList() != null && labelPrintData.getDateCodeList().size() > 0) {
						// QC49516 start 
						// Check for an existing load number and only populate that load number if it exists
						if (printLabelSearch.getLoadNumber() != null) {
							List <DateCode> dateCodeSearch = new ArrayList<>();
							for (DateCode dateCode : labelPrintData.getDateCodeList()) {
								if (printLabelSearch.getLoadNumber().equals(dateCode.getCaseIdentifier())) {
									dateCodeSearch.add(dateCode);
									map.put("dateCodeList", dateCodeSearch);
								}
							}
						} else {
								map.put("dateCodeList", labelPrintData.getDateCodeList());
						} // QC49516 end
					}
				} else {
					map.put("noLabel", "N");
					dbug = 7;
					map.put("shc", labelPrintData.getSpecialHandlingCode());
					dbug = 71;
					map.put("shcUrl", user.getWarehouse().getShcUrl());
					dbug = 72;
					if (labelPrintData.getWarehouse().getWmsTypeCd() != null
							&& !"RP2012".equalsIgnoreCase(labelPrintData.getWarehouse().getWmsTypeCd())) {
						dbug = 8;
						if (labelPrintData.getSpecialHandlingTextList() != null
								&& labelPrintData.getSpecialHandlingTextList().size() > 0)
							map.put("specialHandlingTextList", labelPrintData.getSpecialHandlingTextList());
						if (StringUtils.isNotBlank(labelPrintData.getSpecialInstructions()))
							map.put("specialInstructions", labelPrintData.getSpecialInstructions());
						if (StringUtils.isNotBlank(user.getWarehouse().getFreightCarrierInfo())) {
							map.put("freightCarrierInfo", user.getWarehouse().getFreightCarrierInfo());
						}
					} else {
						dbug = 9;
						if (labelPrintData.getLabelNoteList() != null && labelPrintData.getLabelNoteList().size() > 0) {
							for (LabelNote ln : labelPrintData.getLabelNoteList()) {
								if (ln.getNoteText() != null && !ln.getNoteText().isEmpty()
										&& ln.getNoteText().startsWith("(L)")) {
									lineNoteCount++;
									lineLabelNote.add(ln);
								}
							}
							if (lineNoteCount > 0) {
								map.put("labelNoteList", lineLabelNote);
							} else {
								map.put("labelNoteList", labelPrintData.getLabelNoteList());
							}
						}
					}

//					map.put("labelList", labelList);
					map.put("totalQuantity", labelPrintData.getDeliveryQty());
					map.put("rpmOrderFl", labelPrintData.isRpmOrderFl());

					List<String> ciiList = new ArrayList<String>();
					// Search through the SHC test for CII=. The next 5 digits will be the CII.
					// There can be multiple CII= on each line.
					dbug = 10;
					// ME: 11/01/2019 - Modified to account for a list that is not null but has NO
					// records. Was failing at .get(0)!
					if (labelPrintData.getSpecialHandlingTextList() != null
							&& labelPrintData.getSpecialHandlingTextList().size() > 0) {
						// if (labelPrintData.getSpecialHandlingTextList() != null) {
						// System.out.println(" | Here1 size of
						// labelPrintData.getSpecialHandlingTextList().size():
						// "+labelPrintData.getSpecialHandlingTextList().size());
						dbug = 11;
						int idx = -1;
//						String text=labelPrintData.getSpecialHandlingTextList().get(0);
						for (String text : labelPrintData.getSpecialHandlingTextList()) {
							dbug = 12;
							idx = StringUtils.indexOf(text, "CII-");
							while (idx > -1) {
								dbug = 13;
								try {
									// System.out.println(" | LabelController - cii value???: "+text.substring(idx +
									// 4, idx + 9));
									ciiList.add(text.substring(idx + 4, idx + 9));
									idx = StringUtils.indexOf(text, "CII-", idx + 9);
								} catch (Exception e) {
									idx = -1;
								}
							}
						}
					}
					//
					// ME: 11/08/2019 - code to handle getting the CII out of the data coming from
					// RP12
					if (labelPrintData.getLabelNoteList() != null && labelPrintData.getLabelNoteList().size() > 0) {
						// System.out.println(" | Here1 size of
						// labelPrintData.getLabelNoteList().size():
						// "+labelPrintData.getLabelNoteList().size());
						dbug = 11;
						int idx = -1;
						int lenTxt = 0;
						String noteText = "", cii = "";
						for (LabelNote ln : labelPrintData.getLabelNoteList()) {
							dbug = 12;
							noteText = ln.getNoteText();
							// System.out.println(" | noteText: "+noteText);
							if (noteText != null && !"".equalsIgnoreCase(noteText.trim())) {
								lenTxt = noteText.length();
								//
								idx = StringUtils.indexOf(noteText, "CII-");
								// System.out.println(" | idx: "+idx);
								while (idx > -1) {
									dbug = 13;
									cii = "";
									try {
										if ((idx + 9) > lenTxt) {
											// System.out.println(" | LabelController - note text cii value: lenTxt:
											// "+lenTxt+" | cii value: "+noteText.substring(idx + 4, lenTxt));
											cii = noteText.substring(idx + 4, lenTxt);
										} else {
											// System.out.println(" | LabelController - note text cii value: idx+9:
											// "+(idx + 9)+" | cii value: "+noteText.substring(idx + 4, idx + 9));
											cii = noteText.substring(idx + 4, idx + 9);
											lenTxt = (idx + 9);
										}
										ciiList.add(cii);
										idx = StringUtils.indexOf(noteText, "CII-", lenTxt);
									} catch (Exception e) {
										idx = -1;
									}
								}
							}
						}
					}
					//
					map.put("ciiList", ciiList);
					dbug = 14;
					boolean packageWeightRequired = false;
					boolean mslData = false;
					boolean dcPerPackage = false;
					Map<String, LabelField> userInputFieldLMap = new HashMap<String, LabelField>();
					Map<String, List<LabelField>> labelFieldsByLabel = new HashMap<String, List<LabelField>>();
					// Find fields that require user input
					dbug = 15;
					for (Label label : labelList) {
						dbug = 20;
						label.setPackagingTypeList(labelDao.getPackagingTypesbyLabelId(label.getId()));
						List<LabelField> labelFieldList = labelDao.getLabelFieldListByLabelId(label.getId(),
								user.getLanguage().getId());
						label.setLabelFieldList(labelFieldList);
						if (labelFieldList != null) {
							dbug = 21;
							for (LabelField labelField : labelFieldList) {
								dbug = 22;
								if (StringUtils.isNotBlank(labelField.getLabelTypeField().getJavaFieldNm())) {
									labelField.setUserInputStartValue(getLabalPrintData(labelPrintData, labelField));
								}
								userInputFieldLMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
										labelField);
							}
							labelFieldsByLabel.put(label.getName(), labelFieldList);
						}
					}
					dbug = 30;
					map.put("labelList", labelList);
					map.put("labelFieldsByLabel", labelFieldsByLabel);
					if (userInputFieldLMap.size() > 0)
						map.put("userInputLabelFieldList", userInputFieldLMap.values());
					if (mslData) {
						map.put("mslList", labelDao.getMoistureSensitivityLevelList());
					}
					dbug = 35;
					map.put("packageWeightRequired", packageWeightRequired);
					map.put("dcPerPackage", dcPerPackage);
					if (labelPrintData.getDateCodeList() != null && labelPrintData.getDateCodeList().size() > 0) {
						//map.put("dateCodeList", labelPrintData.getDateCodeList());

						// QC49516 start 
						// Check for an existing load number and only populate that load number if it exists
						if (printLabelSearch.getLoadNumber() != null) {
							List <DateCode> dateCodeSearch = new ArrayList<>();
							for (DateCode dateCode : labelPrintData.getDateCodeList()) {
								if (printLabelSearch.getLoadNumber().equals(dateCode.getCaseIdentifier())) {
									dateCodeSearch.add(dateCode);
									map.put("dateCodeList", dateCodeSearch);
								}
							}
						} else {
								map.put("dateCodeList", labelPrintData.getDateCodeList());
						} // QC49516 end
					
					}
				}
			}
		} catch (Exception e) {
			System.out.println(" | " + this.getClass().getName() + ".printSearchDeliveryBySHC() - dbug: " + dbug
					+ " | Error: " + e.toString());
			e.printStackTrace();
		}
		return retval;
	}

	@RequestMapping(value = "/label/completePrint")
	@ResponseBody
	public Map<String, Object> completePrint(@ModelAttribute JobRequest jobReq, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<>();
		Map<String, Object> mapData = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		User user = labelDao.getAuthenticatedlUser();
		List<String> caseIdentifiers = new ArrayList<String>();
//		Job job = labelDao.getOpenJobByUser(user);
		// DD: 41527 start
		Job job = new Job();
		if (jobReq.getJobId() != null && jobReq.getDeliveryLineNo() != null && jobReq.getDeliveryNo() != null) {
			job = labelDao.getAllOpenJob(jobReq.getJobId(), jobReq.getDeliveryNo(), jobReq.getDeliveryLineNo());
		} else {
			job = labelDao.getOpenJobByUser(user);
		}
		// DD: 41527 end
		List<String> loadIds = new ArrayList<String>();
		Map<String, List<AvgCostPerLoad>> avgCostloadperLabel = new HashMap<String, List<AvgCostPerLoad>>();
		if (job.getJobLoadList() != null) {
			for (JobLoad jl : job.getJobLoadList()) {
				// if(!avgCostloadperLabel.get(jl.getLoadId()).equals(jl.getLoadId())) {
				if (!avgCostloadperLabel.containsKey(jl.getLoadId())) {
					loadIds.add(jl.getLoadId());
					caseIdentifiers.add(jl.getCaseIdentifierCd());
					avgCostloadperLabel.put(jl.getLoadId(),
							labelDao.getAvgCostLoadPerLabel(jl.getLoadId(), user.getWarehouse().getId(), job.getId()));
				} else {
					System.out.println(" | load already exists");
				}
			}
		}
		mapData.put("job", job);
		mapData.put("user", user);
		try {
			System.out.println(" | jobReq.getNoLabel(): " + jobReq.getNoLabel());
			if (StringUtils.equals(jobReq.getNoLabel(), ("N"))) {
				// QC#47682 - Commenting LSC FTP process
				/*
				 * if(user.getWarehouse().getSendToLscFl() != null &&
				 * user.getWarehouse().getSendToLscFl().equals("Y") &&
				 * user.getWarehouse().getWmsTypeCd().equals("RP2012")) {
				 * FtpHelper.createFile(mapData,avgCostloadperLabel); }
				 */
				if (user.getWarehouse().getSendToWmsFl() != null && user.getWarehouse().getSendToWmsFl().equals("Y")
						&& user.getWarehouse().getWmsTypeCd().equals("RP2012")) {
					// deliveryDataService.updateWMS(loadIds, user.getWarehouse().getName());
					// deliveryDataService.updateWMS(caseIdentifiers, "USMC");
					// deliveryDataService.updateWMS(loadIds, "USMC");
					// ME: 02/27/2020 - When RP change is made or needs testing, uncomment the line
					// below and comment out the line above.
					System.out.println(" | getNoLabel = N - B4 RP call...");
					deliveryDataService.updateWMS3(loadIds, "USMC", user);
				}
			} else {
				String jobLoadListJSON = request.getParameter("jobLoadListJSON");
				if (StringUtils.isNotBlank(jobLoadListJSON)) {
					try {
						JSONArray jobLoadListArray = new JSONArray(jobLoadListJSON);
						System.out.println("json val " + jobLoadListArray);
						//
						// ME: 05/26/2020 - loadIds is set up above based on open job. This one is based
						// on, I'm assuming,
						// the items selected by the user (checkbox) So you need to clear the previously
						// set loadIds List
						// so this processes only those loads that were selected.
						loadIds = new ArrayList<String>();
						for (int i = 0; i < jobLoadListArray.length(); i++) {
							JSONObject obj = jobLoadListArray.getJSONObject(i);
							System.out.println("json onj " + obj);
							loadIds.add(obj.getString("loadId"));
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				System.out.println(" | getNoLabel = Y - B4 RP call...");
				deliveryDataService.updateWMS3(loadIds, "USMC", user);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		LabelPrintData labelPrintData = deliveryDataService.getData(jobReq.getDeliveryNo(),
				jobReq.getDeliveryLineNo(), user);
//		labelDao.insertJobHist(job);
		// DD; 41527
		if(jobReq.getSearchLabelTypeCode()!=null) //QC#44423
			job.setLabelType(jobReq.getSearchLabelTypeCode());
		labelDao.insertJobHist(job, user.getId(),labelPrintData.getShipFromCompany());//qc49515 added ShipFromCompany);
		/*
		 * if(job.getJobLoadList() != null) { labelDao.deleteJobLoad(job.getId());
		 * for(JobLoad val:job.getJobLoadList()) {
		 * labelDao.deleteJobLoadLabel(val.getId()); }
		 * 
		 * }
		 */

		// labelDao.deleteJobLoadLabel(job.getJobLoadList().get);
		deletePrintJob(job);
		successMessages.add("Label job history added successfully");
		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/label/deleteJob")
	@ResponseBody
	public Map<String, Object> deleteJob(@ModelAttribute Job job, HttpServletRequest request) {

		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		User user = labelDao.getAuthenticatedlUser();
		job.setCreateUser(user);
		// QC44423 start
		try {
		int jobStatusId = 2; // cancel
		LabelPrintData labelPrintData = deliveryDataService.getData(job.getDeliveryNo(), job.getDeliveryLineNo(), user);
		if (labelPrintData == null) {
			errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
					new Object[] { job.getDeliveryNo(), job.getDeliveryLineNo() }, user.getLocale()));
		} else {
			int jobId = getJobId(job.getDeliveryNo(), job.getDeliveryLineNo(), job.getCreateUser().getId());
			labelDao.insertCancelJobHist(jobId,user.getId(),
					labelPrintData.getShipFromCompany(), jobStatusId);

			// QC44423 end
			deletePrintJob(job);
			successMessages.add("Label job history added successfully");
		}
		} catch (Exception e) {
			log.error("Problem while cancelling a job. Error on: LabelController.java file, Method: deleteJobByAdmin ",
					e);
			errorMessages.add(e.toString());
		}
		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	private int getJobId(String deliveryNo, String deliveryLineNo, Integer user) {

		int jobId = labelDao.getJobId(deliveryNo, deliveryLineNo, user);
		return jobId;
	}

	public Map<String, Object> deletePrintJob(Job job) {

		int jobId = getJobId(job.getDeliveryNo(), job.getDeliveryLineNo(), job.getCreateUser().getId());
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		labelDao.deleteJob(jobId);
		successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	@RequestMapping(value = "/label/saveJobLoad")
	@ResponseBody
	public Map<String, Object> saveJobLoad(@RequestBody List<JobRequest> dataset, HttpServletRequest request) {

		Map<String, Object> map = new HashMap<>();
		// List<String> errorMessages = new ArrayList<String>();
		// List<String> successMessages = new ArrayList<String>();
		JobLoad jobLoad = new JobLoad();
		JobLoadLabel jobLoadLabel = new JobLoadLabel();
		User user = labelDao.getAuthenticatedlUser();

		// List<Job> openJob = labelDao.getOpenJobByUser(user);
		Job job = labelDao.getOpenJobByUser(user);
		if (job != null) {
			jobLoad.setJob(job);
		}

		jobLoad.setCreateUser(user);
		jobLoadLabel.setJobLoad(jobLoad);
		jobLoadLabel.setCreateUser(user);

		for (JobRequest jobLoadData : dataset) {
			jobLoad.setPieceIdentifierCd(jobLoadData.getPieceIdentifierCd());
			// QC 41477
			jobLoad.setShipLineIdCd(jobLoadData.getShipLineIdCd());
			jobLoad.setCaseIdentifierCd(jobLoadData.getCaseIdentifierCd());
			jobLoadLabel.setLabelId(jobLoadData.getLabelId());
			// jobLoadLabel.setLabelQt(jobLoadData.getLabelQt());
			jobLoadLabel.setLabelQt(returnAsInteger(jobLoadData.getTotalLabelCnt()));
			String load = null;
			for (String loadId : jobLoadData.getLoadId()) {
				if (!loadId.trim().equalsIgnoreCase("")) {
					load = loadId;
					jobLoad.setLoadId(loadId);
					if (labelDao.getDublicateJobLoads(jobLoad, jobLoadData.getLabelId()).size() == 0) {
						int jlId = labelDao.insertJobLoad(jobLoad);

					}
					int jobLoadId = labelDao.getJobLoadId(jobLoad, jobLoadData.getLabelId());
					jobLoadLabel.setJobLoadId(jobLoadId);
					if (jobLoadData.getLabelId() != null) {
						labelDao.insertJobLoadLabel(jobLoadLabel);
					}

				} else {
					System.out.println("Load Id is not present");
				}

			}
			if (jobLoadData.getNoLabel() != "Y") {
				if (load != null) {
					List<LabelPrintAudit> lpaList = jobLoadData.getLabelPrintAuditList();
					if (lpaList != null) {
						for (LabelPrintAudit lpa : lpaList) {
							lpa.setJobId(job.getId());
							lpa.setCreateUser(user);
							lpa.setLoadId(load);
							lpa.setPieceIdentifierCD(jobLoadData.getPieceIdentifierCd());
							labelDao.saveLabelFieldAudit(lpa);
						}
					}

				} else {
					System.out.println("loadId not present cannot store data ");
				}
			}
		}

		map.put("openJob", labelDao.getOpenJobByUser(user));
		return map;
	}

	public Integer getJobLoadId(JobLoad jobLoad, Integer labelId) {

		int jobId = labelDao.getJobLoadId(jobLoad, labelId);
		return jobId;
	}

	private void printSearchReceivingWaybill(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch) {
		LabelType labelType = labelDao.getLabelTypeByCode(printLabelSearch.getSearchLabelTypeCode(),
				user.getLanguage().getId());
		UpdateLabelSearch updateLabelSearch = new UpdateLabelSearch();
		updateLabelSearch.setSearchLabelTypeId(labelType.getId());
		updateLabelSearch.setLanguageId(user.getLanguage().getId());
		updateLabelSearch.setSearchLabelMapTypeId(null);
		updateLabelSearch.setSearchLabelMapTypeValue(null);
		updateLabelSearch.setDefaultLabelFl("Y");
		List<Label> labelList = labelDao.searchLabels(updateLabelSearch);

		if (labelList == null || labelList.size() == 0) {
			errorMessages.add(messageSource.getMessage("error.no.labels.found", null, user.getLocale()));
		} else {
			map.put("labelList", labelList);

			Map<String, LabelField> userInputFieldLMap = new HashMap<String, LabelField>();
			// Find fields that require user input
			for (Label label : labelList) {
				// List<LabelPackagingType> labelPackagingTypeList =
				// labelDao.getPackagingTypesbyLabelId(label.getId());
				label.setPackagingTypeList(labelDao.getPackagingTypesbyLabelId(label.getId()));
				List<LabelField> labelFieldList = labelDao.getLabelFieldListByLabelId(label.getId(),
						user.getLanguage().getId());
				if (labelFieldList != null) {
					for (LabelField labelField : labelFieldList) {
						if ("Y".equals(labelField.getLabelTypeField().getUserInputRequiredFl()) && !userInputFieldLMap
								.containsKey(labelField.getLabelTypeField().getLabelApplicationFieldNm())) {

							userInputFieldLMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
									labelField);

						}
					}
				}
			}

			if (userInputFieldLMap.size() > 0)
				map.put("userInputLabelFieldList", userInputFieldLMap.values());
		}
	}

	private void printSearchInBondLabel(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch) {
		LabelType labelType = labelDao.getLabelTypeByCode(printLabelSearch.getSearchLabelTypeCode(),
				user.getLanguage().getId());
		UpdateLabelSearch updateLabelSearch = new UpdateLabelSearch();
		updateLabelSearch.setSearchLabelTypeId(labelType.getId());
		updateLabelSearch.setLanguageId(user.getLanguage().getId());
		updateLabelSearch.setSearchLabelMapTypeId(null);
		updateLabelSearch.setSearchLabelMapTypeValue(null);
		updateLabelSearch.setDefaultLabelFl("Y");
		List<Label> labelList = labelDao.searchLabels(updateLabelSearch);

		if (labelList == null || labelList.size() == 0) {
			errorMessages.add(messageSource.getMessage("error.no.labels.found", null, user.getLocale()));
		} else {
			map.put("labelList", labelList);

			Map<String, LabelField> userInputFieldLMap = new HashMap<String, LabelField>();
			// Find fields that require user input
			for (Label label : labelList) {
				label.setPackagingTypeList(labelDao.getPackagingTypesbyLabelId(label.getId()));
				List<LabelField> labelFieldList = labelDao.getLabelFieldListByLabelId(label.getId(),
						user.getLanguage().getId());
				if (labelFieldList != null) {
					for (LabelField labelField : labelFieldList) {
						if ("Y".equals(labelField.getLabelTypeField().getUserInputRequiredFl()) && !userInputFieldLMap
								.containsKey(labelField.getLabelTypeField().getLabelApplicationFieldNm())) {
							userInputFieldLMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
									labelField);
						}
					}
				}
			}

			if (userInputFieldLMap.size() > 0)
				map.put("userInputLabelFieldList", userInputFieldLMap.values());
		}
	}

	/*
	 * @RequestMapping(value = "/label/print")
	 * 
	 * @ResponseBody public Map<String, Object> print(@ModelAttribute
	 * PrintLabelSearch printLabelSearch, HttpServletRequest request) { User user =
	 * labelDao.getAuthenticatedlUser();
	 * 
	 * Map<String, Object> map = new HashMap<>(); List<String> errorMessages = new
	 * ArrayList<String>(); List<String> successMessages = new ArrayList<String>();
	 * 
	 * if
	 * (LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode()))
	 * { this.printDeliveryBySHC(user, map, errorMessages, successMessages,
	 * printLabelSearch, request); } else if
	 * (LabelType.RECEIVING_WAYBILL.equals(printLabelSearch.getSearchLabelTypeCode()
	 * )) { this.printReceivingWaybill(user, map, errorMessages, successMessages,
	 * printLabelSearch, request); } else if
	 * (LabelType.INBOND_LABEL.equals(printLabelSearch.getSearchLabelTypeCode())) {
	 * this.printInBondLabel(user, map, errorMessages, successMessages,
	 * printLabelSearch, request); } else { errorMessages.add("Label type " +
	 * printLabelSearch.getSearchLabelTypeCode() + " not ready."); }
	 * 
	 * if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages); if
	 * (!successMessages.isEmpty()) map.put("successMessages", successMessages);
	 * return map; }
	 */

	//QC49333 start modified print method for non serialization and serialization labels.
	@RequestMapping(value = "/label/print")
	@ResponseBody
	public Map<String, Object> print(@ModelAttribute PrintLabelSearch printLabelSearch, HttpServletRequest request) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		if (LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode())
				|| (LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())
						&& printLabelSearch.getLabelPckgTypeId().equals(2))) { // QC#44423
			int printCount = 0;
			int packageNumber = 0;
			printLabelSearch.setLabelsPerPackage(1);
			int pagesToPrint;
			if ("Y".equals(printLabelSearch.getSerialNumberFlag())) {
				pagesToPrint = printLabelSearch.getXmlQty(); // QC 49333 Passing xml quantity
				for (int i = 0; i < pagesToPrint; i++) {
					packageNumber++;
					int labelPrintQty = printLabelSearch.getIdenticalCopies();
					String totalPackages = String.valueOf(printLabelSearch.getXmlQty());
					// QC#44423 start

					if (LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())) {
						Map<String, String> doMap = new HashMap<>();
						doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
						if (doMap.isEmpty()) {
							printLabelSearch.setDelivery("");
							printLabelSearch.setDeliveryLine("");
						} else {
							printLabelSearch.setDelivery(doMap.get("do"));
							printLabelSearch.setDeliveryLine(doMap.get("line"));

						}
					}

					// QC#44423 end
					this.printDeliveryBySHC(user, map, errorMessages, successMessages, printLabelSearch, request,
							printLabelSearch.getQuantity().toString(), printCount, totalPackages, labelPrintQty,
							packageNumber);
				}
			} else {
				pagesToPrint = printLabelSearch.getMultiNoLabel().length;
				for (int i = 0; i < pagesToPrint; i++) {
					packageNumber++;
					String totalPackages = printLabelSearch.getMultiNoLabel()[i];
					// QC#44423 start

					if (LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())) {
						Map<String, String> doMap = new HashMap<>();
						doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
						if (doMap.isEmpty()) {
							printLabelSearch.setDelivery("");
							printLabelSearch.setDeliveryLine("");
						} else {
							printLabelSearch.setDelivery(doMap.get("do"));
							printLabelSearch.setDeliveryLine(doMap.get("line"));

						}
					}

					// QC#44423 end
					this.printDeliveryBySHC(user, map, errorMessages, successMessages, printLabelSearch, request,
							printLabelSearch.getMultiLabelRowQty()[i], printCount, totalPackages,
							new Integer(totalPackages), packageNumber);
				}
			}
			// QC49333 end
		} else if (LabelType.RECEIVING_WAYBILL.equals(printLabelSearch.getSearchLabelTypeCode())) {
			this.printReceivingWaybill(user, map, errorMessages, successMessages, printLabelSearch, request);
		} else if (LabelType.INBOND_LABEL.equals(printLabelSearch.getSearchLabelTypeCode())) {
			this.printInBondLabel(user, map, errorMessages, successMessages, printLabelSearch, request);
		} else if(LabelType.MANUAL_WHS_LABEL.equals(printLabelSearch.getSearchLabelTypeCode())) {
			this.printManualWHSLabel(user, map, errorMessages, successMessages, printLabelSearch, request); //QC51303
		} else {
			errorMessages.add("Label type " + printLabelSearch.getSearchLabelTypeCode() + " not ready.");
		}

		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;}
	
	//QC51303 start
	private void printManualWHSLabel(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch, HttpServletRequest request) {

		List<LabelRequest> labelRequestList = new ArrayList<LabelRequest>();
		int labelPrintQty= printLabelSearch.getIdenticalCopies();
		Map<String, String> userInputStringMap = new HashMap<String, String>();
		try {
			String userInputListJSON = request.getParameter("userInputListJSON");
			JSONArray userInputListArray = new JSONArray(userInputListJSON);
			for (int i = 0; i < userInputListArray.length(); i++) {
				JSONObject obj = userInputListArray.getJSONObject(i);
				userInputStringMap.put(obj.getString("labelApplicationFieldNm"), obj.get("value").toString());				
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for user input fields", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}

		try {
			String selectedLabelId = request.getParameter("selectedLabel");
			Label label = labelDao.getLabel(Integer.parseInt(selectedLabelId), user.getLanguage().getId());
			if (label != null) {
				LabelRequest labelRequest = new LabelRequest();
				labelRequest.setLabel(label);
				labelRequest.setPrinter(printLabelSearch.getPrinter());
				labelRequest.setPrintQty(labelPrintQty);
				labelRequest.setLabelTypeCode(printLabelSearch.getSearchLabelTypeCode());

				Map<String, String> namedSubStringMap = new HashMap<String, String>();
				labelRequest.setNamedSubStringMap(namedSubStringMap);

				for (LabelField labelField : label.getLabelFieldList()) {
					namedSubStringMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
							userInputStringMap.get(labelField.getLabelTypeField().getLabelApplicationFieldNm()));
				}

				labelRequestList.add(labelRequest);
			}

			if (errorMessages.size() == 0) {
				LabelResponse labelReponse = bartenderLabelService.print(labelRequestList, user,
						printLabelSearch.getDelivery());
				if (labelReponse.isSuccess()) {
					LabelPrintHistDelivery hist = new LabelPrintHistDelivery();
					hist.setLabelQty(labelPrintQty);
					hist.setCreateUser(user);
					hist.setXml(labelReponse.getXml());
					hist.setLabel(label);
					hist.setPrintedFrom(printLabelSearch.getPrinter());
					labelDao.insertLabelPrintHistoryDelivery(hist);
					successMessages.add(labelReponse.getMessage());
				} else {
					errorMessages.add(labelReponse.getMessage());
				}
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for label ID", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}
	}
	//QC51303 end
	
	/*
	 * private int getTotalPrintPage(String[] multiNoLabel) { Integer sum=null; int
	 * totalSum=0; for(int i=0;i<multiNoLabel.length;i++) { sum=(Integer)
	 * this.returnAsInteger(multiNoLabel[i]); if(sum!=null) { totalSum=totalSum+sum;
	 * }else { totalSum=totalSum; } } return totalSum; }
	 */

	public void printDeliveryBySHC(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch, HttpServletRequest request,
			String quantityOnEachLabel, int printCount, String totalPackages, int labelPrintQty, int packNumber) {

		LabelPrintData labelPrintData = deliveryDataService.getData(printLabelSearch.getDelivery(),
				printLabelSearch.getDeliveryLine(), user);

		String billToCustomer = null;
		String shipToCustomer = null;
		String pieceIdentifier = null;
		String caseIdentifier = null;
		// ME: 10/24/2019 Added this so I could figure out where the error was
		// happening.
		// Leave it, it doesn't hurt anything.
		int dbug = 0;

		List<String> loadIds = new ArrayList<String>();
		if (labelPrintData == null) {
			errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
					new Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine() },
					user.getLocale()));
		} else {
			List<LabelRequest> labelRequestList = new ArrayList<LabelRequest>();
			List<PackageData> packageDataList = new ArrayList<PackageData>();
			TreeMap<Integer, List<DateCode>> dateCodeBoxData = new TreeMap<Integer, List<DateCode>>();

			try {
				if (labelPrintData.getDateCodeList() != null) {
					for (DateCode dateCode : labelPrintData.getDateCodeList()) {
						if (dateCode.getPieceIdentifier() != null) {
							pieceIdentifier = dateCode.getPieceIdentifier();
						}
						if (dateCode.getCaseIdentifier() != null) {
							caseIdentifier = dateCode.getCaseIdentifier();
						}

						if (dateCode.getBillToCustomer() != null) {
							billToCustomer = dateCode.getBillToCustomer();

						}
						if (dateCode.getShipToCustomer() != null) {
							shipToCustomer = dateCode.getShipToCustomer();
						}
					}
				}
				dbug = 1;
				String packageQuantityListJSON = request.getParameter("packageQuantityListJSON");
				// This told me what was actually being passed. Commented it out as it's no
				// longer necessary.
//				System.out.println(" | packageQuantityListJSON:\n"+packageQuantityListJSON+"\n");
				dbug = 2;
				if (StringUtils.isNotBlank(packageQuantityListJSON)) {
					dbug = 3;
					JSONArray packageQuantityListArray = new JSONArray(packageQuantityListJSON);
					dbug = 4;
					Integer pQty = null, pNo = null;
					for (int i = 0; i < packageQuantityListArray.length(); i++) {
						dbug = 5;
						JSONObject obj = packageQuantityListArray.getJSONObject(i);
						dbug = 6;
						PackageData packageData = new PackageData();
//						packageData.setPackageNumber(Integer.parseInt(obj.getString("packageNumber")));
//						packageData.setQuantity(Integer.parseInt(obj.getString("packageQuantity")));
						dbug = 7;
						String packageQuantity = printLabelSearch.getQuantityPerPackage();
						// ME: 10/24/2019 - New private method added to end of this file for this.
						// Takes a string and returns an Integer or null.
						pQty = (Integer) this.returnAsInteger(packageQuantity);
						dbug = 8;
						if (pQty != null) {
							// if(packageQuantity != null && !"".equalsIgnoreCase(packageQuantity)) {
							dbug = 9;
							// packageData.setQuantity(Integer.parseInt(packageQuantity));
							packageData.setQuantity(pQty);
						} else {
							packageData.setQuantity(new Integer(0));
						}
						//
//						String packageNumber = packageNumberPerPack;
//						pNo = (Integer)this.returnAsInteger(packageNumber);
						dbug = 10;
//						if(pNo != null) {
						// if(packageNumber!=null && !packageNumber.equalsIgnoreCase("")) {
						dbug = 11;
						// packageData.setPackageNumber(Integer.parseInt(packageNumber));
//							packageData.setPackageNumber(pNo);
//						} else {
//							packageData.setPackageNumber(new Integer(0));
//						}
						dbug = 12;
						// ME: 10/24/2019 - Wrapped this in try to account for the value not in the
						// object
						// If not in the object just set the weight to blank.
						try {
							String packageWeight = (String) obj.getString("packageWeight");
							// String packageWeight = obj.get("packageWeight").toString(); //QC47682
							if (packageWeight != null && !"".equalsIgnoreCase(packageWeight.trim())) {
								packageData.setWeight(obj.getString("packageWeight"));
							} else {
								packageData.setWeight("");
							}
						} catch (Exception pw1) {
							packageData.setWeight("");
						}
						dbug = 13;
						packageDataList.add(packageData);
					}
				}
			} catch (Exception e) {
				log.error("Problem parsing JSON string for label IDs - dbug: " + dbug + "", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}

			try {
				String dcPackageListJSON = request.getParameter("dcPackageListJSON");
				if (StringUtils.isNotBlank(dcPackageListJSON)) {
					JSONArray dcPackageListArray = new JSONArray(dcPackageListJSON);
					for (int i = 0; i < dcPackageListArray.length(); i++) {
						JSONObject obj = dcPackageListArray.getJSONObject(i);

						DateCode dc = new DateCode();
						if (obj.get("dateCode") != null && obj.get("dateCode") instanceof String) {
							dc.setDateCode(obj.getString("dateCode"));
						}
						if (obj.get("lotCode") != null && obj.get("lotCode") instanceof String) {
							dc.setLotCode(obj.getString("lotCode"));
						}
						dc.setCoo(obj.getString("coo"));
						dc.setQuantity(obj.getInt("quantity"));
//						dc.setQuantity(rowWiseQty);;
						dc.setLoadId(obj.getString("loadId"));
						if (dc.getLoadId() != null) {
							loadIds.add(dc.getLoadId());
						}

						Integer packageNumber = obj.getInt("packageNumber");
						List<DateCode> dcList = dateCodeBoxData.get(packageNumber);

						if (dcList == null)
							dcList = new ArrayList<DateCode>();
						dcList.add(dc);
						dateCodeBoxData.put(packageNumber, dcList);
					}
				}
			} catch (Exception e) {
				log.error("Problem parsing JSON string for label IDs", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}

			if (packageDataList.size() == 0 && dateCodeBoxData.size() > 0) {
				for (Integer packageNumber : dateCodeBoxData.keySet()) {
					List<DateCode> dcList = dateCodeBoxData.get(packageNumber);
					int quantity = 0;
					for (DateCode dc : dcList) {
						quantity += dc.getQuantity();
					}
					PackageData packageData = new PackageData();
					packageData.setPackageNumber(packageNumber);
					packageData.setQuantity(quantity);
					packageDataList.add(packageData);
				}
			}

			Map<String, String> userInputStringMap = new HashMap<String, String>();
			try {
				String userInputListJSON = request.getParameter("userInputListJSON");
				JSONArray userInputListArray = new JSONArray(userInputListJSON);

				for (int i = 0; i < userInputListArray.length(); i++) {
					JSONObject obj = userInputListArray.getJSONObject(i);
					userInputStringMap.put(obj.getString("name"), obj.get("value").toString());

				}
//				labelRequest.getNamedSubStringMap().put(LabelField.TOTAL_QUANTITY, labelRequest.getTotalQuantity());
				userInputStringMap.put("DATE_CODE_QTY1", quantityOnEachLabel);// quantity
				userInputStringMap.put("TOTAL_PACKAGES", totalPackages);
				userInputStringMap.put("PACKAGE_NUMBER",String.valueOf(packNumber));
			} catch (Exception e) {
				log.error("Problem parsing JSON string for user input fields", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}

			try {
//				Class<?> labelPrintDataClass = Class.forName("com.label.model.LabelPrintData");

				String labelIdListJSON = request.getParameter("labelIdListJSON");

				// System.out.println(this.getClass().getName()+".printDeliveryBySHC() | value
				// of labelIdListJSON: "+labelIdListJSON+" | totalPackages: "+totalPackages);

				JSONArray labelIdListArray = new JSONArray(labelIdListJSON);
				for (int i = 0; i < labelIdListArray.length(); i++) {
					// System.out.println(" | Inside the labelIdListArray loop. I'm guessing this
					// will be 1... "+(i+1));

					Label label = labelDao.getLabel(labelIdListArray.getInt(i), user.getLanguage().getId());
					// QC#47682 - Get the Pckg Type details
					List<LabelPackagingType> labelPckgTypeList = new ArrayList<LabelPackagingType>();
					for (LabelPackagingType labelPckgType : label.getPackagingTypeList()) {
						if (labelPckgType.getId() == printLabelSearch.getLabelPckgTypeId()) {
							labelPckgTypeList.add(labelPckgType);
						}
					}
					label.setPackagingTypeList(labelPckgTypeList);
					//
					if (label != null) {
						LabelRequest labelRequest = new LabelRequest();
						labelRequest.setLabel(label);
						labelRequest.setPrinter(printLabelSearch.getPrinter());
						labelRequest.setPackageDataList(packageDataList);
						labelRequest.setPrintQty(labelPrintQty);
						labelRequest.setDateCodeBoxData(dateCodeBoxData);
						labelRequest.setTotalQuantity(labelPrintData.getDeliveryQty());
						labelRequest.setTotalPackage(new Integer(totalPackages));
						// QC47600
						labelRequest.setProcStrategyCd(labelPrintData.getProcStrategyCd());
						labelRequest.setSoldToAccNo(labelPrintData.getSoldToAccNo());
						labelRequest.setShipToAccNo(labelPrintData.getShipToAccNo());
						labelRequest.setBillToAccNo(labelPrintData.getBillToAccNo());
						labelRequest.setVendorPartNo(labelPrintData.getVendorPartNo());
						// QC47600
						Map<String, String> namedSubStringMap = new HashMap<String, String>();
						labelRequest.setNamedSubStringMap(namedSubStringMap);
//						namedSubStringMap.put(LabelField.TOTAL_PACKAGES, Integer.toString(packageDataList.size()));
						namedSubStringMap.put(LabelField.TOTAL_PACKAGES, totalPackages);
//						namedSubStringMap.put(LabelField.TOTAL_QUANTITY, labelPrintData.getDeliveryQty());
						String serialNumber= "";
						labelRequest.setSerialNumber(serialNumber);
						for (LabelField labelField : label.getLabelFieldList()) {
							//QC#49333 start -send the SERIAL_NUMBER on label when SERIAL_NUMBER label field selected
							if(labelField.getLabelTypeField().getLabelApplicationFieldNm().equalsIgnoreCase("SERIAL_NUMBER")) {
//								String serialNumber= "";
								LabelSerialNoAttrib serialNoAttrib = labelDao.getLabelSerialNoAttrib(label.getId());
								if(serialNoAttrib != null) {
									 if(serialNoAttrib.getUseAlphaPrefix().equals("Y")) {
										 if(serialNoAttrib.getMaxSizeOfSn().intValue() == 1) {
											 serialNumber = serialNoAttrib.getNextAlphaToUse();
											 this.updateNextAlphaToUse(serialNoAttrib);
										 }else {
											 //qc54097 change int to long value
											 //int resetVal = this.getResetVal(serialNoAttrib.getMaxSizeOfSn()-1);
											 long resetVal = this.getResetVal(serialNoAttrib.getMaxSizeOfSn()-1);
											 String counter =this.getCounterWithReset(labelDao.getLabelSerialNoAttribSequence(),resetVal);
											 serialNumber = serialNoAttrib.getNextAlphaToUse()+counter;
							            	  int c = Integer.parseInt(counter);
							            	  if(c == resetVal) {
							            		  this.updateNextAlphaToUse(serialNoAttrib);
							            	  }
										 }
										 
						              }else {
						            	  //qc54097 change int to long value
						            	  //int resetVal = this.getResetVal(serialNoAttrib.getMaxSizeOfSn());
						            	  long resetVal = this.getResetVal(serialNoAttrib.getMaxSizeOfSn());
						            	  serialNumber = this.getCounterWithReset(labelDao.getLabelSerialNoAttribSequence(),resetVal);
						              }
									labelRequest.setSerialNumber(serialNumber);
									userInputStringMap.put("SERIAL_NUMBER", serialNumber);
								}else {
									errorMessages.add(messageSource.getMessage("serial.number.error.message", null, user.getLocale()));
									return;
								}
							}
							//QC49333 end
							if (userInputStringMap
									.containsKey(labelField.getLabelTypeField().getLabelApplicationFieldNm())) {
								namedSubStringMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
										userInputStringMap
												.get(labelField.getLabelTypeField().getLabelApplicationFieldNm()));
							}
						}
						labelRequestList.add(labelRequest);
					}
				}
				int jobId = getJobId(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(), user.getId());
				if (errorMessages.size() == 0) {
					LabelResponse labelReponse = bartenderLabelService.print(labelRequestList, user,
							printLabelSearch.getDelivery());
					if (labelReponse.isSuccess()) {
						try {
							for (LabelRequest labelRequest : labelRequestList) {
								LabelPrintHistDelivery hist = new LabelPrintHistDelivery();
//								hist.setLabelQty(printLabelSearch.getLabelsPerPackage());
								hist.setLabelQty(labelPrintQty);//QC49333 set duplicate label qty
								hist.setCreateUser(user);
								hist.setSerialNumber(labelRequest.getSerialNumber());//QC49333 set Serial Number on Label print hist delivery table
								// hist.setXml(xml);
								// System.out.println("---xml file---"+ labelReponse);
								// System.out.println("---xml---"+ labelRequest);

								// ME: 10/01/2020 - Default was set to 1, should now be the total packages /
								// label required to print.
//								hist.setLabelQty(new Integer(totalPackages));
								//
								hist.setXml(labelReponse.getXml());
								hist.setDeliveryLineNo(printLabelSearch.getDeliveryLine());
								hist.setDeliveryNo(printLabelSearch.getDelivery());
								hist.setLabel(labelRequest.getLabel());
								hist.setJobId(jobId);
								// QC47600
								hist.setProcStrategyCd(labelRequest.getProcStrategyCd());
								hist.setVendorPartNo(labelRequest.getVendorPartNo());
								hist.setSoldToAccNo(labelRequest.getSoldToAccNo());
								// QC47600
								hist.setLabelPckgTypeId(labelRequest.getLabel().getPackagingTypeList().get(0).getId()); // QC#47682
								// System.out.println("jobid" + jobId + "pcid" +pieceIdentifier + "case" +
								// caseIdentifier + printLabelSearch.getLabelsPerPackage() );
								if (pieceIdentifier != null) {
									hist.setPieceIdentifier(pieceIdentifier);
								}
								if (caseIdentifier != null) {
									hist.setCaseIdentifier(caseIdentifier);
								}
								if (billToCustomer != null) {
									hist.setBillToCustomer(billToCustomer);
								} else {
									hist.setBillToCustomer(labelRequest.getBillToAccNo());
								}
								if (shipToCustomer != null) {
									hist.setShipToCustomer(shipToCustomer);
								} else {
									hist.setShipToCustomer(labelRequest.getShipToAccNo());
								}
								
								hist.setRePrintFl("N");   //QC49333 set reprint_fl 'N' when label print first time
								hist.setPrintedFrom(printLabelSearch.getPrinter());//QC53871
								labelDao.insertLabelPrintHistoryDelivery(hist);

							}
						} catch (Exception he) {
							log.error("Problem inserting label history", he);
						}
						/*
						 * System.out.println("flags:user.getWarehouse().getSendToWmsFl()"+user.
						 * getWarehouse().getSendToWmsFl()+"::user.getWarehouse().getSendToLscFl()"+user
						 * .getWarehouse().getSendToLscFl()); if(user.getWarehouse().getSendToLscFl() !=
						 * null && user.getWarehouse().getSendToLscFl().equals("Y")) {
						 * FtpHelper.createFile(labelPrintData); }
						 * if(user.getWarehouse().getSendToWmsFl() != null &&
						 * user.getWarehouse().getSendToWmsFl().equals("Y")) {
						 * deliveryDataService.updateWMS(loadIds, user.getWarehouse().getName()); }
						 */
						if (printCount == 0) {
							successMessages.add(labelReponse.getMessage());
						}
					} else {
						errorMessages.add(labelReponse.getMessage());
					}
				}
			} catch (Exception e) {
				log.error("Problem parsing JSON string for label IDs", e);
				errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
				errorMessages.add(e.toString());
			}

		}
	}

	public void printReceivingWaybill(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch, HttpServletRequest request) {
		List<LabelRequest> labelRequestList = new ArrayList<LabelRequest>();

		// only pass 1 package with the total packages passed the number of labels to
		// print.
		// this will reduce the size of the XML passed to bartender
		List<PackageData> packageDataList = new ArrayList<PackageData>();
		PackageData packageData = new PackageData();
		packageData.setPackageNumber(1);
		packageData.setQuantity(1);
		packageDataList.add(packageData);

		Map<String, String> userInputStringMap = new HashMap<String, String>();
		try {
			String userInputListJSON = request.getParameter("userInputListJSON");
			JSONArray userInputListArray = new JSONArray(userInputListJSON);
			for (int i = 0; i < userInputListArray.length(); i++) {
				JSONObject obj = userInputListArray.getJSONObject(i);
				userInputStringMap.put(obj.getString("name"), obj.get("value").toString());
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for user input fields", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}

		try {
			String labelIdListJSON = request.getParameter("labelIdListJSON");
			JSONArray labelIdListArray = new JSONArray(labelIdListJSON);
			for (int i = 0; i < labelIdListArray.length(); i++) {
				Label label = labelDao.getLabel(labelIdListArray.getInt(i), user.getLanguage().getId());
				if (label != null) {
					LabelRequest labelRequest = new LabelRequest();
					labelRequest.setLabel(label);
					labelRequest.setPrinter(printLabelSearch.getPrinter());
					labelRequest.setPackageDataList(packageDataList);
					labelRequest.setPrintQty(printLabelSearch.getTotalPackages());
					// labelRequest.setPrintQty(printLabelSearch.getLabelsPerPackage());
					labelRequest.setTotalPackage(printLabelSearch.getTotalPackages());

					// System.out.println(" | printQty: "+labelRequest.getPrintQty().intValue()+" |
					// totalPackages: "+labelRequest.getTotalPackage().intValue());

					Map<String, String> namedSubStringMap = new HashMap<String, String>();
					labelRequest.setNamedSubStringMap(namedSubStringMap);
					namedSubStringMap.put(LabelField.TOTAL_PACKAGES,
							Integer.toString(printLabelSearch.getTotalPackages()));
					// namedSubStringMap.put(LabelField.WAYBILL, printLabelSearch.getWaybill());
					for (LabelField labelField : label.getLabelFieldList()) {

						namedSubStringMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
								userInputStringMap.get(labelField.getLabelTypeField().getLabelApplicationFieldNm()));
					}

					labelRequestList.add(labelRequest);
				}
			}

			if (errorMessages.size() == 0) {
				LabelResponse labelReponse = bartenderLabelService.print(labelRequestList, user,
						printLabelSearch.getDelivery());
				if (labelReponse.isSuccess()) {
					successMessages.add(labelReponse.getMessage());
				} else {
					errorMessages.add(labelReponse.getMessage());
				}
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for label IDs", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}
	}

	public void printInBondLabel(User user, Map<String, Object> map, List<String> errorMessages,
			List<String> successMessages, PrintLabelSearch printLabelSearch, HttpServletRequest request) {
		List<LabelRequest> labelRequestList = new ArrayList<LabelRequest>();

		// only pass 1 package with the total packages passed the number of labels to
		// print.
		// this will reduce the size of the XML passed to bartender
		List<PackageData> packageDataList = new ArrayList<PackageData>();
		PackageData packageData = new PackageData();
		packageData.setPackageNumber(1);
		packageData.setQuantity(1);
		packageDataList.add(packageData);

		Map<String, String> userInputStringMap = new HashMap<String, String>();
		try {
			String userInputListJSON = request.getParameter("userInputListJSON");
			JSONArray userInputListArray = new JSONArray(userInputListJSON);
			for (int i = 0; i < userInputListArray.length(); i++) {
				JSONObject obj = userInputListArray.getJSONObject(i);
				userInputStringMap.put(obj.getString("name"), obj.get("value").toString());
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for user input fields", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}

		try {
			String labelIdListJSON = request.getParameter("labelIdListJSON");
			JSONArray labelIdListArray = new JSONArray(labelIdListJSON);
			for (int i = 0; i < labelIdListArray.length(); i++) {
				Label label = labelDao.getLabel(labelIdListArray.getInt(i), user.getLanguage().getId());
				if (label != null) {
					LabelRequest labelRequest = new LabelRequest();
					labelRequest.setLabel(label);
					labelRequest.setPrinter(printLabelSearch.getPrinter());
					labelRequest.setPackageDataList(packageDataList);
					// labelRequest.setPrintQty(printLabelSearch.getLabelsPerPackage());
					labelRequest.setPrintQty(printLabelSearch.getTotalPackages());
					labelRequest.setTotalPackage(printLabelSearch.getTotalPackages());

					Map<String, String> namedSubStringMap = new HashMap<String, String>();
					labelRequest.setNamedSubStringMap(namedSubStringMap);
					namedSubStringMap.put(LabelField.TOTAL_PACKAGES,
							Integer.toString(printLabelSearch.getTotalPackages()));

					for (LabelField labelField : label.getLabelFieldList()) {
						namedSubStringMap.put(labelField.getLabelTypeField().getLabelApplicationFieldNm(),
								userInputStringMap.get(labelField.getLabelTypeField().getLabelApplicationFieldNm()));
					}

					labelRequestList.add(labelRequest);
				}
			}

			if (errorMessages.size() == 0) {
				LabelResponse labelReponse = bartenderLabelService.print(labelRequestList, user,
						printLabelSearch.getDelivery());
				if (labelReponse.isSuccess()) {
					successMessages.add(labelReponse.getMessage());
				} else {
					errorMessages.add(labelReponse.getMessage());
				}
			}
		} catch (Exception e) {
			log.error("Problem parsing JSON string for label IDs", e);
			errorMessages.add(messageSource.getMessage("error.contact.support", null, user.getLocale()));
			errorMessages.add(e.toString());
		}
	}

	private String getLabalPrintData(LabelPrintData labelPrintData, LabelField labelField) {
		String returnValue = null;
		try {
			Class<?> labelPrintDataClass = Class.forName("com.label.model.LabelPrintData");
			if (labelPrintDataClass.getDeclaredMethod(labelField.getLabelTypeField().getJavaFieldNm()) != null) {
				Method method = labelPrintDataClass.getDeclaredMethod(labelField.getLabelTypeField().getJavaFieldNm());
				if (method != null) {
					Object value = method.invoke(labelPrintData);
					if (value != null)
						returnValue = value.toString();
				}
			}

		} catch (Exception e) {
			log.error("Problem pulling label print data", e);
		}
		return returnValue;
	}

	private void savePrintJob(String deliveryNo, String deliveryLineNo, User user, Map<String, Object> map) {
		Job job = new Job();
		job.setCreateUser(user);
		job.setDeliveryLineNo(deliveryLineNo);
		job.setDeliveryNo(deliveryNo);
		String shc_cd = null;
		String labelType = null; //QC#44423
		if (map != null && map.size() > 0) {
			shc_cd = (String) map.get("shc");
			job.setLabelType((String)map.get("labelType")); //QC#44423
			job.setLoadNo((String)map.get("loadNo"));//QC#44423
		}
		if (shc_cd != null && !shc_cd.equalsIgnoreCase("")) {
			job.setShcCode(shc_cd);
		}
		labelDao.insertJob(job);
	}

	/**
	 * Pass in a String and get back either an Integer object or null.
	 * 
	 * @param fieldVal
	 * @return Integer or null if it can't be converted.
	 */
	private Integer returnAsInteger(String fieldVal) {
		if (fieldVal == null || fieldVal.trim().length() == 0)
			return null;
		try {
			return Integer.valueOf(fieldVal);
		} catch (Exception ex) {
			return null;
		}
	}

	// QC 41341
	@RequestMapping(value = "/label/getLatestLabel")
	@ResponseBody
	public Map<String, Object> getLatestLabel(@ModelAttribute PrintLabelSearch printLabelSearch) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> map = new HashMap<String, Object>();
		List<JobLoadLabel> printedLabels = null;
		List<JobLoadLabel> printedLabels1 = null;
		List<JobLoadLabel> printedLabels2 = new ArrayList<>();
		// pr:qc:42858
		List<JobLoad> printedLoads = null;
		List<JobLoad> printedLoads1 = null;
		List<JobLoad> printedLoads2 = new ArrayList<>();
		if (LabelType.DELIVERY_BY_SHC.equals(printLabelSearch.getSearchLabelTypeCode())) {
			Job openJob = labelDao.getOpenJobByUser(user);
			if (openJob != null) {
				printedLabels = labelDao.getPrintedLabelInfoByJob(printLabelSearch.getDelivery());
				printedLabels1 = labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
				printedLoads = labelDao.getPrintedLoadInfoByJob(printLabelSearch.getDelivery());
				printedLoads1 = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
				if (printedLabels1 != null && printedLabels1.size() > 0) {
					printedLabels2.addAll(printedLabels1);
				}
				if (printedLabels != null && printedLabels.size() > 0) {
					printedLabels2.addAll(printedLabels);
					map.put("printedLabels", printedLabels2);
				} else {
					printedLabels = labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
					if (printedLabels != null && printedLabels.size() > 0) {
						map.put("printedLabels", printedLabels);
					}
				}
				if (printedLoads1 != null && printedLoads1.size() > 0) {
					printedLoads2.addAll(printedLoads1);
				}
				if (printedLoads != null && printedLoads.size() > 0) {
					printedLoads2.addAll(printedLoads);
					map.put("printedLoads", printedLoads2);
				} else {
					printedLoads = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
					if (printedLoads != null && printedLoads.size() > 0) {
						map.put("printedLoads", printedLoads);
					}
				}
			} else {
				printedLabels = labelDao.getPrintedLabelInfo(printLabelSearch.getDelivery());
				if (printedLabels != null) {
					map.put("printedLabels", printedLabels);
				}
				printedLoads = labelDao.getPrintedLoadInfo(printLabelSearch.getDelivery());
				if (printedLoads != null) {
					map.put("printedLoads", printedLoads);
				}
			}

		}

		return map;
	}

	// DD: 41527
	@RequestMapping(value = "/label/deleteJobByAdmin")
	@ResponseBody
	public Map<String, Object> deleteJobByAdmin(@RequestParam(name = "jobId") String jobId,
			HttpServletRequest request) {

		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		User user = labelDao.getAuthenticatedlUser();
		Job job = labelDao.getJobById(Integer.parseInt(jobId));

		JobAudit jobAudit = new JobAudit();
		jobAudit.setJobId(Integer.parseInt(jobId));
		jobAudit.setDeliveryNo(job.getDeliveryNo());
		jobAudit.setDeliveryLineNo(job.getDeliveryLineNo());
		jobAudit.setJobCreatedByUserId(job.getCreateUser().getId());
		jobAudit.setChangeRsn("Cancelled By Admin");
		jobAudit.setCreateUser(user);
		try {
			labelDao.insertJobAudit(jobAudit);
			//QC44423 end
			int jobStatusId = 2;
			LabelPrintData labelPrintData = deliveryDataService.getData(job.getDeliveryNo(), job.getDeliveryLineNo(),
					user);
			if (labelPrintData == null) {
				errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
						new Object[] { job.getDeliveryNo(), job.getDeliveryLineNo() }, user.getLocale()));
			} else {
				labelDao.insertCancelJobHist(Integer.parseInt(jobId), user.getId(), labelPrintData.getShipFromCompany(),
						jobStatusId);
			}
			//QC44423 end
			labelDao.deleteJob(Integer.parseInt(jobId));
			successMessages.add(messageSource.getMessage("save.successful", null, user.getLocale()));
		} catch (Exception e) {
			log.error("Problem while cancelling a job. Error on: LabelController.java file, Method: deleteJobByAdmin ",
					e);
			errorMessages.add(e.toString());
		}
		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}

	// SNOW Automation Code Changes
	@RequestMapping(value = "/label/fetchServiceNowURL")
	@ResponseBody
	public Map<String, Object> fetchServiceNowURL(@ModelAttribute PrintLabelSearch printLabelSearch,
			HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();

		try {

			String serviceNowUrl = labelDao.getServiceNowUrl();
			String snowUserName = labelDao.getServiceNowUserName();
			String snowPassword = labelDao.getServiceNowPassword();
			User user = labelDao.getAuthenticatedlUser();
			map.put("SnowUrl", serviceNowUrl);
			map.put("snowUserName", snowUserName);
			map.put("snowPassword", snowPassword);
			map.put("avnetEmpId", user.getAvnetGlobalUserId());
		} catch (Exception e) {
			log.error("fetchServiceNowURL Error", e);
			map.put("message", e.getMessage());
		}
		return map;
//		return new ModelAndView(ApplicationConstants.getJsonView(map));

	}

	// QC#49325
	@RequestMapping(value = "/label/getLabelWHS")
	@ResponseBody
	public Map<String, Object> getLabelWHS() {
		Map<String, Object> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		List<Label> labelsListWHS = labelDao.getLabelWHS(user.getWarehouse().getCode());
		map.put("labelsListWHS", labelsListWHS);
		return map;
	}
	
	//QC51303 start
	@RequestMapping(value = "/label/getManualWHSLabelFields")
	@ResponseBody
	public Map<String, Object> getManualWHSLabelFields(@ModelAttribute LabelPrintHistDelivery delivery, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		map.put("manualWHSLabelFields", labelDao.getLabelFieldListByLabelId(delivery.getLabelId(),user.getLanguage().getId()));
		return map;
	}
	//QC51303 end
	
	//QC49333 Handling Re Print start
		@RequestMapping(value = "/label/getPrintLabelHistory")
		@ResponseBody
		public Map<String, Object> getPrintLabelHistory(@ModelAttribute LabelPrintHistDelivery labelPrintHistDelivery, HttpServletRequest request) {
//			User user = labelDao.getAuthenticatedlUser();
			String caseIdentifier = labelPrintHistDelivery.getCaseIdentifier();
			String deliveryNo = labelPrintHistDelivery.getDeliveryNo();
			String deliveryLineNo = labelPrintHistDelivery.getDeliveryLineNo();
			Map<String, Object> params = new HashMap<String, Object>();

			params.put("printLabelHisList", labelDao.getLabelPrintHistDeliveryList(caseIdentifier, deliveryNo, deliveryLineNo));
			return params;
		}
		
		@RequestMapping(value = "/label/rePrint")
		@ResponseBody
		public Map<String, Object> rePrint(@ModelAttribute LabelPrintHistDelivery labelPrintHistDelivery, HttpServletRequest request) {

			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			LabelResponse labelResponse = null;
			Integer id = labelPrintHistDelivery.getId();
			Integer labelPrintQty = labelPrintHistDelivery.getLabelPrintQty();
			LabelPrintHistDelivery hist = labelDao.getLabelPrintHistDeliveryById(id);
			if(hist.getRePrintFl() == null || hist.getRePrintFl().equalsIgnoreCase("N")) {
				hist.setRePrintFl("Y");
			}
				String xml = hist.getXml();
				String newXml = xml.substring(0, xml.lastIndexOf("<IdenticalCopiesOfLabel>")+"<IdenticalCopiesOfLabel>".length()) + labelPrintQty
			              + xml.substring((xml.lastIndexOf("<IdenticalCopiesOfLabel>")+"<IdenticalCopiesOfLabel>".length()) +(xml.lastIndexOf("</IdenticalCopiesOfLabel>") -( xml.lastIndexOf("<IdenticalCopiesOfLabel>")+"<IdenticalCopiesOfLabel>".length())));
				labelResponse = bartenderLabelService.rePrint(newXml, user);
				
			if(labelResponse.isSuccess()) {
				successMessages.add(labelResponse.getMessage());
			}else {
				errorMessages.add(labelResponse.getMessage()) ;
			}
			hist.setCreateUser(user);
			
			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}
		//QC49333 Handling Re Print end
	//QC49333 start
		//qc54097 change int resetVal to long resetVal
	//public String getCounterWithReset(long num, int resetVal) throws Exception {
	public String getCounterWithReset(long num, long resetVal) throws Exception {
		long retVal = 0;
        String counter="";
        try {
              if(num != 0 && resetVal != 0) {
                     retVal = ((num % resetVal)+1);
              }
              counter = String.format("%0"+String.valueOf(resetVal).length()+"d", retVal);
        } catch(Exception e) {
              throw new Exception("Problem getting next counter value: "+e.toString());
        }
        return counter;
 }
	//QC54097 change int to long value
	public long getResetVal(long maxSize) {
		String resetVal ="";
		 for(int i=1; i<=maxSize; i++) {
			 resetVal+="9";
	        }
		 return Long.parseLong(resetVal);
	}
	public void updateNextAlphaToUse(LabelSerialNoAttrib labelSerialNoAttrib) {
		User user = labelDao.getAuthenticatedlUser();
		if(labelSerialNoAttrib.getNextAlphaToUse().equalsIgnoreCase("Z")) {
			  if(labelSerialNoAttrib.getNextAlphaToUse().equals("z")) {
				  labelSerialNoAttrib.setNextAlphaToUse("a");
			  }else {
				  labelSerialNoAttrib.setNextAlphaToUse("A");
			  }
			  labelSerialNoAttrib.setUpdateUser(user);
			  labelDao.updateLabelSerialNoAttrib(labelSerialNoAttrib);
		  }else {
			  labelSerialNoAttrib.setNextAlphaToUse(String.valueOf((char) (labelSerialNoAttrib.getNextAlphaToUse().charAt(0) + 1)));
			  labelSerialNoAttrib.setUpdateUser(user);
			  labelDao.updateLabelSerialNoAttrib(labelSerialNoAttrib);  
		  } 
	}
	//QC49333 end
	
	// QC#44423
		@RequestMapping(value = "/label/websocketScreen")
		@PreAuthorize("hasAuthority('WEBSK')")
		public ModelAndView websocketScreen(ModelMap model) {

			User user = labelDao.getAuthenticatedlUser();
			if (user.getWarehouse() == null || user.getWarehouse().getId() == null || user.getLabelPrinter() == null
					|| user.getLabelPrinter().getLabelPrinterId() == null) {
	// The user must have their warehouse set before they can print a label
				return new ModelAndView("redirect:../admin/userSettings");
			}

			Map<String, Object> params = new HashMap<>();
			params.put("labelTypeList", labelDao.getLabelTypeList(user.getLanguage().getId()));
			params.put("themeTxPath", user.getThemeTxPath());
			params.put("labelPrinterList", labelDao.getActiveLabelPrinter());

			params.put("printerName", user.getLabelPrinter().getPrinterNm());
			params.put("printer", user.getLabelPrinter().getLabelPrinterId());

			if (!StringUtils.equals(yamlConfig.getEnvironment(), "prod")) {
				// makes testing easier so i don't have to enter a value each time

				params.put("delivery", "8008590248");
				params.put("deliveryLine", "420");

			}

			return new ModelAndView("websocket/websocket", params);
		}

		@RequestMapping(value = "/label/getAoiIpAndPort")
		@ResponseBody
		public Map<String, Object> getAoiIpAndPort(HttpServletRequest request) {
			Map<String, Object> map = new HashMap<String, Object>();

			try {

				String ip = labelDao.getEnvPropByName("AoiIpAddress");
				String port = labelDao.getEnvPropByName("AoiPort");
				map.put("ip", ip);
				map.put("port", port);
			} catch (Exception e) {
				log.error("getAoiIpAndPort Error", e);
				map.put("message", e.getMessage());
			}
			return map;

		}

		@RequestMapping(value = "/label/printLM")
		@ResponseBody
		public Map<String, Object> printLabelMachine(@ModelAttribute PrintLabelSearch printLabelSearch,
				HttpServletRequest request) {

			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<>();
			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			if (LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode())) { // QC#44423
				Map<String, String> doMap = new HashMap<>();
				try {
					System.out.println("Inside printLabelMachine method");
					doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
					if (doMap.isEmpty()) {
						printLabelSearch.setDelivery("");
						printLabelSearch.setDeliveryLine("");
						errorMessages.add("Delivery Not Found");
					} else {
						printLabelSearch.setDelivery(doMap.get("do"));
						printLabelSearch.setDeliveryLine(doMap.get("line"));
					}
					//CR
					List<PrintLabel> printLabel1 = new ArrayList<>();
					String labelFormat="";
					if (StringUtils.isNotBlank(printLabelSearch.getLabelName()))
						labelFormat=String.valueOf(labelDao.getLabelIdLM(printLabelSearch.getLabelName() + ".btw"));
					if(labelFormat!=null && printLabelSearch.getLoadNumber()!=null)
						printLabel1 = labelDao.getLoadnoLabelRecord(printLabelSearch.getLoadNumber(), labelFormat, labelDao.getPackagingTypeIdLM(printLabelSearch.getLabelType()));
					else
						errorMessages.add("Load No or LabelId is null.");
					//CR
					if(!printLabel1.isEmpty()) {
						successMessages.add("Record already exist.");
					}else {
					
					PrintLabel printLabel = new PrintLabel();

					if (printLabelSearch.getDelivery() != null) {
						int jobId = labelDao.getJobIdLM(printLabelSearch.getDelivery(),printLabelSearch.getLoadNumber(),user.getId(),LabelType.LABELING_MACHINE);
						printLabel.setPrintCustLabelId(String.valueOf(jobId));
						printLabel.setSetId(jobId);
					}

					if (StringUtils.isNotBlank(printLabelSearch.getLoadNumber()))
						printLabel.setDO(printLabelSearch.getLoadNumber());
					else
						errorMessages.add("Please Provide Load Number");

					if (StringUtils.isNotBlank(printLabelSearch.getLabelName()))
						printLabel.setLabelFormat(labelFormat);

					if (StringUtils.isNotBlank(printLabelSearch.getShcnumber()))
						printLabel.setLabelCode(printLabelSearch.getShcnumber());

					if (StringUtils.isNotBlank(printLabelSearch.getCustomerPartNo()))
						printLabel.setCpn(printLabelSearch.getCustomerPartNo());

					if (StringUtils.isNotBlank(printLabelSearch.getMfgPartNum())) {
						if (StringUtils.isNotBlank(printLabelSearch.getMfgCode()))
							printLabel.setApn(printLabelSearch.getMfgCode() + printLabelSearch.getMfgPartNum());
						else
							printLabel.setApn("ZZZ" + printLabelSearch.getMfgPartNum());
						printLabel.setPn(printLabelSearch.getMfgPartNum());
					} else
						errorMessages.add("Please provide MFG Part number");

					if (StringUtils.isNotBlank(printLabelSearch.getDateCode1()))
						printLabel.setDc(printLabelSearch.getDateCode1());

					if (StringUtils.isNotBlank(printLabelSearch.getLotCode1()))
						printLabel.setLot(printLabelSearch.getLotCode1());

					if (printLabelSearch.getDOQty() != 0)
						printLabel.setDoQty(printLabelSearch.getDOQty());

					if (StringUtils.isNotBlank(printLabelSearch.getLabelType()))
						printLabel.setLabelType(labelDao.getPackagingTypeIdLM(printLabelSearch.getLabelType()));
					else
						errorMessages.add("Label Type is not found");

					printLabel.setPrintNum(1);
					if (printLabelSearch.getQtyPerPackage() != 0)
						printLabel.setLabelPrintQty(printLabelSearch.getQtyPerPackage());
					else if (printLabelSearch.getQuantity()!=0)
						printLabel.setLabelPrintQty(printLabelSearch.getQuantity());

					printLabel.setNoOfSets(1);
					printLabel.setIsUpdatedLine(0);
				    labelDao.insertPrintLabel(printLabel);
					successMessages.add("Record Inserted successfully");
				}
				} catch (Exception e) {
					errorMessages.add("Error in inserting row in PrintLabel table");
					System.out.println(" | " + this.getClass().getName() + ".printLabelMachine() - dbug: " 
							+ " | Error: " + e.toString());
					e.printStackTrace();
				}

				/*
				 * int printCount = 0; int
				 * pagesToPrint=printLabelSearch.getMultiNoLabel().length;
				 * printLabelSearch.setLabelsPerPackage(1); for (int i = 0; i < pagesToPrint;
				 * i++) { String totalPackages= printLabelSearch.getMultiNoLabel()[i]; int
				 * totalLabel = this.returnAsInteger(totalPackages)==null ? 0 :
				 * this.returnAsInteger(totalPackages); //QC#44423 start
				 * if(LabelType.LABELING_MACHINE.equals(printLabelSearch.getSearchLabelTypeCode(
				 * ))) { Map<String,String> doMap= new HashMap<>();
				 * doMap=redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.
				 * getLoadNumber()); if(doMap.isEmpty()) { printLabelSearch.setDelivery("");
				 * printLabelSearch.setDeliveryLine(""); }else {
				 * printLabelSearch.setDelivery(doMap.get("do"));
				 * printLabelSearch.setDeliveryLine(doMap.get("line"));
				 * 
				 * } } //QC#44423 end this.printDeliveryBySHC(user, map, errorMessages,
				 * successMessages, printLabelSearch, request,
				 * printLabelSearch.getMultiLabelRowQty()[i], printCount,totalPackages); }
				 */
			} else {
				errorMessages.add("Label type " + printLabelSearch.getSearchLabelTypeCode() + " not ready.");
			}

			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		}

		@RequestMapping(value = "/label/websocketLoadSearch")
		@ResponseBody
		public Map<String, Object> websocketLoadSearch(@ModelAttribute PrintLabelSearch printLabelSearch,
				HttpServletRequest request) {

			System.out.println("websocketSearch before call:" + printLabelSearch);
			User user = labelDao.getAuthenticatedlUser();
			Map<String, Object> map = new HashMap<String, Object>();
			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			Job openJob = labelDao.getOpenJobByUser(user);
			boolean differentOpenJob=false; //QC52909
			
			
			if (StringUtils.isNotBlank(printLabelSearch.getLoadNumber())
					&& !StringUtils.isNotBlank(printLabelSearch.getDelivery())
					&& !StringUtils.isNotBlank(printLabelSearch.getDeliveryLine())) {
				Map<String, String> doMap = new HashMap<>();
				String delivery = null;
				String line = null;
				doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
				if (doMap.isEmpty()) {
					printLabelSearch.setDelivery("");
					printLabelSearch.setDeliveryLine("");
				} else {
					delivery = doMap.get("do");
					line = doMap.get("line");
					printLabelSearch.setDelivery(delivery);
					printLabelSearch.setDeliveryLine(line);
				}

				map.put("deliveryNumber", delivery);
				map.put("deliveryLineNumber", line);
			} else {
				errorMessages.add("Label type not ready.");
			}

			int dbug = 0;
			
			try {
				LabelPrintData labelPrintData = deliveryDataService.getData(printLabelSearch.getDelivery(),
						printLabelSearch.getDeliveryLine(), user);
				if (labelPrintData == null) {
					dbug = 1;
					errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
							new Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine() },
							user.getLocale()));
				}
				else {
					if(openJob !=null && openJob.getLabelType() != null) { //QC52909
						if(openJob.getLabelType().equals(LabelType.DELIVERY_BY_SHC))
							differentOpenJob=true;
						else if(openJob.getLabelType().equals(LabelType.LABELING_MACHINE) 
								&& openJob.getLoadNo()!=null && printLabelSearch.getLoadNumber()!=null && !openJob.getLoadNo().equals(printLabelSearch.getLoadNumber()))
							differentOpenJob=true;
							
					}
					if(differentOpenJob) {
						labelDao.insertJobHist(openJob, user.getId(),labelPrintData.getShipFromCompany());
						deletePrintJob(openJob);
					}
					Job openJob1 = labelDao.getOpenJobByUser(user);
					if(openJob1==null) {
					map.put("shc", labelPrintData.getSpecialHandlingCode());
					map.put("labelType", LabelType.LABELING_MACHINE);
					map.put("loadNo", printLabelSearch.getLoadNumber());
					savePrintJob(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(), user, map);
					}
					//CR
					List<PrintLabel> printLabel1 = new ArrayList<>();
					if(printLabelSearch.getLoadNumber()!=null)
						printLabel1 = labelDao.getLoadnoLRecordTest(printLabelSearch.getLoadNumber());
					else
						errorMessages.add("Load No is Empty.");
					//CR
					if(!printLabel1.isEmpty()) {
						successMessages.add("Record already exist.");
					}else {
					
					PrintLabel printLabel = new PrintLabel();
					if (printLabelSearch.getDelivery() != null) {
						int jobId = labelDao.getJobIdLM(printLabelSearch.getDelivery(),printLabelSearch.getLoadNumber(),user.getId(),LabelType.LABELING_MACHINE);
						printLabel.setPrintCustLabelId(String.valueOf(jobId));
						printLabel.setSetId(jobId);
					}
					if (StringUtils.isNotBlank(printLabelSearch.getLoadNumber()))
						printLabel.setDO(printLabelSearch.getLoadNumber());
					else
						errorMessages.add("Please Provide Load Number");
					if (StringUtils.isNotBlank(labelPrintData.getSpecialHandlingCode()))
						printLabel.setLabelCode(labelPrintData.getSpecialHandlingCode());
					if (StringUtils.isNotBlank(labelPrintData.getCustomerPartNumber()))
						printLabel.setCpn(labelPrintData.getCustomerPartNumber());
					if (StringUtils.isNotBlank(labelPrintData.getMfgPartNumber())) {
						if (StringUtils.isNotBlank(labelPrintData.getMfgCode()))
							printLabel.setApn(labelPrintData.getMfgCode() + labelPrintData.getMfgPartNumber());
						else
							printLabel.setApn("ZZZ" + labelPrintData.getMfgPartNumber());
						printLabel.setPn(labelPrintData.getMfgPartNumber());
					} else
						errorMessages.add("Please provide MFG Part number");
					if (StringUtils.isNotBlank(labelPrintData.getDateCode1()))
						printLabel.setDc(labelPrintData.getDateCode1());
					if (StringUtils.isNotBlank(labelPrintData.getLotCode1()))
						printLabel.setLot(labelPrintData.getLotCode1());
					if (labelPrintData.getDeliveryQty() != null)
						printLabel.setDoQty(Integer.valueOf(labelPrintData.getDeliveryQty()));
					if (StringUtils.isNotBlank(printLabelSearch.getLabelType()))
						printLabel.setLabelType(labelDao.getPackagingTypeIdLM(printLabelSearch.getLabelType()));
					else
						errorMessages.add("Label Type is not found");
					printLabel.setPrintNum(1);
					if (printLabelSearch.getQtyPerPackage() != 0)
						printLabel.setLabelPrintQty(printLabelSearch.getQtyPerPackage());
					printLabel.setNoOfSets(1);
					printLabel.setIsUpdatedLine(0);
					labelDao.insertPrintLabelWebsocket(printLabel);
					successMessages.add("Record Inserted successfully");
				}
				}

			} catch (Exception e) {
				errorMessages.add("Error in inserting row in PrintLabel table");
				System.out.println(" | " + this.getClass().getName() + ".printSearchDeliveryBySHC() - dbug: " + dbug
						+ " | Error: " + e.toString());
				e.printStackTrace();
			}
			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;

		}


		
		@RequestMapping(value = "/label/getAOIRecord")
		@ResponseBody
		public Map<String, Object> getAOIRecord(@ModelAttribute PrintLabel printLabel, HttpServletRequest request) {
			Map<String, Object> map = new HashMap<>();
			List<String> errorMessages = new ArrayList<String>();
			List<String> successMessages = new ArrayList<String>();
			User user = labelDao.getAuthenticatedlUser();
			if(printLabel.getId()==0) {
				errorMessages.add("Problem in getting Id from AOI.");
			}else {
				
			PrintLabel printLabel1 = labelDao.getAOIRecord(printLabel.getId());
			if(printLabel1==null)
				errorMessages.add("Problem in getting Record from the table.");
			else {
			Label label = labelDao.getLabel(Integer.parseInt(printLabel1.getLabelFormat()), user.getLanguage().getId());
			map.put("LoadNo", printLabel1.getDO());
			map.put("DoQty", printLabel1.getDoQty());
			map.put("PN", printLabel1.getPn());
			map.put("CPN", printLabel1.getCpn());
			map.put("DC", printLabel1.getDc());
			map.put("LC", printLabel1.getLot());
			map.put("labelPrintQty", printLabel1.getLabelPrintQty());
			map.put("labelId", Integer.parseInt(printLabel1.getLabelFormat())); //QC56428
			map.put("labelName", label.getName());  //QC56428
			map.put("labelPackType", printLabel1.getLabelType());  //QC56428
			successMessages.add("Fetched Record successfully.");
			}
			
		}
			if (!errorMessages.isEmpty())
				map.put("errorMessages", errorMessages);
			if (!successMessages.isEmpty())
				map.put("successMessages", successMessages);
			return map;
		//QC44423 ends
		}
		@RequestMapping(value = "/label/printLMLabel")
		@ResponseBody
		public Map<String, Object> printLMLabel(@ModelAttribute PrintLabelSearch printLabelSearch, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		List<String> successMessages = new ArrayList<String>();
		User user = labelDao.getAuthenticatedlUser();
		PrintLabel printLabel1 = labelDao.getAOIRecord(printLabelSearch.getAoiId());
		// Picking issues
		printLabelSearch.setLoadNumber(printLabel1.getDO());
		Map<String, String> doMap = new HashMap<>();
		doMap = redPrairieService.getDoByLoadNumberRP2021(printLabelSearch.getLoadNumber());
		if (doMap.isEmpty()) {
			printLabelSearch.setDelivery("");
			printLabelSearch.setDeliveryLine("");
		} else {
			printLabelSearch.setDelivery(doMap.get("do"));
			printLabelSearch.setDeliveryLine(doMap.get("line"));
		}
		LabelPrintData labelPrintData = deliveryDataService.getData(printLabelSearch.getDelivery(),
				printLabelSearch.getDeliveryLine(), user);
		if (labelPrintData == null) {
			errorMessages.add(messageSource.getMessage("error.delivery.line.not.found",
					new Object[] { printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine() },
					user.getLocale()));
		} else {
		//	if (!labelPrintData.getMfgPartNumber().equals(printLabel1.getPn())) { //QC52946
				/*
				 * int jobId = labelDao.getJobId(labelPrintData.getDeliveryNumber(),
				 * labelPrintData.getDeliveryLineNumber(), user.getId()); int userId =
				 * user.getId(); String notes = ("Part number "+
				 * labelPrintData.getMfgPartNumber()+" picked does not match Red Prairie." +
				 * " Job was automatically cancelled"); int processAudit = 2; // int jobStatusId
				 * = 2; // labelDao.insertJobHistory(jobId, printLabelSearch.getLoadNumber(),
				 * jobStatusId, userId,labelPrintData.getShipFromCompany());
				 * labelDao.deleteJob(jobId); labelDao.insertJobProcessAudit(jobId, userId,
				 * processAudit, notes);
				 * errorMessages.add(messageSource.getMessage("pickingissues.errmsg", null,
				 * user.getLocale()));
				 * 
				 */
			//	warningMessages.add(messageSource.getMessage("pickingissues.errmsg", null,
			//			  user.getLocale()));
			//	}
                    // QC#44423
            			int printCount = 0;
            			int packageNumber = 0;
            			printLabelSearch.setLabelsPerPackage(1);
            			int pagesToPrint;
            			if("Y".equals(printLabelSearch.getSerialNumberFlag())) {
            				pagesToPrint = printLabelSearch.getXmlQty(); //QC 49333 Passing xml quantity
            				for (int i = 0; i < pagesToPrint; i++) {
            					packageNumber++;
            					int labelPrintQty = printLabelSearch.getIdenticalCopies();
            					String totalPackages = String.valueOf(printLabelSearch.getXmlQty());
            					this.printDeliveryBySHC(user, map, errorMessages, successMessages, printLabelSearch, request,
            							printLabelSearch.getQuantity().toString(), printCount, totalPackages,labelPrintQty,packageNumber);
            				}
            			}else {
            				pagesToPrint = printLabelSearch.getMultiNoLabel().length;
            				for (int i = 0; i < pagesToPrint; i++) {
            					packageNumber++;
            					String totalPackages = printLabelSearch.getMultiNoLabel()[i];
            					this.printDeliveryBySHC(user, map, errorMessages, successMessages, printLabelSearch, request,
            							printLabelSearch.getMultiLabelRowQty()[i], printCount, totalPackages, new Integer(totalPackages), packageNumber);
            				}
            			}
            			//QC49333 end
            		
		}
		if (!errorMessages.isEmpty())
			map.put("errorMessages", errorMessages);
		if (!successMessages.isEmpty())
			map.put("successMessages", successMessages);
		return map;
	}
		//QC44423 ends
		//QC56428 start
	@RequestMapping(value = "/label/getPrinterListByPackageType")
	@ResponseBody
	public Map<String, Object> getPrinterListByPackageType(HttpServletRequest request) {

		Map<String, Object> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		map.put("useDefaultPrinterFl", user.getUseDefaultPrinterFl());
		map.put("printerList", labelDao.getUserPackTypePrinterXrefList(user.getId()));
		return map;
	}
	//QC56428 end
	//QC60148 start
	@RequestMapping(value = "/label/resetLoad")
	@ResponseBody
	public Map<String, Object> resetLoad(@ModelAttribute PrintLabelSearch printLabelSearch, HttpServletRequest request) {

		Map<String, Object> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		int deleteRow = labelDao.deletePrintLabelByLoadNo(printLabelSearch.getLoadNumber());
		if(deleteRow != 0) {
			Job openJob1 = labelDao.getOpenJobByUser(user);
			int jobId;
			int processAudit = 4;
			String notes = "Load "+printLabelSearch.getLoadNumber()+" was reset by "+user.getFirstNm()+" "+user.getLastNm();
			if (openJob1 == null) {
				jobId = labelDao.getJobId(printLabelSearch.getDelivery(), printLabelSearch.getDeliveryLine(),user.getId());
			}
			else {
				jobId = labelDao.getJobId(openJob1.getDeliveryNo(), openJob1.getDeliveryLineNo(),
						user.getId());
			}
			labelDao.insertJobProcessAuditTable(jobId, user.getId(), processAudit, notes);
		}
		map.put("successMsg", messageSource.getMessage("load.reset.successfully", null, user.getLocale()));
		return map;
	}
	//QC60148 end
	//QC53722 start
	@RequestMapping(value = "/label/addNewApprovedPartAndSendMail")
	@ResponseBody
	public Map<String, Object> addNewApprovedPartAndSendMail(@ModelAttribute ApprovedPart approvedPart, HttpServletRequest request)
			throws MessagingException {
		Map<String, Object> map = new HashMap<>();
		User user = labelDao.getAuthenticatedlUser();
		if (StringUtils.isBlank(approvedPart.getPartNumber())) {
			map.put("errorMsg", "Part number is missing for approved part. Must correct before continuing.");
			return map;
		} else if (StringUtils.isBlank(approvedPart.getPartMfgId())) {
			map.put("errorMsg", "Part number(" + approvedPart.getPartNumber()
					+ ") is missing the part mfg id value. Must correct before continuing.");
			return map;
		} else if (StringUtils.isBlank(approvedPart.getSupplierCode())) {
			map.put("errorMsg", "Part number(" + approvedPart.getPartNumber()
					+ ") is missing the supplier code value. Must correct before continuing.");
			return map;
		} else if (StringUtils.isBlank(approvedPart.getCustPartNo())) {
			map.put("errorMsg", "Part number(" + approvedPart.getPartNumber()
					+ ") is missing the customer part number value. Must correct before continuing.");
			return map;
		}
		String successMsg = "";
		int port = request.getServerPort();
		String protocol = request.getScheme();  
        String serverName = request.getServerName();
		
		Boolean partExists = Boolean.valueOf(request.getParameter("partExists"));
		ApprovedPartType approvedPartType = labelDao
				.getApprovedbyId(Integer.parseInt(request.getParameter("approvedPartTypeId")));
		if (!partExists) {
			approvedPart.setApprovedPartTypeId(approvedPartType.getApprovedPartTypeId());
			approvedPart.setCreateUser(user);
			approvedPart.setUpdateUser(user);
			labelDao.insertApprovedPart(approvedPart);
			successMsg = messageSource.getMessage("approved.part.inserted", null, user.getLocale());			
		}else {
			successMsg = messageSource.getMessage("approved.part.already.present", null, user.getLocale());
		}
		if(!StringUtils.isBlank(approvedPartType.getApprovalGroupEmail())) {
			System.out.println("inside mail");
			Properties props = new Properties();
			props.put("mail.smtp.host", "smtprelay.avnet.com");
			props.put("mail.smtp.port", "25");

			StringBuilder tableBuilder = new StringBuilder();
			String baseUrl = "";
			
			if(yamlConfig.getEnvironment().equalsIgnoreCase("local")) {
				baseUrl = protocol+"://"+serverName+":"+port+"/admin/getPartsPendingApprovalQueue";
			}else {
				baseUrl = protocol+"://"+serverName+"/admin/getPartsPendingApprovalQueue";
			}

			tableBuilder.append(
					"<p>There are currently ALPS parts that require your attention to approve or reject.  They are as follows:</p>")
					.append("<table width='100%' border='1' align='center'>").append("<tr>").append("<th>Part Number</th>")
					.append("<th>Part Mfg ID</th>").append("<th>Cust Part No</th>").append("<th>Supplier Code</th>")
					.append("</tr>");

			tableBuilder.append("<tr>").append("<td>").append(approvedPart.getPartNumber()).append("</td>").append("<td>")
					.append(approvedPart.getPartMfgId()).append("</td>").append("<td>").append(approvedPart.getCustPartNo())
					.append("</td>").append("<td>").append(approvedPart.getSupplierCode()).append("</td>").append("</tr>");

			tableBuilder.append("</table>");
			tableBuilder.append("<p>Please click on the following link : </p>");
			tableBuilder.append("<p><a href=\"").append(baseUrl).append("\">").append(baseUrl).append("</a></p>");

			String text = tableBuilder.toString();
			Session session = Session.getDefaultInstance(props);
			Message msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress("do-not-reply@avnet.info", false));
			msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(approvedPartType.getApprovalGroupEmail()));
			if (!StringUtils.equals(yamlConfig.getEnvironment(), "prod")) {
				msg.setSubject("ALPS Parts Require Approval or Rejection - Tier: " + yamlConfig.getEnvironment().toUpperCase());
			} else {
				msg.setSubject("ALPS Parts Require Approval or Rejection");
			}
			msg.setContent("test", "text/html");
			msg.setSentDate(new Date());
			MimeBodyPart messageBodyPart = new MimeBodyPart();
			messageBodyPart.setContent(text, "text/html");
			Multipart multipart = new MimeMultipart();
			multipart.addBodyPart(messageBodyPart);
			msg.setContent(multipart);
			Transport.send(msg);
			successMsg =  successMsg+" "+ messageSource.getMessage("send.mail.to.user", null, user.getLocale());
		}else {
			map.put("errorMsg", messageSource.getMessage("no.mail.attached", null, user.getLocale()));
		}
		map.put("successMsg", successMsg);
		return map;
	}

	@RequestMapping(value = "/label/getApprovedPartsQueueList")
	@ResponseBody
	public Map<String, Object> getApprovedPartsQueuelist(@RequestParam(value="shcCode") String shcCode,
			@RequestParam(value="lastXdaysToShow") String lastXdaysToShow) {
		Map<String, Object> map = new HashMap<>();
		List<ApprovedPart> approvedPartsQueuelist = labelDao.getApprovedPartsQueueList(shcCode, lastXdaysToShow);
		SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy hh:mm a");
		for (ApprovedPart part : approvedPartsQueuelist) {
			if (StringUtils.isNotBlank(part.getApprovedPartCd())) {
				if (part.getApprovedPartCd().equals("A"))
					part.setApprovedPartCd("Approved");
				else if (part.getApprovedPartCd().equals("R"))
					part.setApprovedPartCd("Rejected");
				else if (part.getApprovedPartCd().equals("O"))
					part.setApprovedPartCd("One Time Exception");
			} else {
				part.setApprovedPartCd("Not Reviewed");
			}
			if (part.getUpdateDt() != null) {
				String formattedDate = sdf.format(part.getUpdateDt());
				// Temporarily add the formatted date to the map or modify as needed
				part.setFormattedUpdateDt(formattedDate); // If you're using a formattedUpdateDt, or you can return the
															// formatted value directly
			}
		}
		map.put("approvedPartsQueueList", approvedPartsQueuelist);
		return map;
	}
	//QC53722 end
}