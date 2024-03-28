package com.label.webservice;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize.Inclusion;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.label.domain.RestfulResult;
import com.label.domain.TickerResponse;
import com.label.mapper.LabelDao;


@Component
public class TickerConfiguration
{
	@Autowired
	LabelDao labelDao;
	
	private static final Log log = LogFactory.getLog(LabelDao.class);
	private HttpURLConnection connection;
	
	private ObjectMapper objMapper;
	
	  public ObjectMapper getObjMapper() {
	        return objMapper;
	    }

	    public void setObjMapper(ObjectMapper objMapper) {
	        this.objMapper = objMapper;
	    }
	
	public TickerResponse getTickerData()
	{
		TickerResponse tickerResponse = null;
		
		final String TICKER_DATA_URL = labelDao.getTickerEnvPropByName("ticker_data_url");
		final int TICKER_DATA_URL_TIMEOUT = Integer.parseInt(labelDao.getTickerEnvPropByName("ticker_data_url_timeout"));
		final String TICKER_USERID = labelDao.getTickerEnvPropByName("ticker_data_user_id");
		final String TICKER_PASSWORD = labelDao.getTickerEnvPropByName("ticker_data_password");
		final String TICKER_DATA_APIMKEY = labelDao.getTickerEnvPropByName("ticker_data_apimKey");
		final String TICKER_DATA_APIMKEYVALUE = labelDao.getTickerEnvPropByName("ticker_data_apim_keyValue");
		final String TICKER_APPLICATION = labelDao.getTickerEnvPropByName("ticker_application");
		final String TICKER_CURRENTLY_ACTIVE = labelDao.getTickerEnvPropByName("ticker_currently_active");
		final String TICKER_TIER = labelDao.getTickerEnvPropByName("ticker_tier");
		final String TICKER_SORT_ORDER = labelDao.getTickerEnvPropByName("ticker_sort_order");
		String plainCreds = TICKER_USERID + ":" + TICKER_PASSWORD;
		byte[] plainCredsBytes = plainCreds.getBytes();
		byte[] base64CredsBytes = Base64.encodeBase64(plainCredsBytes);
		String base64Creds = new String(base64CredsBytes);
		
		String tickerURL = TICKER_DATA_URL + "?Application=" + TICKER_APPLICATION + "&CurrentlyActive=" + TICKER_CURRENTLY_ACTIVE + "&Tier=" + TICKER_TIER + "&SortOrder="+ TICKER_SORT_ORDER;
		//System.out.println("TICKER_URL-->"+tickerURL);
		
		try
			{
		URL apiUrl = new URL(tickerURL);
		connection = (HttpURLConnection)apiUrl.openConnection();
		connection.setRequestMethod("GET");
		connection.setRequestProperty("Authorization", "Basic " +base64Creds );
		connection.setRequestProperty(TICKER_DATA_APIMKEY,TICKER_DATA_APIMKEYVALUE);
		connection.setRequestProperty("Accept", "application/json");
		connection.setConnectTimeout(TICKER_DATA_URL_TIMEOUT);
		
		BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
		StringBuilder response = new StringBuilder();
		String line;
		
		while((line = reader.readLine()) != null)
		{
			response.append(line);
		}
		reader.close();
				
				int responseCode = connection.getResponseCode();				
				//Process the Response here
		 if (responseCode == 200 && !(response.toString()).contains("No Data Found")) {
			// System.out.println("===========Live Feed Ticker HttpStatus OK ==========");
			 //Deserialize the JSON
			 ObjectMapper objectMapper = new ObjectMapper();
		//	 SerializationConfig config = objectMapper.getSerializationConfig();
			 tickerResponse = objectMapper.readValue(response.toString(), TickerResponse.class);
	             } else {
	            	System.out.println("Live Feed Ticker HttpStatus Failed ==" +response);
	             }
		
	} catch (Exception e) {
		System.out.println("Error while calling Azure Ticker API");
		e.printStackTrace();
	} finally {
		 connection.disconnect();
	}
		return tickerResponse;
	
	}
}