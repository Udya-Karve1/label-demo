var warehouses = []; //QC 47471 Added this to store all warehouse details
$(document).ready(function(){
	labelPrintHistory.getAllWarehouses();//QC 47471
//	general.addEnterEvent('deliveryNo', labelPrintHistory.search);
//	general.addEnterEvent('deliveryLineNo', labelPrintHistory.search);
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});

	//	document.getElementById('deliveryNo').focus();
	
	// DC : 41018
	labelPrintHistory.report1Table = $('#report1Table').DataTable(
			{
			paging : false,

			// scrollCollapse: true,
			//ordering : false,
			info : false,
			searching : false,
			//orderable : false										
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
					{
						targets : 0, className: "text-center",
						data : "jobDate"
					},
					{
						targets : 1, className: "text-center",
						data : "userName",
						orderable : false								
					},
					//QC 47471 Added below target to show warehouse code
					{
						targets : 2, className: "text-center",
						data : "whsCd",
						orderable : false								
					},
//					{
//						targets : 2, className: "text-center",
//						data : "packageType",
//						orderable : false								
//					},
//					{
//						targets : 3, className: "text-center",
//						data : "totalJobCompleted",
//						orderable : false								
//					},
//					{
//						targets : 4, className: "text-center",
//						data : "totalLabelPrinted",
//						orderable : false								
//					},
//					{
//						targets : 5, className: "text-center",
//						data : "totalTimeInminutes",
//						orderable : false								
//					}
					{
						targets : 3, className: "text-center",
						data : "totalInnerLabels",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "totalOuterLabels",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "totalDeviceLabel",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "totalLabelPrinted",
						orderable : false								
					},
					{
						targets : 7, className: "text-center",
						data : "innerTime",
						orderable : false								
					},
					{
						targets : 8, className: "text-center",
						data : "outterTime",
						orderable : false								
					},
					{
						targets : 9, className: "text-center",
						data : "deviceTime",
						orderable : false								
					},
					{
						targets : 10, className: "text-center",
						data : "totalTimeInminutes",
						orderable : false								
					}
				]

			});
	// DC : 41018
	labelPrintHistory.report2Table = $('#report2Table').DataTable(
			{
			paging : false,
	
			// scrollCollapse: true,
			//ordering : false,
			info : false,
			searching : false,
			//orderable : false										
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
					{
						targets : 0, className: "text-center",
						data : "jobDate"
					},
					//QC 47471 Added below target to show warehouse code
					{
						targets : 1, className: "text-center",
						data : "whsCd",
						orderable : false								
					},
					{
						targets : 2, className: "text-center",
						data : "shcCode",
						orderable : false								
					},
					{
						targets : 3, className: "text-center",
						data : "packageType",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "totalLabelPrinted",
						orderable : false								
					}
			      ]

			});
	// DC : 41018
	labelPrintHistory.report3Table = $('#report3Table').DataTable(
			{
			paging : false,
	
			// scrollCollapse: true,
			//ordering : false,
			info : false,
			searching : false,
			//orderable : false										
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
					{
						targets : 0, className: "text-center",
						data : "jobId"
					},
					{
						targets : 1, className: "text-center",
						data : "deliveryNo",
						orderable : false								
					},
					{
						targets : 2, className: "text-center",
						data : "deliveryLineNo", 
						orderable : false								
					},
					{
						targets : 3, className: "text-center",
						data : "shcCode",
						orderable : false								
					},
					//QC 47471 Added below target to show warehouse code
					{
						targets : 4, className: "text-center",
						data : "whsCd",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "billToAccNo",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "shipToAccNo",
						orderable : false								
					},
					//QC 47471 Added below target to show Sold To Account No
					{
						targets : 7, className: "text-center",
						data : "soldToAccNo",
						orderable : false								
					},
					{
						targets : 8, className: "text-center",
						data : "jobStartDate",
						orderable : false								
					},
					{
						targets : 9, className: "text-center",
						data : "jobCompleteDate",
						orderable : false								
					},
					{
						targets : 10, className: "text-center",
						data : "totalJobMinute",
						orderable : false								
					},
					{
						targets : 11, className: "text-center",
						data : "labelName",
						orderable : false								
					},
					{
						targets : 12, className: "text-center",
						data : "packageType",
						orderable : false								
					},
					{
						targets : 13, className: "text-center",
						data : "qtyPrinted",
						orderable : false								
					},
					{
						targets : 14, className: "text-center",
						data : "printerName",
						orderable : false								
					},
					{
						targets : 15, className: "text-center",
						data : "printerCategoryName",
						orderable : false								
					},
					{
						targets : 16, className: "text-center",
						data : "printerType",
						orderable : false								
					},
					{
						targets : 17, className: "text-center",
						data : "facilityName",
						orderable : false								
					},
					{
						targets : 18, className: "text-center",
						data : "stationName",
						orderable : false								
					}
			      ]

			});
	// DC : 41018
	labelPrintHistory.report4Table = $('#report4Table').DataTable(
			{
				paging : false,

				// scrollCollapse: true,
				//ordering : false,
				info : false,
				searching : false,
				//orderable : false										
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
					
						//QC 47471 Added below target to show warehouse code
						{
							targets : 0, className: "text-center",
							data : "whsCd",
							orderable : false								
						},
						{
							targets : 1, className: "text-center",
							data : "labelName"
						},
						{
							targets : 2, className: "text-center",
							data : "lastPrintDate",
							orderable : false								
						},
						{
							targets : 3, className: "text-center",
							data : "totalPrintCount",
							orderable : false								
						}
				]

			});
	
	// labelPrintHistoryTable - END
	//QC#49517 Start
	labelPrintHistory.report5Table = $('#report5Table').DataTable(
			{
			paging : false,

			info : false,
			searching : false,
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
					{
						targets : 0, className: "text-center",
						data : "jobId"
					},
					{
						targets : 1, className: "text-center",
						data : "deliveryNo",
						orderable : false								
					},
					{
						targets : 2, className: "text-center",
						data : "deliveryLineNo", 
						orderable : false								
					},
					{
						targets : 3, className: "text-center",
						data : "shcCode",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "whsCd",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "billToAccNo",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "shipToAccNo",
						orderable : false								
					},
					{
						targets : 7, className: "text-center",
						data : "soldToAccNo",
						orderable : false								
					},
					{
						targets : 8, className: "text-center",
						data : "jobStartDate",
						orderable : false								
					},
					{
						targets : 9, className: "text-center",
						data : "jobCompleteDate",
						orderable : false								
					},
					{
						targets : 10, className: "text-center",
						data : "totalJobMinute",
						orderable : false								
					},
					{
						targets : 11, className: "text-center",
						data : "labelName",
						orderable : false								
					},
					{
						targets : 12, className: "text-center",
						data : "packageType",
						orderable : false								
					},
					{
						targets : 13, className: "text-center",
						data : "qtyPrinted",
						orderable : false								
					}
			      ]

			});
	//QC#49517 End
	changeSearchFilter();
});

