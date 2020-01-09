package com.label.service;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.xml.sax.InputSource;

import com.label.domain.LabelField;
import com.label.domain.User;
import com.label.model.DateCode;
import com.label.model.LabelRequest;
import com.label.model.LabelResponse;
import com.label.model.PackageData;
import com.label.springconfig.YAMLConfig;

import bartender.xsd.FormatType;
import bartender.xsd.MessageType;
import bartender.xsd.NamedSubStringType;
import bartender.xsd.Print;
import bartender.xsd.PrintResponseType;
import bartender.xsd.PrintSetupFullType;
import bartender.xsd.Response;
import bartender.xsd.Response.Command;
import bartender.xsd.XMLScript;

@Component
public class BartenderLabelService {

	private static final Log log = LogFactory.getLog(BartenderLabelService.class);
	
	public static final DateFormat BARTENDER_DATE_FROMAT = new SimpleDateFormat("MMMM dd, yyyy");
	
	private static final DateFormat PRINT_DATE_FORMAT = new SimpleDateFormat("MMM-dd-yyyy_kk:mm");
	private static final byte EOT = 0x04;
	private static final int SOCKET_TIMEOUT = 30000; // 30 seconds
	
	private static final int WAYBILL_LABEL_TYPE_ID = 21;
	private static final int INBOND_LABEL_TYPE_ID = 41;
	

	@Autowired 
	MessageSource messageSource;
	
	@Autowired
	private YAMLConfig yamlConfig;
	
	public LabelResponse print(List<LabelRequest> labelRequests, User user) {
		LabelResponse labelResponse = new LabelResponse();
		boolean doLoop = false;
		int loopQty = 1;
		String requestXml = "";
		String responseXml = "";
		int dbug = 0;
		try {
			
			if(labelRequests != null && labelRequests.size() > 0) {
				LabelRequest lr = null;
				for(int i = 0; i < labelRequests.size(); i++) {
					lr = (LabelRequest)labelRequests.get(i);
					
					if(lr.getLabel() != null && lr.getLabel().getLabelType() != null && lr.getLabel().getLabelType().getId() != null && (lr.getLabel().getLabelType().getId().intValue() == this.WAYBILL_LABEL_TYPE_ID || lr.getLabel().getLabelType().getId().intValue() == this.INBOND_LABEL_TYPE_ID)) {
						doLoop = true;
						loopQty = (lr.getPrintQty() != null ? lr.getPrintQty().intValue() : 1);
						break;
					}
				}
			}
			dbug = 1;
			if(doLoop) {
				dbug = 2;
		//		System.out.println(" | B4 Refactoring....");
		//		requestXml = getRequestXml(labelRequests, user);
		//		System.out.println(" | AFTER Refactoring\n\n");
				boolean showSuccess = true;
				// So if processing Waybills in a loop, have to reset the qty in the XML to 1
				List<LabelRequest> al = new ArrayList<LabelRequest>();
				LabelRequest lr = null;
				for(int i = 0; i < labelRequests.size(); i++) {
					lr = (LabelRequest)labelRequests.get(i);
					lr.setPrintQty(new Integer(1));
					al.add(lr);
				}
				dbug = 5;
				//
				for(int i = 0; i < loopQty; i++) {
					requestXml = getRequestXml((List<LabelRequest>)al, user);
					labelResponse.setXml(requestXml);
			//		System.out.println(" | doLoop - requestXml = "+requestXml);
					responseXml = sendMessage(requestXml);
			//		System.out.println(" | responseXml = "+responseXml);
					parseResponse(responseXml, labelResponse);
					if(labelResponse.isSuccess()) {
						// So if any one of the requests is not successful, then trip flag.
					} else {
						showSuccess = false;
						
					}
				}
				dbug = 10;
			//	if (labelResponse.isSuccess()) {
				if(showSuccess) {
					dbug = 11;
					// use a generic success message instead of the one returned from BarTener
					labelResponse.setMessage(messageSource.getMessage("label.print.success", null, user.getLocale()));
				} else {
					// Shouldn't have to do anything here if it fails
				}
			} else {
				dbug = 20;
				requestXml = getRequestXml(labelRequests, user);
				labelResponse.setXml(requestXml);
			//	System.out.println(" | doLoop - requestXmlinelse = "+requestXml);
				dbug = 21;
				responseXml = sendMessage(requestXml);
				dbug = 22;
				parseResponse(responseXml, labelResponse);
				dbug = 23;
				//
				if (labelResponse.isSuccess()) {
					dbug = 24;
					// use a generic success message instead of the one returned from BarTener
					labelResponse.setMessage(messageSource.getMessage("label.print.success", null, user.getLocale()));
				}
			}
		} catch (SocketTimeoutException to) {
			log.info("Socket Timeout");
			labelResponse.setSuccess(true);
			labelResponse.setMessage(messageSource.getMessage("label.print.success.sto", null, user.getLocale()));
		} catch (Exception e) {
			log.error("Send Print Label Error", e);
			System.out.println(" | "+this.getClass().getName()+".print() - dbug: "+dbug+" | Error: "+e.toString());
			labelResponse.setSuccess(false);
			labelResponse.setMessage("Unable to Print Label - Print Job Failed - Exception thrown: "+e.toString());
		}
		return labelResponse;
	}
	
