$(document).ready(function(){
	document.getElementById('DOSHCSearchButton').addEventListener('click', printLabel.search);
	document.getElementById('printButton').addEventListener('click', printLabel.print);
	
	general.setInputFilter(document.getElementById("deliveryLine"), function(value) { return /^\d*$/.test(value); });
	general.setInputFilter(document.getElementById("labelsPerPackage"), function(value) { return /^\d*$/.test(value); });
	general.setInputFilter(document.getElementById("totalPackages"), function(value) { return /^\d*$/.test(value); });
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});

	document.getElementById('delivery').focus();
	document.getElementById('totalPackages').addEventListener("change", printLabel.totalPackagesChange);
	
	// packageQuantityTable - START
	printLabel.packageQuantityTable = $('#packageQuantityTable').DataTable( {
		paging: false,
		ordering: false,
		info: false,
		searching: false,
		language: { url: "/getDatatableLanguage" },
		order: [[ 0, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, className: "text-center", data: "packageNumber"},
    		{targets: 1, data: "packageQuantity", 
	        	render: function (data, type, row, meta) {
	        		if (type === 'display' || type === 'filter') {
	        			return "<input type='text' id='packageQuantity-" + row.packageNumber + "' value='" + data + "' class='form-control col-md-4 form-control-sm editor-packageQuantity' required>";
	        		}
	        		return data; // this will be used for sorting
	        	}
	        }
        ],
        rowCallback: function (row, data) {
        	// Set the value of the field
        	$('input.editor-packageQuantity', row).prop('value', data.packageQuantity);
        },
        footerCallback: function (row, data, start, end, display) {
        	var api = this.api(), data;
        	var total = 0;
        	printLabel.packageQuantityTable.rows().eq(0).each(function (index) {
    			var rowData = printLabel.packageQuantityTable.row(index).data();
    			total += (rowData.packageQuantity*1);
    		});
        	$(api.column(1).footer()).html(total);
        }
    } );
	
	printLabel.packageQuantityTable.on('change', 'input.editor-packageQuantity', function () {
		var rowTR = $(this).closest('tr');
		var rowData = printLabel.packageQuantityTable.row(rowTR).data();
		rowData.packageQuantity = $(this).prop('value');
		printLabel.packageQuantityTable.row(rowTR).data(rowData).draw(false);
    } );
	// packageQuantityTable - END
});

PrintLabel = function() {
	
	var packageQuantityTable;
	var labelList;

	this.search = function() {
		
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('shcDiv').style.display = 'none';
		document.getElementById('specialInstructionsDiv').style.display = 'none';
		document.getElementById('labelFieldDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		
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
		xhr.open('POST', '/label/printSearch', true);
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
					
					printLabel.totalPackagesChange();
			    	
					var labelListDiv = '';
					printLabel.labelList = result.labelList;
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
					$("#printForm").removeClass('was-validated');
    			}
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.totalPackagesChange = function() {
		var totalQuantity = document.getElementById('totalQuantity').value;
		var totalPackages = document.getElementById('totalPackages').value;
		
		var qtyPerpackage = Math.floor(totalQuantity / totalPackages);
		var addToLastPackage = totalQuantity - (qtyPerpackage * totalPackages);
		
		printLabel.packageQuantityTable.clear();
		for (var p=0;p<totalPackages;p++) {
	    	var packageQuantityData = {
	    		packageNumber: p+1,
	    		packageQuantity: qtyPerpackage
	    	}
	    	if (p+1 == totalPackages) packageQuantityData.packageQuantity += addToLastPackage;
	    	printLabel.packageQuantityTable.row.add(packageQuantityData);
		}
    	printLabel.packageQuantityTable.draw();
	}
	
	this.print = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		
	    var form = $("#printForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }

	    var formData = new FormData();
	    
		var packageQuantityList = [];
		var idx = 0;
		printLabel.packageQuantityTable.rows().eq(0).each(function (index) {
			var rowData = printLabel.packageQuantityTable.row(index).data();
			packageQuantityList.push({
				"packageNumber": rowData.packageNumber,
				"packageQuantity": rowData.packageQuantity
        	});
			idx++;
		});
		formData.append('packageQuantityListJSON', JSON.stringify(packageQuantityList));
		
		var labelIdList = [];
		for (var l=0;l<printLabel.labelList.length;l++) {
			if (document.getElementById('label-'+printLabel.labelList[l].id).checked) {
				labelIdList.push(printLabel.labelList[l].id);
			}
		}
		if (labelIdList.length == 0) {
			document.getElementById('printErrorMessage').innerHTML = document.getElementById('select.label.to.print').value;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}
		formData.append('labelIdListJSON', JSON.stringify(labelIdList));

		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		if (searchLabelTypeCode == 'DOSHC') {
			formData.append('searchLabelTypeCode', searchLabelTypeCode);
			formData.append('delivery', document.getElementById('delivery').value.trim());
			formData.append('deliveryLine', document.getElementById('deliveryLine').value.trim());
		} else {
			document.getElementById('printErrorMessage').innerHTML = 'Print is not ready yet for label type ' + searchLabelTypeCode;
			document.getElementById('printErrorMessageDiv').style.display = '';
			return;
		}
		formData.append('printer', document.getElementById('labelPrinter').value.trim());
		formData.append('labelsPerPackage', document.getElementById('labelsPerPackage').value);

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/label/print', true);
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