function changeSearchFilter(){
	
	var html ="";
	var searchLabelReportName = document.getElementById('searchLabelReportName').options[document.getElementById('searchLabelReportName').selectedIndex].value;
	var searchLabelTypeIdHtml =$("#searchLabelTypeId_hidden").html();
	if (searchLabelReportName == 'usractivity') {
		html +='<div class="card col-md-10 p-1"><div class="card-body p-1">';
		// Package Type
//		html +='<div class="form-row mb-1"> <div class="form-group col-md-4 mb-1"> <label for="searchLabelTypeCode" class="font-weight-bold" th:text="#{label.type}">Label Package Type</label> ';
//		html +='<select class="form-control" id="searchLabelTypeCode" style="width:90%"> '+searchLabelTypeIdHtml;
//		html +='</select> </div> </div>';
		// Job Start and End Date
		html +='<div class="form-row mb-2">';
		html +='<div class="col-md-4 col-sm-4 col-xs-12"><label for="fromdatepicker" class="font-weight-bold">Job Start Date</label>';
		html +='<input type="text" name="fromdatepicker" class="form-control" style="width:90%;display:inline !important" id="fromdatepicker" ng-required="true" placeholder="MM/DD/YYYY">';
		html +='<i id="fromdatepicker" class="fas fa-calendar-alt fromdatepicker" style="font-size:28px; margin-left: 5px"></i></div><div class="col-md-4 col-sm-4 col-xs-12">';
		html +='<label for="todatepicker" class="font-weight-bold">Job End Date</label>';
		html +='<input type="text" name="todatepicker" class="form-control" style="width:90%; display:inline !important" id="todatepicker" ng-required="true" placeholder="MM/DD/YYYY" >';
		html +='<span id="todatepicker" class="fas fa-calendar-alt todatepicker" style="font-size:28px; margin-left: 5px"></span></div>';
		html +='<div class="col-md-4 col-sm-4 col-xs-12"><label for="cmpltJobOnly" class="font-weight-bold"> Completed Jobs Only</label><br><input type="checkbox" id="cmpltJobOnly" style="width:30px ; height:30px"></div></div>';	//QC#52689 -- By C22916
		// Radio Button
		html +='<div><input type="radio" id="showdata" name="datatoshow" value="showgrid" checked> <label for="showdata" style="margin-right:20px">show grid</label>';
		html +='<input type="radio" id="exportdata" name="datatoshow" value="showcsv" ><label for="exportdata">export to csv</label></div>';
		// Go Button 
		html +='<div class="form-row mb-2" id="DOSHCDiv"><div class="form-group col-md-6 mb-0"><div class="form-group row mb-1 pl-3">';
		html +='<button type="button" class="btn btn-primary" id="useractivityGo">Go</button>';
		html +='</div></div></div></div></div>';
		$('#showfilter').html(html);
		document.getElementById('useractivityGo').addEventListener('click', labelPrintHistory.userActivityGo);
	}else if(searchLabelReportName == 'actsumshc'){	
		//QC 47471 Made design changes to add warehouse filter
		html +='<div class="card"><div class="form-row"><div class="col-md-6 p-1"><div class="card-body p-1">';
		// Package Type & SHC Code
		html +='<div class="form-row mb-1"> <div class="form-group col-md-6 mb-1"> <label for="searchLabelTypeCode" class="font-weight-bold" th:text="#{label.type}">Label Package Type</label> ';
		html +='<select class="form-control" id="searchLabelTypeCode" style="width:90%">'+searchLabelTypeIdHtml;
		html +='</select> </div>';
		html +='<div class="form-group col-md-6 mb-1"><label for="shccode" class="font-weight-bold" >SHC Code</label>';
		html +='<input type="text" class="form-control col-md-6 mr-3" id="shccode" ></div></div>';
		// Job Start and End Date
		html +='<div class="form-row mb-2">';
		html +='<div class="col-md-6 col-sm-4 col-xs-12"><label for="fromdatepicker" class="font-weight-bold">Job Start Date</label>';
		html +='<input type="text" name="fromdatepicker" class="form-control" style="width:90%;display:inline !important" id="fromdatepicker" ng-required="true" placeholder="MM/DD/YYYY">';
		html +='<i id="fromdatepicker" class="fas fa-calendar-alt fromdatepicker" style="font-size:28px; margin-left: 5px"></i></div><div class="col-md-6 col-sm-4 col-xs-12">';
		html +='<label for="todatepicker" class="font-weight-bold">Job End Date</label>';
		html +='<input type="text" name="todatepicker" class="form-control" style="width:90%; display:inline !important" id="todatepicker" ng-required="true" placeholder="MM/DD/YYYY" >';
		html +='<span id="todatepicker" class="fas fa-calendar-alt todatepicker" style="font-size:28px; margin-left: 5px"></span></div></div>';
		// Radio Button
		html +='<div><input type="radio" id="showdata" name="datatoshow" value="showgrid" checked> <label for="showdata" style="margin-right:20px">show grid</label>';
		html +='<input type="radio" id="exportdata" name="datatoshow" value="showcsv" ><label for="exportdata">export to csv</label></div>';
		// Go Button 
		html +='<div class="form-row mb-2" id="DOSHCDiv"><div class="form-group col-md-6 mb-0"><div class="form-group row mb-1 pl-3">';
		html +='<button type="button" class="btn btn-primary" id="activeSummaryShcGO">Go</button>';
		html +='</div></div></div></div></div>'; 
		// Multi Select dropdown
		html +='<div class="col-md-4 p-1">';
		html +='<div class="form-row"><label for="whsCd" class="font-weight-bold" style="background: #DFDFE5;padding-top: 73px;margin-bottom: inherit;text-align: center;">WHS CD';
		html +='<br><br> (Hold &lt;Ctrl&gt; key <br> to select multiple)</label><select id="whsCd" multiple class="form-control col-md-6 mr-3" size="11"><option></option>';
		for (const whs of warehouses[0]){
			html +='<option id="'+whs.id+'">'+whs.code+'</option>' 
		}
		html +='</select></div></div> </div></div>';
		$('#showfilter').html(html);
		document.getElementById('activeSummaryShcGO').addEventListener('click', labelPrintHistory.activeSummaryShcGO);
	}else if(searchLabelReportName == 'lblsumm'){
		//QC 47471 Made design changes to add warehouse filter
		html +='<div class="card"><div class="form-row"><div class="card col-md-6 p-1"><div class="card-body p-1">';
		// Job Start and End Date
		html +='<div class="form-row mb-2">';
		html +='<div class="col-md-6 col-sm-4 col-xs-12"><label for="fromdatepicker" class="font-weight-bold">Start Date</label>';
		html +='<input type="text" name="fromdatepicker" class="form-control" style="width:90%;display:inline !important" id="fromdatepicker" ng-required="true" placeholder="MM/DD/YYYY">';
		html +='<i id="fromdatepicker" class="fas fa-calendar-alt fromdatepicker" style="font-size:28px; margin-left: 5px"></i></div><div class="col-md-6 col-sm-4 col-xs-12">';
		html +='<label for="todatepicker" class="font-weight-bold">End Date</label>';
		html +='<input type="text" name="todatepicker" class="form-control" style="width:90%; display:inline !important" id="todatepicker" ng-required="true" placeholder="MM/DD/YYYY" >';
		html +='<span id="todatepicker" class="fas fa-calendar-alt todatepicker" style="font-size:28px; margin-left: 5px"></span></div></div>';
		// Radio Button
		html +='<div><input type="radio" id="showdata" name="datatoshow" value="showgrid" checked> <label for="showdata" style="margin-right:20px">show grid</label>';
		html +='<input type="radio" id="exportdata" name="datatoshow" value="showcsv" ><label for="exportdata">export to csv</label></div>';
		// Go Button 
		html +='<div class="form-row mb-2" id="DOSHCDiv"><div class="form-group col-md-6 mb-0"><div class="form-group row mb-1 pl-3">';
		html +='<button type="button" class="btn btn-primary" id="labelSummaryGO">Go</button>';
		html +='</div></div></div>';
		html +='<div><b><label>&#42 The data in this report includes both completed and cancelled jobs.</label></b>'; // QC49515
		html +='</div></div></div>';
		// Multi Select dropdown
		html +='<div class="col-md-4 p-1">';
		html +='<div class="form-row"><label for="warehouseCd" class="font-weight-bold" style="background: #DFDFE5;padding-top: 46px;margin-bottom: inherit;text-align: center;">Site'; //QC49515
		html +='<br><br> (Hold &lt;Ctrl&gt; key <br> to select multiple)</label><select id="warehouseCd" multiple class="form-control col-md-6 mr-3" size="8"><option></option>';
		for (const whs of warehouses[0]){
			html +='<option id="'+whs.id+'">'+whs.code+'</option>' 
		}
		html +='</select></div></div> </div></div>';
		$('#showfilter').html(html);
		document.getElementById('labelSummaryGO').addEventListener('click', labelPrintHistory.labelSummaryGO);
	}else if(searchLabelReportName == 'actdtl'){
		
		html +='<div class="card col-md-10 p-1"><div class="card-body p-1">';
		// Delivery , SHC Code and Label Name
		html +='<div class="form-row mb-1"><div class="form-group col-md-4 mb-0">';
		html +='<label for="deliveryNo" class="font-weight-bold" th:text="#{delivery}">Delivery</label>';
		html +='<input type="text" class="form-control" id="deliveryNo" maxlength="12" style="width:90%">';
		html +='</div><div class="form-group col-md-2 mb-0">';
		html +='<label for="lblname" class="font-weight-bold" >Label Name</label>';
		html +='<input type="text" class="form-control mr-3" id="lblname" >';
		html +='</div><div class="form-group col-md-2 mb-1">';
		html +='<label for="shccode" class="font-weight-bold" >SHC Code</label>';
		html +='<input type="text" class="form-control mr-3" id="shccode" >';
		html +='</div><div class="form-group col-md-4 mb-1"></div></div>';
		// Job Start and End Date
		html +='<div class="form-row mb-2">';
		html +='<div class="col-md-4 col-sm-4 col-xs-12"><label for="fromdatepicker" class="font-weight-bold">Job Start Date</label>';
		html +='<input type="text" name="fromdatepicker" class="form-control" style="width:90%;display:inline !important" id="fromdatepicker" ng-required="true" placeholder="MM/DD/YYYY">';
		html +='<i id="fromdatepicker" class="fas fa-calendar-alt fromdatepicker" style="font-size:28px; margin-left: 5px"></i></div><div class="col-md-4 col-sm-4 col-xs-12">';
		html +='<label for="todatepicker" class="font-weight-bold">Job End Date</label>';
		html +='<input type="text" name="todatepicker" class="form-control" style="width:90%; display:inline !important" id="todatepicker" ng-required="true" placeholder="MM/DD/YYYY" >';
		html +='<span id="todatepicker" class="fas fa-calendar-alt todatepicker" style="font-size:28px; margin-left: 5px"></span></div></div>';
		// Radio Button
		html +='<div><input type="radio" id="showdata" name="datatoshow" value="showgrid" checked> <label for="showdata" style="margin-right:20px">show grid</label>';
		html +='<input type="radio" id="exportdata" name="datatoshow" value="showcsv" ><label for="exportdata">export to csv</label></div>';
		// Go Button 
		html +='<div class="form-row mb-2" id="DOSHCDiv"><div class="form-group col-md-6 mb-0"><div class="form-group row mb-1 pl-3">';
		html +='<button type="button" class="btn btn-primary" id="activeDetailGO">Go</button>';
		html +='</div></div></div></div></div>';
		$('#showfilter').html(html);
		document.getElementById('activeDetailGO').addEventListener('click', labelPrintHistory.activeDetailGO);
	}
	//QC#49517 Start -by C22916
	else if(searchLabelReportName == 'actdtlsumm'){
		
		html +='<div class="card"><div class="form-row"><div class="col-md-6 p-1"><div class="card-body p-1">';
		html +='<div class="form-row mb-1"><div class="form-group col-md-4 mb-0">';
		html +='<label for="deliveryNo" class="font-weight-bold" th:text="#{delivery}">Delivery</label>';
		html +='<input type="text" class="form-control" id="deliveryNo" maxlength="12" style="width:90%">';
		html +='</div><div class="form-group col-md-2 mb-0">';
		html +='<label for="lblname" class="font-weight-bold" >Label Name</label>';
		html +='<input type="text" class="form-control mr-3" id="lblname" >';
		html +='</div><div class="form-group col-md-2 mb-1">';
		html +='<label for="shccode" class="font-weight-bold" >SHC Code</label>';
		html +='<input type="text" class="form-control mr-3" id="shccode" >';
		html +='</div></div>';
		// Job Start and End Date
		html +='<div class="form-row mb-2">';
		html +='<div class="col-md-4 col-sm-4 col-xs-12"><label for="fromdatepicker" class="font-weight-bold">Job Start Date</label>';
		html +='<input type="text" name="fromdatepicker" class="form-control" style="width:90%;display:inline !important" id="fromdatepicker" ng-required="true" placeholder="MM/DD/YYYY">';
		html +='<i id="fromdatepicker" class="fas fa-calendar-alt fromdatepicker" style="font-size:28px; margin-left: 5px"></i></div><div class="col-md-4 col-sm-4 col-xs-12">';
		html +='<label for="todatepicker" class="font-weight-bold">Job End Date</label>';
		html +='<input type="text" name="todatepicker" class="form-control" style="width:90%; display:inline !important" id="todatepicker" ng-required="true" placeholder="MM/DD/YYYY" >';
		html +='<span id="todatepicker" class="fas fa-calendar-alt todatepicker" style="font-size:28px; margin-left: 5px"></span></div></div>';
		// Radio Button
		html +='<div><input type="radio" id="showdata" name="datatoshow" value="showgrid" checked> <label for="showdata" style="margin-right:20px">show grid</label>';
		html +='<input type="radio" id="exportdata" name="datatoshow" value="showcsv" ><label for="exportdata">export to csv</label></div>';
		// Go Button 
		html +='<div class="form-row mb-2" id="DOSHCDiv"><div class="form-group col-md-6 mb-0"><div class="form-group row mb-1 pl-3">';
		html +='<button type="button" class="btn btn-primary" id="activeDetailSummaryGO">Go</button>';
		html +='</div></div></div></div></div>';
		// Multi Select dropdown
		html +='<div class="col-md-4 p-1">';
		html +='<div class="form-row"><label for="warehouseCd1" class="font-weight-bold" style="background: #DFDFE5;padding-top: 46px;margin-bottom: inherit;text-align: center;">Site';
		html +='<br><br> (Hold &lt;Ctrl&gt; key <br> to select multiple)</label><select id="warehouseCd1" multiple class="form-control col-md-6 mr-3" size="8"><option></option>';
		for (const whs of warehouses[0]){
			html +='<option id="'+whs.id+'">'+whs.code+'</option>' 
		}
		html +='</select></div></div> </div></div>';
		$('#showfilter').html(html);
		document.getElementById('activeDetailSummaryGO').addEventListener('click', labelPrintHistory.activeDetailSummaryGO);
	}
	//QC#49517 Start -by C22916
	$("#fromdatepicker").datepicker();
    $("#todatepicker").datepicker();
    $('.fromdatepicker').click(function() {
      $("#fromdatepicker").focus();
    });
    $('.todatepicker').click(function() {
        $("#todatepicker").focus();
    });
    document.getElementById('report1Div').style.display ='none';
    document.getElementById('report2Div').style.display ='none';
    document.getElementById('report3Div').style.display ='none';
    document.getElementById('report4Div').style.display ='none';
    document.getElementById('report5Div').style.display ='none';  //QC#49517 Start -by C22916
}
function validateDate(){
	var date_regex = /^(0[1-9]|1[0-2])\/(0[1-9]|1\d|2\d|3[01])\/(19|20)\d{2}$/;
	var fromdate=document.getElementById('fromdatepicker').value.trim();
	var todate=document.getElementById('todatepicker').value.trim();
	if(fromdate==''){
		document.getElementById('errorMessage').innerHTML = 'Please select Start Date';
		document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}if(todate==''){
		document.getElementById('errorMessage').innerHTML = 'Please select End Date';
		document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}
	if(!(date_regex.test(fromdate)))
       {
			  //QC 52650 "Start" was a typo
              document.getElementById('errorMessage').innerHTML = 'Start Date should be in MM/DD/YYYY format';
      		  document.getElementById('errorMessageDiv').style.display = '';
              document.getElementById('fromdatepicker').focus();
              return false;
       }
	if(!(date_regex.test(todate)))
       {
			  document.getElementById('errorMessage').innerHTML = 'End Date should be in MM/DD/YYYY format';
		      document.getElementById('errorMessageDiv').style.display = '';
              document.getElementById('todatepicker').focus();
              return false;
       }
	//QC 52650 inserted a check for if the start date is after the end date
	
	if(splitDate(fromdate,2) > splitDate(todate,2) || (splitDate(fromdate,2) >= splitDate(todate,2) && splitDate(fromdate,0) > splitDate(todate,0)) || (splitDate(fromdate,2) >= splitDate(todate,2) && splitDate(fromdate,0) >= splitDate(todate,0) && splitDate(fromdate,1) > splitDate(todate,1))) {
		  document.getElementById('errorMessage').innerHTML = 'End Date should be after the Start Date';
	      document.getElementById('errorMessageDiv').style.display = '';
          document.getElementById('todatepicker').focus();
		return false;
	}
	//QC 52650 added true return statement to prevent accidental false
	else{
		return true;
	}
}
function splitDate(dateStr,i) {
	const dateParts = dateStr.split('/');
	const dateSplit = dateParts[i];
	return parseInt(dateSplit);
}

