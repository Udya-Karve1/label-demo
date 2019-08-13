package com.label.service;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;

public class ServerEnvironmentUtil {
	private static HashMap<String, String> serverMap = new HashMap<String, String>();
	
	static {
		serverMap.put("192.168.227.240", "verbena1");
		serverMap.put("192.168.227.241", "verbena2");
		serverMap.put("192.168.227.242", "venice1");
		serverMap.put("192.168.227.243", "venice2");
		serverMap.put("192.168.227.244", "venice3");
		serverMap.put("192.168.229.37", "vanquish1");
		serverMap.put("192.168.229.46", "vanquish2");
		serverMap.put("192.168.229.148", "vanquish3");
		serverMap.put("192.168.229.238", "vanquish4");
		serverMap.put("192.168.229.239", "vanquish5");
		serverMap.put("192.168.229.21", "vanquish6");
		serverMap.put("192.168.229.2", "vanquish7");
		serverMap.put("192.168.229.3", "vanquish8");
		serverMap.put("192.168.229.4", "vanquish9");
		serverMap.put("192.168.227.30", "valencia1");
		serverMap.put("192.168.227.31", "valencia2");
		serverMap.put("172.16.20.107", "valencia3");
		serverMap.put("172.16.56.27", "vinci1");
		serverMap.put("172.16.56.230", "vinci2");
	}

	public static String getServerName() {
		String serverName = "unknown";
		try {
			String ip = InetAddress.getLocalHost().getHostAddress();
			serverName = (serverMap.get(ip) != null ? (String) serverMap.get(ip) : "unknown (" + ip + ")");
		} catch (UnknownHostException e) {
			System.out.println("\ncom.avnet.config.ServerEnvironmentUtil.getServerName() error = "+e.toString()+"\n");
		}
		return serverName;
	}
}
