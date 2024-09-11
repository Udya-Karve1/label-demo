var dispVal = '';
var newDispVal = '';
var warehouses = []; //QC#49325
var labelStaticWHSId = ''; //QC#49325
$(document).ready(function(){
	updateLabel.getAllWarehouses(); //QC#49325
	document.getElementById('searchButton').addEventListener('click', updateLabel.search);
	document.getElementById('addNewLabelButton').addEventListener('click', updateLabel.displayAddNewLabelModal);
	
	document.getElementById('saveUpdateLabelButton').addEventListener('click', updateLabel.saveUpdateLabel);
	document.getElementById('saveLabelSerialNoAttrib').addEventListener('click', updateLabel.saveLabelSerialNoAttrib);//QC#49333
	document.getElementById('updateLabelTypeId').addEventListener("change", updateLabel.loadLabelTypeFields);
	document.getElementById('labelMapTypeId').addEventListener("change", updateLabel.loadLabelMapTypeFields); //QC#49325
	
	document.getElementById('addLabelMapButton').addEventListener('click', updateLabel.addLabelMap);
	
	general.addEnterEvent('searchLabelName', updateLabel.search);
	general.addEnterEvent('searchLabelMapTypeValue', updateLabel.search);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#updateLabelModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	// labelTable - START
	//QC#4933 - Added Serial Number column
	updateLabel.labelTable = $('#labelTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
		order: [[ 1, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, data: "labelType.name"},
    		{targets: 1, data: "name"},
    		{targets: 2, className: "text-center", data: "defaultLabelFl"},
    		{targets: 3, className: "text-center", orderable: false, data: {id : "id", labelFieldList : "labelFieldList"},   //QC49333 Added new column
    			render: function (data, type, row, meta) {
    				var labelField= data.labelFieldList;
    				html= "<i class='far fa-edit click-serialNumber' style='display:none' />";
    				for(var i=0;i < labelField.length; i++){
	        			if(labelField[i].labelTypeField.labelApplicationFieldNm == "SERIAL_NUMBER"){
	        				html= "<i class='far fa-edit click-serialNumber' style='cursor: pointer;' />";
	        			}
	        		}
    				return html;
	        	}
	        },
    		{targets: 4, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return "<i class='far fa-edit click-map' style='cursor: pointer;' />";
	        	}
	        },
    		{targets: 5, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return "<i class='far fa-edit click-edit' style='cursor: pointer;' />";
	        	}
	        }
        ]
    } );
	//QC49333 new column added
	updateLabel.labelTable.on('click', 'i.click-serialNumber', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTable.row(rowTR).data();
		document.getElementById('serialNumberAttrib').innerHTML = rowData.name;
		updateLabel.getSerialNumber(rowData.id);
    } );
	updateLabel.labelTable.on('click', 'i.click-map', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTable.row(rowTR).data();
		document.getElementById('labelMapLabelName').innerHTML = rowData.name;
		updateLabel.getLabelMap(rowData.id);
    } );
	updateLabel.labelTable.on('click', 'i.click-edit', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTable.row(rowTR).data();
		updateLabel.getLabel(rowData.id);
    } );
	
	document.getElementById('labelTableDiv').style.display = 'none';
	// labelTable - END
	
	// labelTypeFieldTable - START
	updateLabel.labelTypeFieldTable = $('#labelTypeFieldTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
		order: [[ 1, "asc" ]],
		autoWidth: false,
    	columnDefs: [ 
	        { width: 1,targets: 0, className: "text-center", data: "selected", 
	        	render: function (data, type, row, meta) {
	        		if (type === 'display' || type === 'filter') {
		        		return "<div class='custom-control custom-checkbox'>" +
		        			"<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='selected-" + row.labelTypeFieldId + "'>" +
		        			"<label class='custom-control-label' for='selected-" + row.labelTypeFieldId + "'>&nbsp;</label>" +
		        			"</div>";
	        		}
	        		return data; // this will be used for sorting
	        	}
	        },
    		{ width: 10,targets: 1, data: "labelApplicationFieldNm"},
    		{ width: 2,targets: 2, className: "text-center",data: "dataRequiredFl", 
    			render: function (data, type, row, meta) {
    				if (type === 'display' || type === 'filter') {
			    		return "<div class='custom-control custom-checkbox'>" +
							"<input type='checkbox' value='Y' class='custom-control-input editor-dataRequiredFl' id='dataRequiredFl-" + row.labelTypeFieldId + "'>" +
							"<label class='custom-control-label' for='dataRequiredFl-" + row.labelTypeFieldId + "'>&nbsp;</label>" +
							"</div>";
    				}
    				return data; // this will be used for sorting
    			}
	        },
    		{ width: 2,targets: 3, className: "text-center", data: "userInputRequiredFl"},
    		{width: 500,targets: 4, data: "displayFieldHelpTx", 
	        	render: function (data, type, row, meta) {
	        		dispVal = data;
	        		//if (type === 'display' || type === 'filter') {
	        				return "<input type='text' id='displayFieldHelpTx-" + row.labelTypeFieldId + "' value='" + data + "' maxlength='500' class='form-control col-md-12 form-control-sm editor-displayFieldHelpTx'>";
	        			/*} else {
	        				return '';
	        			}*/
	        }
    		}
        ],
        rowCallback: function (row, data) {
        	// Set the checked state of the checkbox in the table
        	$('input.editor-selected', row).prop('checked', data.selected == 'Y');
        	$('input.editor-dataRequiredFl', row).prop('checked', data.dataRequiredFl == 'Y');
        }
    } );
	
	updateLabel.labelTypeFieldTable.on('change', 'input.editor-selected', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTypeFieldTable.row(rowTR).data();
		rowData.selected = $(this).prop('checked') ? 'Y' : 'N';
		if(rowData.selected == 'Y') {
			
			$('#displayFieldHelpTx-'+rowData.labelTypeFieldId).prop('readonly', false);
		//	$('#displayFieldHelpTx-'+rowData.labelTypeFieldId).prop('readonly', false);
		}
		else{
			$('#displayFieldHelpTx-'+rowData.labelTypeFieldId).prop('readonly', true);
		}
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	updateLabel.labelTypeFieldTable.on('change', 'input.editor-dataRequiredFl', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTypeFieldTable.row(rowTR).data();
		rowData.dataRequiredFl = $(this).prop('checked') ? 'Y' : 'N';
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	
	updateLabel.labelTypeFieldTable.on('change', 'input.editor-displayFieldHelpTx', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTypeFieldTable.row(rowTR).data();
		rowData.displayFieldHelpTx = $(this).prop('value');
		
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	// labelTypeFieldTable - END
	
	// labelMapTable - START
	updateLabel.labelMapTable = $('#labelMapTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
    	columnDefs: [ 
	        {targets: 0, data: "labelMapType.name"},
    		{targets: 1, data: "labelMapValueTx"},
    		{targets: 2, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return "<i class='far fa-trash-alt click-map-trash' style='cursor: pointer;' />";
	        	}
	        }
        ]
    } );
	
	updateLabel.labelMapTable.on('click', 'i.click-map-trash', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelMapTable.row(rowTR).data();
		updateLabel.deleteLabelMap(rowData.id);
    } );
	// labelMapTable - END
});

