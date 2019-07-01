var printLabelResult = [];
var printablelabels = [];
$(document)
		.ready(
				function() {
				
					document.getElementById('addDcPackageButton')
							.addEventListener('click', printLabel.addDcPackage);

					document.getElementById('DOSHCSearchButton')
							.addEventListener('click', printLabel.search);
					document.getElementById('DOSHCClearButton')
							.addEventListener('click', printLabel.clearAll);
					document.getElementById('RECWYSearchButton')
							.addEventListener('click', printLabel.search);
					document.getElementById('printButton').addEventListener(
							'click', printLabel.print);
					document.getElementById('searchLabelTypeCode').addEventListener("change", printLabel.searchLabelTypeCodeChange);
					// document.getElementById('addDcPackageButton').addEventListener('click',
					// printLabel.addDcPackage);
					// document.getElementById('savePrintLabelEditButton').addEventListener('click',
					// printLabel.savePrintLabelEdit);
					// document.getElementById('chckHead').addEventListener('click',printLabel.checkAll);
					document.getElementById('searchLabelTypeCode').addEventListener("change", printLabel.searchLabelTypeCodeChange);
					general.setInputFilter(document
							.getElementById("deliveryLine"), function(value) {
						return /^\d*$/.test(value);
					});
					general.setInputFilter(document
							.getElementById("labelsPerPackage"),
							function(value) {
								return /^\d*$/.test(value);
							});
					general.setInputFilter(document
							.getElementById("totalPackages"), function(value) {
						return /^\d*$/.test(value);
					});

					general.setInputFilter(document
							.getElementById("dcPackageNumber"),
							function(value) {
								return /^\d*$/.test(value);
							});
					general.setInputFilter(document
							.getElementById("dcQuantity"), function(value) {
						return /^\d*$/.test(value);
					});
					/*
					 * document.getElementById('savePrintLabelEditButton').addEventListener('click',
					 * printLabel.savePrintLabelEdit);
					 */
					general.addEnterEvent('labelPrinter', printLabel.search);
					general.addEnterEvent('delivery', printLabel.search);
					general.addEnterEvent('deliveryLine', printLabel.search);

					/*
					 * general.addEnterEvent('dcPackageNumber',
					 * printLabel.addDcPackage);
					 * general.addEnterEvent('dcDateCode',
					 * printLabel.addDcPackage);
					 * general.addEnterEvent('dcLotCode',
					 * printLabel.addDcPackage);
					 * general.addEnterEvent('dcQuantity',
					 * printLabel.addDcPackage);
					 */

					$('#processingModal').modal({
						keyboard : false, // block escape from hiding modal
						show : false, // do not show modal in this call
						backdrop : 'static' // do not hide modal when user
											// clicks screen
					});

					document.getElementById('delivery').focus();
					document.getElementById('totalPackages').addEventListener(
							"change", printLabel.totalPackagesChange);

					$('#chckHead').click(function(event) {
						$('.chckbody:checkbox').prop('checked', this.checked);
					});

					$("#submitButton")
							.click(
									function() {

										// reset the logger
										$('#log').empty();
										var form = $("#dcPackageForm");
										if (form[0].checkValidity() === false) {
											form.addClass('was-validated');
											return;
										}
										var val = '';
										var array = [];
										var dataset = [];
										var loadIdPack='';

										$.each(
														$('.chckbody:checked'),
														function() {
															var chkval = $(this)
																	.val();
															var eachitem = printLabelResult
																	.filter(function(eachrow) {
																		return (chkval == eachrow.uid);
																	});
		
																printablelabels.push(eachitem[0]);
															console.log(printLabelResult.loadId,"YEHHHHHHHHHH",printLabelResult.dateCode);
															dataset
																	.push({
																		packageNumber : 1,
																		loadId : eachitem[0].loadId,
																		dateCode : eachitem[0].dateCode,
																		lotCode : eachitem[0].lotCode,
																		coo : eachitem[0].coo,
																		quantity : eachitem[0].quantity,
																		billToCustomer : eachitem[0].billToCustomer,
																		shipToCustomer : eachitem[0].shipToCustomer
																	});
														});
										
											printLabel.dcPackageTable.clear();

											printLabel.dcPackageTable.rows.add(dataset);
											
											printLabel.dcPackageTable.order([ 0, "asc" ]);
											printLabel.dcPackageTable.draw();
											//document.getElementById('dcPackageDiv').style.display = '';
											$("#dcPackageTable tbody tr").css('cursor', 'pointer');
											
											loadIdPack = dataset[0].loadId;
											if(loadIdPack != null){
											
											// show/hide load ID column if not RPM
											printLabel.dcPackageTable.column(1).visible(true);
											}
											
									});

					// packageQuantityTable - START
					printLabel.packageQuantityTable = $('#packageQuantityTable')
							.DataTable(
									{
										paging : false,
										ordering : false,
										info : false,
										searching : false,
										language : {
											url : "/getDatatableLanguage"
										},
										order : [ [ 0, "asc" ] ],
										columnDefs : [
												{
													targets : 0,
													className : "text-center",
													data : "packageNumber"
												},
												{
													targets : 1,
													data : "packageQuantity",
													render : function(data,
															type, row, meta) {
														if (type === 'display'
																|| type === 'filter') {
															return "<input type='text' id='packageQuantity-"
																	+ row.packageNumber
																	+ "' value='"
																	+ data
																	+ "' class='form-control col-md-4 form-control-sm editor-packageQuantity' required>"
																	+ "<div class='invalid-feedback alert alert-danger mb-0 p-2'>"
																	+ document
																			.getElementById('enter.value').value
																	+ "</div>";
														}
														return data; // this
																		// will
																		// be
																		// used
																		// for
																		// sorting
													}
												},
												{
													targets : 2,
													data : "packageWeight",
													render : function(data,
															type, row, meta) {
														if (type === 'display'
																|| type === 'filter') {
															return "<input type='text' id='packageWeight-"
																	+ row.packageNumber
																	+ "' value='"
																	+ data
																	+ "' class='form-control col-md-5 form-control-sm editor-packageWeight' required>"
																	+ "<div class='invalid-feedback alert alert-danger mb-0 p-2'>"
																	+ document
																			.getElementById('enter.value').value
																	+ "</div>";
														}
														return data; // this
																		// will
																		// be
																		// used
																		// for
																		// sorting
													}
												} ],
										rowCallback : function(row, data) {
											// Set the value of the field
											$('input.editor-packageQuantity',
													row).prop('value',
													data.packageQuantity);
											$('input.editor-packageWeight', row)
													.prop('value',
															data.packageWeight);
											// You have to set input filter here
											// because it seems to remove it
											// after an edit check
											var packageQuantity = document
													.getElementById("packageQuantity-"
															+ data.packageNumber);
											if (packageQuantity)
												general
														.setInputFilter(
																packageQuantity,
																function(value) {
																	return /^\d*$/
																			.test(value);
																}); // Only
																	// numeric
																	// for
																	// package
																	// quantity
										},
										footerCallback : function(row, data,
												start, end, display) {
											var api = this.api(), data;
											var total = 0;
											printLabel.packageQuantityTable
													.rows()
													.eq(0)
													.each(
															function(index) {
																var rowData = printLabel.packageQuantityTable
																		.row(
																				index)
																		.data();
																total += (rowData.packageQuantity * 1);
															});
											$(api.column(1).footer()).html(
													total);
										}
									});
					var table = document.getElementById("dateCodeListTable");

					printLabel.packageQuantityTable
							.on(
									'change',
									'input.editor-packageQuantity',
									function() {
										var rowTR = $(this).closest('tr');
										var rowData = printLabel.packageQuantityTable
												.row(rowTR).data();
										rowData.packageQuantity = $(this).prop(
												'value');
										printLabel.packageQuantityTable.row(
												rowTR).data(rowData)
												.draw(false);
									});
					printLabel.packageQuantityTable.on('change',
							'input.editor-packageWeight', function() {
								var rowTR = $(this).closest('tr');
								var rowData = printLabel.packageQuantityTable
										.row(rowTR).data();
								rowData.packageWeight = $(this).prop('value');
								printLabel.packageQuantityTable.row(rowTR)
										.data(rowData).draw(false);
							});
					// packageQuantityTable - END

					// packageQuantityTable - START
					printLabel.dateCodeListTable = $('#dateCodeListTable').DataTable(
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
													targets : 0,
													data : "loadId"
												},
												{
													targets : 1,
													data : "dateCode",
													orderable : false								
												},
												{
													targets : 2,
													data : "lotCode",
													orderable : false								
														
												},
												{
													targets : 3,
													data : "coo",
													orderable : false								
												},
												{
													targets : 4,
													data : "quantity",
													orderable : false								
												},
												{
													targets : 5,
													data : "billToCustomer",
													orderable : false								
												},
												{
													targets : 6,
													data : "shipToCustomer",
													orderable : false								
												},
												{
													targets : 7,
													className : "text-center",
													orderable : false,
													data : "uid",
													render : function(data,
															type, row, meta) {
														return '<input type="checkbox" value="'
																+ data
																+ '" class = "chckbody" />';
													}
												}

										]

									});

				/*	$('#dateCodeListTable tbody').on('click','tr',function() {
										var data = printLabel.dateCodeListTable																.row(this).data();
										if (document.getElementById('dcDateCode'))
											document
													.getElementById('dcDateCode').value = data.dateCode;
										if (document
												.getElementById('dcLotCode'))
											document
													.getElementById('dcLotCode').value = data.lotCode;
										if (document
												.getElementById('dcQuantity'))
											document
													.getElementById('dcQuantity').value = data.quantity;
										if (document.getElementById('COO_AUTO')
												&& printLabel.cooAuto) {
											var cooStartValue = '';
											for (var c = 0; c < printLabel.cooList.length; c++) {
												if (printLabel.cooList[c]
														.indexOf('(' + data.coo
																+ ')') > -1) {
													cooStartValue = printLabel.cooList[c];
												}
											}
											printLabel.cooAuto
													.val(cooStartValue);
										}
										if (document
												.getElementById('dcCooAuto')) {
											var cooStartValue = '';
											for (var c = 0; c < printLabel.cooList.length; c++) {
												if (printLabel.cooList[c]
														.indexOf('(' + data.coo
																+ ')') > -1) {
													cooStartValue = printLabel.cooList[c];
												}
											}
											document.get
											printLabel.dcCooAuto
													.val(cooStartValue);
										}
									});*/
					// dateCodeListTable - END

					// dcPackageTable - START
					printLabel.dcPackageTable = $('#dcPackageTable')							
							.DataTable(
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
													className : "text-center",
													data : "packageNumber"
												},
												{
													targets : 1,
													data : "loadId",
													visible : false,
													orderable : false
													
												},
												{
													targets : 2,
													data : "dateCode",
													orderable : false
												},
												{
													targets : 3,
													data : "lotCode",
													orderable : false
												},
												{
													targets : 4,
													className : "text-center",
													data : "coo",
													orderable : false
												},
												{
													targets : 5,
													data : "quantity",
													orderable : false
												},
												{
													targets : 6,
													data : "billToCustomer",
													orderable : false
												},
												{
													targets : 7,
													data : "shipToCustomer",
													orderable : false
												},
												{
													targets : 8,
													className : "text-center",
													orderable : false,
													data : "id",
													render : function(data,
															type, row, meta) {
														return "<i class='far fa-edit click-edit' style='cursor: pointer;' />";
													}
												} ,
												{
													targets : 9,
													className : "text-center",
													orderable : false,
													data : "id",
													render : function(data,
															type, row, meta) {
														return "<i class='far fa-trash-alt click-map-trash' style='cursor: pointer;' />";
													}
												}
												]
									});

					printLabel.dcPackageTable.on('click', 'i.click-map-trash',
							function() {
								printLabel.dcPackageTable.row(
										$(this).closest('tr')).remove().draw();
							});
					printLabel.dcPackageTable.on('click', 'i.click-edit',
							function() {
								var rowTR = $(this).closest('tr');
								
								printLabel.getPrintData(rowTR);

							});

					// dcPackageTable - END

					document.getElementById('labelPrinter').value = general
							.getCookie('labelPrinter');
					var labelTypeCode = general.getCookie('labelTypeCode');
					if (labelTypeCode && labelTypeCode != '') {
						document.getElementById('searchLabelTypeCode').value = labelTypeCode;
					}
					printLabel.searchLabelTypeCodeChange();

					printLabel.loadCooAutocomplete();
				});

