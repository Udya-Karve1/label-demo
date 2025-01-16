var printLabelResult = [];
var labelData = [];
var selectedLabelDataId = '';
var selectedLoadDataId = '';
var labeldataValues = [];
var lastfiveSearchVal = [];
var lastfiveDeliveryLinechVal = [];
var totalQuatity = '';
//QC#47682 
var checkedLabels=[]; 
var checkedLabelsCount=0;
var globalUId=0;
var changedLabelFieldList = [];
var isPrintPageCalled = 'N';
var idleTime = 0;
//QC#44423 start
var staticWHSLabelList=''; 
var whsLabelStatic='';
var manualWHSStaticList=''; //QC51303
var labelStaticWHSId='';
var selectedLMLabels = []; 
var totalLoadQuantityLM=0;
var mfgPartNum=''; 
var DATE_CODE1=''; 
var LOT_CODE1=''; 
var CUSTOMER_PART_NUMBER=''; 
var mfgCode='';
var QTY_PER_PACKAGE=0;
var aoiConnection=0;
var timeInc=false;
var manualWHSLabelFieldsList=[]; //QC51303
var labelFieldForIDs = [];
var nextPrintLM = 0;
var printerList = /*[[${dataMap}]]*/ {};//QC56428
var useDefaultPrinterFl = /*[[${stringValue}]]*/ ''; //QC56428
//QC56428 start
document.addEventListener('DOMContentLoaded', function() {
	   // Log the data to the console
		getPrinterListByPackageType();
});

getPrinterListByPackageType = function() {
		$.ajax({
			url: '/label/getPrinterListByPackageType',
			type: 'GET',
			dataType: 'json',
			success: function(result) {
				useDefaultPrinterFl = result.useDefaultPrinterFl;
				printerList = result.printerList;
		}
	});
}
//QC56428 end
//var ws =null;
var worker = new SharedWorker("../js/webworker/webWorker.js");
worker.port.addEventListener("message", function(e) {	
document.getElementById('printErrorMessageDiv').style.display = 'none';
document.getElementById('printSuccessMessageDiv').style.display = 'none';


if(e.data.includes('Id received from server')){
	  var idArr =e.data.split(": ");
	  getAOIid(idArr[1]);
  }
else if(e.data.includes('Error')){
	aoiConnection=2;
	document.getElementById('printErrorMessage').innerHTML = e.data;
	document.getElementById('printErrorMessageDiv').style.display = '';
}
else if(e.data.includes('Connected with AOI Machine')){	
	aoiConnection=1;
	printLabel.printLM('true'); //QC56428 changed method print to printLM
}
else if(timeInc)
{		
	document.getElementById('successMessage').innerHTML = "No signals sent to AOI for more than 20 mins.";
		document.getElementById('successMessageDiv').style.display = '';
}
else{
	document.getElementById('successMessage').innerHTML = e.data;
	document.getElementById('successMessageDiv').style.display = '';
	
}}, false);
worker.onmessage = (event) => {
  console.log("Received message from AOI Machine: "+event);
};

worker.onmessageerror = (event) => {
  console.log("Error receiving message from AOI Machine: "+event);
};
worker.onerror = function(err){
	  console.log(err.message);
	  worker.port.close();
}
worker.port.start();

//QC#44423 end

//
$(document)
.ready(
		function() {
			getWmsType();//QC48068
			$('#LMDiv').hide(); //QC#44423
			document.getElementById('DOSHCSearchButton')
			.addEventListener('click', printLabel.search);
			document.getElementById('LBSearchButton')
			.addEventListener('click', printLabel.search); //QC#44423
			document.getElementById('cancelprintButton')
			.addEventListener('click', printLabel.cancelPrint);
      document.getElementById('rePrintButton')
			.addEventListener('click', printLabel.callPrintLabelHistory);
	     const resetLoadButton = document.getElementById('resetLoadButton'); // or your specific selector
	      if (resetLoadButton) {
	    	  resetLoadButton.addEventListener('click', printLabel.resetLoad);//QC60148 
	      }
			document.getElementById('cancelRePrintButton')
			.addEventListener('click', printLabel.cancelRePrint);
			 //QC#44423 start
			document.getElementById('LBClearButton')
			.addEventListener('click', printLabel.clearLMAll);
			 // Increment the idle time counter every minute.
		    var idleInterval = setInterval(timerIncrement, 60000); 

		    // Zero the idle timer on mouse movement.
		    $(this).mousemove(function (e) {
		        idleTime = 0;
		    });
		    $(this).keypress(function (e) {
		        idleTime = 0;
		    });
		    //QC#44423 end
			
			
			$('[data-toggle="tooltip"]').tooltip({
				placement : 'top',
				disable : true
			});

			if(localStorage.getItem("searchitem") != null){
				lastfiveSearchVal = localStorage.getItem("searchitem").split(",");
			}
			if(localStorage.getItem("deliverLineitem") != null){
				lastfiveDeliveryLinechVal = localStorage.getItem("deliverLineitem").split(",");
			}
			printLabel.staticWHSLabel(); //QC#49325
			$('#searchLabel').show(); //QC#44423
			$('#printLabel').hide();//QC#44423
			//$('#LMDiv').hide(); //QC#44423
			
			document.getElementById('searchLabelTypeCode').addEventListener("change", printLabel.searchLabelTypeCodeChange);
			document.getElementById('searchManualWHSLabel').addEventListener("change", printLabel.manualWHSLabel); //QC51303

			document.getElementById('nooflabeltoprintperpackage').addEventListener("change", printLabel.changeLabelQty);
			document.getElementById('DOSHCinbndSearchButton').addEventListener("click", printLabel.search);
			document.getElementById('errorMessage').addEventListener("click", printLabel.autoFillDeliveryData);
			document.getElementById('DOSHCClearButton')
			.addEventListener('click', printLabel.clearAll);
			document.getElementById('printWayBillButton').addEventListener(
					'click', printLabel.print);
			document.getElementById('cancelButton').addEventListener(
					'click', printLabel.cancel);
			document.getElementById('LMCancelButton').addEventListener(
					'click', printLabel.cancel); //QC#44423
			general.setInputFilter(document
					.getElementById("deliveryLine"), function(value) {
				return /^\d*$/.test(value);
			});
			general.addEnterEvent('labelPrinter', printLabel.search);
			general.addEnterEvent('delivery', printLabel.search);
			general.addEnterEvent('deliveryLine', printLabel.search);
			document.getElementById('completeButton').addEventListener(
					'click', printLabel.completePrint);
			document.getElementById('LMCompleteButton').addEventListener(
					'click', printLabel.completePrint);//QC#44423
			document.getElementById('reLoadButton').addEventListener(
					'click', printLabel.reLoadApprovedPartQueue);  //QC53722
			document.getElementById('noMsgButton').addEventListener(
					'click', printLabel.refresh);//QC#44423 Veoneer Part
			document.getElementById('yesMsgButton').addEventListener(
					'click', printLabel.addNewApprovedPartAndSendMail);  //QC53722
			document.getElementById('okMsgPartButton').addEventListener(
					'click', printLabel.refresh);
			
			$('#ErrorMessageShow').modal({  //QC44423 Veoneer Part
				keyboard : false, // block escape from hiding modal
				show : false, // do not show modal in this call
				backdrop : 'static' // do not hide modal when user
					// clicks screen
			});
//			$('#ErrorMessageShowPart').modal({  //QC44423 Picking Part
//				keyboard : false, // block escape from hiding modal
//				show : false, // do not show modal in this call
//				backdrop : 'static' // do not hide modal when user
//					// clicks screen
//			}); //QC52946

			$('#processingModal').modal({
				keyboard : false, // block escape from hiding modal
				show : false, // do not show modal in this call
				backdrop : 'static' // do not hide modal when user
					// clicks screen
			});

			document.getElementById('delivery').focus();
			//enable auto complete
			$( "#delivery" ).autocomplete({
				source: lastfiveSearchVal,
				minLength: 0,
				scroll: true,
				select: function(event, ui) {   

				}
			}).focus(function() {
				$(this).autocomplete("search", "");
			});
			$( "#deliveryLine" ).autocomplete({
				source: lastfiveDeliveryLinechVal,
				minLength: 0,
				scroll: true,
				select: function(event, ui) {   
					//console.log(ui.item.value);

				}
			}).focus(function() {
				$(this).autocomplete("search", "");
			});

			printLabel.labelListTable = $('#labelListTable').DataTable(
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
								targets : 0,
								className: "text-center",
								data : "name"
							},
							{
								targets : 1,className: "text-center",
								data : "packagingTypeName",
								orderable : false
							},
							{
								targets : 2,
								className: "text-center",
								data : "selectCheck",
								orderable : false
							}
							]

					});
			// packageQuantityTable - START
			printLabel.dateCodeListTable = $('#dateCodeListTable').DataTable(
					{
						paging : false,

						scrollCollapse: true,
						ordering : false,
						info : false,
						searching : false,
						//orderable : false										
						language : {
							url : "/getDatatableLanguage"
						},
						order : [ [ 0, "asc" ] ],
						rowCallback: function (row, data) {
							if ( data.printed) {
								$(row).addClass('background-light-yellow');
							}
						},
						columnDefs : [
							{
								targets : 0,
								className : "text-center",
								orderable : false,
								data : "uid",
								render : function(data,
										type, row, meta) {
									return '<input type="checkbox" value="'
											+ data
											+ '" class = "chckbody" />';
								}
							},
							{
								targets : 1,
								className: "text-center",
								data : "uid",
								orderable : false,
								render : function(data,
										type, row, meta) {
									var eachitem = printLabelResult
									.filter(function(eachrow) {
										return (data == eachrow.uid);
									});
									var idCaseIden = "caseIdetifier"+data;
									var onclick = '';
									var href = '';								if(!eachitem[0].printed && eachitem[0].noLabel == 'N') {
										onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
										href = ' href="#"';
									}
									return '<a ' + href + ' id = "'+idCaseIden+'" class="customLink" ' + onclick + '>'+eachitem[0].caseIdentifier+'</a>';

								}
							},
							{
								targets : 2,
								//data : "dateCode",
								className: "text-center",
								orderable : false,
								data : "uid",
								render : function(data,
										type, row, meta) {
									var eachitem = printLabelResult
									.filter(function(eachrow) {
										return (data == eachrow.uid);
									});


									var idDC = "gotoDateCode"+data;

									var onclick = '';
									var href = '';
									if(eachitem[0].dcVisible) {
										if(!eachitem[0].printed) {  //QC56428 
											if(document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
												onclick = ' onClick = "printLabel.nextPageLM()"';
											}else{
												onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
											}
											href = ' href="#"';
										}
									}
									return '<a ' + href + ' id = "'+idDC+'" class="customLink" ' + onclick + '>'+eachitem[0].dateCode+'</a>';

								}
							},
							{
								targets : 3,
								data : "lotCode",className: "text-center",
								orderable : false

							},
							{
								targets : 4,
								data : "coo",className: "text-center",
								orderable : false
							},
							{
								targets : 5,className: "text-center",
								data : "quantity",
								orderable : false
							},
							{
								targets : 6,className: "text-center",
								data : "billToCustomer",
								visible : false,
								orderable : false
							},
							{
								targets : 7,className: "text-center",
								data : "shipToCustomer",
								visible : false,
								orderable : false
							},
							{
								targets : 8,className: "text-center",
								data : "pieceIdentifier",
								visible : false,
								orderable : false
							},
							// QC 41477
							{
								targets : 9,className: "text-center",
								data : "shipLineId",
								visible : false,
								orderable : false
							},
							{
								targets : 10,className: "text-center",
								data : "loadId",
								orderable : false
							},
							{
								targets: 11,
								className: "text-center",
								orderable: false,

								data: "uid", 
								render : function(data,
										type, row, meta) {
									var eachitem = printLabelResult
									.filter(function(eachrow) {

										return (data == eachrow.uid);
									});

									//var uidId = $.trim(eachitem[0].uid);
									var uidId = (eachitem[0].uid).toString();

									var idEdit = "editLoad"+data;
									var onclick = '';
									var style = 'style="pointer-events: none;"';
									var href = '';
									var style='';

									if(eachitem[0].printed) {  //QC56428
										if(document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
											onclick = ' onClick = "printLabel.nextPageLM()"';
										}else{
											onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
										}
										href = '';
										style='style="color: #2FA4E7;text-decoration: none;background-color: transparent;cursor:pointer"';
									}
									return '<i '+style+' class="far fa-edit click-edit" id = "'+idEdit+'" ' + onclick + '/>';

								}								
							}

							]

					});

			//QC 49333 start printLabelHistoryTable added 
			printLabelHistoryTable = $('#printLabelHistoryTable').DataTable(
					{
						paging : true,
						info : false,
						searching : true,
						orderable:true,
						language : {
							url : "/getDatatableLanguage"
						},
						columnDefs : [
								{
									targets : 0, className: "text-center",
									data : "dateTime",
									type : "date",
									orderable : true
									
								},
								{
									targets : 1, className: "text-center",
									data : "label",
									orderable : false								
								},
								{
									targets : 2, className: "text-center",
									data : "type",
									orderable : false								
								},
								{
									targets : 3, className: "text-center",
									data : "qty",
									orderable : false								
								},
								{
									targets : 4, className: "text-center",
									data : "serialNumber",
									orderable : false								
								},
								{
									targets : 5, className: "text-center",
									data : "labelPrintQty",
									orderable : false								
								},
								{
									targets : 6, className: "text-center",
									data : "rePrint",
									orderable : false								
								}

						]

					});
			//QC51303 added for manual WHS label
			printLabel.manualWHSLabelTable = $('#manualWHSLabelTable').DataTable(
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
								data : "dataRequiredFl",
								orderable : false,
								render: function (data, type, row, meta) {
									if(data == 'Y')
									{
										return row.labelTypeField.displayFieldNm + ' <span style="color: red;">*</span>';
									}
									else {
										return row.labelTypeField.displayFieldNm;
									}
																	
					        	}
							},
							{
								targets : 1, className: "text-center",
								data : "labelTypeField.id",
								orderable : false,
								render: function (data, type, row, meta) {
									return '<input type="textbox" id="'+data+'">';
					        	}
							}
						]

					});

		});

//QC 49333 printLabelHistoryTable data
function fillData(resultnew){
	printLabelHistoryTable.clear();
	dataset = [];

	for(var i = 0; i<resultnew.printLabelHisList.length;i++){
		dataset
		.push({
			rePrint :'<input type="button" onClick="printLabel.rePrintLabel('+resultnew.printLabelHisList[i].id+')" class="btn btn-primary" value="Re Print"/>',
			label : resultnew.printLabelHisList[i].labelName,
			type : resultnew.printLabelHisList[i].labelPackageTypeName,
			qty : resultnew.printLabelHisList[i].labelQt,
			serialNumber : resultnew.printLabelHisList[i].serialNumber,
			labelPrintQty : '<input type="number" id="'+resultnew.printLabelHisList[i].id+'" class="col-md-12"/>', //Added input field for Print Qty
			dateTime : resultnew.printLabelHisList[i].dateTime,
		});
	}

	printLabelHistoryTable.rows.add(dataset);

	printLabelHistoryTable.order([ 0, "asc" ]);
	printLabelHistoryTable.draw();

	}
// QC 49333 end
//QC48068 start
function getWmsType(){
	document.getElementById('LoadNumberDiv1').style.display = 'none';
	document.getElementById('LoadNumberDiv2').style.display = 'none';
	document.getElementById('LoadNumberDiv3').style.display = 'none';
	//QC#44423 start
	document.getElementById('LoadNumberDiv4').style.display = 'none';
	document.getElementById('LoadNumberDiv5').style.display = 'none';
	//QC#44423 end
	var xhr = new XMLHttpRequest();
	xhr.open('POST', '/label/getUserWarehouseCode', true);
	xhr.onload = function() {
		var result = JSON.parse(xhr.response);
	        if(result.warehouseCode=='RP2012')
	    	{	
	        	document.getElementById('wmsTypeCode').value='RP2012';
	        	$('#LoadNumberDiv1').show();
				$('#LoadNumberDiv2').show();
				$('#LoadNumberDiv3').show();
				//QC#44423 start
				$('#LoadNumberDiv4').show();
				$('#LoadNumberDiv5').show();
				//QC#44423 end
				document.getElementById('loadNumber').focus();
	    	}
	        else{
	        	document.getElementById('wmsTypeCode').value='';
	        	$('#LoadNumberDiv1').hide();
				$('#LoadNumberDiv2').hide();
				$('#LoadNumberDiv3').hide();
				//QC#44423 start
				$('#LoadNumberDiv4').hide();
				$('#LoadNumberDiv5').hide();
				//QC#44423 end
	        }
	};
	xhr.send();
	return false;
}
//QC48068 end


