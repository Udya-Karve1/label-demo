
var facilityStationTable;
var resultnew;

$(document).ready(function(){
	facilityStation.callUpdateFacilityStation();
	document.getElementById('addButtonFacilityStation').addEventListener('click', facilityStation.displayAddNewFacilityStationModal);
	document.getElementById('saveFacilityStnId').addEventListener('click', facilityStation.saveUpdateFacilityStation);
	document.getElementById('cancelButton').addEventListener('click', facilityStation.close);
	
	facilityStationTable = $('#facilityStationTable').DataTable(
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
							data : "stationName"
						},
						{
							targets : 1, className: "text-center",
							data : "facilityName"
						},
						{
							targets : 2, className: "text-center",
							data : "stationCategoryName"
						},
						
						{
							targets : 3, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						
						{targets: 4, className: "text-center", orderable: false, data: "stationId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditFacilityStnModal('+data+')"/>';
				        	}
				        },
				        {targets: 5, className: "text-center", orderable: false, data: "stationId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	
	
});

function fillData(resultnew){
	facilityStationTable.clear();
	dataset = [];
	for(var i = 0; i<resultnew.facilityStation.length; i++){
		dataset
		.push({
			stationId : resultnew.facilityStation[i].stationId,
			stationName : resultnew.facilityStation[i].stationName,
			facilityId : resultnew.facilityStation[i].facilityId,
			facilityName : resultnew.facilityStation[i].facilityName,
			stationCategoryid : resultnew.facilityStation[i].stationCategoryId,
			stationCategoryName : resultnew.facilityStation[i].stationCategoryName,
			activeFl : resultnew.facilityStation[i].activeFl
		});
	}

	facilityStationTable.rows.add(dataset);
	facilityStationTable.order([ 0, "asc" ]);
	facilityStationTable.draw();
}

FacilityStation = function(){
	var facilityStationTable;
	var savedFacilityStation;
	
	this.displayAddNewFacilityStationModal = function() {
		$('#AddNewFacilityStnModal').find('form').trigger('reset');
		$('#AddNewFacilityStnModal').modal('show');
		$('#AddNewFacilityStnModal').trigger("reset");
		document.getElementById('activeFl').checked = true;
		$("#AddNewFacilityStnModal").removeClass('was-validated');
		
		var select = document.getElementById('facilityType');
		var select2 = document.getElementById('facilityStnCtgType');
		
		while (select.options.length > 1) {
		    select.remove(1);
		    var defaultOption = select.options[0];
		    select.selectedIndex = 0;  // Set the default option as selected
		}
		
		while (select2.options.length > 1) {
		    select2.remove(1);
		    var defaultOption = select2.options[0];
		    select2.selectedIndex = 0;  // Set the default option as selected
		}
		
		facilityStation.getFacilityType();
		facilityStation.getFacilityStnCategoryType();

	}
	
	this.saveUpdateFacilityStation = function() {
		document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewFacilityStnForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('facilityId', document.getElementById('facilityType').value);
	    formData.append('stationCategoryId', document.getElementById('facilityStnCtgType').value);
	    
	    formData.append('stationName', document.getElementById('facilityStnName').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    
	    if(facilityStation.savedFacilityStation != null && facilityStation.savedFacilityStation != undefined){
	    	formData.append('stationId', facilityStation.savedFacilityStation.stationId);
	    }

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		//xhr.open('POST', '/admin/saveFacilityStationCategory', true);
		xhr.open('POST', '/admin/saveFacilityStation', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewPrinterErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewFacilityStnModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				facilityStation.callUpdateFacilityStation();
    		}
		};
		facilityStation.savedFacilityStation = null;
		xhr.send(formData);
		return false;
	}
	
	this.getFacilityStationById = function(stationId) {
	    document.getElementById('errorMessageDiv').style.display = 'none';
	    document.getElementById('successMessageDiv').style.display = 'none';
	   // facilityStation.getFacilityType();
	    facilityStation.getFacilityStnCategoryType();
	    
	    facilityStation.getFacilityType().then(() => {
	        $('#processingModal').modal('show');
	        var formData = new FormData();
	        formData.append('stationId', stationId);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getFacilityStationById', true);
	        xhr.onload = function () {
	            $('#processingModal').modal('hide');
	            var result = JSON.parse(xhr.response);
	            if (result.errorMessages) {
	                var errorMessage = result.errorMessages.join("<br/>");
	                document.getElementById('errorMessage').innerHTML = errorMessage;
	                document.getElementById('errorMessageDiv').style.display = '';
	            } else {
	            	facilityStation.savedFacilityStation = result.facilityStation;
	                document.getElementById('facilityStnName').value = facilityStation.savedFacilityStation.stationName;
	                document.getElementById('activeFl').checked = (facilityStation.savedFacilityStation.activeFl === 'Y');
	                document.getElementById('facilityType').value = facilityStation.savedFacilityStation.facilityId || "";
	                document.getElementById('facilityStnCtgType').value = facilityStation.savedFacilityStation.stationCategoryId || "";
	                $("#AddNewFacilityStnForm").removeClass('was-validated');
	                $('#AddNewFacilityModalLabelId').text("Edit Facility Station");
	                $('#AddNewFacilityStnModal').modal('show');
	                facilityStation.callUpdateFacilityStation();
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
	
	this.callUpdateFacilityStation = function(){
		$.ajax({
			url: '/admin/getUpdatedFacilityStation',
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
	                    
	                    facilityStation.callUpdateFacilityStation();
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
	
	this.getFacilityStnCategoryType = function() {
	    return new Promise((resolve, reject) => {
	        var formData = new FormData();
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getFacilityStationCtgType', true);
	        
	        xhr.onload = function() {
	            if (xhr.status === 200) {
	                var result = JSON.parse(xhr.response);
	                if (result.facilityStnCategoryFields) {
	                    var stationCategoryTypes = result.facilityStnCategoryFields;
	                    var selectElement = document.getElementById("facilityStnCtgType");
	                    
	                    // Clear existing options except the first one
	                    while (selectElement.options.length > 1) {
	                        selectElement.remove(1);
	                    }
	                    
	                    // Populate station category Types
	                    stationCategoryTypes.forEach(function(stationCategoryType) {
	                        if (stationCategoryType && stationCategoryType.stationCategoryName) {
	                            var option = document.createElement("option");
	                            option.value = stationCategoryType.stationCategoryId; 
	                            option.text = stationCategoryType.stationCategoryName;
	                            selectElement.appendChild(option);
	                        } else {
	                            console.warn("Missing station category name for id: " + stationCategoryType.id);
	                        }
	                    });
	                    
	                    facilityStation.callUpdateFacilityStation();
	                    resolve(); // Resolve the promise when done
	                } else {
	                    reject(new Error("No station category fields returned.")); // Reject if no data
	                }
	            } else {
	                reject(new Error("Failed to fetch station category: " + xhr.statusText)); // Reject on error status
	            }
	        };

	        xhr.onerror = function() {
	            reject(new Error("Network error occurred.")); // Reject on network error
	        };
	        
	        xhr.send(formData);
	    });
	};
	
	this.deleteFacilityStation = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('stationId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteFacilityStation', true);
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
				facilityStation.callUpdateFacilityStation();
    		}
    		else{
    			facilityStation.callUpdateFacilityStation();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
}

function displayEditFacilityStnModal(id){

	facilityStation.getFacilityStationById(id);

}

function confirmDelete(stationId)
{
  var x = confirm("Are you sure you want to delete label printer category?");
  if (x)
	  facilityStation.deleteFacilityStation(stationId);
  else
    return false;
}

var facilityStation = new FacilityStation();