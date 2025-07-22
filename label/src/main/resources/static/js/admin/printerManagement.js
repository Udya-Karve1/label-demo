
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
							data : "facilityName"
						},
						{
							targets : 4, className: "text-center",
							data : "stationName"
						},
						{
							targets : 5, className: "text-center",
							data : "categoryName"
						},
						{
							targets : 6, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{
							targets : 7, className: "text-center",
							data : "notesTx",
							orderable : false								
						},	
						{targets: 8, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditPrinterModal('+data+')"/>';
				        	}
				        },
				        {targets: 9, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	
	$("#printerdata").attr("onclick","getExportPrinter()");
	
	

});
	
	function getExportPrinter(){
		var formData = new FormData();
		var xhr = new XMLHttpRequest();
		//if(action=='printerDataTocsv'){
			generateCSV(xhr,'/admin/printerexporttocsv');
		//}
			xhr.send(formData);
		}
	function changeFacilityOption(Obj){
		var functionTypeId = $(Obj).val();
		labelPrinter.getStationList(functionTypeId);
		$("#stationType").prop("disabled", false);
	}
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
			facilityName : resultnew.labelPrinters[i].facilityName,
			stationName : resultnew.labelPrinters[i].stationName,
			categoryName : resultnew.labelPrinters[i].categoryName,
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
	$("#stationType").prop("disabled", true);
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
		
		//QC54847
		var select2 = document.getElementById('facilityType');
		var select3 = document.getElementById('stationType');
		var select4 = document.getElementById('printerCategoryType');