PrintLabel = function() {
	var approvedPart; //QC53722
	var shcCode; //QC53722
	var approvedPartTypeId; //QC53722
	var partExists; //QC53722
	var labelList = [];
	var dateCodeListTable;
	var labelListTable;
	var manualWHSLabelTable; //QC51303
	var ApprovedPartsQueueTable;  //QC53722
	var labelList;
	var mslList;
	var cooList;
	var dcCooAuto;
	var cooAuto;
	var labelDetailsPerPackageGrp;
	var metadata;
	var openJob;
	//var printedLabels;
	var printedLoadsVal;
	var labelFieldsByLabel;
	var labelFieldsForSelectedLabel;
	var labelFieldsForAllLabels; //QC56428
	var labelFieldForIDs; //QC56428
	var selectedLabelId;
	var loadId;
	var openJobData;
	var dataset = [];
	var printLoadList;
	var labelListWaybill = '';
	var labelListInbnd = '';
	var printed = false;
	var noLabel = 'N';
	var dcVisible = false;
	var printedData = [];
	var serialNumberFlag; //QC49333
	this.clearAll = function() {
		printLabel.clear();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('delivery').value = '';
		document.getElementById('deliveryLine').value = '';
		document.getElementById('loadNumber').value = '';//QC48068
		//QC#48068 - If LoadNumber field is present then focus on to that field
		var loadNumberDiv = document.getElementById("LoadNumberDiv2");
		if (window.getComputedStyle(loadNumberDiv).display === "none") {
			$('#delivery').focus();
		}
		else{
			$('#loadNumber').focus();
		}
	}
		this.close = function(){
		$('#AddNewRePrintModal').modal('hide');
	}
	this.clearLMAll = function() {
		printLabel.clear();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('loadNumberLM').value = '';
			$('#loadNumber').focus();
	}

	this.autoFillDeliveryData = function() {
		//QC#44423 start
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;		
		if(openJobData != null) {
			document
			.getElementById('searchLabelTypeCode').selectedIndex='1';
			$('#LBSearchButton').show();
		if($('#DOSHCinbndSearchButton').show())
		{
			$('#DOSHCinbndSearchButton').hide();
		}
		$('#inbndLabel').hide();
		//QC#49325 start
		$('#StaticWHSLabel').hide();
		//QC#49325 end
		$('#DOSHCDiv').hide();
		$('#LMDiv').show(); //QC#44423
			//if (searchLabelTypeCode == 'LBLMH'){
			
				document.getElementById('loadNumberLM').value = openJobData.loadNo;
			//}
			/*else{ //QC#44423 end
			
			document.getElementById('delivery').value = openJobData.deliveryNo;
			document.getElementById('deliveryLine').value = openJobData.deliveryLineNo;
			document.getElementById('loadNumber').value = '';//QC48068
			}*/
		}
		$('#errorMessageDiv').hide();
	}
	this.drawDatatable = function (gridtable, data, order) {
		gridtable.clear();
		gridtable.rows.add(data)

		if(order != undefined && order != '') {
			gridtable.order(order);
		}

		gridtable.draw();
	}
	this.cancelPrint = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		$('#labelPrintDiv').hide();
		$('#labelFieldDiv').show();
		$('#DOSHCSearchButton').show();
		$('#DOSHCClearButton').show();
		$('#dateCodeListDiv').show();
		$("#delivery").prop("readonly", false);
		$("#deliveryLine").prop("readonly", false);
		$("#labelPrinter").prop("readonly", false);
		$("#printButtonfreightCarrier").prop('disabled', false);
		//$('#searchLabelTypeCode').attr("disabled", false); 
		$('.chckbody').prop("checked", false);
		$(".CompleteCancelbutton").show();
		//QC#47682
		checkedLabelsCount = 0; 
		checkedLabels = []; 
		changedLabelFieldList = [];
		isPrintPageCalled = 'N';
		//

	}

	this.ShowHideCompleteCancel = function(){
		if($("#labelFieldDiv").is(":visible") && $("#dateCodeListDiv").is(":visible")){
			$('.CompleteCancelbutton').show();
		}else{
			$('.CompleteCancelbutton').hide();
		}
	}

	this.clear = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';
		//document.getElementById("nextButton").disabled = true; //QC#44423 
		$('#dateCodeListDiv').hide();
		printLabel.ShowHideCompleteCancel();

	}

	this.cancel = function() {
		if (confirm("Are you sure you want to Cancel the Job?")) {
			document.getElementById('scrollableArea').style.display = 'none';  //QC53722
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
			document.getElementById('printErrorMessageDiv').style.display = 'none';
			var formData = new FormData();
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value
			.trim();

			if (delivery == '' || deliveryLine == '') {
				valid = false;
			} else {
				formData.append('deliveryNo', delivery);
				formData.append('deliveryLineNo', deliveryLine);
				var xhr = new XMLHttpRequest();
				xhr.open('POST', '/label/deleteJob', true);
				xhr.onload = function() {
					$('#processingModal').modal('hide');
					var result = JSON.parse(xhr.response);
				}
				xhr.send(formData);
				$('#LBSearchButton').show();
				$('#LBClearButton').show();
				$('#loadNumberLM').prop("readonly", false);
				$('#searchLabelTypeCode').attr("disabled", false);
				printLabel.clearAll();
				return false;

			}
		}
	}

	this.printPage = function(uid) {
		nextPrintLM = 0; //QC56428
		document.getElementById("labelQuantity").value= 1;//QC49333
		//QC#47682 start
		isPrintPageCalled ='Y';
		//loop to find checked Labels with label type
		globalUId=uid;
		//QC#44423 start
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'LBLMH'){
			checkedLabels=selectedLMLabels;
		}
		else{   //QC#44423 end
		if(checkedLabelsCount == 0){
			$.each($('.labelChecked:checked'),function() {
				var id = $(this).attr("id");
				var splitId = id.split('--//--');
				var labelName=splitId[0];
				var labelId=splitId[1];
				var labelTypeId=splitId[2];
				var labelTypeName = $("label[for='"+id+"']").text();
				
				checkedLabels.push({
					'labelId' : labelId,
					'labelName' : labelName,
					'labelTypeId' : labelTypeId,
					'labelTypeName' :labelTypeName
				});
	
			});
		}
		}
		if(checkedLabels.length == 0){
			$('#labelsCheckedErrorDiv').show();
			//document.getElementById("nextButton").disabled = false; //QC#44423 
			return false;
		}
		$('#labelsCheckedErrorDiv').hide();
		//document.getElementById("nextButton").disabled = true; //QC#44423 
		//QC#47682 end
		$('#dateCodeListDiv').hide();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('labelQuantity').readOnly = true;
		$('#DOSHCSearchButton').hide();
		$('#DOSHCClearButton').hide();
		$('#LabelErrorDiv').hide();
		var rpmVal = false;
		var searchLabelTypeCode = $('#searchLabelTypeCode').val();
		var labelPrinter = $('#labelPrinter').val();
		var delivery = $('#delivery').val();
		var deliveryLine = $('#deliveryLine').val();
		var shcUrl = $('#shcUrl').val();
		var labelNamePrint = "";
		printLabel.dataset = {
				'deliveryNo' : $('#delivery').val().trim(),
				'deliveryLineNo' : $('#deliveryLine').val().trim(),
				'loadId' : [],
				'labelId' : '',
				'labelQt' : '',
				'pieceIdentifierCd' : '',
				// Qc 41477
				'shipLineIdCd' : '',
				'caseIdentifierCd' : ''
		}
		var localDataset = [];
		var countryCode = "";
		var printLabelByLoadHeader = {};
		var loadIdData = [];
		var pieceIdentifierCd ='';
		// QC 41477
		var shipLineIdCd ='';
		var caseIdentifierCd ='';
		printLabel.labelDetailsPerPackageGrp = {
				"labelName" : '',
				"noOfLabel" : '',
				"fieldHelp" : '',
				"printLabelByLoad" : []
		}
		
		//QC47682 start
		var quantVal = 1;
		checkedLabels[checkedLabelsCount].quantity = quantVal;
		
		labelNamePrint=checkedLabels[checkedLabelsCount].labelName;
		printLabel.labelDetailsPerPackageGrp.labelName = checkedLabels[checkedLabelsCount].labelName;
		printLabel.labelDetailsPerPackageGrp.noOfLabel = checkedLabels[checkedLabelsCount].quantity;
		nooflabeltoprintperpackage = checkedLabels[checkedLabelsCount].quantity;
		printLabel.dataset.labelId = checkedLabels[checkedLabelsCount].labelId;
		printLabel.dataset.labelQt = nooflabeltoprintperpackage;
		$('#printLabelPckgType').val(checkedLabels[checkedLabelsCount].labelTypeName);
		printLabel.selectedLabelId = checkedLabels[checkedLabelsCount].labelId;
		//QC47682 end
		
		
		
		// loop over checked radio button

		/*$.each($('.radiochecked:checked'),function() {
			idVal = $(this).attr("id");
			labelNamePrint = $("label[for='"+idVal+"']").text();
			printLabel.selectedLabelId = idVal;
			var eachitem = labeldataValues
			.filter(function(eachrow) {
				return (idVal == eachrow.id);
			});
			//var quantVal = $('#quantVal-' + eachitem[0].id).val();
			var quantVal = 1;
			eachitem[0].quantity = quantVal;

			printLabel.labelDetailsPerPackageGrp.labelName = labelNamePrint;
			printLabel.labelDetailsPerPackageGrp.noOfLabel = eachitem[0].quantity;
			nooflabeltoprintperpackage = eachitem[0].quantity;
			printLabel.dataset.labelId = printLabel.selectedLabelId;
			printLabel.dataset.labelQt = nooflabeltoprintperpackage;

		});*/
		//QC56428
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'LBLMH'){
			printLabel.labelFieldsForAllLabels = printLabel.labelFieldsByLabel;
		} else {
		printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
		}
		//loadIdData = [];
		printLabel.dataset = [];
		var printLabelByLoadHeader = {};
		var eachitem = printLabelResult
		.filter(function(eachrow) {
			return (uid == eachrow.uid);
		});

		printLabel.metaData = [{
			'COO': eachitem[0].coo ? eachitem[0].coo : '',
					'DateCode':	eachitem[0].dateCode ? eachitem[0].dateCode : '',
						'DateCodeYYYYMMDD':	eachitem[0].dateCodeYYYYMMDD ? eachitem[0].dateCodeYYYYMMDD : '',//QC49345
							//QC#52295 Added CaseIdentifier and PieceIdentifier
							'caseIdentifier':eachitem[0].caseIdentifier ? eachitem[0].caseIdentifier : '',
							'pieceIdentifier':eachitem[0].pieceIdentifier ? eachitem[0].pieceIdentifier : '',
							'LotCode':eachitem[0].lotCode ? eachitem[0].lotCode : '',
									'LoadId':eachitem[0].loadId?eachitem[0].loadId:'',
											'uid' :eachitem[0].uid,
											'dateCodeQuantity' : eachitem[0].quantity,
											'batch' : eachitem[0].batch
		}
		];
		if(eachitem[0].loadId == undefined || eachitem[0].loadId == null ) {
			eachitem[0].loadId = '';
		}
		if(eachitem[0].caseIdentifier == undefined || eachitem[0].caseIdentifier == null ) {
			eachitem[0].caseIdentifier = '';
		}
		printLabel.loadId = eachitem[0].loadId;
		pieceIdentifierCd = eachitem[0].pieceIdentifier;
		// QC 41477
		shipLineIdCd = eachitem[0].shipLineId;
		caseIdentifierCd = eachitem[0].caseIdentifier;
		if(eachitem[0].loadId != "") {
			//QC 41341
			printLabelByLoadHeader['loadLabel'] = "UCL Load# "; //previous value was "Load: "
			printLabelByLoadHeader['loadQuantity'] = "Load Quantity: "; 
			printLabelByLoadHeader['loadId'] = eachitem[0].caseIdentifier; //previous value was eachitem[0].loadId;
			printLabelByLoadHeader['loadQty'] = eachitem[0].quantity;
			localDataset['printLabelByLoadHeader'] = printLabelByLoadHeader;
		}
		else{
			printLabelByLoadHeader['loadLabel'] = "DateCode: "; 
			printLabelByLoadHeader['loadQuantity'] = "DateCode Quantity: "; 
			printLabelByLoadHeader['loadId'] = eachitem[0].dateCode;
			printLabelByLoadHeader['loadQty'] = eachitem[0].quantity;
			localDataset['printLabelByLoadHeader'] = printLabelByLoadHeader;
		}



		loadIdData.push(eachitem[0].loadId);
		printLabel.labelDetailsPerPackageGrp.fieldHelp = eachitem[0].coo;
		countryCode = eachitem[0].coo;
		loadQty = eachitem[0].quantity;


		printLabel.dataset
		.push({
			'deliveryNo' : $('#delivery').val().trim(),
			'deliveryLineNo' : $('#deliveryLine').val().trim(),
			'loadId' : loadIdData,
			'labelId' : printLabel.selectedLabelId,
			'labelQt' : printLabel.labelDetailsPerPackageGrp.noOfLabel,
			'pieceIdentifierCd' : pieceIdentifierCd,
			// QC 41477
			'shipLineIdCd' : shipLineIdCd,
			'caseIdentifierCd' : caseIdentifierCd
		});

		printLabel.labelDetailsPerPackageGrp.printLabelByLoad.push(localDataset);

		if(labelNamePrint != "") {
			$("#delivery").prop("readonly", true);
			$("#deliveryLine").prop("readonly", true);
			$("#labelPrinter").prop("readonly", true);

			$('#searchLabelTypeCode').attr("disabled", true); 
			$('#labelsCheckedErrorDiv').hide();
			$('#labelFieldDiv').hide();
			$('#lbDiv').show();
			$('#lbqDiv').show();
			$('#nooflabeltoprintperpackage').val(nooflabeltoprintperpackage);
			printLabel.createTable();

			$('#labelPrintDiv').show();
			if(document
		 			.getElementById('searchLabelTypeCode').options[document
		 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
				$('#rePrintButton').hide();	
				$('#resetLoadButton').show();//QC60148 
			}
			else{
				$('#rePrintButton').show();
				$('#resetLoadButton').hide();//QC60148
			}//QC#44423
			$('#labelname').val(labelNamePrint.substring(0,labelNamePrint.length-4)); //QC#47682
			$('#fieldhelp').val(countryCode);	
			printLabel.ShowHideCompleteCancel();
			$(".table-striped tbody tr:visible:even").css("background", "#fff");
			$(".table-striped tbody tr:visible:odd").css("background", "rgba(0,0,0,0.05)");
		}else {
			$('#labelsCheckedErrorDiv').show();
		}
		
	}
	//QC#44423 start
	//QC56428 modified nextPageLM method
	this.nextPageLM = function(){
		var labelPackageTypeList = [];
		 var proceed = true;
		$.each($('.labelChecked:checked'),function() {
			if (!proceed) return false; 
			var id = $(this).attr("id");
			var splitId = id.split('--//--');
			var labelName=splitId[0];
			var labelId=splitId[1];
			var labelTypeId=splitId[2];
			var labelTypeName = $("label[for='"+id+"']").text();
			if (labelPackageTypeList.includes(splitId[2])) {
					alert("You can only select one "+labelTypeName+" label type.");
					proceed = false; 
		            return false;
			} else {
				  labelPackageTypeList.push(splitId[2]);
			}
			checkedLabels.push({
				'labelId' : labelId,
				'labelName' : labelName,
				'labelTypeId' : labelTypeId,
				'labelTypeName' :labelTypeName
			});
 
		});
		if (proceed) {
	        printLabel.printPage("1");
	    }
	}
	//QC#44423 end
	
	this.printfreightData = function(){
		
		//QC#47682 start
		//loop to find checked Labels with label type
		//globalUId=uid;
		if(checkedLabelsCount == 0){
			
			$.each($('.labelChecked:checked'),function() {
				var id = $(this).attr("id");
				var splitId = id.split('--//--');
				var labelName=splitId[0];
				var labelId=splitId[1];
				var labelTypeId=splitId[2];
				var labelTypeName = $("label[for='"+id+"']").text();
				
				checkedLabels.push({
					'labelId' : labelId,
					'labelName' : labelName,
					'labelTypeId' : labelTypeId,
					'labelTypeName' :labelTypeName
				});
	
			});
		}
		if(checkedLabels.length == 0){
			$('#labelsCheckedErrorDiv').show();
			//document.getElementById("nextButton").disabled = false; //QC#44423 
			return false;
		}
		$('#labelsCheckedErrorDiv').hide();
		//document.getElementById("nextButton").disabled = true; //QC#44423 
		//QC#47682 end
		
		$('#dateCodeListDiv').hide();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		$("#printButtonfreightCarrier").prop('disabled', false);
		$('#DOSHCSearchButton').hide();
		$('#DOSHCClearButton').hide();
		$('#LabelErrorDiv').hide();
		var rpmVal = false;
		var searchLabelTypeCode = $('#searchLabelTypeCode').val();
		var labelPrinter = $('#labelPrinter').val();
		var delivery = $('#delivery').val();
		var deliveryLine = $('#deliveryLine').val();
		var shcUrl = $('#shcUrl').val();
		var labelNamePrint = "";
		printLabel.dataset = {
				'deliveryNo' : $('#delivery').val().trim(),
				'deliveryLineNo' : $('#deliveryLine').val().trim(),
				'loadId' : [],
				'labelId' : '',
				'labelQt' : '',
				'pieceIdentifierCd' : '',
				// Qc 41477
				'shipLineIdCd' : '',
				'caseIdentifierCd' : ''
		}
		var localDataset = [];
		var countryCode = "";
		var printLabelByLoadHeader = {};
		var loadIdData = [];
		var pieceIdentifierCd ='';
		var shipLineIdCd ='';
		var caseIdentifierCd ='';
		printLabel.metaData = null;
		printLabel.labelDetailsPerPackageGrp = {
				"labelName" : '',
				"noOfLabel" : '',
				"fieldHelp" : '',
				"printLabelByLoad" : []
		}
		
		//QC47682 start
		var quantVal = 1;
		checkedLabels[checkedLabelsCount].quantity = quantVal;
		
		labelNamePrint=checkedLabels[checkedLabelsCount].labelName;
		printLabel.labelDetailsPerPackageGrp.labelName = checkedLabels[checkedLabelsCount].labelName;
		printLabel.labelDetailsPerPackageGrp.noOfLabel = checkedLabels[checkedLabelsCount].quantity;
		nooflabeltoprintperpackage = checkedLabels[checkedLabelsCount].quantity;
		printLabel.dataset.labelId = checkedLabels[checkedLabelsCount].labelId;
		printLabel.dataset.labelQt = nooflabeltoprintperpackage;
		$('#printLabelPckgType').val(checkedLabels[checkedLabelsCount].labelTypeName);
		printLabel.selectedLabelId = checkedLabels[checkedLabelsCount].labelId;
		//QC47682 end
		
		
		// loop over checked radio button

		/*$.each($('.radiochecked:checked'),function() {
			idVal = $(this).attr("id");
			labelNamePrint = $("label[for='"+idVal+"']").text();
			printLabel.selectedLabelId = idVal;
			var eachitem = labeldataValues
			.filter(function(eachrow) {
				return (idVal == eachrow.id);
			});
			//var quantVal = $('#quantVal-' + eachitem[0].id).val();
			var quantVal = 1;
			eachitem[0].quantity = quantVal;

			printLabel.labelDetailsPerPackageGrp.labelName = labelNamePrint;
			printLabel.labelDetailsPerPackageGrp.noOfLabel = eachitem[0].quantity;
			nooflabeltoprintperpackage = eachitem[0].quantity;
			printLabel.dataset.labelId = printLabel.selectedLabelId;
			printLabel.dataset.labelQt = nooflabeltoprintperpackage;

		});*/

		printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
		//loadIdData = [];
		printLabel.dataset = [];
		var printLabelByLoadHeader = {};
		if(labelNamePrint != "") {
			$("#delivery").prop("readonly", true);
			$("#deliveryLine").prop("readonly", true);
			$("#labelPrinter").prop("readonly", true);

			$('#searchLabelTypeCode').attr("disabled", true); 
			$('#labelsCheckedErrorDiv').hide();
			$('#labelFieldDiv').hide();
			$('#lbDiv').show();
			$('#lbqDiv').show();
			$('#nooflabeltoprintperpackage').val(nooflabeltoprintperpackage);
			printLabel.createFreightTable();

			$('#labelPrintDiv').show();
			if(document
		 			.getElementById('searchLabelTypeCode').options[document
		 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){ //QC56428 removed condition for OUTER 
				$('#rePrintButton').hide();	
				$('#resetLoadButton').show();//QC60148
			}
			else{
				$('#rePrintButton').show();
				$('#resetLoadButton').hide();//QC60148
			}//QC#44423
			$('#labelname').val(labelNamePrint.substring(0,labelNamePrint.length-4)); //QC#47682
			$('#fieldhelp').val(countryCode);	
			printLabel.ShowHideCompleteCancel();
			$(".table-striped tbody tr:visible:even").css("background", "#fff");
			$(".table-striped tbody tr:visible:odd").css("background", "rgba(0,0,0,0.05)");
		}else {
			$('#labelsCheckedErrorDiv').show();
		}

	}
	this.sortFieldsLogic = function(nameDisp,valDisp,fieldValueArr,helpFieldArr,helpFieldValueArr,idArr,datarequirefield){
		var sortedArray=[];
		for(var i =0;i<nameDisp.length;i++){
	        for(var j= i+1;j<nameDisp.length;j++){
	            if(nameDisp[i]>nameDisp[j]){
	                var swap = nameDisp[i];
	                nameDisp[i] = nameDisp[j];
	                nameDisp[j] = swap;
	                var swap1=valDisp[i];
	                valDisp[i] = valDisp[j];
	                valDisp[j] = swap1;
	                var swap2=fieldValueArr[i];
	                fieldValueArr[i] = fieldValueArr[j];
	                fieldValueArr[j] = swap2;
	                var swap3=helpFieldArr[i];
	                helpFieldArr[i] = helpFieldArr[j];
	                helpFieldArr[j] = swap3;
	                var swap4=helpFieldValueArr[i];
	                helpFieldValueArr[i] = helpFieldValueArr[j];
	                helpFieldValueArr[j] = swap4;
	                var swap5=idArr[i];
	                idArr[i] = idArr[j];
	                idArr[j] = swap5;
	                var swap6=datarequirefield[i];
	                datarequirefield[i] = datarequirefield[j];
	                datarequirefield[j] = swap6;
	            }
	        }
	    }
		sortedArray.push(nameDisp);
		sortedArray.push(valDisp);
		sortedArray.push(fieldValueArr);
		sortedArray.push(helpFieldArr);
		sortedArray.push(helpFieldValueArr);
		sortedArray.push(idArr);
		sortedArray.push(datarequirefield);
	 return sortedArray;
	}
	
	this.createFreightTable = function() {

		printLabel.printLoadList = [];
		var fieldToDisp=[];
		var fieldNameToDisp=[];
		var fieldValueArr=[];
		var helpFieldArr=[];
		var helpFieldValueArr=[];
		var idArr=[];
		var datarequirefield=[];
		var sortedArray=[];
		var onclick = '';
		var style = 'style="pointer-events: none;"';
		var href = '';
		//QC49333 start
		document.getElementById('autoCalculate').style.display = '';
	 	document.getElementById('lbqDivMulti').style.display = '';
	 	document.getElementById('serialNumberDiv').style.display = 'none';
	 	printLabel.serialNumberFlag = "N";
	 	if(document
	 			.getElementById('searchLabelTypeCode').options[document
	 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){ //QC56428 
	 		document.getElementById('autoCalculate').readOnly = true;
	 	}//QC#44423
	 	//QC49333 end
		if(printLabel.labelFieldsForSelectedLabel.length != 0){
			 for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
				 var html = '<table id="labelprintlistTable" class="table table-striped table-bordered compact dataTable no-footer" style="width: 100%;" role="grid">';
					html += '<col width="20"><col width="10"><col width="50"><thead><tr><th style = "padding: 0 0.75rem;">Label Field Name</th><th style = "padding: 0 0.75rem;">Data to send to label</th><th class="text-center" style = "padding: 0 0.75rem;">Edit</th></tr>';
					html += '</thead></tbody>';
				//  ME: 04/14/2020 - Remove non-RP12 line per Leslie.  QC: 42740	
				//	html += '</thead></tbody><tr><td style = "padding: 0 0.75rem;">Load'
				//			+ printLabel.labelDetailsPerPackageGrp.labelName
				//			+ '</td>';
				//	html += '<td style = "padding: 0 0.75rem;">'+totalQuantity
				//			+ '<td class="text-center"><i class="far fa-edit click-edit editButton" ></td></tr>';
					
					//QC49333 make "Number of Items Needing a Label:"  editable when serial number field selected
					if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "SERIAL_NUMBER"){
						if(document
					 			.getElementById('searchLabelTypeCode').options[document
					 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){  //QC56428
							document.getElementById('autoCalculate').style.display = 'none';
						 	document.getElementById('lbqDivMulti').style.display = 'none';
						 	document.getElementById('serialNumberDiv').style.display = '';
						 	document.getElementById('labelQuantity').value=1;
						 	document.getElementById('labelQuantity').readOnly = true;	
						 	document.getElementById('identicalCopies').value=1;
						 	document.getElementById('identicalCopies').readOnly = true;
							document.getElementById('quantity').value=$("#loadOty").val();
							document.getElementById('quantity').readOnly = true;
						}//QC#44423
						else{
							document.getElementById('autoCalculate').style.display = 'none';
						 	document.getElementById('lbqDivMulti').style.display = 'none';
						 	document.getElementById('serialNumberDiv').style.display = '';
						 	document.getElementById('labelQuantity').readOnly = false;	
						 	document.getElementById('identicalCopies').readOnly = false;
						 	document.getElementById('quantity').readOnly = false;
						 	document.getElementById('quantity').value='';
						 	//QC#56484 add serial number flag so that multiple serialized labels can be printed in one click
						 	printLabel.serialNumberFlag = "Y";
						}
					 	
					}
				 	fieldToDisp.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm);
				 	fieldNameToDisp.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm);
				 	fieldValueArr.push(printLabel.labelFieldsForSelectedLabel[k].userInputStartValue);
				 	helpFieldArr.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx);
				 	helpFieldValueArr.push(printLabel.labelFieldsForSelectedLabel[k].displayFieldHelpTx);
				 	idArr.push(printLabel.labelFieldsForSelectedLabel[k].id);
				 	datarequirefield.push(printLabel.labelFieldsForSelectedLabel[k].dataRequiredFl);
			 }
		}
			sortedArray=printLabel.sortFieldsLogic(fieldNameToDisp,fieldToDisp,fieldValueArr,helpFieldArr,helpFieldValueArr,idArr,datarequirefield);
			fieldNameToDisp=sortedArray[0];
			fieldToDisp=sortedArray[1];
			fieldValueArr=sortedArray[2];
			helpFieldArr=sortedArray[3];
			helpFieldValueArr=sortedArray[4];
			idArr=sortedArray[5];
			datarequirefield=sortedArray[6];
			if(printLabel.labelFieldsForSelectedLabel.length != 0){
			 for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
					//var userInputStartValue = printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				    var userInputStartValue=fieldValueArr[k];
					//if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm =="COO_CODE1")
				    var userInputStartValue=fieldValueArr[k];
				    //QC#47682
				    var eachitem = changedLabelFieldList.filter(function(eachrow) {
						return (fieldToDisp[k] == eachrow.fieldNm);
					});
				    if(eachitem && eachitem!=null && eachitem.length>0)
				    	userInputStartValue = eachitem[0].value;
				    //
					//if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm =="COO_CODE1")
				   /* if(fieldToDisp[k] =="COO_CODE1")
						{
						userInputStartValue = "";
						}
					else if(fieldToDisp[k] =="DATE_CODE1")
						{
						userInputStartValue = "";
						}
					else if(fieldToDisp[k] =="DATE_CODE_QTY1")
					{
						userInputStartValue = "";
					}
					else if(fieldToDisp[k] =="LOT_CODE1")
					{
						userInputStartValue = "";
					}*/
					
	onclick = ' onClick = "printLabel.enableUserInput(\''+idArr[k]+'\',\''+fieldToDisp[k]+'\',\''+String(userInputStartValue).replace(/\\/g, '')+'\')"';			// QC#60429 - By C22916
	href = ' href="#"';
	//alert("before if"+userInputStartValue);
	if (userInputStartValue == null
			//|| userInputStartValue == "NODATA"
			|| userInputStartValue == "No Data"
			|| userInputStartValue == "NULL") {
		userInputStartValue = "";
	}
	'<tr>'
	+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-9">'
	//+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
	+fieldNameToDisp[k]
	+ '</div><div class="col-md-2">'
	+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>'
	+ ' <td style = "padding: 0 0.75rem;"><input type="text" class="form-control form-control-sm user-input" id="'
	+ fieldToDisp[k]
	+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"  style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"/></td>'
	+ '</tr>';
	//if(printLabel.labelFieldsForSelectedLabel[k].dataRequiredFl == "Y") {
	if(datarequirefield[k] == "Y") {
		//alert("after if"+userInputStartValue);
		html += '<tr>'
			+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-10">'
			+ fieldNameToDisp[k]
			+ '<strong><span style="color:red;">*</span></strong></div><div class="col-md-2">'
			+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>';
		html	+= '<td style = "padding: 0 0.75rem;">';
		
		if(userInputStartValue !="") {
			
		html += '<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+helpFieldArr[k] +'" class="control-label form-control form-control-sm user-input" id="'
		+ fieldToDisp[k]
		+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"  required onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')"></div></div></td>'									
		+ '<td class="text-center"><i style="color: #2FA4E7;text-decoration: none;background-color: transparent;cursor:pointer" class="far fa-edit click-edit editButton" ' + onclick + '"></td>'
		+ '</tr>';
		}
		else {
			//QC49333 make text field readonly for serial number
			if(fieldToDisp[k] =="SERIAL_NUMBER")
			{
				html +=	'<input readonly type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input" id="'
				+ fieldToDisp[k]
				+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" required onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')"/></td>'
				+ '<td class="text-center"><i class="far fa-edit click-edit editButton" ></td>'
				+ '</tr>';
			}else{
				html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input" id="'
				+ fieldToDisp[k]
				+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" required onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')"/></td>'
				+ '<td class="text-center"><i class="far fa-edit click-edit editButton" ></td>'
				+ '</tr>';
			}
		}
	}
	else {
		html += '<tr>'
			+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-10">'
			+ fieldNameToDisp[k]
			+ '</div><div class="col-md-2">'
			+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>';
		html	+= '<td style = "padding: 0 0.75rem;">';
		if(userInputStartValue != "") {
		html +=	'<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')" title="'+helpFieldArr[k] +'" class="control-label form-control form-control-sm user-input" id="'
		+ fieldToDisp[k]
		+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldValueArr[k]+'\')"/></td>'									
		+ '<td class="text-center"><i style="color: #2FA4E7;text-decoration: none;background-color: transparent;cursor:pointer" class="far fa-edit click-edit" ' + onclick + '/></td>'
		+ '</tr>';
		}
		else {
			html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input" id="'
				+ fieldToDisp[k]
				+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldValueArr[k]+'\')"/></td>'
				+ '<td class="text-center"><i  class="far fa-edit click-edit"/></td>'
				+ '</tr>';
		}
	}
				

				
			}
			html += '</tbody></table>';
		
			html += '</div>';
			$('#lbDiv').html(html);
			
			// Hiding the fields.
			$("#PACKAGE_NUMBER,#TOTAL_PACKAGES,#DATE_CODE_QTY1,#TOTAL_QUANTITY").parent().parent().hide();
			
			$(".fa-question-circle").remove();
			}else{
					$('#LabelErrorDiv').show();
					$('#lbDiv').hide();
					$('#lbqDiv').hide();
				}
			
			
	//	}
		
		//code for calculator functionality
		this.calculateTotalQty = function(){
			var sum = 0;
			
			var cnt = 0;
			if(document
		 			.getElementById('searchLabelTypeCode').options[document
		 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){  //QC56428
			$(".numberLabel").prop("readonly", true);
			$(".loadQuantities").prop("readonly", true);
			}
			else{
				$(".numberLabel").prop("readonly", false);
				$(".loadQuantities").prop("readonly", false);
			} //QC#44423
	
			$('.loadQuantities').each(function(){
				var RowObj = $(this).parent().parent();
				var value = $(this).val();
				var numberLabel = RowObj.find(".numberLabel").val();
			    if (!isNaN(value) && !isNaN(numberLabel)){
			    	var rowsum = value * numberLabel
			    	sum += rowsum;
			    	RowObj.find(".loadTotalQuantities").text(rowsum)
			    }
			    cnt++;
			});
		
			$('#calcTotal').val(sum);
			if($('#calcTotal').val() != loadQty)
				{
				document.getElementById("calcTotal").style.border="2px solid red";
				
				}else{
				document.getElementById("calcTotal").style.border="2px solid green";
			}
		}
		this.fillMultipleLabel = function(labelPrintPerLoad) {
			//	var labelPrintPerLoad = $('#nooflabeltoprintperpackage').val();
				var count = 0;
				loadQty = totalQuantity;
				var html = '<form id="multipleLabels" class="mb-2" novalidate>';
				html += '<div class="card"><div class="card-header p-2" th:text="#{multiple.label}">Multiple Label</div><div class="card-body p-2">';
				
				html +=	'<div class="form-group row m-0 mb-1" id="labelToPrintPerPackageDiv">';
				html +=	'<label for="loadOty" class="font-weight-bold col-md-6 text-right" th:text="#{load.qty}">Load Qty</label>';
				html +=	'<input type="text" readonly id="loadOty" class="form-control form-control-sm col-md-4" maxlength="7" value="'+loadQty+'" required>';
			//	html += '<button type="button" class="btn btn-primary" id="RemoveButton" th:text="#{remove}">Remove</button>';
				html +=	'<div class="invalid-feedback alert alert-danger m-2 ml-3 mr-3" th:text="#{enter.value}">Please enter a value.</div>';
				html +=	'</div>';
				var total = 0;
				if(labelPrintPerLoad == 1)
				{
					total = loadQty;
				}
				html +=	'<div  class="form-group row m-0 mb-1">';
				html +=	'<label for="calcTotal" class="font-weight-bold col-md-6 text-right"  th:text="#{calc.total}">Calc Total</label>';
				html +=	'<input type="text" readonly id="calcTotal" class="form-control form-control-sm col-md-4 user-input" value="'+total+'"  required>';
				html +=	'<div class="invalid-feedback alert alert-danger m-2 ml-3 mr-3" th:text="#{enter.value}">Please enter a value.</div></div></div></div></form>';
				
					html += '<table id="multipleLabel" class="table table-striped table-bordered compact dataTable no-footer" style="width: 100%;" role="grid">';
					html += '<thead><tr><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:20%"># Of Labels</th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:4%"></th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:30%">Total Qty for Label</th><th style = "padding: 0 0.75rem;width:4%"></th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:25%">Total Qty</th><th style = "padding: 0 0.75rem;width:17%"></th></tr>';
					var calVal = 0;
					if(labelPrintPerLoad == 1)
						{
							html += '</thead></tbody><tr><td style = "padding: 0 0.75rem;width:20%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="1"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required></td>';
							html += '<td style = "padding: 0 0.75rem;width:5%">@</td><td style = "padding: 0 0.75rem;width:30%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" class="form-control form-control-sm  user-input loadQuantities" value="'+loadQty+'" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td  class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+loadQty+'</td>';
							html += '<td class="actionTd" style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							calVal = loadQty;
							
						}
					else{
						if(labelPrintPerLoad == 0){
							alert("No of labels to print per package cannot be Zero");
							$("#nooflabeltoprintperpackage").val("").focus();
						}
						
						var reminderval = labelPrintPerLoad == 0 ? 0 :  (loadQty % labelPrintPerLoad);
						var qtyforlabel = labelPrintPerLoad == 0 ? 0 :  (loadQty - reminderval) / labelPrintPerLoad ;
						
						
							html += '</thead><tr><td style = "padding: 0 0.75rem;width:20%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="'+labelPrintPerLoad+'"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
							html += '<td style = "padding: 0 0.75rem;width:30%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="'+qtyforlabel+'"  class="form-control form-control-sm user-input loadQuantities" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td  class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+(qtyforlabel*labelPrintPerLoad)+'</td>';
							html += '<td class="actionTd" style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							
							if(reminderval > 0){
								html += '<tr id="reminderRow"><td style = "padding: 0 0.75rem;width:20%"><input type="text" value="1"  min="1" max="9999999"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required onchange="printLabel.calculateTotalQty()" style="width:90%" /></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
								html += '<td style = "padding: 0 0.75rem;width:30%"><input type="text" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" class="form-control form-control-sm user-input loadQuantities" maxlength="7" value="'+reminderval+'" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td id="loadTotalQuantities2" class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+reminderval+'</td>';
								html += '<td style = "padding: 0 0.75rem;width:17%" class="actionTd"><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							}
							
					}
					$('#lbqDivMulti').html(html);
					document.getElementById("calcTotal").value = calVal;
					count = 0;
					
					printLabel.calculateTotalQty();

			}
		var labelPrintPerLoad = $('#nooflabeltoprintperpackage').val()==0 ? 1 :$('#nooflabeltoprintperpackage').val();
		printLabel.fillMultipleLabel(labelPrintPerLoad);
	
		var	html = '<div class="col-md-4 p-1 ml-2">';
		html += '<label for="fieldHelps" class="font-weight-bold" th:text="#{field.helps}">Field Help</label></div>';
		html += '<div class="col-md-12" style="height: 150px; overflow-y: auto;"><textarea name="text" rows="5" cols="10" wrap="soft" class="form-control" id="fieldHelps"></textarea></div>';
		html += '</div>';
		$('#lbqHelpDiv').html(html);
			
	}
	this.createTable = function() {
		var html2 = ''; //QC56428
		var checkedLabelLoop; //QC56428
		printLabel.printLoadList = [];
		var fieldToDisp=[];
		var fieldNameToDisp=[];
		var fieldValueArr=[];
		var helpFieldArr=[];
		var helpFieldValueArr=[];
		var idArr=[];
		var datarequirefield=[];
		var sortedArray=[];
		var onclick = '';
		var style = 'style="pointer-events: none;"';
		var href = '';
		var html=''; //QC56428
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;  //QC56428
		//QC49333 start
		document.getElementById('autoCalculate').style.display = '';
	 	document.getElementById('lbqDivMulti').style.display = '';
	 	document.getElementById('serialNumberDiv').style.display = 'none';
	 	printLabel.serialNumberFlag = "N";
	 	if(document
	 			.getElementById('searchLabelTypeCode').options[document
	 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
	 		document.getElementById('autoCalculate').readOnly = true;
	 	}//QC#44423
	 	//QC49333 end
		var labelPackageTable = printLabel.labelDetailsPerPackageGrp.printLabelByLoad;
		for (var i = 0; i < labelPackageTable.length; i++) {
			//QC56428 start
			if (searchLabelTypeCode == 'LBLMH'){
				checkedLabelLoop = checkedLabels.length;
			} else {
				checkedLabelLoop = 1;
			}
			labelFieldForIDs = [];
			for(var x=0; x<checkedLabelLoop ;x++){
				if(x > 0) {	
					fieldToDisp=[];
					fieldNameToDisp=[];
					fieldValueArr=[];
					helpFieldArr=[];
					helpFieldValueArr=[];
					idArr=[];
					datarequirefield=[];
					sortedArray=[];
					
					html += '</br>';
					html += '<div class="card-header p-1 ml-2" style="height: 40px;">';
					html += '<div class="form-row mb-2" id="lbprDiv">';
					html += '<div class="col-md-1.5 p-1"><label for="labelname" class="font-weight-bold">Label Name</label></div>';
					html += '<div class="col-md-2"><input type="text" class="form-control" value="'+((checkedLabels[x].labelName).substring(0,(checkedLabels[x].labelName).length-4))+'"  style="height: 30px; color: limegreen; font-weight: bold;"></div>';
					html += '<div class="col-md-1.5 p-1"><label for="printLabelPckgType" class="font-weight-bold">Label Type :</label></div>';
					html += '<div class="col-md-3"><input type="text" class="form-control" value="'+checkedLabels[x].labelTypeName+'" style="height: 30px; color: limegreen; font-weight: bold;"></div>';
					html +=	'<div class="col-md-3 p-1"></div></div></div>';
				}
					//QC56428 end
				html += '<table id="labelprintlistTable" class="table table-bordered compact dataTable no-footer" style="width: 100%;" role="grid">';
				html += '<col width="20"><col width="10"><col width="50"><thead><tr><th style = "padding: 0 0.75rem;">Label Field Name</th><th style = "padding: 0 0.75rem;">Data to send to label</th><th class="text-center" style = "padding: 0 0.75rem;">Edit</th></tr>';
				html += '</thead></tbody><tr><td style = "padding: 0 0.75rem;">'+labelPackageTable[i].printLabelByLoadHeader.loadLabel
						+ labelPackageTable[i].printLabelByLoadHeader.loadId
						+ '</td>';
				html += '<td style = "padding: 0 0.75rem;">'+labelPackageTable[i].printLabelByLoadHeader.loadQuantity
						+ labelPackageTable[i].printLabelByLoadHeader.loadQty
						+ '<td class="text-center"><i class="far fa-edit click-edit editButton" ></td></tr>';
			//QC49333 make "Number of Items Needing a Label:"  editable when serial number field selected 
				//QC56428
				if (searchLabelTypeCode == 'LBLMH'){
					printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsForAllLabels[checkedLabels[x].labelName];
				}
				
			//	printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
				
				if(printLabel.labelFieldsForSelectedLabel.length != 0) {
					
					var arrayLabelObjects = [];
							
			 for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
				 if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "SERIAL_NUMBER"){
					 //QC49333 start 

						
						if(document
					 			.getElementById('searchLabelTypeCode').options[document
					 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){  //QC56428
							document.getElementById('autoCalculate').style.display = 'none';
						 	document.getElementById('lbqDivMulti').style.display = 'none';
						 	document.getElementById('serialNumberDiv').style.display = '';
						 	document.getElementById('labelQuantity').value=1;
						 	document.getElementById('labelQuantity').readOnly = true;	
						 	document.getElementById('identicalCopies').value=1;
						 	document.getElementById('identicalCopies').readOnly = true;
							document.getElementById('quantity').value=$("#loadOty").val();
							document.getElementById('quantity').readOnly = true;
						}//QC#44423
						else{
							document.getElementById('autoCalculate').style.display = 'none';
						 	document.getElementById('lbqDivMulti').style.display = 'none';
						 	document.getElementById('serialNumberDiv').style.display = '';
						 	document.getElementById('labelQuantity').readOnly = false;	
						 	document.getElementById('identicalCopies').readOnly = false;
						 	document.getElementById('quantity').readOnly = false;
						 	document.getElementById('quantity').value='';
						 	printLabel.serialNumberFlag = "Y";
						}
					 	
					
					 	
					 	//QC49333 end
					}
				 	fieldToDisp.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm);
				 	fieldNameToDisp.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm);
				 	fieldValueArr.push(printLabel.labelFieldsForSelectedLabel[k].userInputStartValue);
				 	helpFieldArr.push(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx);
				 	helpFieldValueArr.push(printLabel.labelFieldsForSelectedLabel[k].displayFieldHelpTx);
				 	//QC56428 added conditions
				 	if (searchLabelTypeCode == 'LBLMH'){
				 		idArr.push((checkedLabels[x].labelName).substring(0,(checkedLabels[x].labelName).length-4)+'_'+checkedLabels[x].labelTypeName+'_'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm);
					} else {
						idArr.push(printLabel.labelFieldsForSelectedLabel[k].id);
					}
				 	datarequirefield.push(printLabel.labelFieldsForSelectedLabel[k].dataRequiredFl);
				 	//QC#44423 start
				 	/*if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm == "MFG Part Number")
				 		mfgPartNum=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "DATE_CODE1")
				 		DATE_CODE1=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "LOT_CODE1")
				 		LOT_CODE1=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "CUSTOMER_PART_NUMBER")
				 		CUSTOMER_PART_NUMBER=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "QTY_PER_PACKAGE" && printLabel.labelFieldsForSelectedLabel[k].userInputStartValue!=null)
				 		QTY_PER_PACKAGE=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "MFG_CODE")
				 		mfgCode=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;*/
				 		//QC#44423 end
				 	//QC56428
				 	arrayLabelObjects.push({
				 		[fieldToDisp[k]] : idArr[k]
				 	});
			 }
			}
				//QC56428
				labelFieldForIDs.push(arrayLabelObjects);
				arrayLabelObjects =[];
				
				
			sortedArray=printLabel.sortFieldsLogic(fieldNameToDisp,fieldToDisp,fieldValueArr,helpFieldArr,helpFieldValueArr,idArr,datarequirefield);
			fieldNameToDisp=sortedArray[0];
			fieldToDisp=sortedArray[1];
			fieldValueArr=sortedArray[2];
			helpFieldArr=sortedArray[3];
			helpFieldValueArr=sortedArray[4];
			idArr=sortedArray[5];
			datarequirefield=sortedArray[6];
			if(printLabel.labelFieldsForSelectedLabel.length != 0){
			 for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
					//var userInputStartValue = printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				    var userInputStartValue=fieldValueArr[k];
				    //QC#47682
				    if (searchLabelTypeCode == 'LBLMH'){
				    	 var eachitem = changedLabelFieldList.filter(function(eachrow) {
								return (idArr[k] == eachrow.id);
							});
					} else {
						var eachitem = changedLabelFieldList.filter(function(eachrow) {
							return (fieldToDisp[k] == eachrow.fieldNm);
						});
					}
				    
				    if(eachitem && eachitem!=null && eachitem.length>0)
				    	userInputStartValue = eachitem[0].value;
				    //
					//if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm =="COO_CODE1")
					if(fieldToDisp[k] =="COO_CODE1")
						{
						userInputStartValue = printLabel.metaData[0].COO;
						}
					else if(fieldToDisp[k] =="DATE_CODE1")
						{
						userInputStartValue = printLabel.metaData[0].DateCode;
						}
					else if(fieldToDisp[k] =="DATE_CODE_YYYYMMDD")
					{
					userInputStartValue = printLabel.metaData[0].DateCodeYYYYMMDD;  //QC49345 line 1156-1159
					}
					else if(fieldToDisp[k] =="DATE_CODE_QTY1")
					{
						userInputStartValue = printLabel.metaData[0].dateCodeQuantity;
					}
					else if(fieldToDisp[k] =="LOT_CODE1")
					{
						userInputStartValue = printLabel.metaData[0].LotCode;
					}
					else if(fieldToDisp[k] =="BATCH")
					{
						userInputStartValue = printLabel.metaData[0].batch;
					}
					//QC#52295 Added CaseIdentifier and PieceIdentifier
					else if(fieldToDisp[k] =="CASE_IDENTIFIER")
					{
						userInputStartValue = printLabel.metaData[0].caseIdentifier;
					}
					else if(fieldToDisp[k] =="PIECE_IDENTIFIER")
					{
						userInputStartValue = printLabel.metaData[0].pieceIdentifier;
					}
	onclick = ' onClick = "printLabel.enableUserInput(\''+idArr[k]+'\',\''+fieldToDisp[k]+'\',\''+String(userInputStartValue).replace(/\\/g, '')+'\')"';		// QC#60429 - By C22916
	href = ' href="#"';
	//alert("before if"+userInputStartValue);
	if (userInputStartValue == null
			//|| userInputStartValue == "NODATA"
			|| userInputStartValue == "No Data"
			|| userInputStartValue == "NULL") {
		userInputStartValue = "";
	}
	
	if (searchLabelTypeCode == 'LBLMH'){
		'<tr>'
		+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-9">'
		//+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
		+fieldNameToDisp[k]
		+ '</div><div class="col-md-2">'
		+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>'
		+ ' <td style = "padding: 0 0.75rem;"><input type="text" class="form-control form-control-sm user-input" id="'
		+ idArr[k]
		+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"  style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"/></td>'
		+ '</tr>';
	} else {
		'<tr>'
		+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-9">'
		//+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
		+fieldNameToDisp[k]
		+ '</div><div class="col-md-2">'
		+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>'
		+ ' <td style = "padding: 0 0.75rem;"><input type="text" class="form-control form-control-sm user-input" id="'
		+ fieldToDisp[k]
		+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"  style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"/></td>'
		+ '</tr>';
	}
	
	
	
	
	//if(printLabel.labelFieldsForSelectedLabel[k].dataRequiredFl == "Y") {
	if(datarequirefield[k] == "Y") {
		//alert("after if"+userInputStartValue);
		html += '<tr>'
			+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-10">'
			+ fieldNameToDisp[k]
			+ '<strong><span style="color:red;">*</span></strong></div><div class="col-md-2">'
			+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>';
		html	+= '<td style = "padding: 0 0.75rem;">';
		
		if(userInputStartValue !="") {
			
		html += '<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+helpFieldArr[k] +'" class="control-label form-control form-control-sm user-input"';
		if (searchLabelTypeCode == 'LBLMH'){
			html += 'id="' + idArr[k] + '"';
		} else {
			html += 'id="' + fieldToDisp[k] + '"';
		}
		html+= ' value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')"  required onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')"></div></div></td>'									
		+ '<td class="text-center"><i style="color: #2FA4E7;text-decoration: none;background-color: transparent;cursor:pointer" class="far fa-edit click-edit editButton" ' + onclick + '"></td>'
		+ '</tr>';
		}
		else {
			html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input"';
			if (searchLabelTypeCode == 'LBLMH'){
				html += 'id="' + idArr[k] + '"';
			} else {
				html += 'id="' + fieldToDisp[k] + '"';
			}
				html += ' value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" required onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')"/></td>'
				+ '<td class="text-center"><i class="far fa-edit click-edit editButton" ></td>'
				+ '</tr>';
		}
	}
	else {
		html += '<tr>'
			+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-10">'
			+ fieldNameToDisp[k]
			+ '</div><div class="col-md-2">'
			+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+helpFieldArr[k] +'"></i></td></div>';
		html	+= '<td style = "padding: 0 0.75rem;">';
		if(userInputStartValue != "") {
		html +=	'<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')" title="'+helpFieldArr[k] +'" class="control-label form-control form-control-sm user-input"';
		if (searchLabelTypeCode == 'LBLMH'){
			html += 'id="' + idArr[k] + '"';
		} else {
			html += 'id="' + fieldToDisp[k] + '"';
		}
		html += ' value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldValueArr[k]+'\')"/></td>'									
		+ '<td class="text-center"><i style="color: #2FA4E7;text-decoration: none;background-color: transparent;cursor:pointer" class="far fa-edit click-edit" ' + onclick + '/></td>'
		+ '</tr>';
		}
		else {
			//QC49333 make text field readonly for serial number
			if(fieldToDisp[k] =="SERIAL_NUMBER")
			{
				html +=	'<input readonly type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input"';
				if (searchLabelTypeCode == 'LBLMH'){
					html += 'id="' + idArr[k] + '"';
				} else {
					html += 'id="' + fieldToDisp[k] + '"';
				}
				html += ' value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldValueArr[k]+'\')"/></td>'
				+ '<td class="text-center"><i  class="far fa-edit click-edit"/></td>'
				+ '</tr>';
			}else{
				html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" onfocus="printLabel.fieldLabelInput(\''+helpFieldArr[k]+'\')" onBlur="printLabel.newTextboVal(\''+idArr[k]+'\',\''+userInputStartValue+'\',\''+fieldToDisp[k]+'\')" title="'+helpFieldArr[k] +'" class="form-control form-control-sm user-input"';
				if (searchLabelTypeCode == 'LBLMH'){
					html += 'id="' + idArr[k] + '"';
				} else {
					html += 'id="' + fieldToDisp[k] + '"';
				}
				html += 'value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+helpFieldValueArr[k]+'\')"/></td>'
				+ '<td class="text-center"><i  class="far fa-edit click-edit"/></td>'
				+ '</tr>';
			}
		}
	}
				

				
			}
			html += '</tbody></table>';

			html += '</div>';
