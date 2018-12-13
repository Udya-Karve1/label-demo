$(document).ready(function(){
	document.getElementById('DOSHCSearchButton').addEventListener('click', printLabel.search);
	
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
		document.getElementById('specialInstructionsDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		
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

    				document.getElementById('shcUrl').href = result.shcUrl;
    				document.getElementById('shcUrl').innerHTML = result.shc;
					document.getElementById('shcText').innerHTML = result.shcText;
					document.getElementById('shcDiv').style.display = '';
					
					if (result.specialInstructions) {
						document.getElementById('specialInstructionsBody').innerHTML = result.specialInstructions;
						document.getElementById('specialInstructionsDiv').style.display = '';
					}
					
					document.getElementById('totalQuantity').value = result.totalQuantity;
					document.getElementById('labelsPerPackage').value = 1;
					document.getElementById('totalPackages').value = 1;
					
					var labelListDiv = '';
					// loop over the labels and added them to the screen
					for (var l=0;l<result.labelList.length;l++) {
						//if (l > 0) labelListDiv += "<br>";
						labelListDiv += "<div class='custom-control custom-checkbox'>" +
		        			"<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='label-" + result.labelList[l].id + "' checked>" +
		        			"<label class='custom-control-label' for='label-" + result.labelList[l].id + "'>" + result.labelList[l].name + "</label>" +
		        			"</div>";
					}
					document.getElementById('labelListDiv').innerHTML = labelListDiv;
					document.getElementById('labelFieldDiv').style.display = '';
    			}
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var printLabel = new PrintLabel();