UpdateLabel = function() {
	
	var labelTable;
	var labelTypeFieldTable;
	var labelMapTable;
	var savedLabel;
	var savedSerialNo;
	var savedLabelId;
	var activePackagingTypes;
	
	this.newTextboxVal = function(fieldId,oldVal) {
			var newVal = $('#'+fieldId).val();
			if(newVal != oldVal) {
				dispVal = newVal;
		} else {
			dispVal = oldVal;
		}
	}
	this.search = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		updateLabel.labelTable.clear();
		document.getElementById('labelTableDiv').style.display = 'none';
		
		var formData = new FormData();
		formData.append('searchLabelTypeId', document.getElementById('searchLabelTypeId').options[document.getElementById('searchLabelTypeId').selectedIndex].value);
		formData.append('searchLabelMapTypeId', document.getElementById('searchLabelMapTypeId').options[document.getElementById('searchLabelMapTypeId').selectedIndex].value);
		formData.append('searchLabelName', document.getElementById('searchLabelName').value.trim());
		formData.append('searchLabelMapTypeValue', document.getElementById('searchLabelMapTypeValue').value.trim());
		formData.append('packagingTypeId', document.getElementById('searchLabelPackagingTypeId').options[document.getElementById('searchLabelPackagingTypeId').selectedIndex].value);
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateLabelSearch', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			if (result.labelList && result.labelList.length > 0) {
				updateLabel.labelTable.rows.add(result.labelList);
				updateLabel.labelTable.order([ 1, "asc" ]);
				updateLabel.labelTable.draw();
				document.getElementById('labelTableDiv').style.display = '';
			}
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.displayAddNewLabelModal = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateLabelErrorMessageDiv').style.display = 'none';
		document.getElementById("updateLabelForm").reset();
		updateLabel.labelTypeFieldTable.clear().draw();
		updateLabel.savedLabel = null;
		$('#processingModal').modal('show');
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getActivePackagingTypes', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('updateLabelErrorMessage').innerHTML = errorMessage;
				document.getElementById('updateLabelErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			//$('#updateLabelModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    		}
    		if(result.packagingTypes){
    			updateLabel.activePackagingTypes = result.packagingTypes;
    			var packagingTypeOptions = '<label class="font-weight-bold">Label Packaging Type</label>';
    			for(var i=0;i < result.packagingTypes.length; i++){
    				//QC#47682 - Changed Label Packaging types to checkbox
    				/*packagingTypeOptions +=  "<div class='custom-control custom-radio'>" +
        			"<input type='radio'  name='labelRadio' value='Y' class='custom-control-input editor-selected' id='packagingType-" + result.packagingTypes[i].id + "'>" +
        			"<label class='custom-control-label' for='packagingType-" + result.packagingTypes[i].id + "'>" + result.packagingTypes[i].packagingTypeName + "</label>" +
        			"</div>" ;*/
    				packagingTypeOptions +=  "<div class='custom-control custom-checkbox'>" +
        			"<input type='checkbox'  name='labelCheckbox' value='Y' class='custom-control-input editor-selected' id='packagingType-" + result.packagingTypes[i].id + "'>" +
        			"<label class='custom-control-label' for='packagingType-" + result.packagingTypes[i].id + "'>" + result.packagingTypes[i].packagingTypeName + "</label>" +
        			"</div>" ;
    			}
    			$("#packagingTypes").html(packagingTypeOptions);
    		}
    		$("#updateLabelForm").removeClass('was-validated');
    		$('#updateLabelModalLabel').text("Add Label");
    		$('#updateLabelModal').modal('show');
		};
		xhr.send();
		
	}
	
	this.saveUpdateLabel = function() {
		$('#updateLabelModal').modal('hide');
		document.getElementById('updateLabelErrorMessageDiv').style.display = 'none';
		$('#updateLabelModal').modal('hide');
	    var form = $("#updateLabelForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    if (updateLabel.savedLabel != null) formData.append('id', updateLabel.savedLabel.id);
	    formData.append('labelType.id', document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value);
	    // QC 41372
	    var labelName=document.getElementById('updateLabelName').value.trim();
	    if(labelName.length>4){
	    	var lastFour = labelName.substr(labelName.length - 4);
	    	if(lastFour!='.btw'){
	    		alert("The label name must end with .btw");
		    	return false;
	    	}
	    }else{
	    	alert("The label name must end with .btw");
	    	return false;
	    }
	    // End QC 41372
	    formData.append('name', document.getElementById('updateLabelName').value.trim());
	    formData.append('defaultLabelFl', document.getElementById('defaultLabelFl').checked ? 'Y' : 'N');

		var labelFieldList = [];
		var idx = 0;
		updateLabel.labelTypeFieldTable.rows().eq(0).each(function (index) {
			var rowData = updateLabel.labelTypeFieldTable.row(index).data();
			var newVal = '';
			//formData.append('displayFieldHelpTx',rowData.displayFieldHelpTx?rowData.displayFieldHelpTx:'');
			if (rowData.selected == 'Y') {
				labelFieldList.push({
					"labelTypeField.id": rowData.labelTypeFieldId,
					"displayFieldHelpTx": rowData.displayFieldHelpTx?rowData.displayFieldHelpTx:'',
					"dataRequiredFl": rowData.dataRequiredFl
	        	});
				idx++;
			}
		});
		formData.append('labelFieldListJSON', JSON.stringify(labelFieldList));
		var packagingTypeList = [];
		for(var i = 0;i < updateLabel.activePackagingTypes.length;i++){
			if($("#packagingType-"+updateLabel.activePackagingTypes[i].id).is(':checked')){
				packagingTypeList.push({"id":updateLabel.activePackagingTypes[i].id});
			}
		}
		// QC 41372
		//QC51303 added condition for Manual WHS label
		if((document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value!='41' && packagingTypeList.length==0) && (document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value!='43' && packagingTypeList.length==0)){ //added condition for QC#49325
			alert("Please Select Label Packaging Type");
	    	return false;
		}
		// End QC 41372
		
		//QC#49325 start
		var selectedWhs = [];
		$('#whsCdId :selected').each(function() {			
			selectedWhs.push($(this)[0].id);
		});
		//QC#49325 end
		
		formData.append('packagingTypeListJSON', JSON.stringify(packagingTypeList));
		$('#processingModal').modal('show');
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateLabelSave', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('updateLabelErrorMessage').innerHTML = errorMessage;
				document.getElementById('updateLabelErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			var successMessage = '';
    			updateLabel.labelTypeFieldTable.rows().eq(0).each(function (index) {
    				var rowData = updateLabel.labelTypeFieldTable.row(index).data();
    				var newVal = '';
    				//QC#49333 Message Added
    				if (rowData.selected == 'Y') {
    					if(rowData.labelApplicationFieldNm == "SERIAL_NUMBER"){
    						successMessage += $("#messageForSN").text()+"<br/>";
    					}
    				}
    			});
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
    			updateLabel.search();
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				//QC#49325 start
				if(selectedWhs!=null){
					updateLabel.getLabelIdAndInsertLabelMap(labelName,selectedWhs);					
				}
				//QC#49325 end
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.loadLabelTypeFields = function() {
		var labelTypeId = document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value;
		var ware = ''; // QC#49325
		if (labelTypeId == '') {
			updateLabel.labelTypeFieldTable.clear().draw();
			$('#packagingTypes').show(); // QC#49325
			$('#warehouseMultipledrop').hide(); // QC#49325
		} // QC#49325 start
		else { 
			//QC51303 added condition for Manual WHS label
			if (labelTypeId == '41' || labelTypeId == '43'){			
				$('#packagingTypes').hide();
				ware +='<div class="col-md-4 p-1">';
				ware +='<div class="form-row"><label for="whsCdId" class="font-weight-bold" style="background: #DFDFE5;padding-top: 73px;margin-bottom: inherit;text-align: center;">WHS CD';
				ware +='<br><br> (Hold &lt;Ctrl&gt; key <br> to select multiple)</label><select id="whsCdId" multiple class="form-control col-md-6 mr-3" size="11"><option></option>';
				for (const whs of warehouses[0]){
					ware +='<option id="'+whs.code+'">'+whs.code+'</option>' 
				}
				ware +='</select></div></div> </div></div>';
				$('#warehouseMultipledrop').html(ware);
				$('#warehouseMultipledrop').show();
			}
			else
			{
				$('#packagingTypes').show(); // QC#49325
				$('#warehouseMultipledrop').hide(); // QC#49325
			}
			var formData = new FormData();
			formData.append('labelTypeId', labelTypeId);

			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/loadLabelTypeFields', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				updateLabel.processLabelTypeFields(result.labelTypeFieldList);
			};

			xhr.send(formData);

			return false;
		}  // QC#49325 end
		return false;
	}
		
	this.processLabelTypeFields = function(labelTypeFieldList) {
		updateLabel.labelTypeFieldTable.clear();
		for (var i = 0; i < labelTypeFieldList.length; i++) {
			
			var fieldMaximumOccurrenceQt = 0;
			if (labelTypeFieldList[i].maximumOccurrenceFl == 'Y') fieldMaximumOccurrenceQt = 1;
	    	var data = {
	    		labelTypeFieldId: labelTypeFieldList[i].id,
	    		labelApplicationFieldNm: labelTypeFieldList[i].labelApplicationFieldNm,
	    		userInputRequiredFl: labelTypeFieldList[i].userInputRequiredFl,
	    		maximumOccurrenceFl: labelTypeFieldList[i].maximumOccurrenceFl,
	    		fieldMaximumOccurrenceQt: fieldMaximumOccurrenceQt,
	    		displayFieldHelpTx: labelTypeFieldList[i].displayFieldHelpTx ? labelTypeFieldList[i].displayFieldHelpTx :'',
	    		selected: 'N',
	    		dataRequiredFl: 'N'
        	}
			if (updateLabel.savedLabel != null) {
				for (var f=0;f<updateLabel.savedLabel.labelFieldList.length;f++) {
					if (updateLabel.savedLabel.labelFieldList[f].labelTypeField.id == labelTypeFieldList[i].id) {
						data.selected = 'Y';
						data.fieldMaximumOccurrenceQt = updateLabel.savedLabel.labelFieldList[f].fieldMaximumOccurrenceQt;
				//		data.displayFieldHelpTx = data.displayFieldHelpTx;
						data.displayFieldHelpTx = updateLabel.savedLabel.labelFieldList[f].labelTypeField.displayFieldHelpTx ?updateLabel.savedLabel.labelFieldList[f].labelTypeField.displayFieldHelpTx:'' ;
						data.dataRequiredFl = updateLabel.savedLabel.labelFieldList[f].dataRequiredFl;
						break;
					}
				}
			}
	    	   	
	    	updateLabel.labelTypeFieldTable.row.add(data);
	    	
		}
		updateLabel.labelTypeFieldTable.order([ 1, "asc" ]);
		updateLabel.labelTypeFieldTable.draw();
		updateLabel.labelTypeFieldTable.rows().eq(0).each(function (index) {
			var rowData = updateLabel.labelTypeFieldTable.row(index).data();
		$('#displayFieldHelpTx-'+rowData.labelTypeFieldId).prop('readonly', true);	 
		});
	}
	
	this.getLabel = function(labelId) {
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('labelId', labelId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getLabel', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			updateLabel.labelTypeFieldTable.clear();
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		} else {
    			document.getElementById('errorMessageDiv').style.display = 'none';
    			document.getElementById('successMessageDiv').style.display = 'none';
    			document.getElementById('updateLabelErrorMessageDiv').style.display = 'none';
    			updateLabel.savedLabel = result.label;
    			updateLabel.activePackagingTypes = result.packagingTypes;
    			$('#updateLabelModalLabel').text("Edit Label");
    			document.getElementById('updateLabelName').value = updateLabel.savedLabel.name;
    			document.getElementById('defaultLabelFl').checked = (updateLabel.savedLabel.defaultLabelFl == 'Y' ? true : false);
    			document.getElementById('updateLabelTypeId').value = updateLabel.savedLabel.labelType.id;
    			updateLabel.processLabelTypeFields(result.labelTypeFieldList);
    			// QC53326 start -->
    			var labelTypeId = updateLabel.savedLabel.labelType.id;
    			var checkWarehouse = result.labelMapList;
    			var ware = '';
    			const arr = [];
    			if(labelTypeId == '41' || labelTypeId == '43') //QC51303 added condition for Manual WHS label
    			{
    				for (var x = 0;x < checkWarehouse.length;x++)
    				{
    					arr[x] = checkWarehouse[x].labelMapValueTx;
    				}
    				$('#packagingTypes').hide();
    				ware +='<div class="col-md-4 p-1">';
    				ware +='<div class="form-row"><label for="whsCdId" class="font-weight-bold" style="background: #DFDFE5;padding-top: 73px;margin-bottom: inherit;text-align: center;">WHS CD';
    				ware +='<br><br> (Hold &lt;Ctrl&gt; key <br> to select multiple)</label><select id="whsCdId" multiple class="form-control col-md-6 mr-3" size="11"><option></option>';
    				for (const whs of warehouses[0]){
    					ware +='<option id="'+whs.code+'">'+whs.code+'</option>' 
    				}
    				ware +='</select></div></div> </div></div>';
    				$('#warehouseMultipledrop').html(ware);
    				$('#warehouseMultipledrop').show();
    						var element = document.getElementById('whsCdId');
        					for (var i = 0; i < element.options.length; i++) {
        						element.options[i].selected = arr.indexOf(element.options[i].value) >= 0;
        				}
    				
    			} else {
    				$('#warehouseMultipledrop').hide();
//    				// QC53326 end -->
    			var packagingTypeOptions = '<label class="font-weight-bold">Label Packaging Type</label>';
    			for (var i = 0;i < updateLabel.activePackagingTypes.length;i++){
    				var checkedFlag = false;
    				for(var j = 0;j < updateLabel.savedLabel.packagingTypeList.length; j++){
    					if(updateLabel.activePackagingTypes[i].id == updateLabel.savedLabel.packagingTypeList[j].id){
    						checkedFlag = true;
    					}
    				}
    				
    				if(checkedFlag){
    					
    						//QC#47682 - Changed Label Packaging types to checkbox
    	    				/*packagingTypeOptions +=  "<div class='custom-control custom-radio'>" +
    	        			"<input type='radio' value='Y' name='labelRadio1' checked=true class='custom-control-input editor-selected' id='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" +
    	        			"<label class='custom-control-label' for='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" + updateLabel.activePackagingTypes[i].packagingTypeName + "</label>" +
    	        			"</div>" ;*/
    	    				packagingTypeOptions +=  "<div class='custom-control custom-checkbox'>" +
    	        			"<input type='checkbox' value='Y' name='labelCheckbox1' checked=true class='custom-control-input editor-selected' id='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" +
    	        			"<label class='custom-control-label' for='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" + updateLabel.activePackagingTypes[i].packagingTypeName + "</label>" +
    	        			"</div>" ;
    	    			
    	    			
    				} else {
    					//QC#47682 - Changed Label Packaging types to checkbox
    					/*packagingTypeOptions +=  "<div class='custom-control custom-radio'>" +
	        			"<input type='radio' name='labelRadio1' value='Y'  class='custom-control-input editor-selected' id='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" +
	        			"<label class='custom-control-label' for='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" + updateLabel.activePackagingTypes[i].packagingTypeName + "</label>" +
	        			"</div>" ;*/
    					packagingTypeOptions +=  "<div class='custom-control custom-checkbox'>" +
	        			"<input type='checkbox' name='labelCheckbox1' value='Y' class='custom-control-input editor-selected' id='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" +
	        			"<label class='custom-control-label' for='packagingType-" + updateLabel.activePackagingTypes[i].id + "'>" + updateLabel.activePackagingTypes[i].packagingTypeName + "</label>" +
	        			"</div>" ;
    				}
    			}
    			$("#packagingTypes").html(packagingTypeOptions);
    			$('#packagingTypes').show();
    		}
    			$("#updateLabelForm").removeClass('was-validated');
    			$('#updateLabelModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.getLabelMap = function(labelId) {
		updateLabel.savedLabelId = labelId;
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('labelId', labelId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getLabelMapList', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			updateLabel.labelMapTable.clear();
			var result = JSON.parse(xhr.response);
			
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		} else {
    			document.getElementById('errorMessageDiv').style.display = 'none';
    			document.getElementById('successMessageDiv').style.display = 'none';
    			document.getElementById('labelMapSuccessMessageDiv').style.display = 'none';
    			document.getElementById('labelMapErrorMessageDiv').style.display = 'none';

    			document.getElementById('labelMapTypeId').value = '';
    			document.getElementById('labelMapValueTx').value = '';
    			updateLabel.processLabelMapList(result.labelMapList);
    			
    			$("#labelMapForm").removeClass('was-validated');
    			$('#labelMapModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.processLabelMapList = function(labelMapList) {
		updateLabel.labelMapTable.clear();
		if (labelMapList) updateLabel.labelMapTable.rows.add(labelMapList);
		updateLabel.labelMapTable.draw();
	}
	//QC#49325 start
	this.loadLabelMapTypeFields = function() {
		var warehouselists='';
		if(document.getElementById('labelMapTypeId').options[document.getElementById('labelMapTypeId').selectedIndex].value == '2'){
			$('#labelMapValueText').hide();
			warehouselists +='<label for="whsCd" class="font-weight-bold" >Warehouse';
			warehouselists +='</label><select id="whsCd" class="form-control ">';
			for (const whs of warehouses[0]){
				warehouselists +='<option id="'+whs.id+'">'+whs.code+'</option>' 
			}
			warehouselists +='</select></div></div> ';
			$('#warehousedropdown').html(warehouselists);
			$('#warehousedropdown').show();
		}
		else {
			$('#labelMapValueText').show();	
			$('#warehousedropdown').hide();
		}

		
	}
	//QC#49325 end
	
	this.addLabelMap = function() {
		document.getElementById('labelMapErrorMessageDiv').style.display = 'none';
		document.getElementById('labelMapSuccessMessageDiv').style.display = 'none';
		
	    var form = $("#labelMapForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    formData.append('label.id', updateLabel.savedLabelId);
	    formData.append('labelMapType.id', document.getElementById('labelMapTypeId').options[document.getElementById('labelMapTypeId').selectedIndex].value);
	    //QC#49325 start
	    if(document.getElementById('labelMapTypeId').options[document.getElementById('labelMapTypeId').selectedIndex].value=='1')
	    	formData.append('labelMapValueTx', document.getElementById('labelMapValueTx').value.trim());
	    else
	    	formData.append('labelMapValueTx', document.getElementById('whsCd').value.trim());    
	    //QC#49325 end			
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/insertLabelMap', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('labelMapErrorMessage').innerHTML = errorMessage;
				document.getElementById('labelMapErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#updateLabelModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('labelMapSuccessMessage').innerHTML = successMessage;
				document.getElementById('labelMapSuccessMessageDiv').style.display = '';
				updateLabel.processLabelMapList(result.labelMapList);
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteLabelMap = function(labelMapId) {
		document.getElementById('labelMapErrorMessageDiv').style.display = 'none';
		document.getElementById('labelMapSuccessMessageDiv').style.display = 'none';
	    
	    var formData = new FormData();
	    formData.append('id', labelMapId);
	    formData.append('label.id', updateLabel.savedLabelId);
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteLabelMap', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('labelMapErrorMessage').innerHTML = errorMessage;
				document.getElementById('labelMapErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#updateLabelModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('labelMapSuccessMessage').innerHTML = successMessage;
				document.getElementById('labelMapSuccessMessageDiv').style.display = '';
				updateLabel.processLabelMapList(result.labelMapList);
    		}
		};
		xhr.send(formData);
		return false;
	}
	//QC#49325 start
	this.getAllWarehouses =function() {
			$('#processingModal').modal('show');
			var formData = new FormData();
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/getAllWarehouses', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				warehouses.push(result.warehouseList);
			};
			xhr.send(formData);
			return false;
		}
	this.getLabelIdAndInsertLabelMap =function(labelName,selectedWhs) {

			$('#processingModal').modal('show');			
			var formData = new FormData();
			formData.append('labelName', labelName);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/getWHSLabelId', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.errorMessages) {
	     			var errorMessage = '';
	     			for (var i=0;i<result.errorMessages.length;i++) {
	     				errorMessage += result.errorMessages[i] + "<br/>";
	     			}
	 				document.getElementById('labelMapErrorMessage').innerHTML = errorMessage;
	 				document.getElementById('labelMapErrorMessageDiv').style.display = '';
	     		}
				if (result.successMessages) {
	     			$('#updateLabelModal').modal('hide');
	     			var successMessage = '';
	     			for (var i=0;i<result.successMessages.length;i++) {
	     				successMessage += result.successMessages[i] + "<br/>";
	     			}
	 				document.getElementById('labelMapSuccessMessage').innerHTML = successMessage;
	 				document.getElementById('labelMapSuccessMessageDiv').style.display = '';
	 				labelStaticWHSId=result.staticWHSLabelId;
					updateLabel.insertWarehouseInMap(selectedWhs,labelStaticWHSId);
	     		}
				
			};
			xhr.send(formData);
			return false;
		}
	this.insertWarehouseInMap = function(selectedWhs,labelStaticWHSId) {

		document.getElementById('labelMapErrorMessageDiv').style.display = 'none';
		document.getElementById('labelMapSuccessMessageDiv').style.display = 'none';
	    for (const whs of selectedWhs){
	    	$('#processingModal').modal('show');
	    	   var formData = new FormData();
	   	    formData.append('label.id', labelStaticWHSId);
	   	    formData.append('labelMapType.id','2');
	    	 formData.append('labelMapValueTx', whs);
	    	 var xhr = new XMLHttpRequest();
	 		xhr.open('POST', '/admin/insertLabelMap', true);
	 		xhr.onload = function () {
	 			$('#processingModal').modal('hide');	 			
	 			var result = JSON.parse(xhr.response);	 			
	     		if (result.errorMessages) {
	     			var errorMessage = '';
	     			for (var i=0;i<result.errorMessages.length;i++) {
	     				errorMessage += result.errorMessages[i] + "<br/>";
	     			}
	 				document.getElementById('labelMapErrorMessage').innerHTML = errorMessage;
	 				document.getElementById('labelMapErrorMessageDiv').style.display = '';
	     		}
	     		if (result.successMessages) {
	     			$('#updateLabelModal').modal('hide');
	     			var successMessage = '';
	     			for (var i=0;i<result.successMessages.length;i++) {
	     				successMessage += result.successMessages[i] + "<br/>";
	     			}
	 				document.getElementById('labelMapSuccessMessage').innerHTML = successMessage;
	 				document.getElementById('labelMapSuccessMessageDiv').style.display = '';
	 				updateLabel.processLabelMapList(result.labelMapList);
	     		}
	 		};
	 		xhr.send(formData);
		}		
		return false;	
	}
		
	
	//QC#49325 end
	
	//QC#49333 START
	this.getSerialNumber = function(labelId) {
		updateLabel.savedLabelId = labelId;
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('labelId', labelId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getLabelSerialNoAttrib', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    				errorMessage += result.errorMessages;
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		} else {
    			document.getElementById('errorMessageDiv').style.display = 'none';
    			document.getElementById('successMessageDiv').style.display = 'none';
    			document.getElementById('updateLabelErrorMessageDiv').style.display = 'none';
    			updateLabel.savedSerialNo = result.labelSerialNoAttrib;
    			if(result.labelSerialNoAttrib){
    				document.getElementById('useAlphaPrefix').checked = (updateLabel.savedSerialNo.useAlphaPrefix == 'Y' ? true : false);
        			document.getElementById('nextAlphaToUse').value = updateLabel.savedSerialNo.nextAlphaToUse;
        			document.getElementById('maxSizeOfSn').value = updateLabel.savedSerialNo.maxSizeOfSn;
        			$('#serialNumberModal').modal('show');
    				
    			}else{
    				document.getElementById("serialNumberForm").reset();
    				$('#serialNumberModal').modal('show');	
    			}
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.saveLabelSerialNoAttrib = function() {
		var maxSizeOfSn = document.getElementById('maxSizeOfSn').value.trim();
		if(maxSizeOfSn == "" || maxSizeOfSn <= 0 ){
			alert($("#alertForMaxSizeOfSN").text());
			return;
		}
		var aplhaPrefix = document.getElementById("useAlphaPrefix").checked;
		if(aplhaPrefix){
			if(document.getElementById('nextAlphaToUse').value.trim() == ""){
				alert($("#alertForAlphaToUse").text());
				return;
			}
		}
		
		$('#serialNumberModal').modal('hide');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	    var form = $("#serialNumberForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    formData.append('labelIdS', updateLabel.savedLabelId);
	    formData.append('nextAlphaToUse', document.getElementById('nextAlphaToUse').value.trim());
	    formData.append('maxSizeOfSn', document.getElementById('maxSizeOfSn').value.trim());
	    formData.append('useAlphaPrefix', document.getElementById('useAlphaPrefix').checked ? 'Y' : 'N');
	    if(updateLabel.savedSerialNo != null && updateLabel.savedSerialNo != undefined){
	    	formData.append('id', updateLabel.savedSerialNo.id);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveLabelSerialNoAttrib', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
				document.getElementById('errorMessage').innerHTML = result.errorMessages;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
				document.getElementById('successMessage').innerHTML = result.successMessages;
				document.getElementById('successMessageDiv').style.display = '';
    		}
		};
		xhr.send(formData);
		return false;
	}
	//QC#49333 END
}
var updateLabel = new UpdateLabel();