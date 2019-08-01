package com.label.fileUpload;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.User;
import com.label.domain.Warehouse;
import com.label.mapper.LabelDao;
import com.label.model.DateCode;
import com.label.model.LabelPrintData;
import com.label.service.DeliveryDataService;

@Component
public class FtpHelper {
	@Autowired
	LabelDao labelDao;
	DateCode dateCode;
	Warehouse warehouse;
	 
public void createFile(Map<String,Object> mapData) throws IOException
	{ /*
		 * try {
		 */
	System.out.println("MAPdATA "+ mapData);
		String LoadId = "";
		String wms = "";
		Integer avgLabel = 0;
		//User user = labelDao.getAuthenticatedlUser();

		
		/*if(labelPrintData.getDateCodeList().get(0) != null && labelPrintData.getDateCodeList().get(0).getLoadId() != null)
		{
			LoadId = labelPrintData.getDateCodeList().get(0).getLoadId();
			System.out.println("load id "+ labelPrintData.getDateCodeList().get(0).getLoadId());
		}
		else
		{
			LoadId="";
		}
		if(labelPrintData.getWarehouse() != null && labelPrintData.getWarehouse().getAverageLabelRate() != null)
		{
			avgLabel = labelPrintData.getWarehouse().getAverageLabelRate();
		}
		else
		{
			avgLabel = 0;
		}
		
		if(labelPrintData.getWarehouse() != null && labelPrintData.getWarehouse().getSendToWmsFl() != null)
		{
			wms = labelPrintData.getWarehouse().getSendToWmsFl();
		}
		else
		{
			wms = "";
		}
		
		Date date = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
	
		File file = new File("LPSMODC_"+ LoadId + "_" + sdf.format(date) + ".txt");
	  
		//Create the file
		
		if (file.createNewFile())
		{
			System.out.println("File is created!");
		} 
		else 
		{
			System.out.println("File already exists.");
		}
		String data = ""; 

		FileWriter writer = new FileWriter(file);
			data = LoadId 
					+
					"|" + "Label"
				  + "|" + labelPrintData.getDeliveryQty().toString() 
				  + "|" + avgLabel.toString()
				  + "|" + user.getAvnetGlobalUserId().toString() 
				  + "|" + (user.getFirstNm() + " " + user.getLastNm()).toString()
				  + "|" + wms;
	

		writer.write(data);
		writer.close();
		ftp_Connect(file, labelPrintData);
	}
	catch(Exception e)
	{
		e.printStackTrace();
		
	}*/
	
}

public void ftp_Connect(File file,LabelPrintData labelPrintData) {

	String server = "lscsupport.avnet.com";
	int port = 21;
	String user = "modchargesftp";
	String pass = "56jFnhRGHDXwF2idm5rg";

	 
	 FTPClient ftpClient = new FTPClient();
	 FileInputStream fis = null;
	if(labelPrintData.getWarehouse().getSendToLscFl().contains("N"))
	{
		System.out.println("CANNOT FTP ..SEND TO LSC IS N" + labelPrintData.getWarehouse().getSendToLscFl() );
	}
	else {
		
	 try {

	      ftpClient.connect(server, port);
	      ftpClient.login(user, pass);
	      ftpClient.enterLocalPassiveMode();
	 
	      System.out.println("Connected");

	      fis = new FileInputStream(file.toString());
	      ftpClient.storeFile(file.toString(), fis);


	      ftpClient.logout();
	 }
	 catch (IOException e) 
	 {
		 e.printStackTrace();
		  
	}
	 finally
	 {
		 try {
			 if (fis != null) 
			 {
		  
				 fis.close();
			 }
		  
		  
			 ftpClient.disconnect();
			 System.out.println("Disconnected");
		  
		  
		 } catch (IOException e)
		 {
			 e.printStackTrace();
		 }
		  
		}
	}
 }
}