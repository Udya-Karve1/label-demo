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
	
	updateLabel.labelTypeFieldTable = $('#labelTypeFieldTable').DataTable( {
		"order": [[ 1, "asc" ]],
    	"columnDefs": [ 
    		//{"targets": 0, "data": "labelTypeFieldId", "visible": false, "searchable": false},
	        {"targets": 0, "data": "selected", "render": function (data, type, row, meta) {
					var checked = '';
					if (data == 'Y') checked = 'checked';
	        		return "<div class='custom-control custom-checkbox'>" +
	        			"<input type='checkbox' value='Y' class='custom-control-input' id='selected-" + row.labelTypeFieldId + "' " + checked + ">" +
	        			"<label class='custom-control-label' for='selected-" + row.labelTypeFieldId + "'>&nbsp;</label>" +
	        			"</div>";
	        	}
	        },
    		{"targets": 1, "data": "labelApplicationFieldNm"},
    		{"targets": 2, "data": "dataRequiredFl", "render": function (data, type, row, meta) {
				var yesChecked = '';
				var noChecked = 'checked';
				if (data == 'Y') yesChecked = 'checked'; else noChecked = 'checked';
            	return "<div class='custom-control custom-radio custom-control-inline'>" +
            		"<input type='radio' value='Y' id='dataRequiredFlYes" + row.labelTypeFieldId + "' name='dataRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input' " + yesChecked + ">" +
            		"<label class='custom-control-label' for='dataRequiredFlYes" + row.labelTypeFieldId + "'>Yes</label>" +
            		"</div>" +
            		"<div class='custom-control custom-radio custom-control-inline'>" +
            		"<input type='radio' value='N' id='dataRequiredFlNo" + row.labelTypeFieldId + "' name='dataRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input' " + noChecked + ">" +
            		"<label class='custom-control-label' for='dataRequiredFlNo" + row.labelTypeFieldId + "'>No</label>" +
            		"</div>";
	        	}
	        },
    		{"targets": 3, "data": "userInputRequiredFl", "render": function (data, type, row, meta) {
				var yesChecked = '';
				var noChecked = '';
				if (data == 'Y') yesChecked = 'checked'; else noChecked = 'checked';
            	return "<div class='custom-control custom-radio custom-control-inline'>" +
            		"<input type='radio' value='Y' id='userInputRequiredFlYes" + row.labelTypeFieldId + "' name='userInputRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input' " + yesChecked + ">" +
            		"<label class='custom-control-label' for='userInputRequiredFlYes" + row.labelTypeFieldId + "'>Yes</label>" +
            		"</div>" +
            		"<div class='custom-control custom-radio custom-control-inline'>" +
            		"<input type='radio' value='N' id='userInputRequiredFlNo" + row.labelTypeFieldId + "' name='userInputRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input' " + noChecked + ">" +
            		"<label class='custom-control-label' for='userInputRequiredFlNo" + row.labelTypeFieldId + "'>No</label>" +
            		"</div>";
	        	}
	        },
    		{"targets": 4, "data": "fieldMaxOccurrenceQt", "render": function (data, type, row, meta) {
	            	return "<input type='text' id='fieldMaxOccurrenceQt-" + row.labelTypeFieldId + "' value='" + data + "' maxlength='2' class='form-control col-md-4 form-control-sm'>";
	        	}
	        }
        ]
    } );
	
	/*
    		{"targets": 3, "data": "userInputRequiredFl", "render": function (data, type, row, meta) {
    				var yesCheck = '';
    				var noCheck = '';
    				if (data == 'Yes') yesCheck = 'checked' else noCheck = 'checked';
	            	return "<div class='custom-control custom-radio'>" +
	            		"<input type='radio' id='userInputRequiredFlYes" + row.labelTypeFieldId + "' name='userInputRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input' " + yesCheck + ">" +
	            		"<label class='custom-control-label' for='userInputRequiredFlYes" + row.labelTypeFieldId + "'>Yes</label>" +
	            		"</div>" +
	            		"<div class='custom-control custom-radio'>" +
	            		"<input type='radio' id='userInputRequiredFlNo" + row.labelTypeFieldId + "' name='userInputRequiredFl" + row.labelTypeFieldId + "' class='custom-control-input'> " + noCheck + ">" +
	            		"<label class='custom-control-label' for='userInputRequiredFlNo" + row.labelTypeFieldId + "'>No</label>" +
	            		"</div>";
	        	}
	        },
	 */
	//"defaultContent": "<input type='checkbox' class='custom-control-input'>"
	//"defaultContent": "<button>Click</button>"
	//"defaultContent": "<div class='custom-control custom-checkbox'><input type='checkbox' class='custom-control-input' id='labelFieldSelected' name='labelFieldSelected'><label class='custom-control-label'>aaa</label></div>"
});

UpdateLabel = function() {
	
	var labelTypeFieldTable;
	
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
		document.getElementById('updateLabelTypeId').selectedIndex = 0;
		updateLabel.labelTypeFieldTable.clear().draw();
		$('#updateLabelModal').modal('show');
	}
	
	this.saveUpdateLabel = function() {
		document.getElementById('errorMessage').innerHTML = 'Save not ready yet';
		document.getElementById('errorMessageDiv').style.display = '';
		$('#updateLabelModal').modal('hide');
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