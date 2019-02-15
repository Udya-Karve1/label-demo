package com.label;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class LabelLoad {

	// WBS Prod
	private static final String WBS_DB_URL = "jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS_LIST=(ADDRESS=(PROTOCOL=TCP)(HOST=ranchero-scan.avnet.com)(PORT=1521)))(CONNECT_DATA=(SERVICE_NAME=avp68db.avnet.com)))";
	private static final String WBS_DB_USER = "ALAPPS_OWN";
	private static final String WBS_DB_PASSWORD = "1c3cr34m";
	
	// Dev
	private static final String DB_URL = "jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS_LIST=(ADDRESS=(PROTOCOL=TCP)(HOST=redding-scan.avnet.com)(PORT=1521)))(CONNECT_DATA=(SERVICE_NAME=avd68db.avnet.com)))";
	private static final String DB_USER = "LABEL_MAN";
	private static final String DB_PASSWORD = "labeldev2018";
	
	// Stage
	//private static final String DB_URL = "jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS_LIST=(ADDRESS=(PROTOCOL=TCP)(HOST=redding-scan.avnet.com)(PORT=1521)))(CONNECT_DATA=(SERVICE_NAME=avs68db.avnet.com)))";
	//private static final String DB_USER = "LABEL_MAN";
	//private static final String DB_PASSWORD = "labelstage2018";

	// Test
	//private static final String DB_URL = "jdbc:oracle:thin:@(DESCRIPTION=(ADDRESS_LIST=(ADDRESS=(PROTOCOL=TCP)(HOST=redding-scan.avnet.com)(PORT=1521)))(CONNECT_DATA=(SERVICE_NAME=avt68db.avnet.com)))";
	//private static final String DB_USER = "LABEL_MAN";
	//private static final String DB_PASSWORD = "labeltest2018";

	public static void main(String[] args) {
		System.out.println("---- Start LabelLoad");
		Connection wbsCon = null;
		Connection con = null;

		try {
			DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
			wbsCon = DriverManager.getConnection(WBS_DB_URL, WBS_DB_USER, WBS_DB_PASSWORD);
			con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
			
			//mapSHC(wbsCon, con);
			//updateWarehouseSHCURL(con);
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (wbsCon != null) try { wbsCon.close(); } catch (Exception e1) {};
			if (con != null) try { con.close(); } catch (Exception e1) {};
		}
		System.out.println("---- COMPLETE LabelLoad");
	}
	
	@SuppressWarnings("unused")
	private static void mapSHC(Connection wbsCon, Connection con) throws Exception {
		System.out.println("---- START mapSHC");
		
		String getMyUserIdSql = "select user_id from label_own.users where avnet_global_user_id = '031465'";
		String getLabelListSql = "select label_id, label_nm from label_own.label";
		String getLabelMapSql = "select LABEL_MAP_VALUE_TX from label_own.label_map where label_id = ?";
		String getWbsSHCForLabelSql = "select shc.shc_cd " + 
			"from wbs_format f " + 
			"inner join wbs_shc_format shcf on shcf.wbs_format_id = f.wbs_format_id " + 
			"inner join wbs_shc shc on shc.wbs_shc_id = shcf.wbs_shc_id and shc.active_fl = 'Y' " + 
			"where upper(f.format_nm) = ? " + 
			"order by shc.shc_cd";
		String insertLabelMapSql = "insert into label_own.label_map " + 
				"(label_map_id, label_id, label_map_type_id, label_map_value_tx, create_user_id, create_dt, update_user_id, update_dt) " + 
				"values " + 
				"(label_own.label_map_id.nextval, ?, 1, ?, " + 
				"?, cast(sys_extract_utc(systimestamp) as DATE), ?, cast(sys_extract_utc(systimestamp) as DATE))";
		
		PreparedStatement getMyUserIdStmt = con.prepareStatement(getMyUserIdSql);
		PreparedStatement getLabelListStmt = con.prepareStatement(getLabelListSql);
		PreparedStatement getLabelMapStmt = con.prepareStatement(getLabelMapSql);
		PreparedStatement getWbsSHCForLabelStmt = wbsCon.prepareStatement(getWbsSHCForLabelSql);
		PreparedStatement insertLabelMapStmt = con.prepareStatement(insertLabelMapSql);
		
		String userId = null;
		
		ResultSet rs = getMyUserIdStmt.executeQuery();
		if (rs.next()) userId = rs.getString("user_id");
		rs.close();
		
		ResultSet labelRs = getLabelListStmt.executeQuery();
		String labelId = null;
		String labelNm = null;
		String wbsShc = null;
		Set<String> shcSet = new HashSet<String>();
		int addShcCnt = 0;
		while (labelRs.next()) {
			labelId = labelRs.getString("label_id");
			labelNm = labelRs.getString("label_nm");
			addShcCnt = 0;
			
			shcSet.clear();
			getLabelMapStmt.setString(1, labelId);
			rs = getLabelMapStmt.executeQuery();
			while (rs.next()) {
				shcSet.add(rs.getString("LABEL_MAP_VALUE_TX"));
			}
			rs.close();
			System.out.println("---- " + labelNm + " currentShcCnt - " + shcSet.size());
			
			getWbsSHCForLabelStmt.setString(1, labelNm.replace(".btw", ".FMT"));
			rs = getWbsSHCForLabelStmt.executeQuery();
			while (rs.next()) {
				wbsShc = rs.getString("shc_cd");
				if (!shcSet.contains(wbsShc)) {
					insertLabelMapStmt.setString(1, labelId);
					insertLabelMapStmt.setString(2, wbsShc);
					insertLabelMapStmt.setString(3, userId);
					insertLabelMapStmt.setString(4, userId);
					insertLabelMapStmt.executeUpdate();
					addShcCnt++;
				}
			}
			rs.close();
			
			System.out.println("---- " + labelNm + " addShcCnt - " + addShcCnt);
		}

		getMyUserIdStmt.close();
		getLabelListStmt.close();
		getLabelMapStmt.close();
		getWbsSHCForLabelStmt.close();
		insertLabelMapStmt.close();
		
		System.out.println("---- COMPLETE mapSHC");
	}
	
	@SuppressWarnings("unused")
	private static void updateWarehouseSHCURL(Connection con) throws Exception {
		System.out.println("---- START updateWarehouseSHCURL");
		
		String updateSql = "update label_own.warehouse set shc_url_tx = ?";
		PreparedStatement updateStmt = con.prepareStatement(updateSql);
		updateStmt.setString(1, "https://avtinc.sharepoint.com/sites/Global-Logistics/quality/CIIs/Forms/AllItems.aspx?RootFolder=%2Fsites%2FGlobal%2DLogistics%2Fquality%2FCIIs%2FCIIs&id=%2Fsites%2FGlobal%2DLogistics%2Fquality%2FCIIs%2FCIIs&view=7&q=");;
		System.out.println(updateStmt.executeUpdate());
		updateStmt.close();
		
		System.out.println("---- COMPLETE updateWarehouseSHCURL");
	}

}
