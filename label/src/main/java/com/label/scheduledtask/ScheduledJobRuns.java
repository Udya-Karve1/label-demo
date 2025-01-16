package com.label.scheduledtask;

import java.util.Date;
import java.util.List;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.label.domain.ApprovedPart;
import com.label.domain.ApprovedPartType;
import com.label.domain.PartsPendingApprovalQueue;
import com.label.mapper.LabelDao;
import com.label.service.ServerEnvironmentUtil;
import com.label.springconfig.YAMLConfig;

@Component
public class ScheduledJobRuns {
	
	@Autowired
	LabelDao labelDao;
	
	@Autowired
	YAMLConfig yamlConfig;
	//QC53722  Added new class which run the job scheduler
	@Scheduled(cron = "0 0 1 * * *") // Run daily at 01:00 AM cron = "0 0 1 * * *"
	public void scheduleCronTask() throws AddressException, MessagingException {
		String serverName = ServerEnvironmentUtil.getServerName();
		String scheduleCronTaskServer = labelDao.getEnvPropByName("scheduleCronTaskServer");
		if(StringUtils.equalsIgnoreCase(serverName, scheduleCronTaskServer)) {
			System.out.println("scheduleCronTask task runs daily at 01:00 AM.");
			System.out.println("scheduleCronTask running");
			List<ApprovedPartType> approvedPartTypeList = labelDao.getApprovedPartTypeList();
			for(ApprovedPartType approvedPartType : approvedPartTypeList) {
				if(StringUtils.isNotBlank(approvedPartType.getApprovalGroupEmail()) && approvedPartType.getActiveFl().equals("Y")) {
					List<PartsPendingApprovalQueue> approvedPartList = labelDao.getPartsPendingApprovalQueueListByApprovedPartTypeId(approvedPartType.getApprovedPartTypeId());
					if(approvedPartList != null && approvedPartList.size() > 0) {
						   Properties props = new Properties();
						   props.put("mail.smtp.host", "smtprelay.avnet.com");
						   props.put("mail.smtp.port", "25");
						   String baseUrl = "";
							
							if(yamlConfig.getEnvironment().equalsIgnoreCase("prod")) {
								baseUrl = "https://label.avnet.com/admin/getPartsPendingApprovalQueue";
							}else if(yamlConfig.getEnvironment().equalsIgnoreCase("local")) {
								baseUrl = "http://localhost:8080/admin/getPartsPendingApprovalQueue";
							}else {
								baseUrl = "https://label-"+yamlConfig.getEnvironment()+".avnet.com/admin/getPartsPendingApprovalQueue";
							}
						   
						   StringBuilder tableBuilder = new StringBuilder();

					        tableBuilder.append("<p>There are currently ALPS parts that require your attention to approve or reject.  They are as follows:</p>")
					                    .append("<table width='100%' border='1' align='center'>")
					                    .append("<tr>")
					                    .append("<th>Part Number</th>")
					                    .append("<th>Part Mfg ID</th>")
					                    .append("<th>Cust Part No</th>")
					                    .append("<th>Supplier Code</th>")
					                    .append("</tr>");

					        for (PartsPendingApprovalQueue approvedPart : approvedPartList) {
					            tableBuilder.append("<tr>")
					                        .append("<td>").append(approvedPart.getPartNumber()).append("</td>")
					                        .append("<td>").append(approvedPart.getPartMfgId()).append("</td>")
					                        .append("<td>").append(approvedPart.getCustPartNo()).append("</td>")
					                        .append("<td>").append(approvedPart.getSupplierCode()).append("</td>")
					                        .append("</tr>");
					        }

					        tableBuilder.append("</table>");
					        tableBuilder.append("<p>Please click on the following link : </p>");
					        tableBuilder.append("<p><a href=\"").append(baseUrl).append("\">").append(baseUrl).append("</a></p>");

					       String text = tableBuilder.toString();
					       Session session = Session.getDefaultInstance(props);
						   Message msg = new MimeMessage(session);
						   msg.setFrom(new InternetAddress("do-not-reply@avnet.info", false));
						   msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(approvedPartType.getApprovalGroupEmail()));
						   if(!StringUtils.equals(yamlConfig.getEnvironment(), "prod")) {
							   msg.setSubject("ALPS Parts Require Approval or Rejection - Tier: "+yamlConfig.getEnvironment().toUpperCase()); 
						   }else {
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
					}
				}
			}
			System.out.println("scheduleCronTask Completed");
		}
	}
}
