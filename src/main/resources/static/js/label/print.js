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
		document.getElementById('shcDiv').style.display = 'none';
		
		var formData = new FormData();
		var valid = true;
		
		var labelPrinter = document.getElementById('labelPrinter').value.trim();
		if (labelPrinter == '') valid = false;
		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.label.printer').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			var delivery = document.getElementById('delivery').value.trim();
			var deliveryLine = document.getElementById('deliveryLine').value.trim();
			if (delivery == '' || deliveryLine == '') {
				valid = false;
			} else {
				formData.append('delivery', delivery);
				formData.append('deliveryLine', deliveryLine);
			}
		}

		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/printLabelSearch', true);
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
    		} else {
    			var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
    			if (searchLabelTypeCode == 'DOSHC') {
    				var shcText = '';
    				if (result.deliveryBySHC) {
    					if (result.deliveryBySHC.shctext1 && result.deliveryBySHC.shctext1 != '') shcText += result.deliveryBySHC.shctext1;
    					if (result.deliveryBySHC.shctext2 && result.deliveryBySHC.shctext2 != '') shcText += '<br>' + result.deliveryBySHC.shctext2;
    					if (result.deliveryBySHC.shctext3 && result.deliveryBySHC.shctext3 != '') shcText += '<br>' + result.deliveryBySHC.shctext3;
    					if (shcText != '') document.getElementById('shcBody').innerHTML = shcText;
    					document.getElementById('shcDiv').style.display = '';
    				}
    			}
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var printLabel = new PrintLabel();