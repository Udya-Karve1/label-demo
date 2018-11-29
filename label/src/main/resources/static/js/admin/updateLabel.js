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
		
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		var searchLabelTypeValue = '';
		if (searchLabelTypeCode == 'DOSHC') searchLabelTypeValue = document.getElementById('searchShc').value.trim()
		var searchLabelName = document.getElementById('searchLabelName').value.trim();
		
		if (searchLabelName == '' && searchLabelTypeValue == '') {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		var formData = new FormData();
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		formData.append('searchLabelTypeValue', searchLabelTypeValue);
		formData.append('searchLabelName', searchLabelName);
		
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