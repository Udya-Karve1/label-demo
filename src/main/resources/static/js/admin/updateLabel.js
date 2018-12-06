$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateLabel.search);
	document.getElementById('addNewLabelButton').addEventListener('click', updateLabel.displayAddNewLabelModal);
	
	document.getElementById('saveUpdateLabelButton').addEventListener('click', updateLabel.saveUpdateLabel);
	document.getElementById('updateLabelTypeId').addEventListener("change", updateLabel.loadLabelTypeFields);
	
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
	
	// labelTypeFieldTable - START
	updateLabel.labelTypeFieldTable = $('#labelTypeFieldTable').DataTable( {
		order: [[ 1, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, className: "text-center", data: "selected", 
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
    		{targets: 1, data: "labelApplicationFieldNm"},
    		{targets: 2, className: "text-center ", data: "dataRequiredFl", 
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
    		{targets: 3, className: "text-center", data: "userInputRequiredFl"},
    		{targets: 4, data: "fieldMaxOccurrenceQt", 
	        	render: function (data, type, row, meta) {
	        		if (type === 'display' || type === 'filter') {
	        			return "<input type='text' id='fieldMaxOccurrenceQt-" + row.labelTypeFieldId + "' value='" + data + "' maxlength='2' class='form-control col-md-4 form-control-sm editor-fieldMaxOccurrenceQt'>";
	        		} 
	        		return data; // this will be used for sorting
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
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	updateLabel.labelTypeFieldTable.on('change', 'input.editor-dataRequiredFl', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTypeFieldTable.row(rowTR).data();
		rowData.dataRequiredFl = $(this).prop('checked') ? 'Y' : 'N';
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	updateLabel.labelTypeFieldTable.on('change', 'input.editor-fieldMaxOccurrenceQt', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateLabel.labelTypeFieldTable.row(rowTR).data();
		rowData.fieldMaxOccurrenceQt = $(this).prop('value');
		updateLabel.labelTypeFieldTable.row(rowTR).data(rowData).draw(false);
    } );
	// labelTypeFieldTable - END
});

UpdateLabel = function() {
	
	var labelTypeFieldTable;
	var label;
	
	this.search = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		
		var formData = new FormData();
		formData.append('searchLabelTypeId', document.getElementById('searchLabelTypeId').options[document.getElementById('searchLabelTypeId').selectedIndex].value);
		formData.append('searchLabelMapTypeId', document.getElementById('searchLabelMapTypeId').options[document.getElementById('searchLabelMapTypeId').selectedIndex].value);
		formData.append('searchLabelName', document.getElementById('searchLabelName').value.trim());
		formData.append('searchLabelMapTypeValue', document.getElementById('searchLabelMapTypeValue').value.trim());
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateLabelSearch', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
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
		$("#updateLabelForm").removeClass('was-validated');
		$('#updateLabelModal').modal('show');
	}
	
	this.saveUpdateLabel = function() {
		
	    var form = $("#updateLabelForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
		var labelTypeId = document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value;
		var labelNm = document.getElementById('updateLabelName').value.trim();

		var labelFields = [];
		updateLabel.labelTypeFieldTable.rows().eq(0).each(function (index) {
			var rowData = updateLabel.labelTypeFieldTable.row(index).data();
			if (rowData.selected == 'Y') {
				labelFields.push({
		    		labelTypeFieldId: rowData.labelTypeFieldId,
		    		fieldMaxOccurrenceQt: rowData.fieldMaxOccurrenceQt,
		    		dataRequiredFl: rowData.dataRequiredFl
	        	});
			}
		});
		document.getElementById('updateLabelErrorMessage').innerHTML = labelFields;
		document.getElementById('updateLabelErrorMessageDiv').style.display = '';
	}
	
	this.loadLabelTypeFields = function() {
		var labelTypeId = document.getElementById('updateLabelTypeId').options[document.getElementById('updateLabelTypeId').selectedIndex].value;
		if (labelTypeId == '') {
			updateLabel.labelTypeFieldTable.clear().draw();
		} else {
			var formData = new FormData();
			formData.append('labelTypeId', labelTypeId);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/loadLabelTypeFields', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				updateLabel.labelTypeFieldTable.clear();
				var result = JSON.parse(xhr.response);
				for (var i = 0; i < result.labelTypeFieldList.length; i++) {
			    	var data = {
			    		labelTypeFieldId: result.labelTypeFieldList[i].id,
			    		labelApplicationFieldNm: result.labelTypeFieldList[i].labelApplicationFieldNm,
			    		userInputRequiredFl: result.labelTypeFieldList[i].userInputRequiredFl,
			    		fieldMaxOccurrenceQt: 1,
			    		selected: 'N',
			    		dataRequiredFl: 'N'
		        	}
			    	updateLabel.labelTypeFieldTable.row.add(data).draw(false);
				}
			};
			xhr.send(formData);
			return false;
		}
		return false;
	}
}
var updateLabel = new UpdateLabel();