PrintLabel = function() {

	var packageQuantityTable;
	var dateCodeListTable;
	var dcPackageTable;
	var labelList;
	var mslList;
	var cooList;
	var dcCooAuto;
	var cooAuto;

	this.clearAll = function() {
		printLabel.clear();
		document.getElementById("delivery").value = '';
		document.getElementById("deliveryLine").value = '';
	}
	this.getPrintData = function(rowTR) {
		
		var cellData = printLabel.dcPackageTable.column( 1 ).data();
		console.log("VALUES     ",$('#dcPackageTable thead tr').text() );
		document.getElementById('dcPackageNumber1').value = rowTR[0].cells[0].innerText;
		if($('#dcPackageTable thead tr').text().indexOf('Load ID')>= 0)
			{
			document.getElementById('dcLoadId').value = rowTR[0].cells[1].innerText;
			document.getElementById('dcDateCode1').value = rowTR[0].cells[2].innerText;
			document.getElementById('dcLotCode1').value = rowTR[0].cells[3].innerText;
			document.getElementById('dcCooAuto1').value = rowTR[0].cells[4].innerText;
			document.getElementById('dcQuantity1').value = rowTR[0].cells[5].innerText;
			document.getElementById('dcBillToCust').value = rowTR[0].cells[6].innerText;
			document.getElementById('dcShipToCust').value = rowTR[0].cells[7].innerText;
			}
		else{
		document.getElementById('dcDateCode1').value = rowTR[0].cells[1].innerText;
		document.getElementById('dcLotCode1').value = rowTR[0].cells[2].innerText;
		document.getElementById('dcCooAuto1').value = rowTR[0].cells[3].innerText;
		document.getElementById('dcQuantity1').value = rowTR[0].cells[4].innerText;
		document.getElementById('dcBillToCust').value = rowTR[0].cells[5].innerText;
		document.getElementById('dcShipToCust').value = rowTR[0].cells[6].innerText;
		}
		$("#EditPrintModalForm").removeClass('was-validated');
		$('#EditPrintModal').modal('show');
	}
	
	/*this.sortTableLabel() = function(){
		var table, rows, switching, i, x, y, shouldSwitch;
		  table = document.getElementById("dateCodeListTable");
		  switching = true;
		  
		  while (switching) {
		    //start by saying: no switching is done:
		    switching = false;
		    rows = table.rows;
		    
		    for (i = 1; i < (rows.length - 1); i++) {
		      //start by saying there should be no switching:
		      shouldSwitch = false;
		      
		      x = rows[i].getElementsByTagName("TD")[0];
		      y = rows[i + 1].getElementsByTagName("TD")[0];
		      //check if the two rows should switch place:
		      if (x.innerHTML.toLowerCase() > y.innerHTML.toLowerCase()) {
		        //if so, mark as a switch and break the loop:
		        shouldSwitch = true;
		        break;
		      }
		    }
		    if (shouldSwitch) {
	
		      rows[i].parentNode.insertBefore(rows[i + 1], rows[i]);
		      switching = true;
		    }
		  }
		
	}*/
	
	this.savePrintLabelEdit = function() {
		// var rowData = printLabel.dcPackageTable.row(rowTR).data();
		
		var dataT = [];
		var idx = 0;
		var dcPackageNumber1 = document
		.getElementById('dcPackageNumber1').value;;
var dateCode = document
		.getElementById('dcDateCode1').value;
var loadId = document.getElementById('dcLoadId').value;
var lotCode = document
		.getElementById('dcLotCode1').value;
var coo = document
		.getElementById('dcCooAuto1').value;
var quantity = document
		.getElementById('dcQuantity1').value;
		// printablelabels
var billToCustomer = document.getElementById('dcBillToCust').value;
var shipToCustomer = document.getElementById('dcShipToCust').value;
//printLabel.packageQuantityTable.clear();
		printLabelResult.map(function(eachrow) {
			if(eachrow.loadId == loadId) {
				eachrow.loadId = loadId;
				eachrow.dateCode = dateCode;
				eachrow.lotCode = lotCode;
				eachrow.coo = coo;
				eachrow.quantity = quantity;
				
				eachrow.billToCustomer = billToCustomer;
				eachrow.shipToCustomer = shipToCustomer
			}
			else{
				eachrow.dateCode = dateCode;
				eachrow.lotCode = lotCode;
				eachrow.coo = coo;
				eachrow.quantity = quantity;
				
				eachrow.billToCustomer = billToCustomer;
				eachrow.shipToCustomer = shipToCustomer
			}
			$('#EditPrintModal').modal('hide');
		})

//		if(document.getElementById('dcDateCode1').value == printablelabels[])
		
		//printLabel.dcPackageTable.draw with new row
		printLabel.dcPackageTable.clear();
		for (i = 0; i < printablelabels.length; i++) {
			var row = {
					packageNumber : 1,
					loadId : printablelabels[i].loadId,
					dateCode : printablelabels[i].dateCode,
					lotCode : printablelabels[i].lotCode,
					coo : printablelabels[i].coo,
					quantity : printablelabels[i].quantity,
					billToCustomer : printablelabels[i].billToCustomer,
					shipToCustomer : printablelabels[i].shipToCustomer
				}
			printLabel.dcPackageTable.row.add(row);
		}
		
		
		
		

		// printLabel.dcPackageTable.order([ 0, "asc" ]);
		printLabel.dcPackageTable.draw();
		/*
		 * printLabel.dcPackageTable.row.add(dataT);
		 * printLabel.dcPackageTable.draw(false);
		 */
	}

	this.clear = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		document.getElementById('dcErrorMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';
		document.getElementById('packageQuantityTable').style.display = 'none';
		document.getElementById('dcPackageDiv').style.display = 'none';
		document.getElementById("dcPackageForm").reset();
	}

	this.search = function() {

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
		//	document.getElementById('RECWYSearchButton').visible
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

			var result = JSON.parse(xhr.response);
			printLabelResult = [];
			if(result.dateCodeList) {
				for (i=0; i<result.dateCodeList.length; i++) {
					var eachRowRslt = result.dateCodeList[i];
					eachRowRslt['uid'] = i+1;
					printLabelResult.push(eachRowRslt);
				}
			}
//			printLabelResult = result;
			
			if (result.errorMessages) {
				var errorMessage = '';
				for (var i = 0; i < result.errorMessages.length; i++) {
					errorMessage += result.errorMessages[i] + "<br/>";
				}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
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
	
	

	this.searchResultDOSHC = function(result) {
	//	document.getElementById('RECWYSearchButton').style.display= '';
		document.getElementById('quantityDiv').style.display = '';
		document.getElementById('labelToPrintPerPackageDiv').style.display = '';
		document.getElementById('shcUrl').href = result.shcUrl + result.shc;
		document.getElementById('shcUrl').innerHTML = result.shc;
		document.getElementById('shcText').innerHTML = '';
		var shcText = '';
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

		document.getElementById('totalQuantity').value = result.totalQuantity;
		document.getElementById('labelsPerPackage').value = 1;
		document.getElementById('totalPackages').value = 1;

		if (result.dcPerPackage) {
			printLabel.dcPackageTable.clear();
			if (result.rpmOrderFl && result.dateCodeList) {
				document.getElementById('totalPackages').value = result.dateCodeList.length;
				/*for (var d = 0; d < result.dateCodeList.length; d++) {
					var data = {
						packageNumber : d + 1,
						dateCode : result.dateCodeList[d].dateCode,
						lotCode : result.dateCodeList[d].lotCode,
						coo : result.dateCodeList[d].coo,
						quantity : result.dateCodeList[d].quantity
					}
					printLabel.dcPackageTable.row.add(data);
				}*/
			}
			printLabel.dcPackageTable.order([ 0, "asc" ]);
			printLabel.dcPackageTable.draw();
			document.getElementById('dcPackageDiv').style.display = '';
		}
		if (result.packageWeightRequired || !result.dcPerPackage) {
			printLabel.packageQuantityTable.column(2).visible(
					result.packageWeightRequired); // show/hide weight column
													// if it is needed
			printLabel.totalPackagesChange();
			document.getElementById('packageQuantityTable').style.display = '';
		}

		var labelListDiv = '';
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		var flag = false;
		if (result.labelList.length == 1) {
			flag = true;
		}
		for (var l = 0; l < result.labelList.length; l++) {
			var eachLabel = result.labelList[l]
			var packageTypeList = '';
			if (eachLabel.packagingTypeList
					&& (0 < eachLabel.packagingTypeList.length)) {
				eachLabel.packagingTypeList.forEach(function(eachType) {

					packageTypeList += eachType.packagingTypeName + ', ';
					packageTypeList = packageTypeList.slice(0, -2);

				});
			}

			labelListDiv += '<div class="row"><div class="col-md-4"><div class="custom-control custom-checkbox">';
			if (flag) {

				labelListDiv += "<input type='checkbox' value='Y' checked='true' class='custom-control-input editor-selected' id='label-"
						+ result.labelList[l].id
						+ "'>"
						+ "<label class='custom-control-label' for='label-"
						+ result.labelList[l].id
						+ "'>"
						+ result.labelList[l].name
						+ "</label>"
						+ "</div></div>"
						+ '<div class="col-md-8">'
						+ packageTypeList + '</div>' + '</div>';
			} else {
				labelListDiv += "<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='label-"
						+ result.labelList[l].id
						+ "'>"
						+ "<label class='custom-control-label' for='label-"
						+ result.labelList[l].id
						+ "'>"
						+ result.labelList[l].name
						+ "</label>"
						+ "</div></div>"
						+ '<div class="col-md-8">'
						+ packageTypeList + '</div>' + '</div>';
			}
			// }
		}

		document.getElementById('labelListDiv').innerHTML = labelListDiv;

		// add field that user needs to add data for
		var cooFound = false;
		var mslFound = false;
		var cooStartValue = '';
		var userInputFieldDiv = '';
		if (result.userInputLabelFieldList) {
			for (var u = 0; u < result.userInputLabelFieldList.length; u++) {
				var fieldId = result.userInputLabelFieldList[u].labelTypeField.labelApplicationFieldNm;
				var displayFieldNm = result.userInputLabelFieldList[u].labelTypeField.displayFieldNm;
				if ('COO_CODE' == fieldId || 'COO_NAME' == fieldId) {
					if (!cooFound) {
						cooFound = true;
						userInputFieldDiv += "<div class='form-group row m-0 mb-1'>";
						userInputFieldDiv += "<label for='COO_AUTO' class='font-weight-bold col-md-6  text-right'>"
								+ displayFieldNm + "</label>";
						userInputFieldDiv += "<input type='text' id='COO_AUTO' class='form-control form-control-sm col-md-5 user-input'";
						if (result.userInputLabelFieldList[u].userInputStartValue
								&& result.userInputLabelFieldList[u].userInputStartValue != '') {
							for (var c = 0; c < printLabel.cooList.length; c++) {
								if (printLabel.cooList[c]
										.indexOf('('
												+ result.userInputLabelFieldList[u].userInputStartValue
												+ ')') > -1) {
									cooStartValue = printLabel.cooList[c];
								}
							}
						}
						if (result.userInputLabelFieldList[u].dataRequiredFl == 'Y')
							userInputFieldDiv += " required";
						userInputFieldDiv += ">";
						userInputFieldDiv += "<div class='invalid-feedback alert alert-danger m-2 ml-3 mr-3'>"
								+ document.getElementById('enter.value').value
								+ "</div>";
						userInputFieldDiv += "<input type='hidden' id='COO_AUTO_VALUE'>";
						userInputFieldDiv += "</div>";
					}
				} else if ('MSL_CODE' == fieldId
						|| 'MSL_EXPOSED_HOURS' == fieldId) {
					printLabel.mslList = result.mslList;
					if (!mslFound) {
						mslFound = true;
						userInputFieldDiv += "<div class='form-group row m-0 mb-1'>";
						userInputFieldDiv += "<label for='MSL_DROP' class='font-weight-bold col-md-6  text-right'>"
								+ displayFieldNm + "</label>";
						userInputFieldDiv += "<select class='form-control form-control-sm col-md-5 user-input' id='MSL_DROP' ";
						if (result.userInputLabelFieldList[u].dataRequiredFl == 'Y')
							userInputFieldDiv += " required";
						userInputFieldDiv += ">";
						userInputFieldDiv += "<option value=''></option>";
						for (var m = 0; m < result.mslList.length; m++) {
							userInputFieldDiv += "<option value='"
									+ result.mslList[m].code + "'";
							if (result.userInputLabelFieldList[u].userInputStartValue
									&& result.mslList[m].code == result.userInputLabelFieldList[u].userInputStartValue) {
								userInputFieldDiv += " selected";
							}
							userInputFieldDiv += ">" + result.mslList[m].code
									+ "</option>";
						}
						userInputFieldDiv += "</select>";
						userInputFieldDiv += "<div class='invalid-feedback alert alert-danger m-2 ml-3 mr-3'>"
								+ document.getElementById('select.value').value
								+ "</div>";
						userInputFieldDiv += "</div>";
					}
				} else {
					userInputFieldDiv += "<div class='form-group row m-0 mb-1'>";
					userInputFieldDiv += "<label for='"
							+ fieldId
							+ "' class='font-weight-bold col-md-6  text-right'>"
							+ displayFieldNm + "</label>";
					userInputFieldDiv += "<input type='text' id='"
							+ fieldId
							+ "' class='form-control form-control-sm col-md-2 user-input'";
					if (result.userInputLabelFieldList[u].userInputStartValue)
						userInputFieldDiv += " value='"
								+ result.userInputLabelFieldList[u].userInputStartValue
								+ "'";
					if (result.userInputLabelFieldList[u].dataRequiredFl == 'Y')
						userInputFieldDiv += " required";
					userInputFieldDiv += ">";
					userInputFieldDiv += "<div class='invalid-feedback alert alert-danger m-2 ml-3 mr-3'>"
							+ document.getElementById('enter.value').value
							+ "</div>";
					userInputFieldDiv += "</div>";
				}
			}
		}
		document.getElementById('userInputFieldDiv').innerHTML = userInputFieldDiv;

		if (cooFound) {
			printLabel.cooAuto = $("#COO_AUTO").autocomplete({
				source : printLabel.cooList,
				change : function(event, ui) {
					if (!ui.item) {
						$(this).val('');
					}
				}
			});
			if (cooStartValue && cooStartValue != '')
				printLabel.cooAuto.val(cooStartValue);
		}

		if (result.dateCodeList) {
			printLabel.dateCodeListTable.clear();
			printLabel.dateCodeListTable.rows.add(printLabelResult);
			
			printLabel.dateCodeListTable.order([ 0, "asc" ]);
			printLabel.dateCodeListTable.draw();
			document.getElementById('dateCodeListDiv').style.display = '';
			$("#dateCodeListTable tbody tr").css('cursor', 'pointer');
			if(!result.rpmOrderFl) {															
				$('#SearchLoadIdText').hide();
				$('#LoadIdSearch').hide();
			}
			
			// show/hide load ID column if not RPM
			printLabel.dateCodeListTable.column(0).visible(result.rpmOrderFl);
			
			
		}
		
		document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}
	
	this.SearchLoadId = function(){																			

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
		document.getElementById('packageQuantityTable').style.display = 'none';
		document.getElementById('dcPackageDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';
		document.getElementById('quantityDiv').style.display = 'none';
		document.getElementById('labelToPrintPerPackageDiv').style.display = 'none';

		var userInputFieldDiv = '';
		if (result.userInputLabelFieldList) {
			for (var u = 0; u < result.userInputLabelFieldList.length; u++) {
				var fieldId = result.userInputLabelFieldList[u].labelTypeField.labelApplicationFieldNm;
				var displayFieldNm = result.userInputLabelFieldList[u].labelTypeField.displayFieldNm;
				userInputFieldDiv += "<div class='form-group row m-0 mb-1'>";
				userInputFieldDiv += "<label for='" + fieldId
						+ "' class='font-weight-bold col-md-6  text-right'>"
						+ displayFieldNm + "</label>";
				userInputFieldDiv += "<input type='text' id='"
						+ fieldId
						+ "' class='form-control form-control-sm col-md-4 user-input'";
				if (result.userInputLabelFieldList[u].userInputStartValue)
					userInputFieldDiv += " value='"
							+ result.userInputLabelFieldList[u].userInputStartValue
							+ "'";
				if (result.userInputLabelFieldList[u].dataRequiredFl == 'Y')
					userInputFieldDiv += " required";
				userInputFieldDiv += ">";
				userInputFieldDiv += "<div class='invalid-feedback alert alert-danger m-2 ml-3 mr-3'>"
						+ document.getElementById('enter.value').value
						+ "</div>";
				userInputFieldDiv += "</div>";
			}
		}
		document.getElementById('userInputFieldDiv').innerHTML = userInputFieldDiv;

		var labelListDiv = '';
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		for (var l = 0; l < result.labelList.length; l++) {
			// if (l > 0) labelListDiv += "<br>";
			labelListDiv += "<div class='custom-control custom-checkbox'>"
					+ "<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='label-"
					+ result.labelList[l].id + "' checked>"
					+ "<label class='custom-control-label' for='label-"
					+ result.labelList[l].id + "'>" + result.labelList[l].name
					+ "</label>" + "</div>";
		}
		document.getElementById('labelListDiv').innerHTML = labelListDiv;

		document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}

	this.searchResultINBND = function(result) {
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('packageQuantityTable').style.display = 'none';
		document.getElementById('dcPackageDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';
		document.getElementById('quantityDiv').style.display = 'none';
		document.getElementById('labelToPrintPerPackageDiv').style.display = 'none';

		var userInputFieldDiv = '';
		if (result.userInputLabelFieldList) {
			for (var u = 0; u < result.userInputLabelFieldList.length; u++) {
				var fieldId = result.userInputLabelFieldList[u].labelTypeField.labelApplicationFieldNm;
				var displayFieldNm = result.userInputLabelFieldList[u].labelTypeField.displayFieldNm;
				userInputFieldDiv += "<div class='form-group row m-0 mb-1'>";
				userInputFieldDiv += "<label for='" + fieldId
						+ "' class='font-weight-bold col-md-6  text-right'>"
						+ displayFieldNm + "</label>";
				userInputFieldDiv += "<input type='text' id='"
						+ fieldId
						+ "' class='form-control form-control-sm col-md-4 user-input'";
				if (result.userInputLabelFieldList[u].userInputStartValue)
					userInputFieldDiv += " value='"
							+ result.userInputLabelFieldList[u].userInputStartValue
							+ "'";
				if (result.userInputLabelFieldList[u].dataRequiredFl == 'Y')
					userInputFieldDiv += " required";
				userInputFieldDiv += ">";
				userInputFieldDiv += "<div class='invalid-feedback alert alert-danger m-2 ml-3 mr-3'>"
						+ document.getElementById('enter.value').value
						+ "</div>";
				userInputFieldDiv += "</div>";
			}
		}
		document.getElementById('userInputFieldDiv').innerHTML = userInputFieldDiv;

		var labelListDiv = '';
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		for (var l = 0; l < result.labelList.length; l++) {
			// if (l > 0) labelListDiv += "<br>";
			labelListDiv += "<div class='custom-control custom-checkbox'>"
					+ "<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='label-"
					+ result.labelList[l].id + "' checked>"
					+ "<label class='custom-control-label' for='label-"
					+ result.labelList[l].id + "'>" + result.labelList[l].name
					+ "</label>" + "</div>";
		}
		document.getElementById('labelListDiv').innerHTML = labelListDiv;

		document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}

	this.totalPackagesChange = function() {
		if (document.getElementById('packageQuantityTable').style.display == '') {
			var totalQuantity = document.getElementById('totalQuantity').value;
			var totalPackages = document.getElementById('totalPackages').value;

			var qtyPerpackage = Math.floor(totalQuantity / totalPackages);
			var addToLastPackage = totalQuantity
					- (qtyPerpackage * totalPackages);

			printLabel.packageQuantityTable.clear();
			for (var p = 0; p < totalPackages; p++) {
				var packageQuantityData = {
					packageNumber : p + 1,
					packageWeight : '',
					packageQuantity : qtyPerpackage
				}
				if (p + 1 == totalPackages)
					packageQuantityData.packageQuantity += addToLastPackage;
				printLabel.packageQuantityTable.row.add(packageQuantityData);
			}
			printLabel.packageQuantityTable.draw();

			for (var p = 0; p < totalPackages; p++) {
				var packageQuantity = document
						.getElementById("packageQuantity-" + (p + 1));
				if (packageQuantity)
					general.setInputFilter(packageQuantity, function(value) {
						return /^\d*$/.test(value);
					}); // Only numeric for package quantity
			}
		}
	}

	this.print = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('dcErrorMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';

		var form = $("#printForm");
		if (form[0].checkValidity() === false) {
			form.addClass('was-validated');
			return;
		}

		var totalPackages = document.getElementById('totalPackages').value;
		if ((totalPackages * 1) == 0) {
			document.getElementById('printErrorMessage').innerHTML = document
					.getElementById('total.packages.cannot.be.zero').value;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}

		var searchLabelTypeCode = document
				.getElementById('searchLabelTypeCode').options[document
				.getElementById('searchLabelTypeCode').selectedIndex].value;

		var formData = new FormData();

		// Check package data
		var dcPackageList = [];
		if (document.getElementById('dcPackageDiv').style.display == '') {
			var packagesInTable = [];
			var totalPackagesInTable = 0;
			printLabel.dcPackageTable.rows().eq(0).each(function(index) {
				var rowData = printLabel.dcPackageTable.row(index).data();
				dcPackageList.push({
					"packageNumber" : rowData.packageNumber,
					"dateCode" : rowData.dateCode,
					"lotCode" : rowData.lotCode,
					"coo" : rowData.coo,
					"quantity" : rowData.quantity
				});
				var curPackageNumber = (rowData.packageNumber * 1);
				if (curPackageNumber > totalPackagesInTable)
					totalPackagesInTable = curPackageNumber;
				if (packagesInTable.indexOf(curPackageNumber) == -1)
					packagesInTable.push(curPackageNumber);
			});

			if (totalPackagesInTable != totalPackages) {
				document.getElementById('printErrorMessage').innerHTML = document
						.getElementById('package.count.do.not.match').value;
				document.getElementById('printErrorMessageDiv').style.display = '';
				return;
			}
			// Check if there is a missing package
			for (var p = 1; p <= totalPackages; p++) {
				if (packagesInTable.indexOf(p) == -1) {
					document.getElementById('printErrorMessage').innerHTML = document
							.getElementById('data.missing.from.package').value
							+ ' ' + p;
					document.getElementById('printErrorMessageDiv').style.display = '';
					return;
				}
			}
			formData.append('dcPackageListJSON', JSON.stringify(dcPackageList));
		}

		if (document.getElementById('packageQuantityTable').style.display == '') {
			var packageQuantityList = [];
			printLabel.packageQuantityTable.rows().eq(0).each(
					function(index) {
						var rowData = printLabel.packageQuantityTable
								.row(index).data();
						packageQuantityList.push({
							"packageNumber" : rowData.packageNumber,
							"packageWeight" : rowData.packageWeight,
							"packageQuantity" : rowData.packageQuantity
						});
					});
			formData.append('packageQuantityListJSON', JSON
					.stringify(packageQuantityList));
		}

		var labelIdList = [];
		for (var l = 0; l < printLabel.labelList.length; l++) {
			if (document.getElementById('label-' + printLabel.labelList[l].id).checked) {
				labelIdList.push(printLabel.labelList[l].id);
			}
		}
		if (labelIdList.length == 0) {
			document.getElementById('labelsCheckedErrorDiv').style.display = '';
			document.getElementById('printErrorMessage').innerHTML = document
					.getElementById('labelsCheckedError').innerHTML;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}
		formData.append('labelIdListJSON', JSON.stringify(labelIdList));

		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			formData.append('delivery',
					document.getElementById('delivery').value.trim());
			formData.append('deliveryLine', document
					.getElementById('deliveryLine').value.trim());
		} else if (searchLabelTypeCode == 'RECWY') {
			// No additional data is required
		} else if (searchLabelTypeCode == 'INBND') {
			// No additional data is required
		} else {
			document.getElementById('printErrorMessage').innerHTML = 'Print is not ready yet for label type '
					+ searchLabelTypeCode;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}
		formData.append('printer',
				document.getElementById('labelPrinter').value.trim());
		formData.append('labelsPerPackage', document
				.getElementById('labelsPerPackage').value);
		formData.append('totalPackages', document
				.getElementById('totalPackages').value);

		var userInputList = [];
		var elements = document.querySelectorAll('.user-input');
		Array.prototype.forEach.call(elements, function(el, i) {
			if (el.id == 'COO_AUTO') {
				userInputList.push({
					"name" : 'COO_CODE',
					"value" : el.value.substring(el.value.length - 3,
							el.value.length - 1)
				});
				userInputList.push({
					"name" : 'COO_NAME',
					"value" : el.value.substring(0, el.value.length - 5)
				});
			} else if (el.id == 'MSL_DROP') {
				var mslData = null;
				var aaa = el.value;
				for (var m = 0; m < printLabel.mslList.length; m++) {
					if (printLabel.mslList[m].code == el.value)
						mslData = printLabel.mslList[m];
				}
				if (mslData) {
					userInputList.push({
						"name" : 'MSL_CODE',
						"value" : mslData.code
					});
					userInputList.push({
						"name" : 'MSL_NAME',
						"value" : mslData.name
					});
					userInputList.push({
						"name" : 'MSL_EXPOSED_HOURS',
						"value" : mslData.maxExposeHoursAm
					});
				}
			} else {
				userInputList.push({
					"name" : el.id,
					"value" : el.value
				});
			}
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
				if (searchLabelTypeCode == 'RECWY') {
					document.getElementById('totalPackages').value = 1;
					// clear input fields
					var elements = document.querySelectorAll('.user-input');
					Array.prototype.forEach.call(elements, function(el, i) {
						el.value = '';
					});
				}
			}
		};
		xhr.send(formData);
		return false;
	}

	this.addDcPackage = function() {
		document.getElementById('dcErrorMessageDiv').style.display = 'none';

		var form = $("#dcPackageForm");
		if (form[0].checkValidity() === false) {
			form.addClass('was-validated');
			return;
		}

		var cooData = document.getElementById('dcCooAuto').value;
		var coo = cooData.substring(cooData.length - 3, cooData.length - 1);

		var dupFound = 'N';
		printLabel.dcPackageTable
				.rows()
				.eq(0)
				.each(
						function(index) {
							var rowData = printLabel.dcPackageTable.row(index)
									.data();
							if (document.getElementById('dcPackageNumber').value
									.trim() == rowData.packageNumber
									&& document.getElementById('dcDateCode').value
											.trim() == rowData.dateCode
									&& document.getElementById('dcQuantity').value
											.trim() == rowData.quantity
									&& document.getElementById('dcLotCode').value
											.trim() == rowData.lotCode
									&& coo == rowData.coo) {
								dupFound = 'Y';
							}
						});

		if (dupFound == 'Y') {
			document.getElementById('dcErrorMessage').innerHTML = document
					.getElementById('row.already.exist.in.table').value;
			document.getElementById('dcErrorMessageDiv').style.display = '';
			return;
		}

		var data = {
			packageNumber : document.getElementById('dcPackageNumber').value
					.trim(),
			dateCode : document.getElementById('dcDateCode').value.trim(),
			lotCode : document.getElementById('dcLotCode').value.trim(),
			coo : coo,
			quantity : document.getElementById('dcQuantity').value.trim()
		}
		printLabel.dcPackageTable.row.add(data);
		printLabel.dcPackageTable.order([ 0, "asc" ]);
		printLabel.dcPackageTable.draw();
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

	this.searchLabelTypeCodeChange = function() {
		var options = document.getElementById('searchLabelTypeCode');
		for (var i = 0; i < options.length; i++) {
			if (options[i].selected) {
				// if(document.getElementById(options[i].value + 'Div')){
				document.getElementById(options[i].value + 'Div').style.display = '';
				if(options[i].value == 'DOSHC')
					{
					$('#RECWYSearchButton').hide();
					}
				// }
			} else {
				// if(document.getElementById(options[i].value + 'Div')){
				document.getElementById(options[i].value + 'Div').style.display = 'none';
				// }
			}
		}

	}
}
var printLabel = new PrintLabel();