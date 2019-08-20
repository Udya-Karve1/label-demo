var printLabelResult = [];
var labelData = [];
var selectedLabelDataId = '';
var labeldataValues = [];
$(document)
		.ready(
		function() {

					document.getElementById('DOSHCSearchButton')
							.addEventListener('click', printLabel.search);
					document.getElementById('cancelprintButton')
					.addEventListener('click', printLabel.cancelPrint);
			$('[data-toggle="tooltip"]').tooltip({
				placement : 'top',
				disable : true
			});
			
			document.getElementById('searchLabelTypeCode').addEventListener("change", printLabel.searchLabelTypeCodeChange);
			document.getElementById('DOSHCinbndSearchButton').addEventListener("click", printLabel.search);
			document.getElementById('errorMessage').addEventListener("click", printLabel.autoFillDeliveryData);
					document.getElementById('DOSHCClearButton')
							.addEventListener('click', printLabel.clearAll);
					document.getElementById('printButton').addEventListener(
							'click', printLabel.print);
					document.getElementById('printWayBillButton').addEventListener(
							'click', printLabel.print);
					document.getElementById('cancelButton').addEventListener(
							'click', printLabel.cancel);
					general.setInputFilter(document
							.getElementById("deliveryLine"), function(value) {
						return /^\d*$/.test(value);
					});
					/*document.getElementById('submitButton').addEventListener(
							'click', printLabel.submit);*/
					//$('#submitButton').onClick();
			general.addEnterEvent('labelPrinter', printLabel.search);
			general.addEnterEvent('delivery', printLabel.search);
			general.addEnterEvent('deliveryLine', printLabel.search);
					document.getElementById('completeButton').addEventListener(
							'click', printLabel.completePrint);

			$('#processingModal').modal({
				keyboard : false, // block escape from hiding modal
				show : false, // do not show modal in this call
				backdrop : 'static' // do not hide modal when user
			// clicks screen
			});

			document.getElementById('delivery').focus();


			$('#chckHead').click(function(event) {
				$('.chckbody:checkbox').prop('checked', this.checked);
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
									data : "name"
								},
								{
									targets : 1,className: "text-center",
									data : "packagingTypeName",
									orderable : false
								},
								{
									targets : 2,className: "text-center",
									data : "quantity",
									orderable : false,
											render : function(data,
													type, row, meta) {
												return '<input type="number" id="quantVal" value="1" class = "text-center" min=1 />';
												/*+ data
												+ '" class = "" min=1 />';*/
									}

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
							console.log(row,"&&&&",data);
							if ( data.printed) {
					            $(row).addClass('background-light-yellow');
					        }
					    },
						columnDefs : [
							{
									targets : 0,className: "text-center",
									data : "uid",
									render : function(data,
											type, row, meta) {
										var eachitem = printLabelResult
										.filter(function(eachrow) {
												return (data == eachrow.uid);
										});
										
										
										var idLoad = "gotoLoad"+data;
										console.log("VALUES ",idLoad);
										var onclick = '';
										var href = '';
										
										if(!eachitem[0].printed) {
											onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
											href = ' href="#"';
										}
										return '<a ' + href + ' id = "'+idLoad+'" class="customLink" ' + onclick + '>'+eachitem[0].loadId+'</a>';

									}
							},
							{
									targets : 1,
									data : "dateCode",className: "text-center",
									orderable : false
												},
												{
									targets : 2,
									data : "lotCode",className: "text-center",
									orderable : false

												},
												{
									targets : 3,
									data : "coo",className: "text-center",
									orderable : false
												},
												{
									targets : 4,className: "text-center",
									data : "quantity",
									orderable : false
												},
												{
									targets : 5,className: "text-center",
									data : "billToCustomer",
									visible : false,
									orderable : false
												},
												{
									targets : 6,className: "text-center",
									data : "shipToCustomer",
									visible : false,
									orderable : false
												},
												{
									targets : 7,className: "text-center",
									data : "pieceIdentifier",
									orderable : false
												},
												{
									targets : 8,className: "text-center",
									data : "caseIdentifier",
									orderable : false
												},
									{
									targets: 9,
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
										console.log("VALUES ",uidId);
										var idEdit = "editLoad"+data;
										var onclick = '';
										var style = 'style="pointer-events: none;"';
										var href = '';
										
										if(eachitem[0].printed) {
											onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
											href = ' href="#"';
										}
										return '<a ' + href + ' class="customLink"><i class="far fa-edit click-edit" id = "'+idEdit+'" ' + onclick + '/></a>';

									}
										/*if(eachitem[0].printed) {
											onclick = ' onClick = "printLabel.printPage(\''+data+'\')"';
											style = 'style="pointer-events: auto;"';
										}
										
											
										return '<i class="far fa-edit click-edit" id = "'+idEdit+'" ' + style + ' ' + onclick + '/>';
*/
									
									
								
									}

						]

					});

		});

