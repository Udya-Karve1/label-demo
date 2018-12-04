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
	
	updateLabel.labelTypeFieldTable = $('#labelTypeFieldTable').DataTable( {
    	"columnDefs": [ {
	            "targets": 3,
	            "data": null,
	            "defaultContent": "<input type='text' class='form-control' id='maxOccurance' name='maxOccurance'>"
	        }, {
	            "targets": 4,
	            "data": null,
	            "defaultContent": "<div class='custom-control custom-checkbox'><input type='checkbox' class='custom-control-input' id='labelFieldSelected' name='labelFieldSelected'><label class='custom-control-label'>aaa</label></div>"
	        }
        ]
    } );
	//"defaultContent": "<input type='checkbox' class='custom-control-input'>"
	//"defaultContent": "<button>Click</button>"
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
					updateLabel.labelTypeFieldTable.row.add( [
						result.labelTypeFieldList[i].labelApplicationFieldNm,
						'',
						result.labelTypeFieldList[i].userInputRequiredFl,
						''
			        ] ).draw( false );
				}
			};
			xhr.send(formData);
			return false;
		}
		return false;
	}
}
var updateLabel = new UpdateLabel();