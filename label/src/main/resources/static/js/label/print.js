$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', printLabel.search);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});

	document.getElementById('delivery').focus();
});

PrintLabel = function() {
	
	this.search = function() {
		
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		
		var formData = new FormData();
		var valid = true;
		
		var labelPrinter = document.getElementById('labelPrinter').value.trim();
		if (labelPrinter == '') valid = false;
		
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value.trim();
			if (delivery == '' || deliveryLine == '') valid = false;
		}

		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/printLabelSearch', true);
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
}
var printLabel = new PrintLabel();