PrintLabel = function() {
	var dateCodeListTable;
	var labelListTable;
	var labelList;
	var mslList;
	var cooList;
	var dcCooAuto;
	var cooAuto;
	var labelDetailsPerPackageGrp;
	var metadata;
	var openJob;
	var labelFieldsByLabel;
	var labelFieldsForSelectedLabel;
	var selectedLabelId;
	var loadId;
	var openJobData;
	var dataset = [];
	var printLoadList;
	var labelListWaybill = '';
	var labelListInbnd = '';
	var printed = false;
	var printedData = [];
	this.clearAll = function() {
		printLabel.clear();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('delivery').value = '';
		document.getElementById('deliveryLine').value = '';
		$('#delivery').focus();
	}
	
	this.autoFillDeliveryData = function() {
		if(openJobData != null) {
			document.getElementById('delivery').value = openJobData.deliveryNo;
			document.getElementById('deliveryLine').value = openJobData.deliveryLineNo;
		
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
		$("#delivery").prop("readonly", false);
		$("#deliveryLine").prop("readonly", false);
		$("#labelPrinter").prop("readonly", false);
		$("#searchLabelTypeCode").prop("readonly", false);
		/*if($('#labelListTable tr').length != 2)
			{
		$('.radiochecked').prop("checked", false);
			}*/
		$('.chckbody').prop("checked", false);
		

	}

	this.clear = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		// document.getElementById('dcErrorMessageDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';

	}

	this.cancel = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		var formData = new FormData();
		var delivery = document.getElementById('delivery').value.trim();
		var deliveryLine = document.getElementById('deliveryLine').value.trim();
		console.log(delivery, deliveryLine);
		if (delivery == '' || deliveryLine == '') {
			valid = false;
		} else {
			formData.append('deliveryNo', delivery);
			formData.append('deliveryLineNo', deliveryLine);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/label/deleteJob', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
			}
			xhr.send(formData);
			printLabel.clearAll();
			return false;

		}

	}
	
	this.printPage = function(uid) {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		$('#DOSHCSearchButton').hide();
		$('#DOSHCClearButton').hide();
		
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
				'pieceIdentifierCd' : ''
			}
		var localDataset = [];
		var countryCode = "";
		var printLabelByLoadHeader = {};
			var loadIdData = [];
			 var pieceIdentifierCd ='';
		printLabel.labelDetailsPerPackageGrp = {
			"labelName" : '',
			"noOfLabel" : '',
			"fieldHelp" : '',
			"printLabelByLoad" : []
		}
		// loop over checked radio button

		$.each($('.radiochecked:checked'),function() {
						idVal = $(this).attr("id");
				labelNamePrint = $("label[for='"+idVal+"']").text();
						printLabel.selectedLabelId = idVal;
				var eachitem = labeldataValues
				.filter(function(eachrow) {
							return (idVal == eachrow.id);
						});
				if(eachitem[0].quantity != $('#quantVal').val())
					{
					eachitem[0].quantity = $('#quantVal').val();
					}
				else
					{
					eachitem[0].quantity = eachitem[0].quantity;
					}
				printLabel.labelDetailsPerPackageGrp.labelName = labelNamePrint;
				printLabel.labelDetailsPerPackageGrp.noOfLabel = eachitem[0].quantity;
				nooflabeltoprintperpackage = eachitem[0].quantity;
				printLabel.dataset.labelId = printLabel.selectedLabelId;
				printLabel.dataset.labelQt = nooflabeltoprintperpackage;

					});


	printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
		console.log("fields",printLabel.labelFieldsForSelectedLabel);
		//loadIdData = [];
		printLabel.dataset = [];
		var printLabelByLoadHeader = {};
		var eachitem = printLabelResult
		.filter(function(eachrow) {
	//	console.log("VALUES ",loadIdVal, printLabelResult);	
		return (uid == eachrow.uid);
	});
		printLabel.metaData = [{
			'COO': eachitem[0].coo ? eachitem[0].coo : '',
			'DateCode':	eachitem[0].dateCode ? eachitem[0].dateCode : '',
			'LotCode':eachitem[0].lotCode ? eachitem[0].lotCode : '',
			'LoadId':eachitem[0].loadId?eachitem[0].loadId:'',
			'uid' :eachitem[0].uid
		}
		];
		if(eachitem[0].loadId == undefined || eachitem[0].loadId == null ) {
			eachitem[0].loadId = '';
		}
	printLabel.loadId = eachitem[0].loadId;
	pieceIdentifierCd = eachitem[0].pieceIdentifier;
		printLabelByLoadHeader['loadId'] = eachitem[0].loadId;
		printLabelByLoadHeader['loadQty'] = eachitem[0].quantity;
		localDataset['printLabelByLoadHeader'] = printLabelByLoadHeader;

	loadIdData.push(eachitem[0].loadId);
		printLabel.labelDetailsPerPackageGrp.fieldHelp = eachitem[0].coo;
		countryCode = eachitem[0].coo;
		loadQty = eachitem[0].quantity;
	console.log("first array",printLabel.labelDetailsPerPackageGrp);
	
	printLabel.dataset
	.push({
		'deliveryNo' : $('#delivery').val().trim(),
		'deliveryLineNo' : $('#deliveryLine').val().trim(),
		'loadId' : loadIdData,
		'labelId' : printLabel.selectedLabelId,
		'labelQt' : printLabel.labelDetailsPerPackageGrp.noOfLabel,
		'pieceIdentifierCd' : pieceIdentifierCd
	});
	/*printLabel.dataset.loadId.push()*/
	printLabel.labelDetailsPerPackageGrp.printLabelByLoad.push(localDataset);
	/*document.getElementById('errorMessage').innerHTML = document
	.getElementById('enter.label.printer').value;*/
	if(labelNamePrint != "") {
		$("#delivery").prop("readonly", true);
		$("#deliveryLine").prop("readonly", true);
		$("#labelPrinter").prop("readonly", true);
	//	$("#searchLabelTypeCode").prop("readonly", true);
		$('#searchLabelTypeCode').attr("disabled", true); 
		$('#labelsCheckedErrorDiv').hide();
		$('#labelFieldDiv').hide();
		printLabel.createTable();
		//printLabel.jobLoadLabel();
		//printLabel.fillJobLoad(printLabel.dataset);
		$('#labelPrintDiv').show();
		$('#nooflabeltoprintperpackage').val(nooflabeltoprintperpackage);
		$('#labelname').val(labelNamePrint);
		$('#fieldhelp').val(countryCode);	
	}else {
		$('#labelsCheckedErrorDiv').show();
	}
	
	}
	/*$('#chckHead').click(function(event) {
		$('.chckbody:checkbox').prop('checked', this.checked);
	});*/

	this.submit = function() {
		$('#DOSHCSearchButton').hide();
		$('#DOSHCClearButton').hide();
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
			}
		var localDataset = [];
		var countryCode = "";
		var printLabelByLoadHeader = {};
			var loadIdData = [];
		printLabel.labelDetailsPerPackageGrp = {
			"labelName" : '',
			"noOfLabel" : '',
			"fieldHelp" : '',
			"printLabelByLoad" : []
		}

		// loop over checked radio button

			$.each($('.radiochecked:checked'),function() {
							idVal = $(this).attr("id");
					labelNamePrint = $("label[for='"+idVal+"']").text();
							printLabel.selectedLabelId = idVal;
					var eachitem = labeldataValues
					.filter(function(eachrow) {
								return (idVal == eachrow.id);
							});
					if(eachitem[0].quantity != $('#quantVal').val())
						{
						eachitem[0].quantity = $('#quantVal').val();
						}
					else
						{
						eachitem[0].quantity = eachitem[0].quantity;
						}
					printLabel.labelDetailsPerPackageGrp.labelName = $("label[for='"+idVal+"']").text();
							printLabel.labelDetailsPerPackageGrp.noOfLabel = eachitem[0].quantity;
							nooflabeltoprintperpackage = eachitem[0].quantity;
					printLabel.dataset.labelId = printLabel.selectedLabelId;
					printLabel.dataset.labelQt = nooflabeltoprintperpackage;

						});


		printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
			console.log("fields",printLabel.labelFieldsForSelectedLabel);
			loadIdData = [];
			printLabel.dataset = [];
			var printLabelByLoadHeader = {};
			//loop over checklist	
			$.each(
						$('.chckbody:checked'),
						function() {
							var chkval = $(this).val();
							console.log(printLabelResult, "=====");
						var eachitem = printLabelResult
								.filter(function(eachrow) {
								console.log("VALUES " , chkval , printLabelResult);	
								return (chkval == eachrow.uid);
							});
						printLabel.metaData = [{
							'COO': eachitem[0].coo ? eachitem[0].coo : '',
							'DateCode':	eachitem[0].dateCode ? eachitem[0].dateCode : '',
							'LotCode':eachitem[0].lotCode ? eachitem[0].lotCode : '',
								'LoadId':eachitem[0].loadId?eachitem[0].loadId:''
						}
						];
						if(eachitem[0].loadId == undefined || eachitem[0].loadId == null ) {
								eachitem[0].loadId = '';
							}
						printLabel.loadId = eachitem[0].loadId;
							
							printLabelByLoadHeader['loadId'] = eachitem[0].loadId;
							printLabelByLoadHeader['loadQty'] = eachitem[0].quantity;
							localDataset['printLabelByLoadHeader'] = printLabelByLoadHeader;

						loadIdData.push(eachitem[0].loadId);
							printLabel.labelDetailsPerPackageGrp.fieldHelp = eachitem[0].coo;
							countryCode = eachitem[0].coo;
							loadQty = eachitem[0].quantity;
							var spreadDetails = [];

							for (var i = 0; i < printLabel.labelDetailsPerPackageGrp.noOfLabel; i++) {
								console.log("value inside spread sheet",
										printLabel.labelDetailsPerPackageGrp,
										eachitem[0]);
								spreadDetails
										.push({
											labelNo : i + 1,
											qty : (eachitem[0].quantity / printLabel.labelDetailsPerPackageGrp.noOfLabel)
										});
							}
							localDataset['spreadDetails'] = spreadDetails;
						
			
					});
			console.log("first array",printLabel.labelDetailsPerPackageGrp);
			printLabel.dataset
			.push({
				'deliveryNo' : $('#delivery').val().trim(),
				'deliveryLineNo' : $('#deliveryLine').val().trim(),
				'loadId' : loadIdData,
				'labelId' : printLabel.selectedLabelId,
				'labelQt' : printLabel.labelDetailsPerPackageGrp.noOfLabel
				
			});
			/*printLabel.dataset.loadId.push()*/
			printLabel.labelDetailsPerPackageGrp.printLabelByLoad.push(localDataset);
		$('#labelFieldDiv').hide();
		printLabel.createTable();
			//printLabel.jobLoadLabel();
		//	printLabel.fillJobLoad(printLabel.dataset);
		$('#labelPrintDiv').show();
		$('#nooflabeltoprintperpackage').val(nooflabeltoprintperpackage);
		$('#labelname').val(labelNamePrint);
		$('#fieldhelp').val(countryCode);

			
	}

	this.createTable = function() {
		printLabel.printLoadList = [];
		
		var onclick = '';
		var style = 'style="pointer-events: none;"';
		var href = '';
			console.log("printLabel.labelDetailsPerPackageGrp",printLabel.labelDetailsPerPackageGrp);
		var labelPackageTable = printLabel.labelDetailsPerPackageGrp.printLabelByLoad;
		for (var i = 0; i < labelPackageTable.length; i++) {
			
			var html = '<table id="labelprintlistTable" class="table table-striped table-bordered compact dataTable no-footer" style="width: 100%;" role="grid">';
			html += '<thead><tr><th style = "padding: 0 0.75rem;">Label Field Name</th><th style = "padding: 0 0.75rem;">Data to send to label</th><th style = "padding: 0 0.75rem;">Edit</th></tr>';
			html += '</thead></tbody><tr><td style = "padding: 0 0.75rem;">Load: '
					+ labelPackageTable[i].printLabelByLoadHeader.loadId
					+ '</td>';
			html += '<td style = "padding: 0 0.75rem;">Load Qty: '
					+ labelPackageTable[i].printLabelByLoadHeader.loadQty
					+ '<td class="text-center"><i class="far fa-edit click-edit editButton" style="cursor: pointer;"></td></tr>';
			
			for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {

				
				var userInputStartValue = printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				onclick = ' onClick = "printLabel.enableUserInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm+'\',\''+userInputStartValue+'\')"';
				href = ' href="#"';
				if (userInputStartValue == null
						|| userInputStartValue == "NODATA"
						|| userInputStartValue == "NULL") {
					userInputStartValue = "";
				}
				'<tr>'
				+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-9">'
				+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
				+ '</div><div class="col-md-2">'
				+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'"></i></td></div>'
				+ ' <td style = "padding: 0 0.75rem;"><input type="text" class="form-control form-control-sm user-input" id="'
				+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm
				+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx+'\')"  style="height: 23px;" /></td>'
				+ '</tr>';
				
						if(printLabel.labelFieldsForSelectedLabel[k].dataRequiredFl == "Y") {
							html += '<tr>'
								+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-7">'
								+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
								+ '<strong><span style="color:red;">*</span></strong></div><div class="col-md-2">'
								+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'"></i></td></div>';
							html	+= '<td style = "padding: 0 0.75rem;">';
							console.log("tatata",userInputStartValue);
							if(userInputStartValue != "") {
								
							html += '<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'" class="control-label form-control form-control-sm user-input" id="'
							+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm
							+ '" value="' + userInputStartValue + '"/ onClick = "printLabel.fieldLabelInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx+'\')" required></div></div></td>'									
							+ '<td class="text-center"><a ' + href + ' class="customLink"><i class="far fa-edit click-edit editButton" ' + onclick + '"></td>'
							+ '</tr>';
							}
							else {
								html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'" class="form-control form-control-sm user-input" id="'
									+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm
									+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx+'\')"/></td>'
									+ '<td class="text-center"><i class="far fa-edit click-edit editButton" style="cursor: pointer;"></td>'
									+ '</tr>';
							}
						}
						else {
							html += '<tr>'
								+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-7">'
								+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
								+ '</div><div class="col-md-2">'
								+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'"></i></td></div>';
							html	+= '<td style = "padding: 0 0.75rem;">';
							if(userInputStartValue != "") {
							html +=	'<input type="text" readonly="readonly" data-toggle="tooltip" data-placement="top" style="height: 23px;" onBlur="printLabel.newTextboVal(\''+printLabel.labelFieldsForSelectedLabel[k].id+'\',\''+userInputStartValue+'\',\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm+'\')" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'" class="control-label form-control form-control-sm user-input" id="'
							+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm
							+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx+'\')"/></td>'									
							+ '<td class="text-center"><a ' + href + ' class="customLink"><i class="far fa-edit click-edit" ' + onclick + '/></a></td>'
							+ '</tr>';
							}
							else {
								html +=	'<input type="text" data-toggle="tooltip" data-placement="top" style="height: 23px;" onBlur="printLabel.newTextboVal(\''+printLabel.labelFieldsForSelectedLabel[k].id+'\',\''+userInputStartValue+'\',\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm+'\')" title="'+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx +'" class="form-control form-control-sm user-input" id="'
									+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.labelApplicationFieldNm
									+ '" value="' + userInputStartValue + '" onClick = "printLabel.fieldLabelInput(\''+printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldHelpTx+'\')"/></td>'
									+ '<td class="text-center"><i class="far fa-edit click-edit"/></a></td>'
									+ '</tr>';
							}
						}
				

				
			}
			html += '</tbody></table>';
			html += '</div>';
			$('#lbDiv').html(html);
			
			
		}
		for (var l = 0; l < printLabel.labelFieldsForSelectedLabel.length; l++) 
		{
			var	html = '<div class="col-md-4 p-1 ml-2">';
			html += '<label for="fieldHelps" class="font-weight-bold" th:text="#{field.helps}">Field Help</label></div>';
			html += '<div class="col-md-12" style="height: 150px; overflow-y: auto;"><textarea name="text" rows="5" cols="10" wrap="soft" class="form-control" id="fieldHelps" value = "'+printLabel.labelFieldsForSelectedLabel[l].labelTypeField.displayFieldHelpTx+'"></textarea></div>';
			html += '</div>';
		}
			
			$('#lbqDiv').html(html);

	}
	this.fieldLabelInput = function(userData) {
		$('#fieldHelps').val(userData);
	}
	this.enableUserInput = function(dataFor,oldVal) {

		var domObj = $('#'+dataFor);
		domObj.prop("readonly", false);
		console.log("*** id ***",domObj.val());

		domObj.focus();
	
	
	}
	this.newTextboVal = function(userInput,oldVal,fieldName) {
		var newVal = $('#'+fieldName).val();
		if(newVal != oldVal && oldVal != "") {
            printLabel.printLoadList.push({
			'labelField':{
				'id':userInput
			},
                   'originalValueTx' : oldVal,
                   'newValueTx' : newVal
     });
            }

		console.log(" + + + + ",printLabel.printLoadList);
	}
	this.search = function() {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		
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
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value
					.trim();
			if (delivery == '' || deliveryLine == '') {
				valid = false;
			} else {
				formData.append('delivery', delivery);
				formData.append('deliveryLine', deliveryLine);
			}
			// document.getElementById('RECWYSearchButton').visible
			$('#RECWYSearchButton').hide();

		} else if (searchLabelTypeCode == 'RECWY') {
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
			var result = JSON.parse(xhr.response);
			printLabelResult = [];
			/*printLabelResult.push(printed);*/
			if(result.dateCodeList) {
				for (i=0; i<result.dateCodeList.length; i++) {
					var eachRowRslt = result.dateCodeList[i];
					eachRowRslt['uid'] = i+1;
					eachRowRslt['printed'] = printLabel.printed;
					console.log("cccccc",printLabel.printed);
					printLabelResult.push(eachRowRslt);
				//	printLabelResult.push(printLabel.printed);
					
				}
			//	printLabelResult.push(printed);
			//	printablelabels = [];
			}
			

			// printLabelResult = result;

			if (result.errorMessages) {
				var errorMessage = '';
				for (var i = 0; i < result.errorMessages.length; i++) {
					errorMessage += result.errorMessages[i] + "<br/>";
				}
				if(result.openJob != null) {
					openJobData = result.openJob;
					document.getElementById('errorMessage').innerHTML = "<a href='#'>" +errorMessage +"</a>";
					document.getElementById('errorMessageDiv').style.display = '';
					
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
				} else if (searchLabelTypeCode == 'RECWY') {
					printLabel.searchResultRECWY(result);
				} else if (searchLabelTypeCode == 'INBND') {
					printLabel.searchResultINBND(result);
				}
			}
		};
		xhr.send(formData);
		return false;
	}

	this.drawDCListTable = function(printLabelResult) {
		console.log('Data for drawing table',printLabelResult);
		printLabel.dateCodeListTable.clear();
		
		
		
		
	}
	this.searchResultDOSHC = function(result) {
		document.getElementById('shcUrl').href = result.shcUrl + result.shc;
		document.getElementById('shcUrl').innerHTML = result.shc;
		document.getElementById('shcText').innerHTML = '';
		var shcText = '';
		openJob = result.openJob;
	//	printLabel.selectedLabelDataId = "";
		if (result.labelNoteList) {
			for (var s = 0; s < result.labelNoteList.length; s++) {
				if (shcText != '')
					shcText += '<br>';
				shcText += "<label style='font-weight:bold;padding-right:5px;'>"
						+ document.getElementById('rpm.label.note').value
						+ ":</label>" + result.labelNoteList[s];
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
			for (var c = 0; c < result.ciiList.length; c++) {
				var link = document.createElement("a");
				link.setAttribute("href", result.shcUrl + result.ciiList[c]);
				link.setAttribute("target", "_blank");
				link.setAttribute("style", "padding-left: 5px;");
				link.innerHTML = result.ciiList[c];
				document.getElementById('ciiUrlSpan').appendChild(link);
			}
			document.getElementById('ciiUrlLabel').display = '';
		}

		document.getElementById('shcDiv').style.display = '';
		var labelListDiv = '';
		labelData = [];
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		var flag = false;
		if (result.labelList.length == 1) {
			flag = true;
		}
	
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
					if($('#quantVal').val() != undefined || $('#quantVal').val() != null)
						{
						quantity = $('#quantVal').val();
						}
					else
						{
						quantity = 1;
						}
					labeldataValues.push({
						id: result.labelList[l].id,
						name: result.labelList[l].name,
						packagingTypeName: result.labelList[l].packagingTypeList[0].packagingTypeName,
						quantity: quantity
					})

			if (flag) {

				labelData
						.push({
						name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" checked="true" class="custom-control-input radiochecked" id="'+result.labelList[l].id+'"/>' 
						+ '<label class="custom-control-label font-weight-bold" for="'+result.labelList[l].id+'">'+result.labelList[l].name+'</label></div>',
							packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
						quantity : quantity
						});
				selectedLabelDataId = result.labelList[l].id;
				}
			else{
				labelData
						.push({
					name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" class="custom-control-input radiochecked" id="'+result.labelList[l].id+'" onclick = "printLabel.getSelectedId(\''+result.labelList[l].id+'\')"/>' 
					+ '<label class="custom-control-label font-weight-bold" for="'+result.labelList[l].id+'">'+result.labelList[l].name+'</label></div>',
							packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
					quantity : quantity
						});
			}
		}
		// printLabel.drawlabelDataTable(labeldataValues);
		console.log('selected id',printLabel.selectedLabelDataId);
		if (result.labelList) {
			printLabel.labelListTable.clear();
			printLabel.labelListTable.rows.add(labelData);

			printLabel.labelListTable.order([ 0, "asc" ]);
			printLabel.labelListTable.draw();
			
		}
		

		if (result.dateCodeList) {

			console.log("structure", openJob,selectedLabelDataId);

			console.log("structure", openJob);


			printLabel.dateCodeListTable.clear();
			for(var i = 0 ; i < printLabelResult.length ; i++)
			{
				if(openJob != null && openJob.jobLoadList != null){
					for(var j = 0; j < openJob.jobLoadList.length; j++ ) {
						if(openJob.jobLoadList[j].loadId == printLabelResult[i].loadId && openJob.jobLoadList[j].pieceIdentifierCd == printLabelResult[i].pieceIdentifier) {
							if(openJob.jobLoadList[j].jobLoadLabelList != null) {
							for(var k = 0; k < openJob.jobLoadList[j].jobLoadLabelList.length; k++) {
								if(selectedLabelDataId != null && openJob.jobLoadList[j].jobLoadLabelList[k].labelId == selectedLabelDataId) {
									printLabelResult[i].printed = true;
								}
							}
							}
						}
					}
				}else {
					console.log("JOB LOAD IS EMPTY");
				}
			/*if(openJob.loadId == printLabelResult[i].loadId && openJob.*/
			
			}
			printLabel.dateCodeListTable.rows.add(printLabelResult);
		//	

			printLabel.dateCodeListTable.order([ 0, "asc" ]);
			printLabel.dateCodeListTable.draw();
			
			document.getElementById('dateCodeListDiv').style.display = '';
			$("#dateCodeListTable tbody tr").css('cursor', 'pointer');
			if (!result.rpmOrderFl) {
				$('#SearchLoadIdText').hide();
				$('#LoadIdSearch').hide();
			} else {
				$('#SearchLoadIdText').show();
				$('#LoadIdSearch').show();
			}

			// show/hide load ID column if not RPM
			printLabel.dateCodeListTable.column(0).visible(result.rpmOrderFl);

		}
		if (result.labelFieldsByLabel) {
			console.log("LABELSFOR",result);
			printLabel.labelFieldsByLabel = result.labelFieldsByLabel;
		}

		document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}
	
	this.getSelectedId = function(id) {
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		selectedLabelDataId = id;
		var printedLoads = [];
		for(var i = 0 ; i < printLabelResult.length ; i++)
		{
			if(openJob != null && openJob.jobLoadList != null){
				for(var j = 0; j < openJob.jobLoadList.length; j++ ) {
					if(openJob.jobLoadList[j].loadId == printLabelResult[i].loadId && openJob.jobLoadList[j].pieceIdentifierCd == printLabelResult[i].pieceIdentifier) {
						if(openJob.jobLoadList[j].jobLoadLabelList != null) {
						for(var k = 0; k < openJob.jobLoadList[j].jobLoadLabelList.length; k++) {
							if(selectedLabelDataId != null && openJob.jobLoadList[j].jobLoadLabelList[k].labelId == selectedLabelDataId) {
								//printLabelResult[i].printed = true;
								printedLoads.push(i);
								
							}
							
						}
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
		console.log('onchanging radio',selectedLabelDataId ,id);
		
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
		$('#labelFieldDiv').hide();
		$('#labelPrintDiv').hide();
		$('#inbndLabel').show();
		$('#waybilldiv').show();
	//	printLabel.labelList = result.labelList;
		printLabel.labelListWaybill = '';
		// loop over the labels and added them to the screen
		for (var l = 0; l < result.labelList.length; l++) {
			 if (result.labelList.length < 2) {
				 printLabel.labelListWaybill +=  result.labelList[l].id;
				 console.log("value in waybill",result.labelList[l].id,result.labelList[l].name);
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
				console.log("value in inbnd",result.labelList[l].id,result.labelList[l].name);
			}
		}

		$('#inbndLabel').show();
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
			console.log("----sure data---",dataset);
			$.ajax({
			    url: '/label/saveJobLoad',
			    type: 'POST',
			    data: JSON.stringify(dataset),
			    contentType: 'application/json',
			    dataType: 'json',
			    async: false,
			    success: function(result) {
			       console.log('--- val --',result);
			       openJob = result.openJob;
			    }
			});
		}
		
	this.completePrint = function() {
		
		$('#processingModal').modal('show');
		var formData = new FormData();
		var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value
					.trim();
			console.log(delivery,deliveryLine);
		if (delivery == '' || deliveryLine == '') {
			valid = false;
		} else {
			formData.append('deliveryNo', delivery);
			formData.append('deliveryLineNo', deliveryLine);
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

	this.print = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		// document.getElementById('dcErrorMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
		var searchLabelTypeCode = document
				.getElementById('searchLabelTypeCode').options[document
				.getElementById('searchLabelTypeCode').selectedIndex].value;
		var labelIdList = [];
		var formData = new FormData();
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			formData.append('delivery',document.getElementById('delivery').value.trim());
			formData.append('deliveryLine', document.getElementById('deliveryLine').value.trim());
		} else if (searchLabelTypeCode == 'RECWY') {
			// No additional data is required
		} else if (searchLabelTypeCode == 'INBND') {
			// No additional data is required
		} else {
			document.getElementById('printErrorMessage').innerHTML = 'Print is not ready yet for label type ' + searchLabelTypeCode;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}
		
		var dcPackageList = [];
		var userInputList = [];
		if (searchLabelTypeCode == 'DOSHC') {
		dcPackageList
				.push({
					"packageNumber" : 1,
					"dateCode" : printLabel.metaData[0].DateCode,
					"lotCode" : printLabel.metaData[0].LotCode,
					"coo" : printLabel.metaData[0].COO,
					"quantity" : printLabel.labelDetailsPerPackageGrp.printLabelByLoad[0].printLabelByLoadHeader['loadQty'],
					"loadId": printLabel.metaData[0].LoadId
				});
		}
		formData.append('printer',
				document.getElementById('labelPrinter').value.trim());
		
		// may need changes based on discussion
		formData.append('labelsPerPackage', 1);
		formData.append('totalPackages', 1);
		formData.append('dcPackageListJSON', JSON.stringify(dcPackageList));
		
		/*var labelName = $('#labelname').value;
		var eachitem = labeldataValues.filter(function(eachrow) {
			return (labelName == eachrow.name);
		});*/
		if (searchLabelTypeCode == 'DOSHC') {
			labelIdList.push(printLabel.selectedLabelId);
		} else if (searchLabelTypeCode == 'RECWY') {
			labelIdList.push(printLabel.labelListWaybill);
			
		}
			// No additional data is required
		 else if (searchLabelTypeCode == 'INBND') {
			labelIdList.push(printLabel.labelListInbnd);
		}
		else{
			console.log("No Labels");
		}
		//labelIdList.push(printLabel.selectedLabelId);
		formData.append('labelIdListJSON', JSON.stringify(labelIdList));
		var elements = document.querySelectorAll('.user-input');
		Array.prototype.forEach.call(elements, function(el, i) {

			userInputList.push({
				"name" : el.id,
				"value" : el.value
			});

		});
		formData.append('userInputListJSON', JSON.stringify(userInputList));
		
		general.setCookie('labelPrinter', document
				.getElementById('labelPrinter').value.trim(), 365);
		general.setCookie('labelTypeCode', searchLabelTypeCode, 365);

		$('#processingModal').modal('show');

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
					successMessage += result.successMessages[i] + "<br/>";
				}
				document.getElementById('printSuccessMessage').innerHTML = successMessage;
				document.getElementById('printSuccessMessageDiv').style.display = '';

				var searchLabelTypeCode = document
						.getElementById('searchLabelTypeCode').options[document
						.getElementById('searchLabelTypeCode').selectedIndex].value;
				
				if (searchLabelTypeCode == 'RECWY' || searchLabelTypeCode == 'INBND') {
					document.getElementById('totalPackages').value = 1;
					$('#labelFieldDiv').hide();
					// clear input fields
					var elements = document.querySelectorAll('.user-input');
					Array.prototype.forEach.call(elements, function(el, i) {
						el.value = '';
					});
					}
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
					/*if($('#labelListTable tr').length != 2)
					{
					$('.radiochecked').prop("checked", false);
					}*/
				}
			}
		};
		xhr.send(formData);
		printLabel.printedValue(printLabel.metaData[0].uid);
		console.log(" data ",printLabelResult);
		$('#dateCodeListDiv').show();
		printLabel.dateCodeListTable.clear();
		printLabel.dateCodeListTable.rows.add(printLabelResult);
		printLabel.dateCodeListTable.draw();
		printLabel.dataset[0].labelPrintAuditList = printLabel.printLoadList;
		printLabel.fillJobLoad(printLabel.dataset);
		//printLabel.printLoadList.NewValue = $('')
		console.log('printLoadList',printLabel.printLoadList);
		
		//printLabel.fillAuditTable();
		printLabel.printLoadList = [];
		return false;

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
				$('#labelPrintDiv').hide();
				$('#labelFieldDiv').hide();
				document.getElementById('printSuccessMessageDiv').style.display = 'none';
				document.getElementById('printErrorMessageDiv').style.display = 'none';
				if (options[i].value == 'DOSHC') {
					$('#DOSHCSearchButton').show();
				if($('#DOSHCinbndSearchButton').show())
					{
					$('#DOSHCinbndSearchButton').hide();
					}
				$('#inbndLabel').hide();
				$('#DOSHCDiv').show();
			}
				else {
					$('#DOSHCinbndSearchButton').show();
					$('#inbndLabel').hide();
					$('#DOSHCDiv').hide();
					}}
				/*else {
				$('#DOSHCinbndSearchButton').show();
				$('#DOSHCDiv').hide();
			//	document.getElementById(options[i].value + 'Div').style.display = 'none';
			}*/
	}
}
	this.searchWaybill = function() {
		$('#inbndLabel').show();
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'INBND')
			{
			//$('#wayBill').hide();
			$('#waybilldiv').hide();
			}
		else {
			$('#waybilldiv').show();
		}
		
	}
}
var printLabel = new PrintLabel();