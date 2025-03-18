
	var printerTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	labelPrinter.callUpdatePrinter();
	document.getElementById('addButton').addEventListener('click', labelPrinter.displayAddNewPrinterModal);
	document.getElementById('savePrinter').addEventListener('click', labelPrinter.saveUpdateLabelPrinter);
	document.getElementById('cancelButton').addEventListener('click', labelPrinter.close);
	printerTable = $('#printerTable').DataTable(
			{
				paging : false,
				info : false,
				searching : false,									
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "printerNm"
						},
						{
							targets : 1, className: "text-center",
							data : "networkNm"
						},
						{
							targets : 2, className: "text-center",
							data : "networkIpAddr"
						},
						{
							targets : 3, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{
							targets : 4, className: "text-center",
							data : "notesTx",
							orderable : false								
						},	
						{targets: 5, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditPrinterModal('+data+')"/>';
				        	}
				        },
				        {targets: 6, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	printerTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.labelPrinters.length;i++){
		dataset
		.push({
			labelPrinterId : resultnew.labelPrinters[i].labelPrinterId,
			printerNm : resultnew.labelPrinters[i].printerNm,
			networkNm : resultnew.labelPrinters[i].networkNm,
			networkIpAddr : resultnew.labelPrinters[i].networkIpAddr,
			activeFl : resultnew.labelPrinters[i].activeFl,
			notesTx : resultnew.labelPrinters[i].notesTx
		});
	}

	printerTable.rows.add(dataset);
	
	printerTable.order([ 0, "asc" ]);
	printerTable.draw();

}