	private String getRequestXml(List<LabelRequest> labelRequests, User user) throws Exception {
		XMLScript xmlScript = new XMLScript();
		xmlScript.setVersion("2.0");
		XMLScript.Command command = new XMLScript.Command();
		command.setName(user.getAvnetGlobalUserId() + PRINT_DATE_FORMAT.format(new Date()));
		String xmlOutput = "";
		int dbug = 0;
		String packageNumberCurrent="";
	//	System.out.println(" | Inside of getRequestXml() method...");
		try {
			for (LabelRequest labelRequest : labelRequests) {
				dbug = 1;
				labelRequest.getNamedSubStringMap().put(LabelField.TOTAL_QUANTITY, labelRequest.getTotalQuantity());
				dbug = 2;
				LabelField multiOccuranceField = null;
				if(labelRequest.getLabel().getMultiOccurrenceField() != null) {
					multiOccuranceField = (LabelField)labelRequest.getLabel().getMultiOccurrenceField();
					
				}
				dbug = 3;
				if (multiOccuranceField != null) {
					dbug = 4;
					if (LabelField.DATE_LOT_COO_PER_PACKAGE.equals(multiOccuranceField.getLabelTypeField().getLabelApplicationFieldNm())) {
						dbug = 5;
						TreeMap<Integer, List<DateCode>> jobDateCodeBoxData = labelRequest.getDateCodeBoxData();
						for (Integer boxNumber : jobDateCodeBoxData.keySet()) {
							dbug = 6;
							BigDecimal qtyInBox = new BigDecimal(0);
							List<DateCode> dltcList = jobDateCodeBoxData.get(boxNumber);
							dbug = 7;
							for (DateCode dltc : dltcList) {
								qtyInBox = qtyInBox.add(new BigDecimal(dltc.getQuantity()));
							}
							dbug = 8;
							labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_NUMBER, boxNumber.toString());
							labelRequest.getNamedSubStringMap().put(LabelField.QTY_PER_PACKAGE, qtyInBox.toString());
							labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_WEIGHT, labelRequest.getPackageWeight(boxNumber));
							dbug = 9;
							BigDecimal dataCount = new BigDecimal(dltcList.size());
							dbug = 10;
							int numberOfLabels =  dataCount.divide(new BigDecimal(multiOccuranceField.getFieldMaximumOccurrenceQt()), BigDecimal.ROUND_UP).intValue();
							dbug = 11;
							for (int i=0;i<numberOfLabels;i++) {
								dbug = 12;
								int startIndex = multiOccuranceField.getFieldMaximumOccurrenceQt().intValue()*i;
								int endIndex = multiOccuranceField.getFieldMaximumOccurrenceQt().intValue()*(i+1);
								dbug = 13;
								if (endIndex > dltcList.size()) {
									endIndex = dltcList.size();
								}
								dbug = 14;
								command.getFormatSetupOrPrintOrExportPrintPreviewToImage().add(getPrintObject(labelRequest, startIndex, endIndex, multiOccuranceField, dltcList));
							}
						}
					}
				} else if (labelRequest.getPackageDataList() != null) {
					dbug = 20;
					for (PackageData packageData : labelRequest.getPackageDataList()) {
						dbug = 21;
						labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_NUMBER, packageData.getPackageNumber()== null ? "" :packageData.getPackageNumber().toString());
						labelRequest.getNamedSubStringMap().put(LabelField.QTY_PER_PACKAGE,packageData.getQuantity()== null ? "" : packageData.getQuantity().toString());
						labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_WEIGHT, packageData.getWeight());
						
						packageNumberCurrent= packageData.getPackageNumber()== null ? "" :packageData.getPackageNumber().toString();
						command.getFormatSetupOrPrintOrExportPrintPreviewToImage().add(getPrintObject(labelRequest, -1, -1, multiOccuranceField, null));
					}
				} else {
					String totalPackages = labelRequest.getNamedSubStringMap().get(LabelField.TOTAL_PACKAGES);
					if (totalPackages != null) {
						int totalPackagesInt = Integer.parseInt(totalPackages);
						for (int i=1;i<=totalPackagesInt;i++) {
							labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_NUMBER, Integer.toString(i));
							labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_WEIGHT, labelRequest.getPackageWeight(new Integer(i)));;
							
							command.getFormatSetupOrPrintOrExportPrintPreviewToImage().add(getPrintObject(labelRequest, -1, -1, multiOccuranceField, null));
						}
					} else {
						labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_NUMBER, "1");
						labelRequest.getNamedSubStringMap().put(LabelField.TOTAL_PACKAGES, "1");
						labelRequest.getNamedSubStringMap().put(LabelField.PACKAGE_WEIGHT, labelRequest.getPackageWeight(new Integer("1")));
	
						command.getFormatSetupOrPrintOrExportPrintPreviewToImage().add(getPrintObject(labelRequest, -1, -1, multiOccuranceField, null));
					}
				}
			}
			dbug = 40;
			// Reorder the print objects so all the packages print together.
			List<Object> ordered = new ArrayList<Object>();
			int packageNumber = 1;
			int toBoxRange = labelRequests.get(0).getPackageDataList().size();
			boolean packageFound = true;
			while (packageFound) {
				dbug = 42;
				packageFound = false;
				String packageNum = Integer.toString(packageNumber);
				for (Object printObject : command.getFormatSetupOrPrintOrExportPrintPreviewToImage()) {
					dbug = 44;
					Print print = (Print)printObject;
					for (Object subTypeObject : print.getFormatOrMediaHandlingOrLicenseServer()) {
						dbug = 45;
						if (subTypeObject instanceof NamedSubStringType) {
							dbug = 46;
							NamedSubStringType subType = (NamedSubStringType)subTypeObject;
							if (LabelField.PACKAGE_NUMBER.equals(subType.getName())) {
								dbug = 47;
//								if (packageNum.equals(subType.getValue())) {
								if (packageNumberCurrent.equals(subType.getValue())) {
									dbug = 48;
									packageFound = true;
									ordered.add(print);
								}
							}
						}
					}
				}
				dbug = 50;
				packageNumber++;
				if (toBoxRange > 0 && packageNumber > toBoxRange) packageFound = false;
			}
			dbug = 52;
			command.getFormatSetupOrPrintOrExportPrintPreviewToImage().clear();
			command.getFormatSetupOrPrintOrExportPrintPreviewToImage().addAll(ordered);
			dbug = 54;
			xmlScript.getCommand().add(command);
			dbug = 55;
			JAXBContext jcMarshall = JAXBContext.newInstance("bartender.xsd");
			Marshaller marshaller = jcMarshall.createMarshaller();
			marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
			StringWriter writer = new StringWriter();
			marshaller.marshal(xmlScript, writer);
			xmlOutput = writer.toString();
			// Do not log label requests in prod
			if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) { System.out.println("START "+this.getClass().getName()+".getRequestXml() - logging Info now..."); log.info(xmlOutput); System.out.println("END logging Info now."); }
			return xmlOutput;
		} catch(Exception e) {
			throw new Exception(" | "+this.getClass().getName()+".getRequestXml() - dbug: "+dbug+" | Error: "+e.toString()+" ");
		}
	}
	
	private Print getPrintObject(
			LabelRequest labelRequest, 
			int startIndex, 
			int endIndex, 
			LabelField multiOccuranceField, 
			List<?> multiOccruanceFields) {
		Print print = new Print();
		
		PrintSetupFullType printSetup = new PrintSetupFullType();
		printSetup.setPrinter(labelRequest.getPrinter());
		printSetup.setIdenticalCopiesOfLabel(new BigInteger(labelRequest.getPrintQty().toString()));
		print.getFormatOrMediaHandlingOrLicenseServer().add(printSetup);

		FormatType formatType = new FormatType();
		formatType.setValue(labelRequest.getLabelFilePath());
		// The label must be closed so the next label print will always grab the latest label from the share directory
		formatType.setCloseAtEndOfJob(true);
		print.getFormatOrMediaHandlingOrLicenseServer().add(formatType);
		
		Map<String, String> namedSubStringMap = labelRequest.getNamedSubStringMap();
		for (String name : namedSubStringMap.keySet()) {
			NamedSubStringType subType = new NamedSubStringType();
			subType.setName(name);
			if (namedSubStringMap.get(name) != null) {
				subType.setValue(namedSubStringMap.get(name));
			} else {
				subType.setValue("");
			}
			print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
		}
		
		if (startIndex > -1 && multiOccuranceField != null) {
			int fieldIndex = 0;
			for (int i=startIndex;i<endIndex;i++) {
				DateCode dc = (DateCode)multiOccruanceFields.get(i);
				if (dc.getQuantity() != null && dc.getQuantity().intValue() > 0) {
					++fieldIndex;
					//System.out.println("## __##  " + LabelField.DATE_CODE + "++ " + LabelField.REVISION);
					if (LabelField.DATE_LOT_COO_PER_PACKAGE.equals(multiOccuranceField.getLabelTypeField().getLabelApplicationFieldNm())) {
						NamedSubStringType subType = new NamedSubStringType();
						if (!StringUtils.isBlank(dc.getDateCode())) {
							subType = new NamedSubStringType();
							subType.setName(LabelField.DATE_CODE + fieldIndex);
							subType.setValue(dc.getDateCode());
							print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
						}
						if (!StringUtils.isBlank(dc.getLotCode())) {
							subType = new NamedSubStringType();
							subType.setName(LabelField.LOT_CODE + fieldIndex);
							subType.setValue(dc.getLotCode());
							print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
						}
						if (!StringUtils.isBlank(dc.getBatch())) {
							subType = new NamedSubStringType();
							subType.setName(LabelField.BATCH + fieldIndex);
							subType.setValue(dc.getBatch());
							print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
						}
						if (!StringUtils.isBlank(dc.getTraceCode())) {
							subType = new NamedSubStringType();
							subType.setName(LabelField.TRACE_CODE + fieldIndex);
							subType.setValue(dc.getTraceCode());
							print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
						}
						if (!StringUtils.isBlank(dc.getCoo())) {
							subType = new NamedSubStringType();
							subType.setName(LabelField.COO_CODE + fieldIndex);
							subType.setValue(dc.getCoo());
							print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
						}
						subType = new NamedSubStringType();
						subType.setName(LabelField.DATE_CODE_QTY + fieldIndex);
						if (dc.getQuantity() != null) {
							subType.setValue(dc.getQuantity().toString());
						} else {
							subType.setValue("");
						}
						print.getFormatOrMediaHandlingOrLicenseServer().add(subType);
					}
				}
			}
		}
		return print;
	}

	private void parseResponse(String responseXml, LabelResponse labelResponse) {
		//log.info("---- responseXml " + responseXml);
		try {
			JAXBContext jcUnmarshall = JAXBContext.newInstance("bartender.xsd");
			Unmarshaller u = jcUnmarshall.createUnmarshaller();
			Response reponse = (Response)u.unmarshal(new InputSource(new StringReader(responseXml)));
			List<JAXBElement<?>> commands = reponse.getUserOrServerOrCommand();
			if (commands.size() > 0) {
				if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- commands.size() " + commands.size());
				for (JAXBElement<?> responseType : commands) {
					if (responseType.getValue() instanceof String) {
						if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- responseType Name=[" + responseType.getName().getLocalPart() + "] Value=[" + responseType.getValue() + "]");
					} else if (responseType.getValue() instanceof MessageType) {
						MessageType messageType = (MessageType)responseType.getValue();
						if (messageType.getSeverity().equals("Error")) {
							labelResponse.setSuccess(false);
							labelResponse.setMessage(messageType.getText());
							log.info("!!! 1 Label Error - " + messageType.getText());
						}
					} else if (responseType.getValue() instanceof Response.Command) {
						if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- responseType Name=[Command]");
						Command responseCommand = (Command)responseType.getValue();
						List<Object> responsePrintList = responseCommand.getBtSystemOrPrintOrReprint();
						if (responsePrintList.size() > 0) {
							if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- responsePrintList.size() " + responsePrintList.size());
							for (Object responsePrint : responsePrintList) {
								JAXBElement<?> temp = (JAXBElement<?>)responsePrint;
								if (temp.getValue() instanceof PrintResponseType) {
									PrintResponseType printResponseType = (PrintResponseType)temp.getValue();
									List<Object> printDataList = printResponseType.getMessageOrJobStatusOrPrintData();
									if (printDataList.size() > 0) {
										for (Object printDataObj : printDataList) {
											if (printDataObj instanceof PrintResponseType.JobStatus) {
												PrintResponseType.JobStatus status = (PrintResponseType.JobStatus)printDataObj;
												if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- PrintResponseType.JobStatus " + status.isCompleted());
											} else if (printDataObj instanceof PrintResponseType.PrintData) {
												PrintResponseType.PrintData printData = (PrintResponseType.PrintData)printDataObj;
												if (!"prod".equalsIgnoreCase(yamlConfig.getEnvironment())) log.info("---- PrintResponseType.PrintData " + printData.getSummary().getFormatName());
											} else if (printDataObj instanceof MessageType) {
												MessageType messageType = (MessageType)printDataObj;
												if ("Information".equals(messageType.getSeverity())) {
													labelResponse.setSuccess(true);
												} else if (StringUtils.isNotBlank(messageType.getText()) && !messageType.getText().contains("page size")){
													labelResponse.setSuccess(false);
													log.info("!!! 2 Label Error - " + messageType.getText());
												} else {
													labelResponse.setSuccess(true);
												}
												labelResponse.setMessage(messageType.getText());
											} else {
												log.info("---- !!! no match 1");
											}
										}
									} else {
										log.info("---- !!! no print response returned");
									}
								} else {
									log.info("---- !!! no match");
								}
							}
						} else {
							log.info("---- !!! no print response returned");
						}
					}
				}
			} else {
				log.info("---- !!! no commands returned");
			}
		} catch (Exception e) {
			log.error("Parse Print Label Error", e);
			labelResponse.setSuccess(false);
			labelResponse.setMessage(e.toString());
		}
	}

	private String sendMessage(String requestXml) throws Exception {
		StringBuilder sbInput = new StringBuilder();
		Socket s = null;
		try {
			s = new Socket(yamlConfig.getBartenderServer(), yamlConfig.getBartenderServerPort());
			PrintWriter out = new PrintWriter(s.getOutputStream(), true);
			out.println(requestXml);
			out.write(EOT);
			out.flush();

			s.setSoTimeout(SOCKET_TIMEOUT);

		    byte[] buff = new byte[1024];
		    int bufLen = -1;
		    while((bufLen = s.getInputStream().read(buff, 0, buff.length)) > -1) {
		        sbInput.append(new String(Arrays.copyOf(buff, bufLen)));
		        if (sbInput.indexOf("</Response>") > 0) break;
		    }

		} finally {
			if (s != null) s.close();
		}
		return sbInput.toString();
	}
}