//			html2 = html;
			$('#lbDiv').html(html);
			
			
			// Hiding the fields.
		//	$("#PACKAGE_NUMBER,#TOTAL_PACKAGES,#DATE_CODE_QTY1,#TOTAL_QUANTITY").parent().parent().hide();
			
			$(".fa-question-circle").remove();
			}else{
					$('#LabelErrorDiv').show();
					$('#lbDiv').hide();
					$('#lbqDiv').hide();
				}
			}	
		}
		
		//code for calculator functionality
		this.calculateTotalQty = function(){
			var sum = 0;
			var cnt = 0;
			if(document
		 			.getElementById('searchLabelTypeCode').options[document
		 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
			$(".numberLabel").prop("readonly", true);
			$(".loadQuantities").prop("readonly", true);
			}
			else{
				$(".numberLabel").prop("readonly", false);
				$(".loadQuantities").prop("readonly", false);
			} //QC#44423 
			$('.loadQuantities').each(function(){
				var RowObj = $(this).parent().parent();
				var value = $(this).val();
				var numberLabel = RowObj.find(".numberLabel").val();
			    if (!isNaN(value) && !isNaN(numberLabel)){
			    	var rowsum = value * numberLabel
			    	sum += rowsum;
			    	RowObj.find(".loadTotalQuantities").text(rowsum)
			    }
			    cnt++;
			});
		
			$('#calcTotal').val(sum);
			if($('#calcTotal').val() != loadQty)
				{
				document.getElementById("calcTotal").style.border="2px solid red";
				
				}else{
				document.getElementById("calcTotal").style.border="2px solid green";
			}
		}
		//QC49333 remove auto calc functionality
		this.fillMultipleLabel = function(labelPrintPerLoad) {
			//	var labelPrintPerLoad = $('#nooflabeltoprintperpackage').val();
				var count = 0;
				var html = '<form id="multipleLabels" class="mb-2" novalidate>';
				html += '<div class="card"><div class="card-header p-2" th:text="#{multiple.label}">Multiple Label</div><div class="card-body p-2">';
				
				html +=	'<div class="form-group row m-0 mb-1" id="labelToPrintPerPackageDiv">';
				html +=	'<label for="loadOty" class="font-weight-bold col-md-6 text-right" th:text="#{load.qty}">Load Qty</label>';
				html +=	'<input type="text" readonly id="loadOty" class="form-control form-control-sm col-md-4" maxlength="7" value="'+loadQty+'" required>';
			//	html += '<button type="button" class="btn btn-primary" id="RemoveButton" th:text="#{remove}">Remove</button>';
				html +=	'<div class="invalid-feedback alert alert-danger m-2 ml-3 mr-3" th:text="#{enter.value}">Please enter a value.</div>';
				html +=	'</div>';
				var total = 0;
				if(labelPrintPerLoad == 1)
				{
					total = loadQty;
				}
				html +=	'<div  class="form-group row m-0 mb-1">';
				html +=	'<label for="calcTotal" class="font-weight-bold col-md-6 text-right"  th:text="#{calc.total}">Calc Total</label>';
				html +=	'<input type="text" readonly id="calcTotal" class="form-control form-control-sm col-md-4 user-input" value="'+total+'"  required>';
				html +=	'<div class="invalid-feedback alert alert-danger m-2 ml-3 mr-3" th:text="#{enter.value}">Please enter a value.</div></div></div></div></form>';
				
					html += '<table id="multipleLabel" class="table table-striped table-bordered compact dataTable no-footer" style="width: 100%;" role="grid">';
					html += '<thead><tr><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:20%"># Of Labels</th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:4%"></th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:30%">Total Qty for Label</th><th style = "padding: 0 0.75rem;width:4%"></th><th style = "padding: 6px 0px;font-size: 13px;text-align: center;width:25%">Total Qty</th><th style = "padding: 0 0.75rem;width:17%"></th></tr>';
					var calVal = 0;
					if(labelPrintPerLoad == 1)
						{
							html += '</thead></tbody><tr><td style = "padding: 0 0.75rem;width:20%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="1"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required></td>';
							html += '<td style = "padding: 0 0.75rem;width:5%">@</td><td style = "padding: 0 0.75rem;width:30%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" class="form-control form-control-sm  user-input loadQuantities" value="'+loadQty+'" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td  class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+loadQty+'</td>';
							html += '<td class="actionTd" style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							calVal = loadQty;
							
						}
					else{
						if(labelPrintPerLoad == 0){
							alert("No of labels to print per package cannot be Zero");
							$("#nooflabeltoprintperpackage").val("").focus();
						}
						
						var reminderval = labelPrintPerLoad == 0 ? 0 :  (loadQty % labelPrintPerLoad);
						var qtyforlabel = labelPrintPerLoad == 0 ? 0 :  (loadQty - reminderval) / labelPrintPerLoad ;
						
						
							html += '</thead><tr><td style = "padding: 0 0.75rem;width:20%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="'+labelPrintPerLoad+'"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
							html += '<td style = "padding: 0 0.75rem;width:30%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value="'+qtyforlabel+'"  class="form-control form-control-sm user-input loadQuantities" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td  class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+(qtyforlabel*labelPrintPerLoad)+'</td>';
							html += '<td class="actionTd"  style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							
							if(reminderval > 0){
								html += '<tr id="reminderRow"><td style = "padding: 0 0.75rem;width:20%"><input type="text" value="1"  min="1" max="9999999"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required onchange="printLabel.calculateTotalQty()" style="width:90%" /></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
								html += '<td style = "padding: 0 0.75rem;width:30%"><input type="text" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" class="form-control form-control-sm user-input loadQuantities" maxlength="7" value="'+reminderval+'" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td id="loadTotalQuantities2" class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+reminderval+'</td>';
								html += '<td class="actionTd"  style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';
							}
							
					}
					$('#lbqDivMulti').html(html);
					document.getElementById("calcTotal").value = calVal;
					count = 0;
					
					printLabel.calculateTotalQty();

			}
		var labelPrintPerLoad = $('#nooflabeltoprintperpackage').val()==0 ? 1 :$('#nooflabeltoprintperpackage').val();
		printLabel.fillMultipleLabel(labelPrintPerLoad);
	
		var	html = '<div class="col-md-4 p-1 ml-2">';
		html += '<label for="fieldHelps" class="font-weight-bold" th:text="#{field.helps}">Field Help</label></div>';
		html += '<div class="col-md-12" style="height: 150px; overflow-y: auto;"><textarea name="text" rows="5" cols="10" wrap="soft" class="form-control" id="fieldHelps"></textarea></div>';
		html += '</div>';
		$('#lbqHelpDiv').html(html);
			
	}
	this.changeLabelQty = function() {
		printLabel.fillMultipleLabel($('#nooflabeltoprintperpackage').val());
	}
	this.fieldLabelInput = function(userData) {
		$('#fieldHelps').val(userData);
		//alert("calling")
	}
	this.enableUserInput = function(userInput,dataFor,oldVal) {

		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'LBLMH'){
			 var domObj = $('#' + userInput);
		} else {
			var domObj = $('#' + dataFor);
		}

		 domObj.prop('readonly', false); // Enable user input
		 domObj.focus(); // Bring focus to the element
		    
	
	}
	this.newTextboVal = function(userInput,oldVal,fieldName) {
		//QC56428
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'LBLMH'){
			var newVal = $('#'+userInput).val();
		} else {
			var newVal = $('#'+fieldName).val();
		}
		if(newVal != oldVal && oldVal != "") {
            printLabel.printLoadList.push({
			'labelField':{
				'id':userInput
			},
                   'originalValueTx' : oldVal,
                   'newValueTx' : newVal
            });
		}
		
		//QC#47682
		if(newVal != oldVal){
		//QC56428
			if (searchLabelTypeCode == 'LBLMH'){
				if(changedLabelFieldList && changedLabelFieldList.length >0 && changedLabelFieldList.some(row => row.id == userInput)){
		        	for(var i=0;i<changedLabelFieldList.length;i++){
		        		if(changedLabelFieldList[i].id == userInput){
		        			changedLabelFieldList[i].value = newVal;
		        		}
		        	}
		        }
			} else {
				if(changedLabelFieldList && changedLabelFieldList.length >0 && changedLabelFieldList.some(row => row.fieldNm == fieldName)){
		        	for(var i=0;i<changedLabelFieldList.length;i++){
		        		if(changedLabelFieldList[i].fieldNm == fieldName){
		        			changedLabelFieldList[i].value = newVal;
		        		}
		        	}
		        }
			}
		}
	        
	        else{
	        	if (searchLabelTypeCode == 'LBLMH'){
	        		changedLabelFieldList.push({
	        			'id' : userInput,
		            	'fieldNm':fieldName,
		            	'value':newVal
		            });
	    		} else {
	    			changedLabelFieldList.push({
		            	'fieldNm':fieldName,
		            	'value':newVal
		            });
	    		}
	        }
		}
		//QC53722 start
	this.updateApprovalStatus = function(id, status, activeFl){
		var formData = new FormData();		
		formData.append('approvedPartId', id);
		formData.append('approvedPartCd', status);
		formData.append('activeFl', activeFl);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updatePartApprovalStatus', true);
		xhr.onload = function() {
			var result = JSON.parse(xhr.response);
			
		};
		xhr.send(formData);
		return false;	
	}
	this.getApprovedPartsQueueList = function(shcCode, lastXdaysToShow) {
	    var formData = new FormData();
	    formData.append('shcCode', shcCode);
	    formData.append('lastXdaysToShow', lastXdaysToShow);
	    var xhr = new XMLHttpRequest();
	    xhr.open('POST', '/label/getApprovedPartsQueueList', true);
	    xhr.onload = function() {
	        var result = JSON.parse(xhr.response);
	        if (result.approvedPartsQueueList) {
	            var data = result.approvedPartsQueueList;

	            // Sort data by updateDt
	            data.sort(function(a, b) {
	                return new Date(a.updateDt) - new Date(b.updateDt);
	            });

	            var tableBody = document.querySelector('#ApprovedPartsQueueTable tbody');
	            tableBody.innerHTML = ''; // Clear existing rows

	            data.forEach(function(item) {
	            	var statusClass = '';
	                if (item.approvedPartCd === 'Approved') {
	                    statusClass = 'bg-success';  // Green
	                } else if (item.approvedPartCd === 'Rejected') {
	                    statusClass = 'bg-danger';   // Red
	                } else if (item.approvedPartCd === 'One Time Exception') {
	                    statusClass = 'bg-warning';  // Orange
	                }
	                // Create the first row
	                var firstRow = document.createElement('tr');
	                firstRow.innerHTML = `
	                    <td class="text-center; ${statusClass}" style="word-wrap: break-word; white-space: normal;">${item.formattedUpdateDt}</td>
	                    <td class="text-center" style="word-wrap: break-word; white-space: normal;">${item.partMfgId}</td>
	                    <td class="text-center" style="word-wrap: break-word; white-space: normal;">${item.partNumber}</td>
	                `;
	                tableBody.appendChild(firstRow);

	                // Create the second row
	                var secondRow = document.createElement('tr');
	                
	                secondRow.innerHTML = `
	                    <td class="text-center; ${statusClass}" style="word-wrap: break-word; white-space: normal;">${item.approvedPartCd}</td>
	                    <td class="text-center" style="word-wrap: break-word; white-space: normal;">${item.custPartNo}</td>
	                    <td class="text-center" style="word-wrap: break-word; white-space: normal;">${item.supplierCode}</td>
	                `;
	                tableBody.appendChild(secondRow);
	            });
	        }
	    };
	    xhr.send(formData);
	    return false;
	};
	//QC53722 end
	this.refresh = function() {   //QC44423 Veoneer Part //QC52909
		//window.location.replace("/label/printScreen");
		$('#ErrorMessageShow').modal('hide');
		document
		.getElementById('searchLabelTypeCode').selectedIndex=1;
		printLabel.searchLabelTypeCodeChange();
		document.getElementById('loadNumberLM').value = '';
	}
	//QC53722 start
	this.reLoadApprovedPartQueue = function(){
		var lastXDaysInput = document.getElementById('lastXDaysToShow');
		printLabel.getApprovedPartsQueueList(printLabel.shcCode, lastXDaysInput.value);
	}
	
	this.addNewApprovedPartAndSendMail = function() {
			printLabel.refresh();
			var formData = new FormData();
			formData.append('partNumber', printLabel.approvedPart.partNumber);
			formData.append('partMfgId', printLabel.approvedPart.partMfgId);
			formData.append('custPartNo', printLabel.approvedPart.custPartNo);
			formData.append('supplierCode', printLabel.approvedPart.supplierCode);
			formData.append('activeFl', printLabel.approvedPart.activeFl);
			formData.append('approvedPartTypeId', printLabel.approvedPartTypeId);
			formData.append('partExists', printLabel.partExists);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/label/addNewApprovedPartAndSendMail', true);
			xhr.onload = function() {
				var result = JSON.parse(xhr.response);
				if (result.errorMsg) {
					document.getElementById('printErrorMessage').innerHTML = result.errorMsg;
					document.getElementById('printErrorMessageDiv').style.display = '';
				} 
				if(result.successMsg) {
					document.getElementById('printSuccessMessage').innerHTML = result.successMsg;
					document.getElementById('printSuccessMessageDiv').style.display = '';				 
				}
			       
			};
			xhr.send(formData);
			return false;
	}
	//QC53722 end
	this.search = function() {
		var totalLoadQuantity=0; 
		printLabel.approvedPart = null; //QC53722
		printLabel.shcCode = null; //QC53722
		$('#searchLabel').hide(); //QC#44423
		$('#printLabel').show();//QC#44423
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		$("#printButtonfreightCarrier").prop('disabled', false);
		printLabel.clear();

		var formData = new FormData();
		var valid = true;

		var labelPrinter = document.getElementById('labelPrinter').value.trim();
		if (labelPrinter == '')
			valid = false;
		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document
			.getElementById('enter.label.printer').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}

		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			document.getElementById('nextButton').style.display = 'none'; //QC#44423
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value
			.trim();
			//QC48068 start
			var loadNumber=document.getElementById('loadNumber').value
			.trim();
			if(document.getElementById('wmsTypeCode').value=='RP2012'){
				if (loadNumber == '' && delivery == '' ) {
					valid = false;
				}
				else if(loadNumber == ''){
					if(delivery == '' || deliveryLine == ''){
						valid = false;
					}
					else {
						formData.append('delivery', delivery);
						formData.append('deliveryLine', deliveryLine);
					}
				}
				else {
					formData.append('delivery', delivery);
					formData.append('deliveryLine', deliveryLine);
					formData.append('loadNumber',loadNumber);
				}
			}
			else{
				if (delivery == '' || deliveryLine == '') {
					valid = false;
				} else {
					formData.append('delivery', delivery);
					formData.append('deliveryLine', deliveryLine);
				}
			}//QC48068 end
			// document.getElementById('RECWYSearchButton').visible
			$('#RECWYSearchButton').hide();

		}
		//QC#44423 start
		else if (searchLabelTypeCode == 'LBLMH') {
			document.getElementById('nextButton').style.display = '';
			var loadNumberLM=document.getElementById('loadNumberLM').value
			.trim();
			if(document.getElementById('wmsTypeCode').value=='RP2012'){
				if (loadNumberLM == '' ) {
					valid = false;
				}
				else {
					formData.append('loadNumber',loadNumberLM);
				}
			}

		}
		//QC#44423 end
		else if (searchLabelTypeCode == 'RECWY') {
			// no additional fields are needed
		} else if (searchLabelTypeCode == 'INBND') {
			// no additional fields are needed
		}

		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document
			.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}

		$('#processingModal').modal('show');

		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/printSearch', true);
		xhr.onload = function() {
			$('#processingModal').modal('hide');
			printLabel.printed = false;
			printLabel.dcVisible = false;
			
			printLabel.noLabel='N';
			var result = JSON.parse(xhr.response);
			totalQuantity = result.totalQuantity;
			printLabelResult = [];
			/*printLabelResult.push(printed);*/
			if(result.dateCodeList) {
				var labelTypeCode = document
				.getElementById('searchLabelTypeCode').options[document
					.getElementById('searchLabelTypeCode').selectedIndex].value;
				if(labelTypeCode == 'LBLMH'){
					$('#LBSearchButton').hide();
					$('#LBClearButton').hide();
					$('#loadNumberLM').prop("readonly", true);
					$('#searchLabelTypeCode').attr("disabled", true);
					for (i=0; i<result.dateCodeList.length; i++) {
						// QC#44423 start
						var dateCodeDiff=result.dateCodeList[0].dateCode;
						var lotCodeDiff=result.dateCodeList[i].lotCode;
						var cooDiff=result.dateCodeList[i].coo;
						

						if(dateCodeDiff!=result.dateCodeList[i].dateCode)
							dateCodeDiff=true;
						if(lotCodeDiff!=result.dateCodeList[i].lotCode)
							lotCodeDiff=true;
						if(cooDiff!=result.dateCodeList[i].coo)
							cooDiff=true;
						totalLoadQuantity+=result.dateCodeList[i].quantity;
					}
					if(result.dateCodeList.length!=1){
						var RowRslt = result.dateCodeList[0];
						RowRslt.quantity=totalLoadQuantity;
						if(dateCodeDiff==true)
							RowRslt.dateCode='Multiple';
						if(lotCodeDiff==true)
							RowRslt.lotCode='Multiple';
						RowRslt['uid'] = 1;
						RowRslt['printed'] = printLabel.printed;
						RowRslt['noLabel'] = result.noLabel;

						RowRslt['dcVisible'] = printLabel.dcVisible;
						printLabelResult.push(RowRslt);


					}
					else{
						var RowRslt = result.dateCodeList[0];
						RowRslt['uid'] = 1;
						RowRslt['printed'] = printLabel.printed;
						RowRslt['noLabel'] = result.noLabel;

						RowRslt['dcVisible'] = printLabel.dcVisible;
						printLabelResult.push(RowRslt);

					}
					totalLoadQuantityLM=totalLoadQuantity;
					//QC53722 start
					var lastXDaysInput = document.getElementById('lastXDaysToShow');
					if(result.lastXdaysToShow){
						setTimeout(function() {
						    if (lastXDaysInput) {
						        lastXDaysInput.value = result.lastXdaysToShow;
						    }
						}, 100);
					}
					if(result.approvedPartQueueList){
						document.getElementById('scrollableArea').style.display = '';
						printLabel.getApprovedPartsQueueList(result.shcCode, result.lastXdaysToShow);
						if(document.getElementById('scrollableArea').style.display === ''){
							setInterval(function() {
								  printLabel.getApprovedPartsQueueList(result.shcCode, lastXDaysInput.value);
								}, result.refreshRate);
						}
					}
					//QC53722 end
				}
				else{

					for (i=0; i<result.dateCodeList.length; i++) {
						var eachRowRslt = result.dateCodeList[i];
						eachRowRslt['uid'] = i+1;
						eachRowRslt['printed'] = printLabel.printed;
						eachRowRslt['noLabel'] = result.noLabel;

						eachRowRslt['dcVisible'] = printLabel.dcVisible;
						printLabelResult.push(eachRowRslt);

					}

				}

			}
			//QC53722 start
			if(result.approvedPart){
				printLabel.approvedPart = result.approvedPart;
				printLabel.shcCode = result.shcCode;
			}
			//QC53722 end
	if(result.labelList){
				printLabel.labelList = result.labelList;
			}

			// printLabelResult = result;
			if (result.errorMessages) {
				var errorMessage = '';
				for (var i = 0; i < result.errorMessages.length; i++) {
					errorMessage += result.errorMessages[i] + "<br/>";			   
					
				}
					
					if(errorMessage.includes("not found") && !errorMessage.includes("approved parts")){
						//errorMessage = errorMessage + "Complete or Cancel this job.";
						document.getElementById('errorMessage').innerHTML = errorMessage;
						//$(".CompleteCancelbutton").show();
						document.getElementById('errorMessageDiv').style.display = '';						
					}
					else if(errorMessage.includes("jump")){ //QC44423 labelling open job
						if(result.openJob != null) {
							openJobData = result.openJob;}
						document.getElementById('errorMessage').innerHTML = "<a href='#'>" +errorMessage +"</a>";
						document.getElementById('errorMessageDiv').style.display = '';
					}					
					else if(errorMessage.includes("approved parts")){ //QC44423 Veoneer part
							$('#processingModal').modal('hide');
							document.getElementById('successMessageDiv').style.display = 'none';
							$('#ErrorMessageShow').modal('show');
							$('#ErrorMessageShow').trigger("reset");
							$("#ErrorMessageShow").removeClass('was-validated');
//							if(!result.approvedPart){
//								document.getElementById('yesMsgButton').style.display = 'none';
//							}else{
//								printLabel.approvedPart = result.approvedPart;
//							}
							printLabel.approvedPartTypeId = result.approvedPartTypeId; //QC53722
							printLabel.partExists = result.partExists; //QC53722
							return false;
							
//						
					}
				
				else {
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
				}
			} else {

				var searchLabelTypeCode = document
				.getElementById('searchLabelTypeCode').options[document
					.getElementById('searchLabelTypeCode').selectedIndex].value;
				if (searchLabelTypeCode == 'DOSHC') {
					printLabel.searchResultDOSHC(result);
				}
				//QC#44423 start
				 else if (searchLabelTypeCode == 'LBLMH') {
					 printLabel.searchResultDOSHC(result);
					}
				//QC#44423 end
				else if (searchLabelTypeCode == 'RECWY') {
					printLabel.searchResultRECWY(result);
				} else if (searchLabelTypeCode == 'INBND') {
					printLabel.searchResultINBND(result);
				}
			}
//			alert("getSearchItem "+localStorage.getItem("searchitem"))
			if(localStorage.getItem("searchitem") != null){
				lastfiveSearchVal = localStorage.getItem("searchitem").split(",");
			}
			if(localStorage.getItem("deliverLineitem") != null){
				lastfiveDeliveryLinechVal = localStorage.getItem("deliverLineitem").split(",");
			}

			if(lastfiveSearchVal.indexOf(delivery) >=0){

			}
			else if(lastfiveSearchVal.length >= 5 && delivery!= undefined) {
				lastfiveSearchVal.shift();
				lastfiveSearchVal.push(delivery);
			}
			else if(delivery!= undefined){
				lastfiveSearchVal.push(delivery);
			}
			var stringArry = '';
			for(var i=0; i<lastfiveSearchVal.length ; i++){
				if(stringArry == ""){
					stringArry = lastfiveSearchVal[i];
				}else {
					stringArry += "," + lastfiveSearchVal[i];
				}
			}
			localStorage.setItem("searchitem" , stringArry);
			if(lastfiveDeliveryLinechVal.indexOf(deliveryLine) >=0){

			}
			else if(lastfiveDeliveryLinechVal.length >= 5 && deliveryLine!=undefined) {
				lastfiveDeliveryLinechVal.shift();
				lastfiveDeliveryLinechVal.push(deliveryLine);
			}
			else if(deliveryLine!=undefined){
				lastfiveDeliveryLinechVal.push(deliveryLine);
			}
			var dlineArry = '';
			for(var i=0; i<lastfiveDeliveryLinechVal.length ; i++){
				if(dlineArry == ""){
					dlineArry = lastfiveDeliveryLinechVal[i];
				}else {
					dlineArry += "," + lastfiveDeliveryLinechVal[i];
				}
			}
			localStorage.setItem("deliverLineitem" , dlineArry);
			$( "#delivery" ).autocomplete("destroy").autocomplete({
				source: lastfiveSearchVal,
				minLength: 0,
				scroll: true,
				select: function(event, ui) {   
					//console.log(ui.item.value);

				}
			}).focus(function() {
				$(this).autocomplete("search", "");
			});
			$( "#deliveryLine" ).autocomplete("destroy").autocomplete({
				source: lastfiveDeliveryLinechVal,
				minLength: 0,
				scroll: true,
				select: function(event, ui) {   
					//console.log(ui.item.value);

				}
			}).focus(function() {
				$(this).autocomplete("search", "");
			});

		};
		xhr.send(formData);
		return false;
	}

	this.drawDCListTable = function(printLabelResult) {
		printLabel.dateCodeListTable.clear();
	}
	this.searchResultDOSHC = function(result) {
		if(typeof(result.deliveryNumber)!= 'undefined' && result.deliveryNumber != null){
			console.log(result.deliveryNumber);
			console.log(result.deliveryLineNumber);
			document.getElementById("delivery").value=result.deliveryNumber;
			document.getElementById("deliveryLine").value=result.deliveryLineNumber;
		}
		$("#printButtonfreightCarrier").hide();
//		document.getElementById('shcUrl').href = result.shcUrl + result.shc;
//		document.getElementById('shcUrl').innerHTML = result.shc;
		document.getElementById('shcText').innerHTML = '';
		if('00000'==result.shc){
			alert("Special Handling Code Missing on Host --- Defaulting to: 00000... Processing Will Continue!");
		}
		document.getElementById('shcnumber').innerHTML = ' '+result.shc;
		var shcText = '';
		printLabel.noLabel = result.noLabel;
		openJob = result.openJob;
		//printedLabels=result.printedLabels;
		printedLoadsVal=result.printedLoads;
		//	printLabel.selectedLabelDataId = "";
		if (result.labelNoteList) {
			for (var s = 0; s < result.labelNoteList.length; s++) {
				//alert(result.labelNoteList[s].shortDesc)
				document.getElementById('rpm.label.note').value = result.labelNoteList[s].shortDesc =='LABELS' ? 'LABEL NOTE': result.labelNoteList[s].shortDesc+" NOTE";
				if (shcText != '')
					shcText += '<br>';
				shcText += "<label style='font-weight:bold;padding-right:5px;'>"
					+ document.getElementById('rpm.label.note').value
					+ ":</label>" + result.labelNoteList[s].noteText;
			}
		} else if (result.specialHandlingTextList) {
			for (var s = 0; s < result.specialHandlingTextList.length; s++) {
				if (shcText != '')
					shcText += '<br>';
				shcText += "<label style='font-weight:bold;padding-right:5px;'>SHC:</label>"
					+ result.specialHandlingTextList[s];
			}
		}
		if (result.specialInstructions) {
			if (shcText != '')
				shcText += '<br>';
			shcText += "<label style='font-weight:bold;padding-right:5px;'>SI:</label>"
				+ result.specialInstructions;
		}
		if (shcText != '')
			document.getElementById('shcText').innerHTML = shcText;

		document.getElementById('ciiUrlSpan').innerHTML = '';
		document.getElementById('ciiUrlLabel').style.display = 'none';
		if (result.ciiList && result.ciiList.length > 0) {
//			for (var c = 0; c < result.ciiList.length; c++) {
			var link = document.createElement("a");
			link.setAttribute("href", result.shcUrl + result.ciiList[0]);
			link.setAttribute("target", "_blank");
			link.setAttribute("style", "padding-left: 5px;");
			link.innerHTML = result.ciiList[0];
			document.getElementById('ciiUrlSpan').appendChild(link);
//			}
			document.getElementById('ciiUrlLabel').display = '';
		}

		document.getElementById('shcDiv').style.display = '';
		var labelListDiv = '';
		labelData = [];
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		var flag = false;
		//QC51831- comment out check for labels
		/*if (result.labelList != null && result.labelList.length == 1) {
			flag = true;
		}*/
		// QC 41345
		if('Y'==result.defaultLabelAlrt){
			
			alert("Special Handling Code "+result.defaultLabelAlrtSHC+" has No Label(s) Associated to It. Loading Default Label(s) Instead.");
		}
		if(result.labelList != null && result.labelList.length > 0) {
			for (var l = 0; l < result.labelList.length; l++) {
				eachLabel = result.labelList[l];
				var packageTypeList = '';
				if (eachLabel.packagingTypeList
					&& (0 < eachLabel.packagingTypeList.length)) {
				eachLabel.packagingTypeList.forEach(function(eachType) {
					packageTypeList += eachType.packagingTypeName + ', ';
					packageTypeList = packageTypeList.slice(0, -2);

				});
			}
			/*labeldataValues.push({
				id: result.labelList[l].id,
				name: result.labelList[l].name,
				packagingTypeName: result.labelList[l].packagingTypeList[0].packagingTypeName,
				//quantity: quantity
			})*/  //QC47682

			/*if (flag) {

				labelData
				.push({
					name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" checked="true" class="custom-control-input radiochecked" id="'+result.labelList[l].id+'"/>' 
					+ '<label class="custom-control-label font-weight-bold" for="'+result.labelList[l].id+'">'+result.labelList[l].name+'</label></div>',
					packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
					id: result.labelList[l].id
				});
				selectedLabelDataId = result.labelList[l].id;
			}
			else{
				labelData
				.push({
					name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" class="custom-control-input radiochecked" id="'+result.labelList[l].id+'" onclick = "printLabel.getSelectedId(\''+result.labelList[l].id+'\')"/>' 
					+ '<label class="custom-control-label font-weight-bold" for="'+result.labelList[l].id+'">'+result.labelList[l].name+'</label></div>',
					packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
					id: result.labelList[l].id
				});
			}*/
			
			//QC47682
			for (var k = 0; k < result.labelList[l].packagingTypeList.length; k++) {
				if (flag) {
	
					labelData
					.push({
						name : '<label class="font-weight-bold" >'+result.labelList[l].name.substring(0, result.labelList[l].name.length-4)+'</label>',
						//packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
						packagingTypeName : '<label class="font-weight-bold" for="'+result.labelList[l].name+'--//--'+result.labelList[l].id+'--//--'+result.labelList[l].packagingTypeList[k].id+'">'+result.labelList[l].packagingTypeList[k].packagingTypeName+'</label>',
						selectCheck : '<input type="checkbox" checked="true" class="labelChecked checkboxAlignment" name="packagingTypeName" id="'+result.labelList[l].name+'--//--'+result.labelList[l].id+'--//--'+result.labelList[l].packagingTypeList[k].id+'"/>'
						//id: result.labelList[l].id
					});
					selectedLabelDataId = result.labelList[l].id;
				}
				else{
					labelData
					.push({
						name :'<label class="font-weight-bold" >'+result.labelList[l].name.substring(0, result.labelList[l].name.length-4)+'</label>',
						//packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
						packagingTypeName : '<label class="font-weight-bold" for="'+result.labelList[l].name+'--//--'+result.labelList[l].id+'--//--'+result.labelList[l].packagingTypeList[k].id+'">'+result.labelList[l].packagingTypeList[k].packagingTypeName+'</label>',
						
						//selectCheck :'<div class="custom-control custom-checkbox"><input type="checkbox" name="packagingTypeName" onclick = "printLabel.getSelectedId(\''+result.labelList[l].id+'\')" class="custom-control-input radiochecked" id="'+result.labelList[l].packagingTypeList[k].id+'"/></div>',
						selectCheck :'<input type="checkbox" class="labelChecked checkboxAlignment" name="packagingTypeName" id="'+result.labelList[l].name+'--//--'+result.labelList[l].id+'--//--'+result.labelList[l].packagingTypeList[k].id+'"/>'
						
						//id: result.labelList[l].name+'-'+result.labelList[l].id+'-'+result.labelList[l].packagingTypeList[k].id
					});
				}
			}
			//QC47682
		}
		// printLabel.drawlabelDataTable(labeldataValues);
		if (result.labelList) {
			printLabel.labelListTable.clear();
			printLabel.labelListTable.rows.add(labelData);

			printLabel.labelListTable.order([[0, 'asc'], [1, 'asc']]);
			printLabel.labelListTable.draw();

		}
		//QC44423
		$("input[type='checkBox']").change(function(){
			var len = $("input[type='checkBox']:checked").length;
			if(len == 0)
				document.getElementById("nextButton").disabled = true;
			else{
				selectedLMLabels=[];
				document.getElementById("nextButton").disabled = false;
				var deviceLMLabels=[];
				var innerLMLabels=[];
				var OuterLMLabels=[];

				$.each($('.labelChecked:checked'),function() {
					var id = $(this).attr("id");
					var splitId = id.split('--//--');
					var labelName=splitId[0];
					var labelId=splitId[1];
					var labelTypeId=splitId[2];
					var labelTypeName = $("label[for='"+id+"']").text();
					if(labelTypeId=='3'){
						deviceLMLabels.push({
							'labelId' : labelId,
							'labelName' : labelName,
							'labelTypeId' : labelTypeId,
							'labelTypeName' :labelTypeName
						});
					}else if(labelTypeId=='2'){
						OuterLMLabels.push({
							'labelId' : labelId,
							'labelName' : labelName,
							'labelTypeId' : labelTypeId,
							'labelTypeName' :labelTypeName
						});
					}
					else {
						innerLMLabels.push({
							'labelId' : labelId,
							'labelName' : labelName,
							'labelTypeId' : labelTypeId,
							'labelTypeName' :labelTypeName
						});
					}							

				});
				/*if(deviceLMLabels.length!=0)
					selectedLMLabels.push(deviceLMLabels);
				if(innerLMLabels.length!=0)
					selectedLMLabels.push(innerLMLabels);
				if(OuterLMLabels.length!=0)
					selectedLMLabels.push(OuterLMLabels);*/
				if(deviceLMLabels.length!=0)
					selectedLMLabels=selectedLMLabels.concat(deviceLMLabels);
				if(innerLMLabels.length!=0)
					selectedLMLabels=selectedLMLabels.concat(innerLMLabels);
				if(OuterLMLabels.length!=0)
					selectedLMLabels=selectedLMLabels.concat(OuterLMLabels);
				

			}

		});

		$("input[type='checkBox']").trigger('change');

		}

		if(result.freightCarrierInfo != "N")
		{
			if (result.dateCodeList) {

				printLabel.dateCodeListTable.clear();


				var printedLoads = [];
				for(var i = 0 ; i < printLabelResult.length ; i++)
				{
					//QC#47682 - Commented the below If statement
					/*if(printedLabels != null){
						for(var j = 0; j < k.length; j++ ) {

							if(printedLabels[j].caseIdentifierCd == printLabelResult[i].caseIdentifier && printedLabels[j].pieceIdentifierCd == printLabelResult[i].pieceIdentifier){
								if(selectedLabelDataId != null && printedLabels[j].labelId == selectedLabelDataId) {
									printLabelResult[i].printed = true;
								}
							}
						}
					}else if(printedLabels == null && printedLoadsVal != null){*/
					if(printedLoadsVal != null){ //QC#47682 - Added this If statement
						for(var p = 0; p < printedLoadsVal.length; p++ ) {

							if(printedLoadsVal[p].caseIdentifierCd == printLabelResult[i].caseIdentifier && printedLoadsVal[p].pieceIdentifierCd == printLabelResult[i].pieceIdentifier){
							//	if(selectedLoadDataId != null && printedLoads[p].loadId == selectedLoadDataId) {
								printLabelResult[i].printed = true;
								
								
						//		}
							}
						}
						
					}else{
						console.log("JOB LOAD IS EMPTY");
					}

				}
				printLabel.dateCodeListTable.rows.add(printLabelResult);

				printLabel.dateCodeListTable.order([ 0, "asc" ]);
				printLabel.dateCodeListTable.draw();
				$('#dateCodeListDiv').show();
		//		document.getElementById('dateCodeListDiv').style.display = '';
				$(".CompleteCancelbutton").show();
				$("#printButtonfreightCarrier").hide();
				$("#dateCodeListTable tbody tr").css('cursor', 'pointer');
				if (!result.rpmOrderFl) {
					$('#SearchLoadIdText').hide();
					$('#LoadIdSearch').hide();
					for(var z = 0 ; z < printLabelResult.length ; z++)
					{
						printLabelResult[z].dcVisible = true;
					}
					printLabel.dateCodeListTable.column(1).visible(false);
				} else {
					$('#SearchLoadIdText').show();
					$('#LoadIdSearch').show();
					printLabel.dateCodeListTable.column(1).visible(true);
				}

				// show/hide load ID column if not RPM
				//	printLabel.dateCodeListTable.column(0).visible(result.rpmOrderFl);
				if(result.noLabel == 'Y')
					{
					alert("Special Handling Code "+result.shc+" has No Label(s) Associated to It.");
					printLabel.dateCodeListTable.column(0).visible(true);
					printLabel.dateCodeListTable.column(11).visible(false);
					$('#labelFieldDiv').hide();
					}
				else{
					printLabel.dateCodeListTable.column(0).visible(false);
					printLabel.dateCodeListTable.column(11).visible(true);
					document.getElementById('labelFieldDiv').style.display = '';
				}
				printLabel.dateCodeListTable.clear();
				printLabel.dateCodeListTable.rows.add(printLabelResult);
				printLabel.dateCodeListTable.order([ 0, "asc" ]);
				printLabel.dateCodeListTable.draw();
			}
		}
		else{
			$("#printButtonfreightCarrier").show();
			$(".CompleteCancelbutton").show();
			document.getElementById('labelFieldDiv').style.display = '';
		}
		if (result.labelFieldsByLabel) {
			printLabel.labelFieldsByLabel = result.labelFieldsByLabel;
		}

		
		$("#printForm").removeClass('was-validated');
		//printLabel.ShowHideCompleteCancel();
	}

	this.getSelectedId = function(id) {
		var printedLoads = [];
		var printedLabels1 = [];
		var formData = new FormData();
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value
			.trim();
			if (delivery != '' || deliveryLine != '') {
				formData.append('delivery', delivery);
				formData.append('deliveryLine', deliveryLine);
			} 

		}
		$('#processingModal').modal('show');
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/getLatestLabel', true);
		xhr.onload = function() {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			if(result.printedLabels) {
				for (i=0; i<result.printedLabels.length; i++) {
					var eachRowRslt = result.printedLabels[i];
					printedLabels1.push(eachRowRslt);

				}

			}
			selectedLabelDataId = id;
			for(var i = 0 ; i < printLabelResult.length ; i++)
			{
				if(printedLabels1.length != null){
					for(var j = 0; j < printedLabels1.length; j++ ) {
						if(printedLabels1[j].caseIdentifierCd == printLabelResult[i].caseIdentifier && printedLabels1[j].pieceIdentifierCd == printLabelResult[i].pieceIdentifier) {
							if(selectedLabelDataId != null && printedLabels1[j].labelId == selectedLabelDataId) {
								printedLoads.push(i);
							}

						}
					}
				}else {
					printLabelResult[i].printed = false;
				}
			}
			for(var index = 0; index < printLabelResult.length; index++){
				if(printedLoads.indexOf(index) != -1){
					printLabelResult[index].printed = true;
				} else {
					printLabelResult[index].printed = false;
				}
			}
			printLabel.dateCodeListTable.clear();
			printLabel.dateCodeListTable.rows.add(printLabelResult);
			printLabel.dateCodeListTable.order([ 0, "asc" ]);
			printLabel.dateCodeListTable.draw();
		};
		xhr.send(formData);
		return false;

	}	
	this.SearchLoadId = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		var input, filter, table, tr, td, i, txtValue;
		input = document.getElementById('SearchLoadIdText');
		filter = input.value.toUpperCase();
		table = document.getElementById('dateCodeListTable');
		tr = table.getElementsByTagName("tr");
		for (i = 0; i < tr.length; i++) {
			td = tr[i].getElementsByTagName("td")[0];
			if (td) {
				txtValue = td.textContent || td.innerText;
				if (txtValue.toUpperCase().indexOf(filter) > -1) {
					tr[i].style.display = "";
				} else {
					tr[i].style.display = "none";
				}
			}
		}
	}
	this.searchResultRECWY = function(result) {
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		$('#DOSHCDiv').hide();
		$('#LMDiv').hide(); //QC#44423
		$('#labelFieldDiv').hide();
		$('#labelPrintDiv').hide();
		$('#inbndLabel').show();
		//QC#49325 start
		$('#StaticWHSLabel').hide();
		//QC#49325 end
		$('#waybilldiv').show();
		printLabel.ShowHideCompleteCancel();
		//	printLabel.labelList = result.labelList;
		printLabel.labelListWaybill = '';
		// loop over the labels and added them to the screen
		for (var l = 0; l < result.labelList.length; l++) {
			if (result.labelList.length < 2) {
				printLabel.labelListWaybill +=  result.labelList[l].id;
			}
		}


		//document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}
	this.searchResultINBND = function(result) {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';

		//document.getElementById('dateCodeListDiv').style.display = 'none';
		var labelListDiv = '';
		printLabel.labelList = result.labelList;
		printLabel.labelListInbnd = '';
		// loop over the labels and added them to the screen
		for (var l = 0; l < result.labelList.length; l++) {
			if(result.labelList.length < 2) {
				// if (l > 0) labelListDiv += "<br>";
				printLabel.labelListInbnd += result.labelList[l].id;
			}
		}

		$('#inbndLabel').show();
		//QC#49325 start
		$('#StaticWHSLabel').show();
		//QC#49325 end
		$('#waybilldiv').hide();
		$("#printForm").removeClass('was-validated');
	}
	this.loadCooAutocomplete = function() {
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/getCooList', true);
		xhr.onload = function() {
			var result = JSON.parse(xhr.response);
			printLabel.cooList = result.cooList;
			printLabel.dcCooAuto = $("#dcCooAuto").autocomplete({
				source : printLabel.cooList,
				change : function(event, ui) {
					if (!ui.item) {
						$(this).val('');
					}
				}
			});
		};
		xhr.send();
		return false;
	}

	this.fillJobLoad = function(dataset) {
		$.ajax({
			url: '/label/saveJobLoad',
			type: 'POST',
			data: JSON.stringify(dataset),
			contentType: 'application/json',
			dataType: 'json',
			async: false,
			success: function(result) {
				openJob = result.openJob;
			}
		});
	}

	this.completePrint = function() {
		document.getElementById('scrollableArea').style.display = 'none'; //QC53722
		$('#processingModal').modal('show');
		var formData = new FormData();
		var delivery = document.getElementById('delivery').value.trim();
		var deliveryLine = document.getElementById('deliveryLine').value
		.trim();
			var searchLabelTypeCode = document
			.getElementById('searchLabelTypeCode').options[document
				.getElementById('searchLabelTypeCode').selectedIndex].value;
		var chkvalText = '';
		if (delivery == '' || deliveryLine == '') {
			valid = false;
		} else {
			if(printLabel.noLabel == 'Y')
				{
				var loadFieldList = [];
				var loadList = [];
				var jobLoadList = [];
				var idx = 0;
				var chkval = '';
				$.each(
						$('.chckbody:checked'),
						function() {
							chkval = $(this)
									.val();
							var eachitem = printLabelResult
									.filter(function(eachrow) {
										return (chkval == eachrow.uid);
									});
						
							if(eachitem[0].loadId == undefined || eachitem[0].loadId == null ) {
								eachitem[0].loadId = '';
							}
							loadList.push(eachitem[0].loadId);
							jobLoadList.push({
									loadId : eachitem[0].loadId
							});
							console.log(printLabelResult,"YEHHHHHHHHHH");
							loadFieldList
									.push({
										loadId : loadList,
										pieceIdentifierCd : eachitem[0].pieceIdentifier,
										shipLineIdCd : eachitem[0].shipLineId,
										caseIdentifierCd : eachitem[0].caseIdentifier
									});
						});
				
				printLabel.fillJobLoad(loadFieldList);
				formData.append('jobLoadListJSON', JSON.stringify(jobLoadList));
				if(chkval == ''){
					alert("You must select a UCL Load# before you can Complete the job");
					$('#processingModal').modal('hide');
					valid = false;
				}
				else{
					formData.append('deliveryNo', delivery);
					formData.append('deliveryLineNo', deliveryLine);
					formData.append('searchLabelTypeCode',searchLabelTypeCode);
					formData.append('noLabel',printLabel.noLabel);
					var xhr = new XMLHttpRequest();
					xhr.open('POST', '/label/completePrint', true);
					xhr.onload = function () {
						$('#processingModal').modal('hide');
						var result = JSON.parse(xhr.response);
					}

					xhr.send(formData);
					document.getElementById('printSuccessMessageDiv').style.display = 'none';
					document.getElementById('printErrorMessageDiv').style.display = 'none';
					//$('#printSuccessMessageDiv').hide();
					printLabel.clearAll();
					return false;
				}
				}
			else{
			formData.append('deliveryNo', delivery);
			formData.append('deliveryLineNo', deliveryLine);
			formData.append('noLabel',printLabel.noLabel);
			formData.append('searchLabelTypeCode',searchLabelTypeCode);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/label/completePrint', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
			}

			xhr.send(formData);
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
			document.getElementById('printErrorMessageDiv').style.display = 'none';
			//$('#printSuccessMessageDiv').hide();
			$('#LBSearchButton').show();
			$('#LBClearButton').show();
			$('#loadNumberLM').prop("readonly", false);
			$('#searchLabelTypeCode').attr("disabled", false);
			printLabel.clearAll();
			return false;
			}
		}
	//	return false;		
	}
	//QC56428 added new method for labeling machine
	this.printLM = function(val) {
		var cnt = 0;
		var formData = new FormData();
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		 if(val=='true'){
		        var fields=document.getElementById("lbDiv").querySelectorAll("[required]");
				for (var i = 0; i < fields.length; i++) {
					var e = fields[i];
					if(e.value.length==0)
					{
						alert("Please fill the mandatory fields");
						document.getElementById(e.id).focus();
						return false;
					}
				}
		        }
		//QC#44423 start
        if(aoiConnection != '1'){ //QC#44423
               printLabel.getAoiIpAndPort();
          }
               if($('#calcTotal').val() != $("#loadOty").val()){
                     if(confirm("Calculated Quantity does not match the Total Quantity. Do you want to print the labels anyway?")){
                     }else{
                            cnt++;
                     }
               }                                 
        //QC#44423 end
               $("#printButton").attr("disabled","disabled");	
   			document.getElementById('errorMessageDiv').style.display = 'none';
   			document.getElementById('successMessageDiv').style.display = 'none';
   			document.getElementById('printErrorMessageDiv').style.display = 'none';
   			document.getElementById('printSuccessMessageDiv').style.display = 'none';
   			document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
   			formData.append('searchLabelTypeCode', searchLabelTypeCode);
   			//QC#44423 start
   			if (searchLabelTypeCode == 'LBLMH' ) {
   				// No additional data is required
   				var loadNumberLM=document.getElementById('loadNumberLM').value.trim();
   				formData.append('loadNumber',loadNumberLM);
   			}//QC#44423 end
   			else {
   				document.getElementById('printErrorMessage').innerHTML = 'Print is not ready yet for label type ' + searchLabelTypeCode;
   				document.getElementById('printErrorMessageDiv').style.display = '';
   				return;
   			}
   			$(".loadQuantities").each(function(){
				var number=$(this).parent().parent().find(".numberLabel").val();

				if(number==''){
					number=0;
				}
				if(totalLabelCnt==0){
					totalLabelCnt=parseInt(number,10);
				}else{
					totalLabelCnt+= parseInt(number,10);
				}
			})
		if(cnt ==0){
			var labelName = checkedLabels[nextPrintLM].labelName.substring(0,(checkedLabels[nextPrintLM].labelName).length-4);
			var labelTypeName = checkedLabels[nextPrintLM].labelTypeName;
			var labelPrinter = '';
			if(useDefaultPrinterFl === 'N'){
				labelPrinter = printerList[labelTypeName];
			  }else{
				  labelPrinter = document.getElementById('labelPrinter').value.trim();
			  }
			formData.append('printer', labelPrinter);
			var totalLabelCnt=0;
			//QC#44423 start
			var elements = document.querySelectorAll('.user-input');
			Array.prototype.forEach.call(elements, function(el, i) {
				//QC#44423 start
				if(searchLabelTypeCode == 'LBLMH'){
					if(el.id== labelName+'_'+labelTypeName+'_'+'CUSTOMER_PART_NUMBER' && el.value!='')
						CUSTOMER_PART_NUMBER=el.value;
					if(el.id== labelName+'_'+labelTypeName+'_'+'DATE_CODE1' && el.value!='')
						DATE_CODE1=el.value;
					if(el.id== labelName+'_'+labelTypeName+'_'+'LOT_CODE1' && el.value!='')
						LOT_CODE1=el.value;
					if(el.id== labelName+'_'+labelTypeName+'_'+'MFG_PART_NUMBER' && el.value!='')
						mfgPartNum=el.value;
					if(el.id== labelName + '_'+labelTypeName+'_'+'MFG_CODE' && el.value!='')
						mfgCode =el.value;
					if(el.id== labelName+'_'+labelTypeName+'_'+'QTY_PER_PACKAGE' && el.value!='')
						QTY_PER_PACKAGE=el.value;
				}

			});

			general.setCookie('labelPrinter', labelPrinter, 365);
			general.setCookie('labelTypeCode', searchLabelTypeCode, 365);
			if(aoiConnection == '1'){ //QC#44423
				//printLabel.getAoiIpAndPort();
				formData.append('labelName', labelName);
				formData.append('shcnumber', document.getElementById('shcnumber').innerHTML.trim());
				formData.append('DOQty',totalLoadQuantityLM);
				formData.append('labelType', labelTypeName);
				formData.append('mfgPartNum',mfgPartNum);
				formData.append('dateCode1',DATE_CODE1);
				formData.append('lotCode1',LOT_CODE1);
				formData.append('customerPartNo',CUSTOMER_PART_NUMBER);
				formData.append('qtyPerPackage',$("#loadOty").val());
				formData.append('mfgCode',mfgCode);
				
				var xhr = new XMLHttpRequest();
				xhr.open('POST', '/label/printLM', true);
				xhr.onload = function() {
					$('#processingModal').modal('hide');

					var result = JSON.parse(xhr.response);
					mfgPartNum=''; 
					 DATE_CODE1=''; 
					 LOT_CODE1=''; 
					 CUSTOMER_PART_NUMBER=''; 
					 mfgCode='';
					 QTY_PER_PACKAGE=0;
					
					 aoiConnection=0;
					if (result.errorMessages) {
						var errorMessage = '';
						for (var i = 0; i < result.errorMessages.length; i++) {
							errorMessage += result.errorMessages[i] + "<br/>";
						}
						document.getElementById('printErrorMessage').innerHTML = errorMessage;
						document.getElementById('printErrorMessageDiv').style.display = '';
					} else {
						printLabel.sendName();
						var successMessage = '';
						successMessage="Sent Load No to AOI successfully";	
						printLabel.dataset[0].labelPrintAuditList = printLabel.printLoadList; //QC60432
						printLabel.dataset[0].totalLabelCnt=totalLabelCnt; //QC60432
						printLabel.fillJobLoad(printLabel.dataset); //QC60432
						nextPrintLM += 1;
						if(nextPrintLM < checkedLabels.length){
							printLabel.printLM('true');
						}else{
							nextPrintLM = 0;
							if(printLabel.approvedPart.approvedPartCd == 'O'){
								var approvedPartId = printLabel.approvedPart.approvedPartId; //QC53722
								printLabel.updateApprovalStatus(approvedPartId, 'R', 'N');
							}
						}
					}
				};
				$('#processingModal').modal('show');
				xhr.send(formData);
				
			}
				else if(searchLabelTypeCode == 'LBLMH' && aoiConnection == '0') {
					document.getElementById('printSuccessMessage').innerHTML = 'Trying to Connect with AOI Machine';
					document.getElementById('printSuccessMessageDiv').style.display = '';
					aoiConnection=0;
				}
				else if(searchLabelTypeCode == 'LBLMH' && aoiConnection == '2'){
					document.getElementById('printErrorMessage').innerHTML = 'Problem in connecting with AOI Machine';
					document.getElementById('printErrorMessageDiv').style.display = '';
					aoiConnection=0;
				}
			
			$("#printButton").removeAttr("disabled");

			//printLabel.search;
			return false;

		$("#printButton").removeAttr("disabled");
	}
		$('#labelPrintDiv').hide();
		$('#labelFieldDiv').show();
		$("#delivery").prop("readonly", false);
		$("#deliveryLine").prop("readonly", false);
		$("#labelPrinter").prop("readonly", false);
		//	$("#searchLabelTypeCode").prop("readonly", false);
		$('#searchLabelTypeCode').attr("disabled", false); 
		$('#DOSHCSearchButton').show();
		$('#DOSHCClearButton').show();
		$('.chckbody').prop("checked", false);
		if(printLabel.metaData != null) {
		printLabel.printedValue(printLabel.metaData[0].uid);

		$("#printButtonfreightCarrier").hide();

		
		$('#dateCodeListDiv,.CompleteCancelbutton').show();
		printLabel.dateCodeListTable.clear();
		printLabel.dateCodeListTable.rows.add(printLabelResult);
		printLabel.dateCodeListTable.draw();
		}
		else{
			$('#dateCodeListDiv').hide();
			$("#printButtonfreightCarrier").prop('disabled', false);
			$(".CompleteCancelbutton").show();
		}

		printLabel.printLoadList = [];
		checkedLabelsCount = 0; 
		checkedLabels = []; 
		changedLabelFieldList = [];
		isPrintPageCalled = 'N';		
	}
	
	//QC#49333 - Deleted the Auto Calc Part from the print label page and Added new functionality on Print label page
	this.print = function(val) {
		var cnt = 0;
		//QC56428
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		if(searchLabelTypeCode == 'LBLMH'){
			printLabel.printLM('true');
			return;
		}
		var formData = new FormData();
		if(printLabel.serialNumberFlag === "Y"){
			var xmlQty = document.getElementById('labelQuantity').value;
			var identicalCopies = document.getElementById('identicalCopies').value;
			var quantity = document.getElementById('quantity').value;
	  
			if(val=='true'){
				//QC53871 removing print limit
				/*if(xmlQty == "" || xmlQty > 100 || xmlQty <= 0){
					alert("Number Of Items Needing a Label(S) cannot be more that 100 Or Labels should not be Zero (0) Or Blank Or Negetive");
					return false;
				}*/
				/*if(identicalCopies == "" || identicalCopies > 100 || identicalCopies <= 0){
					alert("Number Of Duplicate Label(S) cannot be more that 100 Or Labels should not be Zero (0) Or Blank Or Negetive");		   
					return false;
				}*/
				if(quantity == "" || quantity < 0){
					alert("Quantity to Appear on Each Label should not Blank Or Negetive");
					return false;
				}
				//QC49333 end
			}
			//QC49333 start
			formData.append('xmlQty', xmlQty);
			formData.append('identicalCopies', identicalCopies);
			formData.append('quantity', quantity);
			formData.append('serialNumberFlag', printLabel.serialNumberFlag);
			//QC49333 end
			
		}else{

			var searchLabelTypeCode = document
			.getElementById('searchLabelTypeCode').options[document
				.getElementById('searchLabelTypeCode').selectedIndex].value;
			
			if(val=='true'){
				var fields=document.getElementById("lbDiv").querySelectorAll("[required]");
				for (var i = 0; i < fields.length; i++) {
					var e = fields[i];
					if(e.value.length==0)
					{
						alert("Please fill the mandatory fields");
						document.getElementById(e.id).focus();
						return false;
					}
				}
				//QC 42725 Start
				var returnFlag=true;
				var zeroLabelFlag = true;
				var numberLabelObj = $(".numberLabel"); 
				$(".loadQuantities").each(function(){
					numberLabelObj=$(this).parent().parent().find(".numberLabel");
					var packageCountPerLabel=numberLabelObj.val();
					if(packageCountPerLabel==''){
						packageCountPerLabel=0;
					}
					if(packageCountPerLabel > 100){
						returnFlag= false;
						return false;
						
					}
					if(packageCountPerLabel <= 0){
						zeroLabelFlag= false;
					}
				});
				//QC53871 comment out label print limit.
				/*if(!returnFlag){
					alert("Number Of Label(S) cannot be more that 100");
					numberLabelObj.focus();
					return false;
				}*/
				//QC 42725 End
				
				if(!zeroLabelFlag){
					alert("Label(s) cannot be print as the # Of Labels should not be Zero (0) Or Blank Or Negetive");
					numberLabelObj.focus();
					return false;
				}
					
			}else{
				/*if($('#totalPackages').val()>100){
					alert("Total Packages cannot be more that 100");
					document.getElementById("totalPackages").focus();
					return false;
				}else*/ if($('#totalPackages').val() <= 0 || $('#totalPackages').val() == ''){
					alert("Label(s) cannot be print as Total Packages should not be Zero (0) Or Blank Or Negetive");
					document.getElementById("totalPackages").focus();
					return false;
				}
			}
			
			if (searchLabelTypeCode == 'DOSHC') {
				if($('#calcTotal').val() != $("#loadOty").val()){
					if(confirm("Calculated Quantity does not match the Total Quantity. Do you want to print the labels anyway?")){
					}else{
						cnt++;
					}
				}
			}
		}
		//QC#44423 start
        if (searchLabelTypeCode == 'LBLMH') {
               if(aoiConnection != '1'){ //QC#44423
                     printLabel.getAoiIpAndPort();
               }
               if($('#calcTotal').val() != $("#loadOty").val()){
                     if(confirm("Calculated Quantity does not match the Total Quantity. Do you want to print the labels anyway?")){
                     }else{
                            cnt++;
                     }
               }                                 
        }
        //QC#44423 end
		if(cnt ==0){
			$("#printButton").attr("disabled","disabled");	
			document.getElementById('errorMessageDiv').style.display = 'none';
			document.getElementById('successMessageDiv').style.display = 'none';
			// document.getElementById('dcErrorMessageDiv').style.display = 'none';
			document.getElementById('printErrorMessageDiv').style.display = 'none';
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
			document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
			//document.getElementById("nextButton").disabled = true; //QC#44423 

//			var searchLabelTypeCode = document
//			.getElementById('searchLabelTypeCode').options[document
//				.getElementById('searchLabelTypeCode').selectedIndex].value;
			var labelIdList = [];
			formData.append('searchLabelTypeCode', searchLabelTypeCode);
			if (searchLabelTypeCode == 'DOSHC') {
				formData.append('delivery',document.getElementById('delivery').value.trim());
				formData.append('deliveryLine', document.getElementById('deliveryLine').value.trim());
			} else if (searchLabelTypeCode == 'RECWY') {
				// No additional data is required
			} else if (searchLabelTypeCode == 'INBND') {
				// No additional data is required
			}
			//QC#44423 start
			else if (searchLabelTypeCode == 'LBLMH' ) {
				// No additional data is required
				var loadNumberLM=document.getElementById('loadNumberLM').value
				.trim();
				
				formData.append('loadNumber',loadNumberLM);
			}//QC#44423 end
			else {
				document.getElementById('printErrorMessage').innerHTML = 'Print is not ready yet for label type ' + searchLabelTypeCode;
				document.getElementById('printErrorMessageDiv').style.display = '';
				return;
			}

			var dcPackageList = [];
			var userInputList = [];
			var multiLabelRowQty = [],
			multiNoLabel = [];
			var pckgQtyList = [];
			if (searchLabelTypeCode == 'LBLMH') {
				for (var a=0;a<labelFieldForIDs.length;a++)
					{
					var packWtID = (labelFieldForIDs[a].filter(obj => obj.hasOwnProperty('PACKAGE_WEIGHT')).map(obj => obj['PACKAGE_WEIGHT']))[0] ;
					var curPackNumberID = (labelFieldForIDs[a].filter(obj => obj.hasOwnProperty('PACKAGE_NUMBER')).map(obj => obj['PACKAGE_NUMBER']))[0];
					var qtyPerPackID = (labelFieldForIDs[a].filter(obj => obj.hasOwnProperty('QTY_PER_PACKAGE')).map(obj => obj['QTY_PER_PACKAGE']))[0];
			
					pckgQtyList 
					.push({
						"packageNumber" : $('#'+qtyPerPackID).length==0 ? 0 : $('#'+qtyPerPackID).val(),
						"packageQuantity" : $('#'+curPackNumberID).length==0 ? 0 :$('#'+curPackNumberID).val(),
						"packageWeight": $('#'+packWtID).length==0 ? 0 : $('#'+packWtID).val()
					});
					}
			} else {			
				var packWt=$("#PACKAGE_WEIGHT").length==0 ? 0 : $("#PACKAGE_WEIGHT").val();
				var curPackNumber=$("#PACKAGE_NUMBER").length==0 ? 0 :$("#PACKAGE_NUMBER").val();
				var qtyPerPack=	  $("#QTY_PER_PACKAGE").length==0 ? 0 : $("#QTY_PER_PACKAGE").val();
			}
			
			if (searchLabelTypeCode == 'DOSHC') {
				if(printLabel.metaData != null) {
				dcPackageList
				.push({
					"packageNumber" : 1,
					"dateCode" : printLabel.metaData[0].DateCode,
					"dateCodeYYYYMMDD" : printLabel.metaData[0].DateCodeYYYYMMDD,  //QC49345
					//QC#52295 Added CaseIdentifier and PieceIdentifier
					"caseIdentifier" : printLabel.metaData[0].caseIdentifier,
					"pieceIdentifier" : printLabel.metaData[0].pieceIdentifier,
					"lotCode" : printLabel.metaData[0].LotCode,
					"coo" : printLabel.metaData[0].COO,
					"quantity" : printLabel.labelDetailsPerPackageGrp.printLabelByLoad[0].printLabelByLoadHeader['loadQty'],
					"loadId": printLabel.metaData[0].LoadId
				});
				}
				pckgQtyList
				.push({
					"packageNumber" : qtyPerPack,
					"packageQuantity" : curPackNumber,
					"packageWeight": packWt
				});
			}
			//QC#44423 start
			else if (searchLabelTypeCode == 'LBLMH') {
				if(printLabel.metaData != null) {
					dcPackageList
					.push({
						"packageNumber" : 1,
						"dateCode" : printLabel.metaData[0].DateCode,
						"dateCodeYYYYMMDD" : printLabel.metaData[0].DateCodeYYYYMMDD,  //QC49345
						//QC#52295 Added CaseIdentifier and PieceIdentifier
						"caseIdentifier" : printLabel.metaData[0].caseIdentifier,
						"pieceIdentifier" : printLabel.metaData[0].pieceIdentifier,
						"lotCode" : printLabel.metaData[0].LotCode,
						"coo" : printLabel.metaData[0].COO,
						"quantity" : printLabel.labelDetailsPerPackageGrp.printLabelByLoad[0].printLabelByLoadHeader['loadQty'],
						"loadId": printLabel.metaData[0].LoadId
					});
					}
					
			}//QC#44423 end
			formData.append('printer',
					document.getElementById('labelPrinter').value.trim());

			// may need changes based on discussion
			/*formData.append('labelsPerPackage', nooflabeltoprintperpackage);*/
			var totalLabelCnt=0;
			$(".loadQuantities").each(function(){
				multiLabelRowQty.push($(this).val());
				multiNoLabel.push($(this).parent().parent().find(".numberLabel").val());
				var number=$(this).parent().parent().find(".numberLabel").val();

				if(number==''){
					number=0;
				}
				if(totalLabelCnt==0){
					totalLabelCnt=parseInt(number,10);
				}else{
					totalLabelCnt+= parseInt(number,10);
				}
			})
			//alert(totalLabelCnt);
			formData.append('multiLabelRowQty', multiLabelRowQty);
			formData.append('multiNoLabel', multiNoLabel);
			formData.append('packageWeight', packWt);
			formData.append('currentPackageNumber', curPackNumber);
			formData.append('quantityPerPackage', qtyPerPack);
			formData.append('dcPackageListJSON', JSON.stringify(dcPackageList));
			formData.append('packageQuantityListJSON', JSON.stringify(pckgQtyList));
			
			/*var labelName = $('#labelname').value;
		var eachitem = labeldataValues.filter(function(eachrow) {
			return (labelName == eachrow.name);
		});*/
			var noToPrint = $('#totalPackages').val();
			
			var nooflabeltoprintperpackageVal = $("#nooflabeltoprintperpackage").val();
			var waybill = $('#wayBill').val();
			if (searchLabelTypeCode == 'DOSHC') {
				formData.append('labelPckgTypeId', checkedLabels[checkedLabelsCount].labelTypeId); //QC#47682
				formData.append('labelsPerPackage', nooflabeltoprintperpackageVal);
				formData.append('totalPackages', 1);
				labelIdList.push(printLabel.selectedLabelId);
			}
			//QC#44423 start
			else if (searchLabelTypeCode == 'LBLMH') {
				formData.append('labelPckgTypeId', checkedLabels[checkedLabelsCount].labelTypeId); //QC#47682
				formData.append('labelsPerPackage', nooflabeltoprintperpackageVal);
				formData.append('totalPackages', 1);
				labelIdList.push(printLabel.selectedLabelId);
			} 
			//QC#44423 end
			else if (searchLabelTypeCode == 'RECWY') {
				formData.append('waybill', waybill);
				formData.append('labelsPerPackage', 1);
				formData.append('totalPackages', noToPrint);
				labelIdList.push(printLabel.labelListWaybill);

			}
			// No additional data is required
			else if (searchLabelTypeCode == 'INBND') {
				formData.append('labelsPerPackage', 1);
				formData.append('totalPackages', noToPrint);
				//QC#49325 start
				var staticLabelSelected = document.getElementById('staticLabelWHS').options[document.getElementById('staticLabelWHS').selectedIndex].id;				
				if(staticLabelSelected==""){
					alert("Please select a Label");
					document.getElementById("staticLabelWHS").focus();
					return false;
				}
				printLabel.labelListInbnd= staticLabelSelected;
				//QC#49325 end
				labelIdList.push(printLabel.labelListInbnd);				 					 
			}
			else{
				console.log("No Labels");
			}
			//labelIdList.push(printLabel.selectedLabelId);
			formData.append('labelIdListJSON', JSON.stringify(labelIdList));
			var elements = document.querySelectorAll('.user-input');
			Array.prototype.forEach.call(elements, function(el, i) {
				//QC#44423 start
				if(searchLabelTypeCode == 'LBLMH'){
					/*if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm == "MFG Part Number")
				 		mfgPartNum=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "DATE_CODE1")
				 		DATE_CODE1=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "LOT_CODE1")
				 		LOT_CODE1=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "CUSTOMER_PART_NUMBER")
				 		CUSTOMER_PART_NUMBER=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "QTY_PER_PACKAGE" && printLabel.labelFieldsForSelectedLabel[k].userInputStartValue!=null)
				 		QTY_PER_PACKAGE=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				 	if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm == "MFG_CODE")
				 		mfgCode=printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;*/
					if(el.id=='CUSTOMER_PART_NUMBER' && el.value!='')
						CUSTOMER_PART_NUMBER=el.value;
					if(el.id=='DATE_CODE1' && el.value!='')
						DATE_CODE1=el.value;
					if(el.id=='LOT_CODE1' && el.value!='')
						LOT_CODE1=el.value;
					if(el.id=='MFG_PART_NUMBER' && el.value!='')
						mfgPartNum=el.value;
					if(el.id=='MFG_CODE' && el.value!='')
						mfgCode =el.value;
					if(el.id=='QTY_PER_PACKAGE' && el.value!='')
						QTY_PER_PACKAGE=el.value;
				}
				//QC#44423 end

				userInputList.push({
					"name" : el.id,
					"value" : el.value
				});

			});
			formData.append('userInputListJSON', JSON.stringify(userInputList));

			general.setCookie('labelPrinter', document
					.getElementById('labelPrinter').value.trim(), 365);
			general.setCookie('labelTypeCode', searchLabelTypeCode, 365);
			if(searchLabelTypeCode == 'LBLMH' && aoiConnection == '1'){ //QC#44423
				//printLabel.getAoiIpAndPort();
				formData.append('labelName', document.getElementById('labelname').value.trim());
				formData.append('shcnumber', document.getElementById('shcnumber').innerHTML.trim());
				formData.append('DOQty',totalLoadQuantityLM);
				formData.append('labelType', document.getElementById('printLabelPckgType').value.trim());
				formData.append('mfgPartNum',mfgPartNum);
				formData.append('dateCode1',DATE_CODE1);
				formData.append('lotCode1',LOT_CODE1);
				formData.append('customerPartNo',CUSTOMER_PART_NUMBER);
				formData.append('qtyPerPackage',$("#loadOty").val());
				formData.append('mfgCode',mfgCode);
				
				var xhr = new XMLHttpRequest();
				xhr.open('POST', '/label/printLM', true);
				xhr.onload = function() {
					$('#processingModal').modal('hide');

					var result = JSON.parse(xhr.response);
					mfgPartNum=''; 
					 DATE_CODE1=''; 
					 LOT_CODE1=''; 
					 CUSTOMER_PART_NUMBER=''; 
					 mfgCode='';
					 QTY_PER_PACKAGE=0;
					
					 aoiConnection=0;
					if (result.errorMessages) {
						var errorMessage = '';
						for (var i = 0; i < result.errorMessages.length; i++) {
							errorMessage += result.errorMessages[i] + "<br/>";
						}
						document.getElementById('printErrorMessage').innerHTML = errorMessage;
						document.getElementById('printErrorMessageDiv').style.display = '';
					} else {
						printLabel.sendName();
						var successMessage = '';
						/*for (var i = 0; i < result.successMessages.length; i++) {
							successMessage += result.successMessages[i] + "<br/>";
						}*/
						successMessage="Sent Load No to AOI successfully";
						/*document.getElementById('printSuccessMessage').innerHTML = successMessage;
						document.getElementById('printSuccessMessageDiv').style.display = '';*/
						checkedLabelsCount += 1;
												
					    if((checkedLabelsCount < checkedLabels.length) && confirm("Do you want to continue printing the next selected labels ?")){
							if(isPrintPageCalled == 'Y')
								printLabel.printPage(1);
							else
								printLabel.printfreightData();
							document.getElementById('printSuccessMessage').innerHTML = successMessage;
							document.getElementById('printSuccessMessageDiv').style.display = '';
							//printLabel.print('true');
						}
						//
						else{
							$('#labelPrintDiv').hide();
							$('#labelFieldDiv').show();
							$("#delivery").prop("readonly", false);
							$("#deliveryLine").prop("readonly", false);
							$("#labelPrinter").prop("readonly", false);
							//	$("#searchLabelTypeCode").prop("readonly", false);
							$('#searchLabelTypeCode').attr("disabled", false); 
							$('#DOSHCSearchButton').show();
							$('#DOSHCClearButton').show();
							$('.chckbody').prop("checked", false);
							if(printLabel.metaData != null) {
							printLabel.printedValue(printLabel.metaData[0].uid);
							printLabel.dataset[0].labelPrintAuditList = printLabel.printLoadList;
							$("#printButtonfreightCarrier").hide();
							printLabel.dataset[0].totalLabelCnt=totalLabelCnt;
							
							$('#dateCodeListDiv,.CompleteCancelbutton').show();
							printLabel.dateCodeListTable.clear();
							printLabel.dateCodeListTable.rows.add(printLabelResult);
							printLabel.dateCodeListTable.draw();
							}
							else{
								$('#dateCodeListDiv').hide();
								$("#printButtonfreightCarrier").prop('disabled', false);
								$(".CompleteCancelbutton").show();
							}
							printLabel.fillJobLoad(printLabel.dataset);
							printLabel.printLoadList = [];
						//	printLabel.ShowHideCompleteCancel();
							//QC#47682
							checkedLabelsCount = 0; 
							checkedLabels = []; 
							changedLabelFieldList = [];
							isPrintPageCalled = 'N';
							//
						
						}	
						
					}
				};
				$('#processingModal').modal('show');
				xhr.send(formData);
				
			}
				else if(searchLabelTypeCode == 'LBLMH' && aoiConnection == '0') {
					document.getElementById('printSuccessMessage').innerHTML = 'Trying to Connect with AOI Machine';
					document.getElementById('printSuccessMessageDiv').style.display = '';
					aoiConnection=0;
				}
				else if(searchLabelTypeCode == 'LBLMH' && aoiConnection == '2'){
					document.getElementById('printErrorMessage').innerHTML = 'Problem in connecting with AOI Machine';
					document.getElementById('printErrorMessageDiv').style.display = '';
					aoiConnection=0;
				}
		
			else{
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/label/print', true);
			xhr.onload = function() {
				$('#processingModal').modal('hide');

				var result = JSON.parse(xhr.response);

				if (result.errorMessages) {
					var errorMessage = '';
					for (var i = 0; i < result.errorMessages.length; i++) {
						errorMessage += result.errorMessages[i] + "<br/>";
					}
					document.getElementById('printErrorMessage').innerHTML = errorMessage;
					document.getElementById('printErrorMessageDiv').style.display = '';
				} else {
					var successMessage = '';
					for (var i = 0; i < result.successMessages.length; i++) {
						successMessage = result.successMessages[i] + "<br/>";
					}
					document.getElementById('printSuccessMessage').innerHTML = successMessage;
					document.getElementById('printSuccessMessageDiv').style.display = '';

					var searchLabelTypeCode = document
					.getElementById('searchLabelTypeCode').options[document
						.getElementById('searchLabelTypeCode').selectedIndex].value;

					if (searchLabelTypeCode == 'RECWY' || searchLabelTypeCode == 'INBND') {
						document.getElementById('totalPackages').value = 1;
						$('#labelFieldDiv').hide();
						printLabel.ShowHideCompleteCancel();
						// clear input fields
						var elements = document.querySelectorAll('.user-input');
						Array.prototype.forEach.call(elements, function(el, i) {
							el.value = '';
						});
					}
					else{
						//QC#47682
						checkedLabelsCount += 1;
						if((checkedLabelsCount < checkedLabels.length) && confirm("Do you want to continue printing the next selected labels ?")){
							if(isPrintPageCalled == 'Y'){
								printLabel.printPage(globalUId);
							}else{
								printLabel.printfreightData();
							}	
							document.getElementById('printSuccessMessage').innerHTML = successMessage;
							document.getElementById('printSuccessMessageDiv').style.display = '';
							//printLabel.print('true');
						}
						//
						else{
							$('#labelPrintDiv').hide();
							$('#labelFieldDiv').show();
							$("#delivery").prop("readonly", false);
							$("#deliveryLine").prop("readonly", false);
							$("#labelPrinter").prop("readonly", false);
							//	$("#searchLabelTypeCode").prop("readonly", false);
							$('#searchLabelTypeCode').attr("disabled", false); 
							$('#DOSHCSearchButton').show();
							$('#DOSHCClearButton').show();
							$('.chckbody').prop("checked", false);
							if(printLabel.metaData != null) {
							printLabel.printedValue(printLabel.metaData[0].uid);
							printLabel.dataset[0].labelPrintAuditList = printLabel.printLoadList;
							$("#printButtonfreightCarrier").hide();
							printLabel.dataset[0].totalLabelCnt=totalLabelCnt;
							
							$('#dateCodeListDiv,.CompleteCancelbutton').show();
							printLabel.dateCodeListTable.clear();
							printLabel.dateCodeListTable.rows.add(printLabelResult);
							printLabel.dateCodeListTable.draw();
							}
							else{
								$('#dateCodeListDiv').hide();
								$("#printButtonfreightCarrier").prop('disabled', false);
								$(".CompleteCancelbutton").show();
							}
							printLabel.fillJobLoad(printLabel.dataset);
							printLabel.printLoadList = [];
						//	printLabel.ShowHideCompleteCancel();
							//QC#47682
							checkedLabelsCount = 0; 
							checkedLabels = []; 
							changedLabelFieldList = [];
							isPrintPageCalled = 'N';
							//
						
						}
					}
				}
			};
			$('#processingModal').modal('show');
			xhr.send(formData);
			}
			
			$("#printButton").removeAttr("disabled");

			//printLabel.search;
			return false;

		$("#printButton").removeAttr("disabled");
	}
	}
	this.printedValue = function(firstData) {
		for(var i = 0 ; i < printLabelResult.length ; i++)
		{
			if(firstData == printLabelResult[i].uid)
			{
				printLabelResult[i].printed = true;
			}

		}
	}
	this.fillAuditTable = function() {
		/*for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
			if(printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm)
		}*/
		$.ajax({
			url: '/label/saveJobLoad',
			type: 'POST',
			data: JSON.stringify(printLabel.printLoadList),
			contentType: 'application/json',
			dataType: 'json',
			async: false,
			success: function(msg) {
				alert(dataset);
			}
		});
	}
	this.searchLabelTypeCodeChange = function() {

		var options = document.getElementById('searchLabelTypeCode');
		for (var i=0; i < options.length; i++) {
			if (options[i].selected) {
				$('#shcDiv').hide();
				$('#dateCodeListDiv').hide();
				$('#labelPrintDiv').hide();
				$('#labelFieldDiv').hide();
				printLabel.ShowHideCompleteCancel();
				document.getElementById('printSuccessMessageDiv').style.display = 'none';
				document.getElementById('printErrorMessageDiv').style.display = 'none';
				if (options[i].value == 'DOSHC') {
					$('#labelPrinter').show(); //QC56428
				    $('#labelPrinter1').show(); //QC56428
					$('#DOSHCSearchButton').show();
					if($('#DOSHCinbndSearchButton').show())
					{
						$('#DOSHCinbndSearchButton').hide();
					}
					$('#inbndLabel').hide();
					//QC#49325 start
					$('#StaticWHSLabel').hide();
					//QC#49325 end
					$('#DOSHCDiv').show();
					$('#LMDiv').hide(); //QC#44423
					$('#mlwhsLabel').hide(); //QC51303
				}
				//QC#44423 start
				else if (options[i].value == 'LBLMH') {
					if(useDefaultPrinterFl === 'N'){
					   	$('#labelPrinter').hide(); //QC56428
					    $('#labelPrinter1').hide(); //QC56428
					  }
					$('#LBSearchButton').show();
					$('#LBClearButton').show();
					if($('#DOSHCinbndSearchButton').show())
					{
						$('#DOSHCinbndSearchButton').hide();
					}
					$('#inbndLabel').hide();
					//QC#49325 start
					$('#StaticWHSLabel').hide();
					//QC#49325 end
					$('#DOSHCDiv').hide();
					$('#LMDiv').show(); //QC#44423
					$('#mlwhsLabel').hide(); //QC51303
				}
				//QC#44423 end
				//QC51303 - added condition for manual WHS label
				else if (options[i].value == 'MLWHS') {
					$('#labelPrinter').show();
				    $('#labelPrinter1').show();
					$('#LBSearchButton').hide();
					if($('#DOSHCinbndSearchButton').hide())
					{
						$('#DOSHCinbndSearchButton').hide();
					}
					$('#mlwhsLabel').show();
					//QC#49325 start
					$('#inbndLabel').hide();
					//QC#49325 end
					$('#DOSHCDiv').hide();
					$('#LMDiv').hide(); //QC#44423
				}
				else {
					$('#labelPrinter').show(); //QC56428
				    $('#labelPrinter1').show(); //QC56428
					$('#DOSHCinbndSearchButton').show();
					$('#inbndLabel').hide();
					//QC#49325 start
					$('#StaticWHSLabel').hide();
					//QC#49325 end
					$('#DOSHCDiv').hide();
					$('#LMDiv').hide(); //QC#44423
					$('#mlwhsLabel').hide(); //QC51303
				}}

		}
	}
	this.searchWaybill = function() {
		$('#inbndLabel').show();
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'INBND')
		{
			//$('#wayBill').hide();
			//QC#49325 start
			$('#StaticWHSLabel').show();
			//QC#49325 end
			$('#waybilldiv').hide();
		}
		else {
			//QC#49325 start
			$('#StaticWHSLabel').hide();
			//QC#49325 end
			$('#waybilldiv').show();
		}

	}
	//QC49333 remove auto calc functionality
	this.autoCalculateQty = function(){
		var totalQty = $("#loadOty").val();
		var totalLabelCnt = 0,reminderval=0,totalRemainder=0,flag=true;
		$(".numberLabel").each(function(){
			if($(this).val() == ""){
				if(flag){
					alert("Number of Labels cann't be blank");
					$(this).focus();
					flag=false;
				}

			}else{
				totalLabelCnt =$(this).val();
				reminderval = totalLabelCnt == 0 ? 0 :  (loadQty % totalLabelCnt);
				var qtyforlabel = totalLabelCnt == 0 ? 0 :  (loadQty - reminderval) / totalLabelCnt ;
				$(this).parent().parent().find(".loadQuantities").val(qtyforlabel);
				totalRemainder += parseInt(reminderval);
			}
		});
		$("#reminderRow").remove();
		if(totalRemainder != 0){
			var html = '<tr id="reminderRow"><td style = "padding: 0 0.75rem;width:20%"><input type="text" value="1"  min="1" max="9999999"  class="form-control form-control-sm user-input numberLabel" maxlength="7" required onchange="printLabel.calculateTotalQty()" style="width:90%" /></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
			html += '<td style = "padding: 0 0.75rem;width:30%"><input type="text" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" class="form-control form-control-sm user-input loadQuantities" maxlength="7" value="'+totalRemainder+'" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td id="loadTotalQuantities2" class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%">'+reminderval+'</td>';
			html += '<td style = "padding: 0 0.75rem;width:17%" class="actionTd"><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td>';

			$("#multipleLabel tbody").append(html);

		}
		printLabel.calculateTotalQty();



	}

	this.addRow = function(){
		if(document
	 			.getElementById('searchLabelTypeCode').options[document
	 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
			
		}//QC#44423
		else{
		$(".addIcon").remove();
		var html = '<tr ><td style = "padding: 0 0.75rem;width:20%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="1" max="9999999" value=""  class="form-control form-control-sm user-input numberLabel" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">@</td>';
		html += '<td style = "padding: 0 0.75rem;width:30%"><input type="number" style="width:90%"  onchange="printLabel.calculateTotalQty()" min="0" max="9999999" value=""  class="form-control form-control-sm user-input loadQuantities" maxlength="7" required></td><td style = "padding: 0 0.75rem;width:4%">=</td><td  class="loadTotalQuantities" style ="padding: 0 0.75rem;width:25%"></td>';
		html += '<td class="actionTd" style = "padding: 0 0.75rem;width:17%"><i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i></td></tr>';

		if($("#reminderRow").length == 0){
			$("#multipleLabel tbody").append(html);

		}else{
			$("#reminderRow").before(html);
		}
		}
	}

	this.deleteRow = function(obj){
		if(document
	 			.getElementById('searchLabelTypeCode').options[document
	 				.getElementById('searchLabelTypeCode').selectedIndex].value == 'LBLMH'){
			
		}//QC#44423
		else{
		if ($(".actionTd").length > 1) {
			$(obj).parent().parent().remove();
			$(".actionTd:last").html('<i class="fas fa-plus-square addIcon" onclick="printLabel.addRow()" style="cursor:pointer;padding:4px"></i><i class="far fa-trash-alt deleteIcon" onclick="printLabel.deleteRow(this)" style="cursor:pointer;padding:4px;float:right"></i>');
			printLabel.calculateTotalQty();
		} 
		}
	}
	//QC#49325
	this.staticWHSLabel = function(){
		$('#processingModal').modal('show');
		staticWHSLabelList = [];
		var formData = new FormData();
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/getLabelWHS', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);			
			staticWHSLabelList.push(result.labelsListWHS);
			whsLabelStatic +='<div class="card-body p-2">';
			whsLabelStatic +='<div class="form-group row m-0 mb-1">';
			whsLabelStatic +='<label for="staticLabelWHS" class="font-weight-bold col-md-6 text-right" >Label';
			whsLabelStatic +='</label><select id="staticLabelWHS" class="form-control col-md-5" required>';
			whsLabelStatic +='<option>Select a Label</option>';
			for (const label of staticWHSLabelList[0]){
				whsLabelStatic +='<option id="'+label.id+'">'+label.name+'</option>' 		
				}			
			whsLabelStatic +='</select><div class="invalid-feedback alert alert-danger" th:text="#{select.value}">Please select a label.</div></div></div> </div></div>';
			$('#StaticWHSLabel').html(whsLabelStatic);			
		};	
		xhr.send(formData);				
		return false;		
	}
	
	//QC51303 start
	this.manualWHSLabel = function(){
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printManualWHSLabelButtonDiv').style.display = '';
		$('#processingModal').modal('show');
		manualWHSStatic = '';
		manualWHSStaticList = '';
		var formData = new FormData();
		var xhr = new XMLHttpRequest();
		var labelId = document.getElementById("searchManualWHSLabel").value;
		if (!labelId) {
	        printLabel.manualWHSLabelTable.clear().draw(); // Clear the table if labelId is empty
	        $('#processingModal').modal('hide');
	        return false; 
	    }
		formData.append('labelId', labelId);
		xhr.open('POST', '/label/getManualWHSLabelFields', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			manualWHSLabelFieldsList = result.manualWHSLabelFields;	
			manualWHSStaticList = result.manualWHSLabelFields;
			printLabel.manualWHSLabelTable.clear();
			printLabel.manualWHSLabelTable.rows.add(result.manualWHSLabelFields);
			printLabel.manualWHSLabelTable.order([ 0, "asc" ]);
			printLabel.manualWHSLabelTable.draw();		
		};	
		xhr.send(formData);				
		return false;	
	}
	
	this.printManualWHSLabel = function(){
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		if(document.getElementById("labelPrintQty").value === ''){
			alert("Plese enter label print qty");
			return;
		}
		var dataRequiredFl = '';
		var userInputList =[];
		var formData = new FormData();
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		var selectedLabel = document
		.getElementById('searchManualWHSLabel').options[document
			.getElementById('searchManualWHSLabel').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		formData.append('selectedLabel', selectedLabel);
		formData.append('identicalCopies', document.getElementById("labelPrintQty").value);
		formData.append('printer',
				document.getElementById('labelPrinter').value.trim());
		for(var i = 0; i<manualWHSLabelFieldsList.length;i++){
			dataRequiredFl = manualWHSLabelFieldsList[i].dataRequiredFl;
			if(dataRequiredFl === 'Y' && document.getElementById(manualWHSLabelFieldsList[i].labelTypeField.id).value ==''){
				alert("Please enter required field value ("+manualWHSLabelFieldsList[i].labelTypeField.displayFieldNm+")");
				return;
			}
				userInputList.push({
					"id" : manualWHSLabelFieldsList[i].labelTypeField.id,
					"labelApplicationFieldNm" : manualWHSLabelFieldsList[i].labelTypeField.labelApplicationFieldNm,
					"value" : document.getElementById(manualWHSLabelFieldsList[i].labelTypeField.id).value
				});
		}	
		formData.append('userInputListJSON', JSON.stringify(userInputList));
		$('#processingModal').modal('show');
		var xhr = new XMLHttpRequest();
		xhr.open('POST','/label/print', true);
		xhr.onload = function(){
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			if(result.errorMessages){
				var errorMessage = '';
				for (var i = 0; i < result.errorMessages.length; i++) {
					errorMessage += result.errorMessages[i] + "<br/>";
				}
				document.getElementById('printErrorMessage').innerHTML = errorMessage;
				document.getElementById('printErrorMessageDiv').style.display = '';
				$('#manualWHSLabelFields').html(manualWHSStatic);
			}else{
				var successMessage='';
				for (var i = 0; i < result.successMessages.length; i++) {
					successMessage += result.successMessages[i] + "<br/>";
				}
				document.getElementById('printSuccessMessage').innerHTML = successMessage;
				document.getElementById('printSuccessMessageDiv').style.display = '';
				$('#manualWHSLabelFields').html(manualWHSStatic);
			}
		};
		xhr.send(formData);
	}
	//QC51303 end
	
  //QC 49333 handling reprint start
	this.callPrintLabelHistory = function(){
		$('#processingModal').modal('show');
		document.getElementById('rePrintTablediv').style.display = '';
		var delivery = document.getElementById('delivery').value.trim();
		var deliveryLine = document.getElementById('deliveryLine').value.trim();
		var labelname = document.getElementById('labelname').value.trim();
		var printLabelPckgType = document.getElementById('printLabelPckgType').value.trim();
		var loadNumber= document.getElementById('loadNumber').value.trim();
		var formData = new FormData();
		formData.append('deliveryNo', delivery);
		formData.append('deliveryLineNo', deliveryLine);
		formData.append('labelName', labelname);
		formData.append('labelPackageTypeName', printLabelPckgType);
		formData.append('caseIdentifier', loadNumber);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/getPrintLabelHistory', true);
		xhr.onload = function() {
			$('#processingModal').modal('hide');
			$('#AddNewRePrintModal').modal('show');
				var resultnew = JSON.parse(xhr.response);
				
				fillData(resultnew);
			
			  
			};
		xhr.send(formData);	
		$('#AddNewRePrintModal').trigger("reset");
		$("#AddNewRePrintModal").removeClass('was-validated');
		return false;	
	}
	//QC60148 start
	this.resetLoad= function(){
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		var confirmation = confirm("This will permanently remove all load data from the AOI machine. You will need to start the job completely over. Are you sure you want to proceed?");
	    
	    if (confirmation) {
	        $('#processingModal').modal('show');
	        
	        var delivery = document.getElementById('delivery').value.trim();
	        var deliveryLine = document.getElementById('deliveryLine').value.trim();
	        var loadNumber = document.getElementById('loadNumberLM').value.trim();
	        var formData = new FormData();
	        
	        formData.append('delivery', delivery);
	        formData.append('deliveryLine', deliveryLine);
	        formData.append('loadNumber', loadNumber);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/label/resetLoad', true);
	        
	        xhr.onload = function() {
	            $('#processingModal').modal('hide');
	        	var result = JSON.parse(xhr.response);
	            if(result.successMsg){
	            	document.getElementById('printSuccessMessage').innerHTML = result.successMsg;
					document.getElementById('printSuccessMessageDiv').style.display = '';
	            }
	        };
	        
	        xhr.send(formData);
	    } else {
	        // User clicked Cancel; you might want to handle this case if needed
	        return false;
	    }
	}
	//QC60148 end
	this.cancelRePrint= function(){
		$('#AddNewRePrintModal').modal('hide');
	}
	
	this.rePrintLabel= function(id){
		$('#AddNewRePrintModal').modal('hide');
		var labelPrintQty = document.getElementById(id).value;
		if(labelPrintQty == "" || labelPrintQty <= 0 ){
			alert("Number Of Print Qty should not be Zero (0) Or Blank Or Negetive");
			return;
		}
		var formData = new FormData();
		formData.append('id', id);
		formData.append('labelPrintQty', labelPrintQty);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/rePrint', true);
		xhr.onload = function() {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);

			if (result.errorMessages) {
				var errorMessage = '';
				for (var i = 0; i < result.errorMessages.length; i++) {
					errorMessage += result.errorMessages[i] + "<br/>";
				}
				document.getElementById('printErrorMessage').innerHTML = errorMessage;
				document.getElementById('printErrorMessageDiv').style.display = '';
			} else {
				var successMessage = '';
				for (var i = 0; i < result.successMessages.length; i++) {
					successMessage += result.successMessages[i] + "<br/>";
				}
				document.getElementById('printSuccessMessage').innerHTML = successMessage;
				document.getElementById('printSuccessMessageDiv').style.display = '';
				PrintLabel.callPrintLabelHistory;
			}
		};
			$('#processingModal').modal('show');
		xhr.send(formData);
		return false;
	}
	//QC 49333 handling reprint end
  
	//QC#44423
	this.connect = function(obj){
		//var url = 'ws://' + $('#aoiIpAddress').val() + ':' + $('#aoiPort').val();
		timeInc=false;
		var url = 'ws://' +obj.ip + ':' + obj.port;
	    worker.port.postMessage(["connect",url]);
	   // printLabel.sendName();
	  //  var data =  document.getElementById('loadNumberLM').value.trim();
	  //  worker.port.postMessage(["send",data]);
	    return false;
	}

	this.disconnect = function(){
		timeInc=false;
		worker.port.postMessage("disconnect");
		
	}

	this.sendName = function(){
	  //  ws.send(jq("#name").val());
		//This is needed if you want to pass JSON data
		
		//var data = jq("#name").val();
		//ws.send(data);
		 var data =  document.getElementById('loadNumberLM').value.trim();
		    worker.port.postMessage(["send",data]);
		    timeInc=false;
		
	}

	this.getAoiIpAndPort = function(){
		  $.ajax({
			  	url : '/label/getAoiIpAndPort',
			    type: "POST",
			    dataType: "html",
			    success: function(data, textStatus, jqXHR)
			    {
			        var obj = JSON.parse(data);
			    	$('#aoiIpAddress').val(obj.ip);
			    	$('#aoiPort').val(obj.port);
			    	printLabel.connect(obj);
			        return false;
			    },
			    error: function (jqXHR, textStatus, errorThrown)
			    {
			         // alert(errorThrown);
			          document.getElementById('printErrorMessage').innerHTML = errorThrown;
			          document.getElementById('printErrorMessageDiv').style.display = '';
			          return false;
			    }
			});
		}

	
}
var printLabel = new PrintLabel();
function timerIncrement() {
    idleTime = idleTime + 1;
    if (idleTime > 20) { // More than 20 minutes send signal to AOI
       // window.location.reload();
    	console.log("Timer Incremented!!");
    	 worker.port.postMessage(["send","S*"]);
    	 timeInc=true;
    }
}
//QC#44423
function getAOIid(id){
	var formData = new FormData();
	formData.append('id', id);
	var xhr = new XMLHttpRequest();
	xhr.open('POST', '/label/getAOIRecord', true);
	xhr.onload = function() {
		var result = JSON.parse(xhr.response);
		if (result.errorMessages) {
			var errorMessage = '';
			for (var i = 0; i < result.errorMessages.length; i++) {
				errorMessage += result.errorMessages[i] + "<br/>";
			}
			document.getElementById('printErrorMessage').innerHTML = errorMessage;
			document.getElementById('printErrorMessageDiv').style.display = '';
		} else {
			var successMessage = '';
			 console.log("Got Load No "+result.LoadNo+" DOQTY "+result.DoQty+" Part No "+result.PN+" from table using id "+id);
		        document.getElementById('printSuccessMessage').innerHTML = 'Received id : '+id+' from AOI Machine. Fetched row contains Load No : '+result.LoadNo+', DO Qty : '+result.DoQty+', PN : '+result.PN+' and CPN : '+result.CPN ;
		    	document.getElementById('printSuccessMessageDiv').style.display = '';
		    	printLMLabel(id,result);
		}
	       
	};
	xhr.send(formData);
	return false;
}
function printLMLabel(aoiId,idRecord){
		//print
		var labelPackTypeNm = ''; //QC56428
		var labelName = idRecord.labelName.substring(0,idRecord.labelName.length-4); //QC56428
		var formData = new FormData();
		formData.append('aoiId', aoiId);
		var searchLabelTypeCode = document
		.getElementById('searchLabelTypeCode').options[document
			.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		var loadNumberLM=document.getElementById('loadNumberLM').value
						.trim();
		formData.append('loadNumber',loadNumberLM);
		//QC56428
		if(idRecord.labelPackType == 1){
			labelPackTypeNm = 'DEVICE';
		}else if(idRecord.labelPackType == 2){
			labelPackTypeNm = 'INNER';
		}else{
			labelPackTypeNm = 'OUTER';
		}
		
		var labelPrinter = '';
		if(useDefaultPrinterFl === 'N'){
			labelPrinter = printerList[labelPackTypeNm];
		  }else{
			  labelPrinter = document.getElementById('labelPrinter').value.trim();
		  }
		
		formData.append('printer', labelPrinter);
		var dcPackageList = [];
				var userInputList = [];
				var multiLabelRowQty = [],
				multiNoLabel = [];
				//QC56428
				var packWt=$("#"+labelName+"_"+labelPackTypeNm+"_"+"PACKAGE_WEIGHT").length==0 ? 0 : $("#"+labelName+"_"+labelPackTypeNm+"_"+"PACKAGE_WEIGHT").val();
				var curPackNumber=$("#"+labelName+"_"+labelPackTypeNm+"_"+"PACKAGE_NUMBER").length==0 ? 0 :$("#"+labelName+"_"+labelPackTypeNm+"_"+"PACKAGE_NUMBER").val();
				var qtyPerPack=	  $("#"+labelName+"_"+labelPackTypeNm+"_"+"QTY_PER_PACKAGE").length==0 ? 0 : $("#"+labelName+"_"+labelPackTypeNm+"_"+"QTY_PER_PACKAGE").val();
				var pckgQtyList = [];
					if(printLabel.metaData != null) {
					dcPackageList
					.push({
						"packageNumber" : 1,
						"dateCode" : printLabel.metaData[0].DateCode,
						"dateCodeYYYYMMDD" : printLabel.metaData[0].DateCodeYYYYMMDD,  //QC49345
						"lotCode" : printLabel.metaData[0].LotCode,
						"coo" : printLabel.metaData[0].COO,
						"quantity" : printLabel.labelDetailsPerPackageGrp.printLabelByLoad[0].printLabelByLoadHeader['loadQty'],
						"loadId": printLabel.metaData[0].LoadId
					});
					}
					pckgQtyList
					.push({
						"packageNumber" : qtyPerPack,
						"packageQuantity" : curPackNumber,
						"packageWeight": packWt
					});
				
		var totalLabelCnt=0;
				$(".loadQuantities").each(function(){
					//QC#44423 start
					if($(this).val() == idRecord.labelPrintQty )
					multiLabelRowQty.push($(this).val());
					else
						multiLabelRowQty.push(idRecord.labelPrintQty);
					//QC#44423 end
					multiNoLabel.push($(this).parent().parent().find(".numberLabel").val());
					var number=$(this).parent().parent().find(".numberLabel").val();

					if(number==''){
						number=0;
					}
					if(totalLabelCnt==0){
						totalLabelCnt=parseInt(number,10);
					}else{
						totalLabelCnt+= parseInt(number,10);
					}
				})
				//alert(totalLabelCnt);
				var labelIdList = [];
				formData.append('multiLabelRowQty', multiLabelRowQty);
				formData.append('multiNoLabel', multiNoLabel);
				formData.append('packageWeight', packWt);
				formData.append('currentPackageNumber', curPackNumber);
				formData.append('quantityPerPackage', qtyPerPack);
				formData.append('dcPackageListJSON', JSON.stringify(dcPackageList));
				formData.append('packageQuantityListJSON', JSON.stringify(pckgQtyList));
				var noToPrint = $('#totalPackages').val();
				
				var nooflabeltoprintperpackageVal = $("#nooflabeltoprintperpackage").val();
				var waybill = $('#wayBill').val();
				var labelType=labelPackTypeNm; //QC56428
				var labelPckgTypeId=1;
				if(labelType=='INNER')
					labelPckgTypeId=1;
				else if(labelType=='OUTER')
					labelPckgTypeId=2;
				else 
					labelPckgTypeId=3;
					formData.append('labelPckgTypeId', labelPckgTypeId); //QC#47682
					formData.append('labelsPerPackage', nooflabeltoprintperpackageVal);
					formData.append('totalPackages', 1);
					labelIdList.push(idRecord.labelId); //QC56428
					formData.append('labelIdListJSON', JSON.stringify(labelIdList));
					
					var elements = document.querySelectorAll('.user-input');
					//QC52946 start
					var dc1='';
					var lc1='';
					var mfgPartNo='';
					//QC52946 end
					Array.prototype.forEach.call(elements, function(el, i) {
							//QC#44423 start
							let substringToRemove = labelName + '_' + labelPackTypeNm + '_';
							let newId = '';
							if(el.id== labelName+'_'+labelPackTypeNm+'_'+'DATE_CODE1'){
								newId = el.id.replace(substringToRemove, '');
								if(idRecord.DC!=null)
									dc1=idRecord.DC;
									userInputList.push({
										"name" : newId,
										"value" : dc1
									});
								
							}
								
							if(el.id==labelName+'_'+labelPackTypeNm+'_'+'LOT_CODE1')
							{
								newId = el.id.replace(substringToRemove, '');
								if(idRecord.LC!=null )
									lc1=idRecord.LC;									
								userInputList.push({
									"name" : newId,
									"value" : lc1
								});
							}
							if(el.id==labelName+'_'+labelPackTypeNm+'_'+'MFG_PART_NUMBER') //QC52946
							{
								newId = el.id.replace(substringToRemove, '');
								if(idRecord.PN!=null)
									mfgPartNo=idRecord.PN;								
								userInputList.push({
									"name" : newId,
									"value" : mfgPartNo
								});
								
							}
							//QC#44423 end	
						if(!(el.id==labelName+'_'+labelPackTypeNm+'_'+'LOT_CODE1' ||el.id==labelName+'_'+labelPackTypeNm+'_'+'DATE_CODE1' || el.id==labelName+'_'+labelPackTypeNm+'_'+'MFG_PART_NUMBER')){
							newId = el.id.replace(substringToRemove, '');
						userInputList.push({
							"name" : newId,
							"value" : el.value
						});
						}

					});
					formData.append('userInputListJSON', JSON.stringify(userInputList));

					general.setCookie('labelPrinter', labelPrinter, 365);
					general.setCookie('labelTypeCode', searchLabelTypeCode, 365);
					
					var xhr = new XMLHttpRequest();
					xhr.open('POST', '/label/printLMLabel', true);
					xhr.onload = function() {
						$('#processingModal').modal('hide');

						var result = JSON.parse(xhr.response);

						if (result.errorMessages) {
							var errorMessage = '';
							for (var i = 0; i < result.errorMessages.length; i++) {
								errorMessage += result.errorMessages[i] + "<br/>";
							}
//							if(errorMessage.includes("match Red Prairie")){ //QC44423 Picking Issue Part
//								$('#processingModal').modal('hide');
//								document.getElementById('successMessageDiv').style.display = 'none';
//								//document.getElementById("ErrorMessageShow").innerText = "Part number picked does not match Red Prairie. Please take parts to the Trouble Table. This print job will be cancelled.";
//								$('#ErrorMessageShowPart').modal('show');
//								$('#ErrorMessageShowPart').trigger("reset");
//								$("#ErrorMessageShowPart").removeClass('was-validated');								
//								return false;
//								//QC44423 Picking Issue Part
//						} //QC52946
							document.getElementById('printErrorMessage').innerHTML = errorMessage;
							document.getElementById('printErrorMessageDiv').style.display = '';
						} else {
							console.log("Got Load No "+result.LoadNo+" DOQTY "+result.DoQty+" Part No "+result.PN+" from table using id "+aoiId);
							var successMessage = '';
							for (var i = 0; i < result.successMessages.length; i++) {
								successMessage += result.successMessages[i] + "<br/>";
							}
								//QC#47682
								checkedLabelsCount += 1;
								//QC56428 modifed
								document.getElementById('printSuccessMessage').innerHTML = successMessage;
								document.getElementById('printSuccessMessageDiv').style.display = '';
								/*if((checkedLabelsCount < checkedLabels.length) && confirm("Do you want to continue printing the next selected labels ?")){
									if(isPrintPageCalled == 'Y')
										printLabel.printPage(globalUId);
									else
										printLabel.printfreightData();
									document.getElementById('printSuccessMessage').innerHTML = successMessage;
									document.getElementById('printSuccessMessageDiv').style.display = '';
									//printLabel.print('true');
								}
								//
								else{
									$('#labelPrintDiv').hide();
									$('#labelFieldDiv').show();
									$("#delivery").prop("readonly", false);
									$("#deliveryLine").prop("readonly", false);
									$("#labelPrinter").prop("readonly", false);
									//	$("#searchLabelTypeCode").prop("readonly", false);
									$('#searchLabelTypeCode').attr("disabled", false); 
									$('#DOSHCSearchButton').show();
									$('#DOSHCClearButton').show();
									$('.chckbody').prop("checked", false);
									if(printLabel.metaData != null) {
									printLabel.printedValue(printLabel.metaData[0].uid);
									printLabel.dataset[0].labelPrintAuditList = printLabel.printLoadList;
									$("#printButtonfreightCarrier").hide();
									printLabel.dataset[0].totalLabelCnt=totalLabelCnt;
									
									$('#dateCodeListDiv,.CompleteCancelbutton').show();
									printLabel.dateCodeListTable.clear();
									printLabel.dateCodeListTable.rows.add(printLabelResult);
									printLabel.dateCodeListTable.draw();
									}
									else{
										$('#dateCodeListDiv').hide();
										$("#printButtonfreightCarrier").prop('disabled', false);
										$(".CompleteCancelbutton").show();
									}
									printLabel.fillJobLoad(printLabel.dataset);
									printLabel.printLoadList = [];
								//	printLabel.ShowHideCompleteCancel();
									//QC#47682
									checkedLabelsCount = 0; 
									checkedLabels = []; 
									changedLabelFieldList = [];
									isPrintPageCalled = 'N';
									//
								
								}*/
							
						}
					};
					$('#processingModal').modal('show');
					xhr.send(formData);
					$("#printButton").removeAttr("disabled");

					//printLabel.search;
					return false;

				$("#printButton").removeAttr("disabled");
		//print
		

	}


