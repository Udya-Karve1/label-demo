var printLabelResult = [];
var labelData = [];
var dataset = [];
var eachLabelData = [];
var labeldataValues = [];
$(document).ready(
		function() {

			document.getElementById('DOSHCSearchButton').addEventListener(
					'click', printLabel.search);
			document.getElementById('cancelprintButton').addEventListener(
					'click', printLabel.cancelPrint);
			$('[data-toggle="tooltip"]').tooltip({
				placement : 'top'
			});
			document.getElementById('DOSHCClearButton').addEventListener(
					'click', printLabel.clearAll);
			document.getElementById('printButton').addEventListener('click',
					printLabel.print);
			document.getElementById('cancelButton').addEventListener('click',
					printLabel.cancel);
			general.setInputFilter(document.getElementById("deliveryLine"),
					function(value) {
						return /^\d*$/.test(value);
					});
			document.getElementById('submitButton').addEventListener('click',
					printLabel.submit);
			// $('#submitButton').onClick();
			general.addEnterEvent('labelPrinter', printLabel.search);
			general.addEnterEvent('delivery', printLabel.search);
			general.addEnterEvent('deliveryLine', printLabel.search);
			document.getElementById('completeButton').addEventListener('click',
					printLabel.completePrint);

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
									targets : 1,
									data : "packagingTypeName",
									orderable : false
								},
								{
									targets : 2,
									data : "quantity",
									orderable : false,
									render : function(data, type, row, meta) {
										return '<input type="number" value="'
												+ data
												+ '" class = "" min=1 />';
									}

								} ]

					});
			// packageQuantityTable - START
			printLabel.dateCodeListTable = $('#dateCodeListTable').DataTable(
					{
						paging : false,

						scrollCollapse : true,
						ordering : false,
						info : false,
						searching : false,
						// orderable : false
						language : {
							url : "/getDatatableLanguage"
						},
						order : [ [ 0, "asc" ] ],
						columnDefs : [
								{
									targets : 0,
									className : "text-center",
									orderable : false,
									data : "uid",
									render : function(data, type, row, meta) {
										return '<input type="checkbox" value="'
												+ data
												+ '" class = "chckbody" />';
									}
								}, {
									targets : 1,
									data : "loadId"
								}, {
									targets : 2,
									data : "dateCode",
									orderable : false
								}, {
									targets : 3,
									data : "lotCode",
									orderable : false

								}, {
									targets : 4,
									data : "coo",
									orderable : false
								}, {
									targets : 5,
									data : "quantity",
									orderable : false
								}, {
									targets : 6,
									data : "billToCustomer",
									orderable : false
								}, {
									targets : 7,
									data : "shipToCustomer",
									orderable : false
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
	var labelFieldsByLabel;
	var labelFieldsForSelectedLabel;
	var selectedLabelId;

	this.clearAll = function() {
		printLabel.clear();
		$('#delivery').value = '';
		$('#deliveryLine').value = '';
	}

	this.drawDatatable = function(gridtable, data, order) {
		gridtable.clear();
		gridtable.rows.add(data)

		if (order != undefined && order != '') {
			gridtable.order(order);
		}

		gridtable.draw();
	}
	this.cancelPrint = function() {

		$('#labelPrintDiv').hide();
		$('#labelFieldDiv').show();
		$('#DOSHCSearchButton').show();
		$('#DOSHCClearButton').show();
		$('.chckbody').prop("checked", false);
		$('.radiochecked').prop("checked", false);

	}

	this.clear = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		// document.getElementById('dcErrorMessageDiv').style.display = 'none';
		document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
		document.getElementById('dateCodeListDiv').style.display = 'none';

	}

	this.cancel = function() {
		$('.chckbody').prop("checked", false);
		$('.radiochecked').prop("checked", false);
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
			xhr.onload = function() {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
			}
			xhr.send(formData);
			return false;

		}

	}

	this.submit = function() {
		$('#DOSHCSearchButton').hide();
		$('#DOSHCClearButton').hide();
		var searchLabelTypeCode = $('#searchLabelTypeCode').val();
		var labelPrinter = $('#labelPrinter').val();
		var delivery = $('#delivery').val();
		var deliveryLine = $('#deliveryLine').val();
		var shcUrl = $('#shcUrl').val();
		var labelNamePrint = "";
		dataset = [];
		var localDataset = [];
		var countryCode = "";
		var printLabelByLoadHeader = {};
		// var spreadDetails = [
		// {
		// labelNo : '',
		// loadQty : ''
		// }
		// ]
		printLabel.labelDetailsPerPackageGrp = {
			"labelName" : '',
			"noOfLabel" : '',
			"fieldHelp" : '',
			"printLabelByLoad" : []
		}

		// loop over checked radio button

		$
				.each(
						$('.radiochecked:checked'),
						function() {
							idVal = $(this).attr("id");
							printLabel.selectedLabelId = idVal;
							labelNamePrint = $("label[for='" + idVal + "']")
									.text();
							var eachitem = labeldataValues.filter(function(
									eachrow) {
								return (idVal == eachrow.id);
							});

							printLabel.labelDetailsPerPackageGrp.labelName = $(
									"label[for='" + idVal + "']").text();
							printLabel.labelDetailsPerPackageGrp.noOfLabel = eachitem[0].quantity;
							nooflabeltoprintperpackage = eachitem[0].quantity;

						});

		printLabel.labelFieldsForSelectedLabel = printLabel.labelFieldsByLabel[printLabel.labelDetailsPerPackageGrp.labelName];
		console.log("fields", printLabel.labelFieldsForSelectedLabel);

		// loop over checklist
		$
				.each(
						$('.chckbody:checked'),
						function() {
							var chkval = $(this).val();
							console.log(printLabelResult, "=====");
							var eachitem = printLabelResult.filter(function(
									eachrow) {
								return (chkval == eachrow.uid);
							});
							if (eachitem[0].loadId == undefined
									|| eachitem[0].loadId == null) {
								eachitem[0].loadId = '';
							}

							var printLabelByLoadHeader = {};
							printLabelByLoadHeader['loadId'] = eachitem[0].loadId;
							printLabelByLoadHeader['loadQty'] = eachitem[0].quantity;
							localDataset['printLabelByLoadHeader'] = printLabelByLoadHeader;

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
							printLabel.metadata = [ {
								'COO' : eachitem[0].coo ? eachitem[0].coo : '',
								'DateCode' : eachitem[0].dateCode ? eachitem[0].dateCode
										: '',
								'LotCode' : eachitem[0].lotCode ? eachitem[0].lotCode
										: ''

							}
							/*
							 * { "name":'COO', "value": eachitem[0].coo ?
							 * eachitem[0].coo:'' }, { "name":'DateCode',
							 * "value":eachitem[0].dateCode ?
							 * eachitem[0].dateCode : '' }, { "name":'LotCode',
							 * "value":eachitem[0].lotCode ? eachitem[0].lotCode : '' }, {
							 * "name":'SerialNo', "value":'' },
							 */
							];
							localDataset['metaData'] = printLabel.metadata;
						});

		console.log("first array", printLabel.labelDetailsPerPackageGrp);
		printLabel.labelDetailsPerPackageGrp.printLabelByLoad
				.push(localDataset);
		$('#labelFieldDiv').hide();
		printLabel.createTable();

		$('#labelPrintDiv').show();
		$('#nooflabeltoprintperpackage').val(nooflabeltoprintperpackage);
		$('#labelname').val(labelNamePrint);
		$('#fieldhelp').val(countryCode);

	}

	this.createTable = function() {
		console.log("printLabel.labelDetailsPerPackageGrp",
				printLabel.labelDetailsPerPackageGrp);
		var labelPackageTable = printLabel.labelDetailsPerPackageGrp.printLabelByLoad;
		for (var i = 0; i < labelPackageTable.length; i++) {

			/*
			 * var html = '<div class="col-md-10" id="lbDiv" style="height:
			 * 200px; overflow-y: auto;">';
			 */
			var html = '<table id="labelprintlistTable" class="table table-striped table-bordered compact" cellspacing="0" border="0" cellpadding="0" style="width: 100% !important; border-collapse: collapse;">';
			html += '<thead><tr><th style = "padding: 0 0.75rem;">Label Field Name</th><th style = "padding: 0 0.75rem;">Data to send to label</th></tr>';
			html += '<tr><td style = "padding: 0 0.75rem;">Load: '
					+ labelPackageTable[i].printLabelByLoadHeader.loadId
					+ '</td>';
			html += '<td style = "padding: 0 0.75rem;">Load Qty: '
					+ labelPackageTable[i].printLabelByLoadHeader.loadQty
					+ '</td></tr>';

			for (var k = 0; k < printLabel.labelFieldsForSelectedLabel.length; k++) {
				console
						.log(
								"----FIELDS----",
								printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm);

				var userInputStartValue = printLabel.labelFieldsForSelectedLabel[k].userInputStartValue;
				if (userInputStartValue == null
						|| userInputStartValue == "NODATA"
						|| userInputStartValue == "NULL") {
					userInputStartValue = "";
				}
				html += '<tr>'
						+ ' <td style = "padding: 0 0.75rem;"><div class="row"><div class="col-md-9">'
						+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
						+ '</div><div class="col-md-2">'
						+ '<i class="fas fa-question-circle" data-toggle="tooltip" data-placement="top" title="Tooltip on left"></i></td></div>'
						+ ' <td style = "padding: 0 0.75rem;"><input type="text" class="form-control form-control-sm user-input" id="'
						+ printLabel.labelFieldsForSelectedLabel[k].labelTypeField.displayFieldNm
						+ '" value="' + userInputStartValue + '"/></td>'
						+ '</tr>';

			}
			html += '</thead></table>';
			html += '</div>';
			$('#lbDiv').html(html);

		}
		console.log("====+++++++++++++++++======"
				+ labelPackageTable[0].spreadDetails[0].loadId);
		/*
		 * for(var i = 0; i < labelPackageTable.length ; i++) {
		 * console.log("===================",
		 * labelPackageTable[i].spreadDetails); for(var j = 0; j <
		 * labelPackageTable[i].spreadDetails.length ; j++) { var html = '<div
		 * class = "col-md-4" id="lbqDiv" style="height: 200px; overflow-y:
		 * auto;">'; var html = '<table id="labelprintlistTable" class="table
		 * table-striped table-bordered compact" style="width: 100%
		 * !important;border-collapse: collapse;">'; html += '<thead><tr><th>Label
		 * No</th><th>Qty Of Label<div class="row"><div class="col-md-8"><label
		 * for="spreadQty" class="font-weight-bold">Spread Qty</label></div>';
		 * html += '<div class="col-md-4"><div class="custom-control
		 * custom-checkbox"><input type="checkbox" class="custom-control-input"
		 * id="spreadQty"/>'; html += '<label class="custom-control-label
		 * font-weight-bold" for="spreadQty"></label></div></div></div></th></tr>' + '<tbody
		 * id="spreadBdy"><tr>' + '<td style = "padding: 0 0.75rem;">'+labelPackageTable[i].spreadDetails[j].labelNo+'</td>' + '<td style = "padding: 0 0.75rem;"><input
		 * type="text" class="form-control form-control-sm" id="spreadidq"
		 * value="'+labelPackageTable[i].spreadDetails[j].qty+'"/></td>' + '</tr></tbody>'; }
		 * html += '</thead></table>'; html +='</div>';
		 * $('#lbqDiv').html(html);
		 * 
		 * if ($('#spreadQty').is(":checked")) { $("#spreadidq").show(); } else {
		 * $("#spreadidq").hide(); }
		 * 
		 *  }
		 */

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

			var result = JSON.parse(xhr.response);
			printLabelResult = [];
			if (result.dateCodeList) {
				for (i = 0; i < result.dateCodeList.length; i++) {
					var eachRowRslt = result.dateCodeList[i];
					eachRowRslt['uid'] = $.now();
					printLabelResult.push(eachRowRslt);
				}
				printablelabels = [];
			}

			// printLabelResult = result;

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
		var labelListDiv = '';
		labelData = [];
		printLabel.labelList = result.labelList;
		// loop over the labels and added them to the screen
		var flag = false;
		if (result.labelList.length == 1) {
			flag = true;
		}
		eachLabelData = result.labelList;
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
			labeldataValues
					.push({
						id : result.labelList[l].id,
						name : result.labelList[l].name,
						packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
						quantity : 1
					})

			if (flag) {

				labelData
						.push({
							name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" checked="true" class="custom-control-input radiochecked" id="'
									+ result.labelList[l].id
									+ '"/>'
									+ '<label class="custom-control-label font-weight-bold" for="'
									+ result.labelList[l].id
									+ '">'
									+ result.labelList[l].name
									+ '</label></div>',
							packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
							quantity : /*
										 * '<input type="text"
										 * class="form-control"
										 * id="fieldhelp"/>'
										 */1
						});
			} else {
				labelData
						.push({
							name : '<div class="custom-control custom-radio"><input type="radio" name="labelRadio" class="custom-control-input radiochecked" id="'
									+ result.labelList[l].id
									+ '"/>'
									+ '<label class="custom-control-label font-weight-bold" for="'
									+ result.labelList[l].id
									+ '">'
									+ result.labelList[l].name
									+ '</label></div>',
							packagingTypeName : result.labelList[l].packagingTypeList[0].packagingTypeName,
							quantity : 1
						});
			}
		}
		// printLabel.drawlabelDataTable(labeldataValues);

		if (result.labelList) {
			printLabel.labelListTable.clear();
			printLabel.labelListTable.rows.add(labelData);

			printLabel.labelListTable.order([ 0, "asc" ]);
			printLabel.labelListTable.draw();
		}

		if (result.dateCodeList) {
			console.log("datecodelist", result);
			printLabel.dateCodeListTable.clear();
			printLabel.dateCodeListTable.rows.add(printLabelResult);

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
			printLabel.labelFieldsByLabel = result.labelFieldsByLabel;
		}

		document.getElementById('labelFieldDiv').style.display = '';
		$("#printForm").removeClass('was-validated');
	}
	this.SearchLoadId = function() {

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
		if (result.labelList) {
			printLabel.labelListTable.clear();
			printLabel.labelListTable.rows.add(printLabelResult);

			printLabel.labelListTable.order([ 0, "asc" ]);
			printLabel.labelListTable.draw();
		}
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

		document.getElementById('dateCodeListDiv').style.display = 'none';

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

	this.completePrint = function() {
		$('#processingModal').modal('show');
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
			xhr.open('POST', '/label/completePrint', true);
			xhr.onload = function() {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
			}
			xhr.send(formData);
			return false;

		}
	}

	/*
	 * this.print = function() {
	 * document.getElementById('errorMessageDiv').style.display = 'none';
	 * document.getElementById('successMessageDiv').style.display = 'none';
	 * document.getElementById('dcErrorMessageDiv').style.display = 'none';
	 * document.getElementById('printErrorMessageDiv').style.display = 'none';
	 * document.getElementById('printSuccessMessageDiv').style.display = 'none';
	 * document.getElementById('labelsCheckedErrorDiv').style.display = 'none';
	 * 
	 * var form = $("#printForm"); if (form[0].checkValidity() === false) {
	 * form.addClass('was-validated'); return; }
	 * 
	 * var totalPackages = document.getElementById('totalPackages').value; if
	 * ((totalPackages * 1) == 0) {
	 * document.getElementById('printErrorMessage').innerHTML = document
	 * .getElementById('total.packages.cannot.be.zero').value;
	 * document.getElementById('printErrorMessageDiv').style.display = '';
	 * return; }
	 * 
	 * var searchLabelTypeCode = document
	 * .getElementById('searchLabelTypeCode').options[document
	 * .getElementById('searchLabelTypeCode').selectedIndex].value;
	 * 
	 * var formData = new FormData();
	 *  // Check package data var dcPackageList = []; if
	 * (document.getElementById('dcPackageDiv').style.display == '') { var
	 * packagesInTable = []; var totalPackagesInTable = 0;
	 * printLabel.dcPackageTable.rows().eq(0).each(function(index) { var rowData =
	 * printLabel.dcPackageTable.row(index).data(); dcPackageList.push({
	 * "packageNumber" : rowData.packageNumber, "dateCode" : rowData.dateCode,
	 * "lotCode" : rowData.lotCode, "coo" : rowData.coo, "quantity" :
	 * rowData.quantity }); var curPackageNumber = (rowData.packageNumber * 1);
	 * if (curPackageNumber > totalPackagesInTable) totalPackagesInTable =
	 * curPackageNumber; if (packagesInTable.indexOf(curPackageNumber) == -1)
	 * packagesInTable.push(curPackageNumber); });
	 * 
	 * if (totalPackagesInTable != totalPackages) {
	 * document.getElementById('printErrorMessage').innerHTML = document
	 * .getElementById('package.count.do.not.match').value;
	 * document.getElementById('printErrorMessageDiv').style.display = '';
	 * return; } // Check if there is a missing package for (var p = 1; p <=
	 * totalPackages; p++) { if (packagesInTable.indexOf(p) == -1) {
	 * document.getElementById('printErrorMessage').innerHTML = document
	 * .getElementById('data.missing.from.package').value + ' ' + p;
	 * document.getElementById('printErrorMessageDiv').style.display = '';
	 * return; } } formData.append('dcPackageListJSON',
	 * JSON.stringify(dcPackageList)); }
	 * 
	 * if (document.getElementById('packageQuantityTable').style.display == '') {
	 * var packageQuantityList = [];
	 * printLabel.packageQuantityTable.rows().eq(0).each( function(index) { var
	 * rowData = printLabel.packageQuantityTable .row(index).data();
	 * packageQuantityList.push({ "packageNumber" : rowData.packageNumber,
	 * "packageWeight" : rowData.packageWeight, "packageQuantity" :
	 * rowData.packageQuantity }); });
	 * formData.append('packageQuantityListJSON', JSON
	 * .stringify(packageQuantityList)); }
	 * 
	 * var labelIdList = []; for (var l = 0; l < printLabel.labelList.length;
	 * l++) { if (document.getElementById('label-' +
	 * printLabel.labelList[l].id).checked) {
	 * labelIdList.push(printLabel.labelList[l].id); } } if (labelIdList.length ==
	 * 0) { document.getElementById('labelsCheckedErrorDiv').style.display = '';
	 * document.getElementById('printErrorMessage').innerHTML = document
	 * .getElementById('labelsCheckedError').innerHTML;
	 * document.getElementById('printErrorMessageDiv').style.display = '';
	 * return; } formData.append('labelIdListJSON',
	 * JSON.stringify(labelIdList));
	 * 
	 * formData.append('searchLabelTypeCode', searchLabelTypeCode); if
	 * (searchLabelTypeCode == 'DOSHC') { formData.append('delivery',document.getElementById('delivery').value.trim());
	 * formData.append('deliveryLine', document.getElementById('deliveryLine').value.trim()); } else if
	 * (searchLabelTypeCode == 'RECWY') { // No additional data is required }
	 * else if (searchLabelTypeCode == 'INBND') { // No additional data is
	 * required } else { document.getElementById('printErrorMessage').innerHTML =
	 * 'Print is not ready yet for label type ' + searchLabelTypeCode;
	 * document.getElementById('printErrorMessageDiv').style.display = '';
	 * return; } formData.append('printer',
	 * document.getElementById('labelPrinter').value.trim());
	 * formData.append('labelsPerPackage', document
	 * .getElementById('labelsPerPackage').value);
	 * formData.append('totalPackages', document
	 * .getElementById('totalPackages').value);
	 * 
	 * var userInputList = []; var elements =
	 * document.querySelectorAll('.user-input');
	 * Array.prototype.forEach.call(elements, function(el, i) { if (el.id ==
	 * 'COO_AUTO') { userInputList.push({ "name" : 'COO_CODE', "value" :
	 * el.value.substring(el.value.length - 3, el.value.length - 1) });
	 * userInputList.push({ "name" : 'COO_NAME', "value" : el.value.substring(0,
	 * el.value.length - 5) }); } else if (el.id == 'MSL_DROP') { var mslData =
	 * null; var aaa = el.value; for (var m = 0; m < printLabel.mslList.length;
	 * m++) { if (printLabel.mslList[m].code == el.value) mslData =
	 * printLabel.mslList[m]; } if (mslData) { userInputList.push({ "name" :
	 * 'MSL_CODE', "value" : mslData.code }); userInputList.push({ "name" :
	 * 'MSL_NAME', "value" : mslData.name }); userInputList.push({ "name" :
	 * 'MSL_EXPOSED_HOURS', "value" : mslData.maxExposeHoursAm }); } } else {
	 * userInputList.push({ "name" : el.id, "value" : el.value }); } });
	 * formData.append('userInputListJSON', JSON.stringify(userInputList));
	 * 
	 * general.setCookie('labelPrinter', document
	 * .getElementById('labelPrinter').value.trim(), 365);
	 * general.setCookie('labelTypeCode', searchLabelTypeCode, 365);
	 * 
	 * $('#processingModal').modal('show');
	 * 
	 * var xhr = new XMLHttpRequest(); xhr.open('POST', '/label/print', true);
	 * xhr.onload = function() { $('#processingModal').modal('hide');
	 * 
	 * var result = JSON.parse(xhr.response);
	 * 
	 * if (result.errorMessages) { var errorMessage = ''; for (var i = 0; i <
	 * result.errorMessages.length; i++) { errorMessage +=
	 * result.errorMessages[i] + "<br/>"; }
	 * document.getElementById('printErrorMessage').innerHTML = errorMessage;
	 * document.getElementById('printErrorMessageDiv').style.display = ''; }
	 * else { var successMessage = ''; for (var i = 0; i <
	 * result.successMessages.length; i++) { successMessage +=
	 * result.successMessages[i] + "<br/>"; }
	 * document.getElementById('printSuccessMessage').innerHTML =
	 * successMessage;
	 * document.getElementById('printSuccessMessageDiv').style.display = '';
	 * 
	 * var searchLabelTypeCode = document
	 * .getElementById('searchLabelTypeCode').options[document
	 * .getElementById('searchLabelTypeCode').selectedIndex].value; if
	 * (searchLabelTypeCode == 'RECWY') {
	 * document.getElementById('totalPackages').value = 1; // clear input fields
	 * var elements = document.querySelectorAll('.user-input');
	 * Array.prototype.forEach.call(elements, function(el, i) { el.value = '';
	 * }); } } }; xhr.send(formData); return false; }
	 */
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
		formData.append('delivery',document.getElementById('delivery').value.trim());
		formData.append('deliveryLine', document.getElementById('deliveryLine').value.trim());
		var dcPackageList = [];
		var userInputList = [];
		dcPackageList
				.push({
					"packageNumber" : 1,
					"dateCode" : printLabel.metadata[0].DateCode,
					"lotCode" : printLabel.metadata[0].LotCode,
					"coo" : printLabel.metadata[0].COO,
					"quantity" : printLabel.labelDetailsPerPackageGrp.printLabelByLoad[0].printLabelByLoadHeader['loadQty']
				});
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
		labelIdList.push(printLabel.selectedLabelId);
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
				$('#labelPrintDiv').hide();
				$('#labelFieldDiv').show();
				$('#DOSHCSearchButton').show();
				$('#DOSHCClearButton').show();
				$('.chckbody').prop("checked", false);
				$('.radiochecked').prop("checked", false);
				/*
				 * if (searchLabelTypeCode == 'RECWY') {
				 * document.getElementById('totalPackages').value = 1; // clear
				 * input fields var elements =
				 * document.querySelectorAll('.user-input');
				 * Array.prototype.forEach.call(elements, function(el, i) {
				 * el.value = ''; }); }
				 */
			}
		};
		xhr.send(formData);
		return false;

	}
	this.searchLabelTypeCodeChange = function() {
		var options = document.getElementById('searchLabelTypeCode');
		for (var i = 0; i < options.length; i++) {
			if (options[i].selected) {
				if (document.getElementById(options[i].value + 'Div')) {
					document.getElementById(options[i].value + 'Div').style.display = '';
					if (options[i].value == 'DOSHC') {
						$('#RECWYSearchButton').hide();
					} else {
						$('#RECWYSearchButton').show();

					}

				}
			} else {
				if (document.getElementById(options[i].value + 'Div')) {
					$('#RECWYSearchButton').show();
					document.getElementById(options[i].value + 'Div').style.display = 'none';

				}
			}
		}
	}
}
var printLabel = new PrintLabel();