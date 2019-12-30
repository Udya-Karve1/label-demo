package com.label.fileUpload;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.net.ftp.FTPClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.label.domain.AvgCostPerLoad;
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
	 

	public void createFile(Map<String,Object> mapData, Map<String,List<AvgCostPerLoad>> avgCostloadperLabel) throws IOException
		{
		try {
	List<String> data = new ArrayList<>(); 
	//Map<String,Object> data = new HashMap<>();
		Warehouse wareHouse = null;
		AvgCostPerLoad avgCostPerLoad = null;
		String sendToLsc = "";
		String wmsTypeCd = null;
		String loadId = null;
		File file = null;
		FileWriter writer = null;
		String empNo = null;
		String empName = null;
		User user = null;
		Job job = null;
		int cnt = 0;
		int labelQty = 0;
		Object avgLblRate =  0.0;
		int jobId = 0;
		
		for(Entry<String, Object> entry : mapData.entrySet()) {
			
			/*if(entry.getKey().equals("wareHouse")) {
				wareHouse = (Warehouse) entry.getValue();
				wmsTypeCd = wareHouse.getWmsTypeCd();
				sendToLsc = wareHouse.getSendToLscFl();								
			} else if(entry.getKey().equals("avgCostloadperLabel")) {
				avgCostPerLoad = (AvgCostPerLoad) entry.getValue();
				jobId = avgCostPerLoad.getJobId();
				loadId = avgCostPerLoad.getLoadId();
				avgLblRate = avgCostPerLoad.getAverageCost();
				cnt = avgCostPerLoad.getCnt();*/
				
			/*
				for(int i = 0; i<job.getJobLoadList().size();i++)
				{
					loadId = job.getJobLoadList().get(i).getLoadId();
					System.out.println("get load id"+job.getJobLoadList().get(i).getLoadId()+" "+loadId);
					data.add(loadId);
					for(int j = 0 ; j <job.getJobLoadList().get(i).getJobLoadLabelList().size();j++)
					{System.out.println("get load id"+job.getJobLoadList().get(i).getJobLoadLabelList().get(j).getLabelQt());
						labelQty = job.getJobLoadList().get(i).getJobLoadLabelList().get(j).getLabelQt();
						System.out.println("LabelQuantity" + labelQty);
				//		data.put("labelQty", labelQty);
		}*/
		
			if(entry.getKey().equals("user")) {
				
				user = (User) entry.getValue();
				wmsTypeCd = user.getWarehouse().getWmsTypeCd();
				
				empNo = user.getAvnetGlobalUserId();
			//	data.put("empNo", empNo);
				empName = user.getFirstNm() + " " + user.getLastNm();
			//	data.put("empName", empName);
		
		}
			else if(entry.getKey().equals("job")) {
				job = (Job)entry.getValue();
				jobId = job.getId();
			}
			else {
				System.out.println("NO MATCHING DATA");
			}
		}
		
			
		
		
		
		Date date = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
	
		file = new File("LPSMODC_"+ jobId + "_" + sdf.format(date) + ".txt");
	  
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

		writer = new FileWriter(file);
		System.out.println("data values - " + data);
		//StringBuilder dataToFill=new StringBuilder("Hello "); 
		for(Entry<String, List<AvgCostPerLoad>> entryLoad : avgCostloadperLabel.entrySet())
		//for(AvgCostPerLoad loadId1 : avgCostloadperLabel)
		{ 
		//	avgCostPerLoad = (AvgCostPerLoad) entryLoad.getValue();
			for(AvgCostPerLoad avgCostPerLoad1 : entryLoad.getValue()) {
				//dataToFill = avgCostPerLoad1.getLoadId()
				dataToFill = avgCostPerLoad1.getCaseIdentifier()
					  + "|" + "Labels"
					  + "|" + avgCostPerLoad1.getCnt()
					  + "|" + avgCostPerLoad1.getAverageCost()
					  + "|" + empNo
					  + "|" + empName
					  + "|" + wmsTypeCd
					  //QC 41477
					  + "|" + avgCostPerLoad1.getShipLineId();
				System.out.println(" | "+this.getClass().getName()+".createFile() - dataToFill: "+dataToFill);
				writer.write(dataToFill);
				writer.write("\r\n");
				dataToFill = "";
			}
		
		/* for(Entry val : data.entrySet()) { */
			
		}
		//writer.write(dataToFill);
		writer.close();
		ftp_Connect(file, sendToLsc);
		
		//data.clear();
		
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
	//}
 }
}