function generateCSV(xhr,url){
	xhr.open('POST', url, true);
	//xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	xhr.setRequestHeader('Accept','text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3');
	xhr.onload = function () {
		$('#processingModal').modal('hide');
		if (this.status === 200) {var filename = "";
	    var disposition = xhr.getResponseHeader('Content-Disposition');
	    if (disposition && disposition.indexOf('attachment') !== -1) {
	        var filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
	        var matches = filenameRegex.exec(disposition);
	        if (matches != null && matches[1]) filename = matches[1].replace(/['"]/g, '');
	    }
	    var type = xhr.getResponseHeader('Content-Type');

	    var blob;
	    if (typeof File === 'function') {
	        try {
	            blob = new File([this.response], filename, { type: type });
	        } catch (e) { /* Edge */ }
	    }
	    if (typeof blob === 'undefined') {
	        blob = new Blob([this.response], { type: type });
	    }

	    if (typeof window.navigator.msSaveBlob !== 'undefined') {
	        // IE workaround for "HTML7007: One or more blob URLs were revoked by closing the blob for which they were created. These URLs will no longer resolve as the data backing the URL has been freed."
	        window.navigator.msSaveBlob(blob, filename);
	    } else {
	        var URL = window.URL || window.webkitURL;
	        var downloadUrl = URL.createObjectURL(blob);

	        if (filename) {
	            // use HTML5 a[download] attribute to specify filename
	            var a = document.createElement("a");
	            // safari doesn't support this yet
	            if (typeof a.download === 'undefined') {
	                window.location = downloadUrl;
	            } else {
	                a.href = downloadUrl;
	                a.download = filename;
	                a.click();
	            }
	        } else {
	            window.location = downloadUrl;
	        }

	        //setTimeout(function () { URL.revokeObjectURL(downloadUrl); }, 100); // cleanup
	    }}
	};
}

LabelReports = function() {
	
	//var labelPrintHistoryTable;
//	var report4Table;
//	this.search = function() {
//		
//		document.getElementById('errorMessageDiv').style.display = 'none';
//		document.getElementById('labelPrintHistoryTableDiv').style.display = 'none';
//		
//		var formData = new FormData();
//		var valid = true;
//		
//		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
//		formData.append('searchLabelTypeCode', searchLabelTypeCode);
//		if (searchLabelTypeCode == 'DOSHC') {
//			var deliveryNo = document.getElementById('deliveryNo').value.trim();
//			var deliveryLineNo = document.getElementById('deliveryLineNo').value.trim();
//			if (deliveryNo == '') {
//				valid = false;
//			} else {
//				formData.append('deliveryNo', deliveryNo);
//				formData.append('deliveryLineNo', deliveryLineNo);
//			}
//		}
//
//		if (!valid) {
//			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
//			document.getElementById('errorMessageDiv').style.display = '';
//			return;
//		}
//
//		formData.append('timezoneOffest', general.timezoneOffest);
//		
//		$('#processingModal').modal('show');
//		
//		var xhr = new XMLHttpRequest();
//		xhr.open('POST', '/report/getLabelPrintHistory', true);
//		xhr.onload = function () {
//			$('#processingModal').modal('hide');
//			
//			var result = JSON.parse(xhr.response);
//    		if (result.errorMessages) {
//    			var errorMessage = '';
//    			for (var i=0;i<result.errorMessages.length;i++) {
//    				errorMessage += result.errorMessages[i] + "<br/>";
//    			}
//				document.getElementById('errorMessage').innerHTML = errorMessage;
//				document.getElementById('errorMessageDiv').style.display = '';
//    		} else {
//    			document.getElementById('labelPrintHistoryTableDiv').style.display = '';
//    			labelPrintHistory.labelPrintHistoryTable.clear();
//    			labelPrintHistory.labelPrintHistoryTable.rows.add(result.historyList);
//    			labelPrintHistory.labelPrintHistoryTable.order([ 2, "desc" ]);
//    			labelPrintHistory.labelPrintHistoryTable.draw();
//    		}
//		};
//		xhr.send(formData);
//		return false;
//	}
	this.userActivityGo = function() {
		//QC 52650 added if statement around validate date check function
		if(!validateDate()){
			document.getElementById('report1Div').style.display ='none';
			return false;
		}
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
//		formData.append('searchPackageTypeId', document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value);
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		formData.append('cmpltJobOnly', document.getElementById('cmpltJobOnly').checked ? 'Y' : 'N');		//QC#52689
		$('#processingModal').modal('show');
		labelPrintHistory.report1Table.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showcsv'){
			generateCSV(xhr,'/report/getReportOneCSV');
		}
		else{
			xhr.open('POST', '/report/getReportOne', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.report1 && result.report1.length > 0) {
					labelPrintHistory.report1Table.rows.add(result.report1);
					labelPrintHistory.report1Table.order([ 1, "asc" ]);
					labelPrintHistory.report1Table.draw();
					document.getElementById('report1Div').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('report1Div').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}
	this.activeSummaryShcGO = function() {
		//QC 52650 added if statement around validate date check function
		if(!validateDate()){
			document.getElementById('report2Div').style.display ='none';
			return false;
		}
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
		formData.append('searchPackageTypeId', document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value);
		formData.append('shccode',document.getElementById('shccode').value.trim());
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		// QC 47471 Passed selected warehouses on the Controller 
		var selectedWhs = '';
		$('#whsCd :selected').each(function() {
			if(selectedWhs != '')
				selectedWhs +=','+ $(this)[0].id;
			else
				selectedWhs += $(this)[0].id;
		});
		formData.append('selectedWarehouses', selectedWhs);
		$('#processingModal').modal('show');
		labelPrintHistory.report2Table.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showcsv'){
			generateCSV(xhr,'/report/getReportTwoCSV');
		}
		else{
			xhr.open('POST', '/report/getReportTwo', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.report2 && result.report2.length > 0) {
					labelPrintHistory.report2Table.rows.add(result.report2);
					labelPrintHistory.report2Table.order([ 1, "asc" ]);
					labelPrintHistory.report2Table.draw();
					document.getElementById('report2Div').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('report2Div').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}
	this.activeDetailGO =function() {
		//QC 52650 added if statement around validate date check function
		if(!validateDate()){
			document.getElementById('report3Div').style.display ='none';
			return false;
		}
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
		formData.append('deliveryNo',document.getElementById('deliveryNo').value.trim());
		formData.append('lblname',document.getElementById('lblname').value.trim());
		formData.append('shccode',document.getElementById('shccode').value.trim());
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		$('#processingModal').modal('show');
		labelPrintHistory.report3Table.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showcsv'){
			generateCSV(xhr,'/report/getReportThreeCSV');
		}
		else{
			xhr.open('POST', '/report/getReportThree', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.report3 && result.report3.length > 0) {
					labelPrintHistory.report3Table.rows.add(result.report3);
					labelPrintHistory.report3Table.order([ 1, "asc" ]);
					labelPrintHistory.report3Table.draw();
					document.getElementById('report3Div').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('report3Div').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}
	this.labelSummaryGO =function() {
		//QC 52650 added if statement around validate date check function
		if(!validateDate()){
			document.getElementById('report4Div').style.display ='none';
			return false;
		}
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		// QC 47471 Passed selected warehouses on the Controller 
		var selectedWhs = '';
		$('#warehouseCd :selected').each(function() {
			if(selectedWhs != '')
				selectedWhs +=','+ $(this)[0].id;
			else
				selectedWhs += $(this)[0].id;
		});
		formData.append('selectedWarehouses', selectedWhs);
		$('#processingModal').modal('show');
		labelPrintHistory.report4Table.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showcsv'){
			generateCSV(xhr,'/report/getReportFourCSV');
		}else{
			xhr.open('POST', '/report/getReportFour', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.report4 && result.report4.length > 0) {
					labelPrintHistory.report4Table.rows.add(result.report4);
					labelPrintHistory.report4Table.order([ 1, "asc" ]);
					labelPrintHistory.report4Table.draw();
					document.getElementById('report4Div').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('report4Div').style.display ='none'; //QC 49515
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}
	//QC#49517 Start -by C22916
	this.activeDetailSummaryGO =function() {
		//QC 52650 added if statement around validate date check function
		if(!validateDate()){
			document.getElementById('report5Div').style.display ='none';
			return false;
		}
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
		formData.append('deliveryNo',document.getElementById('deliveryNo').value.trim());
		formData.append('lblname',document.getElementById('lblname').value.trim());
		formData.append('shccode',document.getElementById('shccode').value.trim());
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		var selectedWhs = '';
		$('#warehouseCd1 :selected').each(function() {
			if(selectedWhs != '')
				selectedWhs +=','+ $(this)[0].id;
			else
				selectedWhs += $(this)[0].id;
		});
		formData.append('selectedWarehouses', selectedWhs);
		$('#processingModal').modal('show');
		labelPrintHistory.report5Table.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showcsv'){
			generateCSV(xhr,'/report/getReportFiveCSV');
		}
		else{
			xhr.open('POST', '/report/getReportFive', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.report5 && result.report5.length > 0) {
					labelPrintHistory.report5Table.rows.add(result.report5);
					labelPrintHistory.report5Table.order([ 1, "asc" ]);
					labelPrintHistory.report5Table.draw();
					document.getElementById('report5Div').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('report5Div').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}//QC#49517 End -by C22916
	//QC 47471 Added to fetch all warehouses
	this.getAllWarehouses =function() {
	//function getAllWarehouses() {
		$('#processingModal').modal('show');
		warehouses = [];
		var formData = new FormData();
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/report/getAllWarehouses', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			/*for(var warehouse : result.warehouseList){
				whsCds.push(warehouse);
			}*/
			warehouses.push(result.warehouseList);
		};
		xhr.send(formData);
		return false;
	}
	
}
var labelPrintHistory = new LabelReports();
