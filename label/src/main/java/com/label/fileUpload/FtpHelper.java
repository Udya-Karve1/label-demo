package com.label.fileUpload;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.net.ftp.FTPClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.Job;
import com.label.domain.User;
import com.label.domain.Warehouse;
import com.label.mapper.LabelDao;
import com.label.model.DateCode;
import com.label.model.LabelPrintData;

@Component
public class FtpHelper {
	@Autowired
	LabelDao labelDao;
	 

public void createFile(Map<String,Object> mapData) throws IOException
		{
		try {
		 
	Map<String,Object> data = new HashMap<>();
		Warehouse wareHouse = null;
		String sendToLsc = "";
		String wmsTypeCd = null;
		String loadId = null;
		String empNo = null;
		String empName = null;
		User user = null;
		Job job = null;
		
		for(Entry<String, Object> entry : mapData.entrySet()) {
			
			if(entry.getKey().equals("wareHouse")) {
				wareHouse = (Warehouse) entry.getValue();
				double avgLblRate = wareHouse.getAverageLabelRate();
				wmsTypeCd = wareHouse.getWmsTypeCd();
				sendToLsc = wareHouse.getSendToLscFl();
				data.put("wmsTypeCd", wmsTypeCd);
				data.put("avgLblRate", avgLblRate);
				
			} else if(entry.getKey().equals("job")) {
				job = (Job) entry.getValue();
			//	System.out.println("get JOB"+job.getJobLoadList().get(0).getLoadId());
				for(int i = 0; i<job.getJobLoadList().size();i++)
				{
					loadId = job.getJobLoadList().get(i).getLoadId();
					System.out.println("get load id"+job.getJobLoadList().get(i).getLoadId()+" "+loadId);
					data.put("loadId", loadId);
					for(int j = 0 ; j <job.getJobLoadList().get(i).getJobLoadLabelList().size();j++)
					{System.out.println("get load id"+job.getJobLoadList().get(i).getJobLoadLabelList().get(j).getLabelQt());
						int labelQty = job.getJobLoadList().get(i).getJobLoadLabelList().get(j).getLabelQt();
						data.put("labelQty", labelQty);
		}
		}
				
			
		}
			else if(entry.getKey().equals("user")) {
				
				user = (User) entry.getValue();
				
				empNo = user.getAvnetGlobalUserId();
				data.put("empNo", empNo);
				empName = user.getFirstNm() + " " + user.getLastNm();
				data.put("empName", empName);
		
		}
			else {
				System.out.println("NO MATCHING DATA");
			}
      
			
		}
		
		
		Date date = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
	
		File file = new File("LPSMODC_"+ loadId + "_" + sdf.format(date) + ".txt");
	  
		//Create the file
		
		if (file.createNewFile())
		{
			System.out.println("File is created!");
		} 
		else 
		{
			System.out.println("File already exists.");
		}
		String dataToFill = ""; 

		FileWriter writer = new FileWriter(file);
		/* for(Entry val : data.entrySet()) { */
			dataToFill = data.get("loadId")
					+
					"|" + "Label"
				  + "|" + data.get("labelQty")
				  + "|" + data.get("avgLblRate")
				  + "|" + data.get("empNo")
				  + "|" + data.get("empName")
				  + "|" + data.get("wmsTypeCd");
	

		writer.write(dataToFill);
		writer.close();
		ftp_Connect(file, sendToLsc);
	}
	catch(Exception e)
	{
		e.printStackTrace();
		
	}
	
}

public void ftp_Connect(File file,String sendToLsc) {

	String server = "lscsupport.avnet.com";
	int port = 21;
	String user = "modchargesftp";
	String pass = "56jFnhRGHDXwF2idm5rg";

	 
	 FTPClient ftpClient = new FTPClient();
	 FileInputStream fis = null;
	if(sendToLsc.contains("N"))
	{
		System.out.println("CANNOT FTP ..SEND TO LSC IS N" + sendToLsc);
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