function displayEditPrinterModal(id){

	labelPrinter.getPrinterById(id);

}
function confirmDelete(labelPrinterId)
{
	console.log(labelPrinterId);
  var x = confirm("Are you sure you want to delete label printer?");
  if (x)
	  labelPrinter.deleteLabelPrinter(labelPrinterId);
  else
    return false;
}
LabelPrinter = function(){
	var printerTable;
	var savedPrinter;

	
	this.displayAddNewPrinterModal = function() {
		$('#AddNewPrinterModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#AddNewPrinterModal').modal('show');
		$('#AddNewPrinterModal').trigger("reset");
	//	$('#AddNewPrinterModal').text("Edit Printer");
		document.getElementById('activeFl').checked = true;
		$("#AddNewPrinterModal").removeClass('was-validated');
//		QC#60794
		var select = document.getElementById('printerType');
		while (select.options.length > 1) {
		    select.remove(1);
		    var defaultOption = select.options[0];
		    select.selectedIndex = 0;  // Set the default option as selected
		}
		labelPrinter.getPrinterType();

	}
	
//	QC#60794
//	this.getPrinterType = function(){
////		QC#60794
//		var formData = new FormData();
//		var xhr = new XMLHttpRequest();
//		xhr.open('POST', '/admin/getPrinterType', true);
//		xhr.onload = function () {
////			$('#processingModal').modal('hide');
//			var result = JSON.parse(xhr.response);
//			
//			if (result.printerTypeFields) {
//			    var printerTypes = result.printerTypeFields;
//			    
//			    var selectElement = document.getElementById("printerType");
//				while (selectElement.options.length > 1) {
//					selectElement.remove(1);
//				    var defaultOption = selectElement.options[0];
//				    selectElement.selectedIndex = 0;  // Set the default option as selected
//				}
//			    printerTypes.forEach(function(printerType) {
//			        if (printerType && printerType.printertypeName) {
//			            var option = document.createElement("option");
//			            option.value = printerType.printerTypeId; 
//			            option.text = printerType.printertypeName;
//			            selectElement.appendChild(option);
//			        } else {
//			            console.warn("Missing printer type name for id: " + printerType.id);
//			        }
//			    });
//			    console.log(printerTypes);
//			    labelPrinter.callUpdatePrinter();
//			}
//
//		};
//		xhr.send(formData);
//		return false;
////		QC#60794
//	}
//	
	this.getPrinterType = function() {
	    return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getPrinterType', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                
	                if (result.printerTypeFields) {
	                    var printerTypes = result.printerTypeFields;
	                    var selectElement = document.getElementById("printerType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate printer types
	                    printerTypes.forEach(function(printerType) {
	                        if (printerType && printerType.printertypeName) {
	                            var option = document.createElement("option");
	                            option.value = printerType.printerTypeId; 
	                            option.text = printerType.printertypeName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing printer type name for id: " + printerType.id);
	                        }
	                    });
	                    
	                    console.log(printerTypes);
	                    labelPrinter.callUpdatePrinter();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No printer type fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch printer types: " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
	};

	
	this.saveUpdateLabelPrinter = function() {
		document.getElementById('AddNewPrinterErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewPrinterForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('printerNm', document.getElementById('name').value.trim());
	    
	    formData.append('networkNm', document.getElementById('networkname').value.trim());
	    formData.append('networkIpAddr', document.getElementById('networkIpAddress').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    formData.append('notesTx', document.getElementById('notes').value.trim());
	    
//	    QC#60794
	    console.log(document.getElementById('printerType').value);
	    formData.append('printerTypeId', document.getElementById('printerType').value);
//	    
	    if(labelPrinter.savedPrinter != null && labelPrinter.savedPrinter != undefined){
	    	formData.append('labelPrinterId', labelPrinter.savedPrinter.labelPrinterId);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveLabelPrinter', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewPrinterErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewPrinterErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewPrinterModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				labelPrinter.callUpdatePrinter();
    		}
		};
		labelPrinter.savedPrinter = null;
		xhr.send(formData);
		return false;
	}
	
//	60794
	this.getPrinterTypeById = async function(labelPrinterId) {
		try {
		await labelPrinter.getPrinterType();
		var formData = new FormData();
		formData.append('labelPrinterId', labelPrinterId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getPrinterById', true);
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
    			labelPrinter.savedPrinter = result.labelPrinters;
//    			QC#60794			
    			console.log(labelPrinter.savedPrinter.printerTypeId);
    			if(labelPrinter.savedPrinter.printerTypeId == null){
    				document.getElementById("printerType").value.selectedIndex = 0;;
    			}else{
    				document.getElementById('printerType').value = labelPrinter.savedPrinter.printerTypeId;
        			labelPrinter.callUpdatePrinter();
    			}	
    		}
		};
		xhr.send(formData);
		} catch (error) {
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
				labelPrinter.callUpdatePrinter();
    		}
	    }
		return false;
	}
//	60794
	
	this.getPrinterById = function(labelPrinterId) {
	    document.getElementById('errorMessageDiv').style.display = 'none';
	    document.getElementById('successMessageDiv').style.display = 'none';

	    labelPrinter.getPrinterType().then(() => {
	        $('#processingModal').modal('show');
	        var formData = new FormData();
	        formData.append('labelPrinterId', labelPrinterId);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getPrinterById', true);
	        
	        xhr.onload = function () {
	            $('#processingModal').modal('hide');
	            var result = JSON.parse(xhr.response);
	            if (result.errorMessages) {
	                var errorMessage = result.errorMessages.join("<br/>");
	                document.getElementById('errorMessage').innerHTML = errorMessage;
	                document.getElementById('errorMessageDiv').style.display = '';
	            } else {
	                labelPrinter.savedPrinter = result.labelPrinters;
	                document.getElementById("printerType").value = labelPrinter.savedPrinter.printerTypeId || "";
	                document.getElementById('name').value = labelPrinter.savedPrinter.printerNm;
	                document.getElementById('networkname').value = labelPrinter.savedPrinter.networkNm;
	                document.getElementById('networkIpAddress').value = labelPrinter.savedPrinter.networkIpAddr;
	                document.getElementById('activeFl').checked = (labelPrinter.savedPrinter.activeFl === 'Y');
	                document.getElementById('notes').value = labelPrinter.savedPrinter.notesTx;
	                $("#AddNewPrinterForm").removeClass('was-validated');
	                $('#AddNewPrinterModalLabel').text("Edit Printer");
	                $('#AddNewPrinterModal').modal('show');
	                labelPrinter.callUpdatePrinter();
	            }
	        };

	        xhr.send(formData);
	    }).catch((error) => {
	        $('#processingModal').modal('hide');
	        document.getElementById('errorMessage').innerHTML = error.message;
	        document.getElementById('errorMessageDiv').style.display = '';
	    });

	    return false; // Prevent default form submission
	}

	
	this.deleteLabelPrinter = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('labelPrinterId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteLabelPrinter', true);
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
				labelPrinter.callUpdatePrinter();
    		}
    		else{
    			labelPrinter.callUpdatePrinter();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewPrinterModal').modal('hide');
//	QC#60794
		var select = document.getElementById('printerType');
		while (select.options.length > 1) {
		    select.remove(1);
		    var defaultOption = select.options[0];
		    select.selectedIndex = 0;  // Set the default option as selected
		}
//	QC#60794	
	}
	
	this.callUpdatePrinter = function(){
		$.ajax({
			  url: '/admin/getUpdatedLabelPrinter',
			  method: 'POST'

			}).done(function(response) {
				

				resultnew = response;
				
				fillData(resultnew);
			
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
}

var labelPrinter = new LabelPrinter();