//		QC#60794
		var select = document.getElementById('printerType');
		
		while (select2.options.length > 1) {
		    select2.remove(1);
		    var defaultOption = select2.options[0];
		    select2.selectedIndex = 0;  // Set the default option as selected
		}
		while (select3.options.length > 1) {
			select3.remove(1);
		    var defaultOption = select3.options[0];
		    select3.selectedIndex = 0;  // Set the default option as selected
		}
		while (select4.options.length > 1) {
			select4.remove(1);
		    var defaultOption = select4.options[0];
		    select4.selectedIndex = 0;  // Set the default option as selected
		}
		while (select.options.length > 1) {
		    select.remove(1);
		    var defaultOption = select.options[0];
		    select.selectedIndex = 0;  // Set the default option as selected
		}
		
		labelPrinter.getFacilityType();
		labelPrinter.getStationType();
		labelPrinter.getPrinterCategoryType();
		labelPrinter.getPrinterType();

	}
	
	this.getFacilityType = function() {
	    return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        var xhr = new XMLHttpRequest();
	        //xhr.open('POST', '/admin/getPrinterType', true);
	        xhr.open('POST', '/admin/getFacilityType', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                
	                if (result.facilityFields) {
	                    var facilityTypes = result.facilityFields;
	                    var selectElement = document.getElementById("facilityType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate printer types
	                    facilityTypes.forEach(function(facilityType) {
	                        if (facilityType && facilityType.facilityName) {
	                            var option = document.createElement("option");
	                            option.value = facilityType.facilityId; 
	                            option.text = facilityType.facilityName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing facility name for id: " + facilityType.id);
	                        }
	                    });
	                    
	       				labelPrinter.callUpdatePrinter();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No facility fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch facility: " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
	};
	
	this.getStationList = function(functionTypeId) {
		
		return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        formData.append('facilityId', functionTypeId);
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getStationTypeByFacility', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                
	                if (result.facilityStations) {
	                    var stationTypes = result.facilityStations;
	                    var selectElement = document.getElementById("stationType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate printer types
	                    stationTypes.forEach(function(stationType) {
	                        if (stationType && stationType.stationName) {
	                            var option = document.createElement("option");
	                            option.value = stationType.stationId; 
	                            option.text = stationType.stationName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing station name for id: " + stationType.id);
	                        }
	                    });
	                    
	       				labelPrinter.callUpdatePrinter();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No station fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch station : " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
		
	}
	
	
	this.getStationType = function() {
	    return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getStationType', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                
	                if (result.stationFields) {
	                    var stationTypes = result.stationFields;
	                    var selectElement = document.getElementById("stationType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate printer types
	                    stationTypes.forEach(function(stationType) {
	                        if (stationType && stationType.stationName) {
	                            var option = document.createElement("option");
	                            option.value = stationType.stationId; 
	                            option.text = stationType.stationName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing station name for id: " + stationType.id);
	                        }
	                    });
	                    
	       				labelPrinter.callUpdatePrinter();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No station fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch station : " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
	};
	
	this.getPrinterCategoryType = function() {
	    return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getPrinterCategoryType', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                
	                if (result.printerCategoryFields) {
	                    var printerCategoryTypes = result.printerCategoryFields;
	                    var selectElement = document.getElementById("printerCategoryType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate printer types
	                    printerCategoryTypes.forEach(function(printerCategoryType) {
	                        if (printerCategoryType && printerCategoryType.categoryName) {
	                            var option = document.createElement("option");
	                            option.value = printerCategoryType.printerCategoryId; 
	                            option.text = printerCategoryType.categoryName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing Printer Category name for id: " + printerCategoryType.id);
	                        }
	                    });
	                    
	       				labelPrinter.callUpdatePrinter();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No Printer Category fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch Printer Category : " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
	};
	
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
		
		  var facilityTypeValue = document.getElementById('facilityType').options[document.getElementById('facilityType').selectedIndex].value;
		  var stationTypeV = document.getElementById('stationType').options[document.getElementById('stationType').selectedIndex].value;
		  var printerCategoryTypeV = document.getElementById('printerCategoryType').options[document.
			  getElementById('printerCategoryType').selectedIndex].value;
		  var PrinterTypeTypeV = document.getElementById('printerType').options[document.
			  getElementById('printerType').selectedIndex].value;
		  
		if (facilityTypeValue == '--Select Facility --' || facilityTypeValue == '' || stationTypeV == '--Select Station --' || stationTypeV == '' 
			|| printerCategoryTypeV == '--Select Printer Category --' || printerCategoryTypeV == ''
			|| PrinterTypeTypeV == '--Select Printer Type--' || PrinterTypeTypeV == '') {
			alert("Please select required fields "); 
		}
		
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
	    formData.append('facilityId', document.getElementById('facilityType').value);
	    formData.append('notesTx', document.getElementById('notes').value.trim());
	    formData.append('stationId', document.getElementById('stationType').value);
	    formData.append('printerCategoryId', document.getElementById('printerCategoryType').value);
	    formData.append('printerTypeId', document.getElementById('printerType').value);
	    formData.append('makeName', document.getElementById('makeName').value.trim());
	    formData.append('modelName', document.getElementById('modelName').value.trim());
	    formData.append('serialNumber', document.getElementById('serialNumber').value.trim());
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
			await labelPrinter.getFacilityType();
			await labelPrinter.getStationType();
			await labelPrinter.getPrinterCategoryType();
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
    			
    			if(labelPrinter.savedPrinter.facilityId == null){
    				document.getElementById("facilityType").value.selectedIndex = 0;;
    			}else{
    				document.getElementById('facilityType').value = labelPrinter.savedPrinter.facilityId;
        			labelPrinter.callUpdatePrinter();
    			}
    			
    			if(labelPrinter.savedPrinter.facilityId == null){
    				document.getElementById("stationType").value.selectedIndex = 0;;
    			}else{
    				document.getElementById('stationType').value = labelPrinter.savedPrinter.stationId;
        			labelPrinter.callUpdatePrinter();
    			}
    			
    			if(labelPrinter.savedPrinter.facilityId == null){
    				document.getElementById("printerCategoryType").value.selectedIndex = 0;;
    			}else{
    				document.getElementById('printerCategoryType').value = labelPrinter.savedPrinter.printerCategoryId;
        			labelPrinter.callUpdatePrinter();
    			}
    			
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
	    labelPrinter.getFacilityType();
	    labelPrinter.getStationType();
	    labelPrinter.getPrinterCategoryType();
	    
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
                  	document.getElementById('facilityType').value = labelPrinter.savedPrinter.facilityId || "";
                  	document.getElementById('stationType').value = labelPrinter.savedPrinter.stationId || "";
                  	document.getElementById('printerCategoryType').value = labelPrinter.savedPrinter.printerCategoryId || "";
	                document.getElementById('activeFl').checked = (labelPrinter.savedPrinter.activeFl === 'Y');
	                document.getElementById('makeName').value = labelPrinter.savedPrinter.makeName;
	                document.getElementById('modelName').value = labelPrinter.savedPrinter.modelName;
	                document.getElementById('serialNumber').value = labelPrinter.savedPrinter.serialNumber;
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

function generateCSV(xhr,url){
	xhr.open('POST', url, true);
	xhr.setRequestHeader('Accept','text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3');
	xhr.onload = function () {
		$('#processingModal').modal('hide');
		if (this.status === 200) {var filename = "";
	    var disposition = xhr.getResponseHeader('Content-Disposition');
	    if (disposition && disposition.indexOf('attachment') !== -1) {
	        var filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
	        var matches = filenameRegex.exec(disposition);
	        if (matches != null && matches[1]) filename = matches[1].replace(/['"]/g, '');
	    }
	    var type = xhr.getResponseHeader('Content-Type');

	    var blob;
	    if (typeof File === 'function') {
	        try {
	            blob = new File([this.response], filename, { type: type });
	        } catch (e) { /* Edge */ }
	    }
	    if (typeof blob === 'undefined') {
	        blob = new Blob([this.response], { type: type });
	    }

	    if (typeof window.navigator.msSaveBlob !== 'undefined') {
	        // IE workaround for "HTML7007: One or more blob URLs were revoked by closing the blob for which they were created. These URLs will no longer resolve as the data backing the URL has been freed."
	        window.navigator.msSaveBlob(blob, filename);
	    } else {
	        var URL = window.URL || window.webkitURL;
	        var downloadUrl = URL.createObjectURL(blob);

	        if (filename) {
	            // use HTML5 a[download] attribute to specify filename
	            var a = document.createElement("a");
	            // safari doesn't support this yet
	            if (typeof a.download === 'undefined') {
	                window.location = downloadUrl;
	            } else {
	                a.href = downloadUrl;
	                a.download = filename;
	                a.click();
	            }
	        } else {
	            window.location = downloadUrl;
	        }

	        //setTimeout(function () { URL.revokeObjectURL(downloadUrl); }, 100); // cleanup
	    }}
	};
}

var labelPrinter = new LabelPrinter();