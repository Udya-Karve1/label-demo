package com.label.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.ibatis.annotations.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.label.domain.LabelPrintHistDelivery;
import com.label.domain.LabelType;
import com.label.domain.ReportData;
import com.label.domain.User;
import com.label.domain.Warehouse;
import com.label.form.LabelPrintHistorySearch;
import com.label.form.LabelReportSearchFilter;
import com.label.mapper.LabelDao;
import com.opencsv.CSVWriter;

@Controller
public class ReportController {

	@Autowired
	LabelDao labelDao;
	
	@Autowired 
	MessageSource messageSource;
	
	@RequestMapping(value = "/report/labelPrintHistory")
	@PreAuthorize("hasAuthority('REPRT')")
    public ModelAndView printHistory(ModelMap model) {
		User user = labelDao.getAuthenticatedlUser();
        Map<String, Object> params = new HashMap<>();
        params.put("labelTypeList", labelDao.getLabelTypeList(user.getLanguage().getId()));
        params.put("themeTxPath", user.getThemeTxPath());
        return new ModelAndView("report/labelPrintHistory", params);
    }

	@RequestMapping(value = "/report/getLabelPrintHistory")
	@ResponseBody
	public Map<String, Object> getPrintHistory(@ModelAttribute LabelPrintHistorySearch search) {
		User user = labelDao.getAuthenticatedlUser();
		search.setLanguageId(user.getLanguage().getId());
		Map<String, Object> map = new HashMap<>();
		List<String> errorMessages = new ArrayList<String>();
		
		if (LabelType.DELIVERY_BY_SHC.equals(search.getSearchLabelTypeCode())) {
			List<LabelPrintHistDelivery> historyList = labelDao.getLabelPrintHistDelivery(search);
			if (historyList != null && historyList.size() > 0) {
				map.put("historyList", historyList);
			} else {
				errorMessages.add(messageSource.getMessage("error.no.label.print.history", null, user.getLocale()));
			}
		}
		
		if (!errorMessages.isEmpty()) map.put("errorMessages", errorMessages);
		return map;
	}
	  // DC : 41084
	  @RequestMapping(value = "/report/LabelReports") 
	  @PreAuthorize("hasAuthority('REPRT')")
	  public ModelAndView printReport(ModelMap model) {
		User user = labelDao.getAuthenticatedlUser();
		Map<String, Object> params = new HashMap<>();
		params.put("labelPackageList", labelDao.getLabelPackage());
		params.put("themeTxPath", user.getThemeTxPath());
		return new ModelAndView("report/LabelReports", params);
	  } 
	  
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportOne")
	  @ResponseBody public Map<String, Object> getReportOne(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<ReportData> reportDataList = labelDao.getReportOne(searchFilter);
		if (null != reportDataList && reportDataList.size() > 0) {
			params.put("report1", reportDataList);
		} else {
			//errorMessages.add("Label Information did not found");
			errorMessages.add("Label Information was not found");//QC 49515
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	  } 
	  
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportOneCSV") 
	  public void getReportOneCSV(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) throws IOException {
		response.setContentType("text/csv");
		String reportName = "User Activity Report.csv";
		response.setHeader("Content-disposition", "attachment;filename=" + reportName);
		List<ReportData> reportDataList = labelDao.getReportOne(searchFilter);
		CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
				CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
//		String[] CSV_HEADER = { "Date", "User Name", "Label Package Type", "Total Job(s) Completed", "Total Label(s) Printed",
//				"Total Time(Minutes)" };
		String[] CSV_HEADER = { "Date", "User Name", "WHS CD", "Inner Labels", "Outer Labels", "Device Labels",
		"Total Label(s) Printed","Inner Time","Outer Time","Device Time","Total Time" }; //QC 47471 added WHS CD column
		csvWriter.writeNext(CSV_HEADER);
		for (ReportData user : reportDataList) {
//			String[] data = { String.valueOf(user.getJobDate()), user.getUserName(), user.getPackageType(),
//					user.getTotalJobCompleted(), user.getTotalLabelPrinted(), user.getTotalTimeInminutes() };
			String[] data = { String.valueOf(user.getJobDate()), user.getUserName(), user.getWhsCd(), user.getTotalInnerLabels(),
					user.getTotalOuterLabels(), user.getTotalDeviceLabel(), user.getTotalLabelPrinted(),user.getInnerTime(),user.getOutterTime(),user.getDeviceTime()
					,user.getTotalTimeInminutes()};//QC 47471 added warehouse code
			csvWriter.writeNext(data);
		}
		csvWriter.close();
	  }
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportTwo")
	  @ResponseBody public Map<String, Object> getReportTwo(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<ReportData> reportDataList = labelDao.getReportTwo(searchFilter);
		if (null != reportDataList && reportDataList.size() > 0) {
			params.put("report2", reportDataList);
		} else {
			//errorMessages.add("Label Information did not found");
			errorMessages.add("Label Information was not found");//QC 49515
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	  }
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportTwoCSV") 
	  public void getReportTwoCSV(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) throws IOException {
		response.setContentType("text/csv");
		String reportName = "Label Activity Summary.csv";
		response.setHeader("Content-disposition", "attachment;filename=" + reportName);
		List<ReportData> reportDataList = labelDao.getReportTwo(searchFilter);
		CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
				CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
		String[] CSV_HEADER = { "Date", "WHS CD", "SHC Code", "Label Package Type", "Total Label(s) Printed"}; //QC 47471 added WHS CD column
		csvWriter.writeNext(CSV_HEADER);
		for (ReportData user : reportDataList) {
			String[] data = { String.valueOf(user.getJobDate()),user.getWhsCd(), user.getShcCode(), user.getPackageType(),
					          user.getTotalLabelPrinted()};//QC 47471 added warehouse code
			csvWriter.writeNext(data);
		}
		csvWriter.close();
	  }
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportThree")
	  @ResponseBody public Map<String, Object> getReportThree(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<ReportData> reportDataList = labelDao.getReportThree(searchFilter);
		if (null != reportDataList && reportDataList.size() > 0) {
			params.put("report3", reportDataList);
		} else {
			//errorMessages.add("Label Information did not found");
			errorMessages.add("Label Information was not found");//QC 49515
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	  }
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportThreeCSV") 
	  public void getReportThreeCSV(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) throws IOException {
		response.setContentType("text/csv");
		String reportName = "Label Activity Detail.csv";
		response.setHeader("Content-disposition", "attachment;filename=" + reportName);
		List<ReportData> reportDataList = labelDao.getReportThree(searchFilter);
		CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
				CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
//		String[] CSV_HEADER = { "Label Name","Label Package Type","SHC Code","Job ID","Job Start Date","Job Completion Date","DO","DO Line","Total Minutes Worked"
//				,"Bill to Account No","Ship to Account No","Qty Printed"};
		String[] CSV_HEADER = { "Job ID","DO","DO Line","SHC Code", "WHS CD", "Bill to Account No","Ship to Account No", "Sold to Account No", "Job Start Date","Job Completion Date",
				"Job Minutes Worked","Label Name","Label Package Type"
				,"Qty Printed", "Printer Name", "Printer Category", "Printer Type", 
				"Facility Name", "Station Name"}; //QC 47471 Added warehouse code and sold to account no columns
		csvWriter.writeNext(CSV_HEADER);
		for (ReportData user : reportDataList) {
//			String[] data = { user.getLabelName(),user.getPackageType(), user.getShcCode(), user.getJobId(),user.getJobStartDate(),user.getJobCompleteDate(),
//					          user.getDeliveryNo(),user.getDeliveryLineNo(),user.getTotalJobMinute(),user.getBillToAccNo(),user.getShipToAccNo(),user.getQtyPrinted()};
			String[] data = { user.getJobId(),user.getDeliveryNo(),user.getDeliveryLineNo(),user.getShcCode(),user.getWhsCd(), user.getBillToAccNo(),user.getShipToAccNo(), user.getSoldToAccNo(),
							  user.getJobStartDate(),user.getJobCompleteDate(),user.getTotalJobMinute(),user.getLabelName(),user.getPackageType(),  
							  user.getQtyPrinted(), user.getPrinterName(), user.getPrinterCategoryName(),
							  user.getPrinterType(),user.getFacilityName(),user.getStationName()}; //QC 47471 Added warehouse code and sold to account no
			csvWriter.writeNext(data);
		}
		csvWriter.close();
	  }
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportFour")
	  @ResponseBody 
	  public Map<String, Object> getReportFour(@ModelAttribute LabelReportSearchFilter searchFilter) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<ReportData> reportDataList = labelDao.getReportFour(searchFilter.getFromdatepicker(),
				searchFilter.getTodatepicker(),searchFilter.getSelectedWarehouses());
		if (null != reportDataList && reportDataList.size() > 0) {
			params.put("report4", reportDataList);
		} else {
			//errorMessages.add("Label Information did not found");
			errorMessages.add("Label Information was not found");//QC 49515
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	} 
	  
	  // DC : 41084
	  @RequestMapping(value = "/report/getReportFourCSV") 
	  public void getReportFourCSV(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) throws IOException {
		response.setContentType("text/csv");
		String reportName = "Label Summary Report.csv";
		response.setHeader("Content-disposition", "attachment;filename=" + reportName);
		List<ReportData> reportDataList = labelDao.getReportFour(searchFilter.getFromdatepicker(),
				searchFilter.getTodatepicker(),searchFilter.getSelectedWarehouses());
		CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
				CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
		String[] CSV_HEADER = { "Site", "Label", "Last Print Date", "Total Print Count" }; //QC 47471 Added warehouse code column
		//QC49515 changed warehouse to Site
		csvWriter.writeNext(CSV_HEADER);
		for (ReportData user : reportDataList) {
			String[] data = { user.getWhsCd(), String.valueOf(user.getLabelName()), user.getLastPrintDate(), user.getTotalPrintCount() };//QC 47471 Added warehouse code 
			csvWriter.writeNext(data);
		}
		csvWriter.close();

	}
	  //QC#49517 Start
	  @RequestMapping(value = "/report/getReportFive")
	  @ResponseBody public Map<String, Object> getReportFive(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) {
		Map<String, Object> params = new HashMap<String, Object>();
		List<String> errorMessages = new ArrayList<String>();
		List<ReportData> reportDataList = labelDao.getReportFive(searchFilter);
		if (null != reportDataList && reportDataList.size() > 0) {
			params.put("report5", reportDataList);
		} else {
			errorMessages.add("Label Information was not found");//QC 49515
		}
		if (!errorMessages.isEmpty())
			params.put("errorMessages", errorMessages);
		return params;
	  }
	  @RequestMapping(value = "/report/getReportFiveCSV") 
	  public void getReportFiveCSV(@ModelAttribute LabelReportSearchFilter searchFilter, HttpServletResponse response) throws IOException {
		response.setContentType("text/csv");
		String reportName = "Label Activity Job Summary.csv";
		response.setHeader("Content-disposition", "attachment;filename=" + reportName);
		List<ReportData> reportDataList = labelDao.getReportFive(searchFilter);
		CSVWriter csvWriter = new CSVWriter(response.getWriter(), CSVWriter.DEFAULT_SEPARATOR,
				CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END);
		String[] CSV_HEADER = { "Job ID","DO","DO Line","SHC Code", "WHS CD", "Bill to Account No","Ship to Account No", "Sold to Account No", "Job Start Date","Job Completion Date",
				"Job Minutes Worked","Label Name","Label Package Type","Qty Printed"};
		csvWriter.writeNext(CSV_HEADER);
		for (ReportData user : reportDataList) {
			String[] data = { user.getJobId(),user.getDeliveryNo(),user.getDeliveryLineNo(),user.getShcCode(),user.getWhsCd(), user.getBillToAccNo(),user.getShipToAccNo(), user.getSoldToAccNo(),
							  user.getJobStartDate(),user.getJobCompleteDate(),user.getTotalJobMinute(),user.getLabelName(),user.getPackageType(),  
							  user.getQtyPrinted()}; 
			csvWriter.writeNext(data);
		}
		csvWriter.close();
	  }
	  //QC#49517 End 
	  
	  //QC 47471 Added to fetch all warehouses
	  @RequestMapping(value = "/report/getAllWarehouses")
	  @ResponseBody 
	  public Map<String, Object> getAllWarehouses() {
		Map<String, Object> params = new HashMap<String, Object>();
		List<Warehouse> warehouseList = labelDao.getWarehouseList();
		if (null != warehouseList && warehouseList.size() > 0) {
			params.put("warehouseList", warehouseList);
		} 
		return params;
	} 

}
