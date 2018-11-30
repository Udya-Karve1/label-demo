$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateLabel.search);
	document.getElementById('addNewLabelButton').addEventListener('click', updateLabel.displayAddNewLabelModal);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
});

UpdateLabel = function() {
	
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
		
		document.getElementById('errorMessage').innerHTML = 'Not ready yet';
		document.getElementById('errorMessageDiv').style.display = '';
	}
}
var updateLabel = new UpdateLabel();