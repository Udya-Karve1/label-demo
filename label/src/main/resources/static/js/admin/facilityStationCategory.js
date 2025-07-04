
var facilityStationCategoryTable;
var resultnew;

$(document).ready(function(){
	facilityStationCtg.callUpdateFacilityStationCategory();
	document.getElementById('addButtonFacilityStCtg').addEventListener('click', facilityStationCtg.displayAddNewFacilityStationCtgModal);
	document.getElementById('saveFacilityStnCtgId').addEventListener('click', facilityStationCtg.saveUpdateFacilityStnCtg);
	document.getElementById('cancelButton').addEventListener('click', facilityStationCtg.close);
	
	facilityStationCategoryTable = $('#facilityStationCategoryTable').DataTable(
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
							data : "stationCategoryNm"
						},
						
						{
							targets : 1, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						
						{targets: 2, className: "text-center", orderable: false, data: "stationCategoryId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditFacilityStnCtgModal('+data+')"/>';
				        	}
				        },
				        {targets: 3, className: "text-center", orderable: false, data: "stationCategoryId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	
	
});

function fillData(resultnew){
	facilityStationCategoryTable.clear();
	dataset = [];
	for(var i = 0; i<resultnew.facilityStationCategory.length; i++){
		dataset
		.push({
			stationCategoryId : resultnew.facilityStationCategory[i].stationCategoryId,
			stationCategoryNm : resultnew.facilityStationCategory[i].stationCategoryNm,
			activeFl : resultnew.facilityStationCategory[i].activeFl
		});
	}

	facilityStationCategoryTable.rows.add(dataset);
	facilityStationCategoryTable.order([ 0, "asc" ]);
	facilityStationCategoryTable.draw();
}

FacilityStationCategory = function(){
	var facilityStationCategoryTable;
	var savedFacilityStationCtg;
	
	this.displayAddNewFacilityStationCtgModal = function() {
		$('#AddNewFacilityStnCtgModal').find('form').trigger('reset');
		$('#AddNewFacilityStnCtgModal').modal('show');
		$('#AddNewFacilityStnCtgModal').trigger("reset");
		document.getElementById('activeFl').checked = true;
		$("#AddNewFacilityStnCtgModal").removeClass('was-validated');

	}
	
	this.saveUpdateFacilityStnCtg = function() {
		document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewFacilityStnCtgForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('stationCategoryNm', document.getElementById('facilityStnCtgName').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    
	    if(facilityStationCtg.savedFacilityStationCtg != null && facilityStationCtg.savedFacilityStationCtg != undefined){
	    	formData.append('stationCategoryId', facilityStationCtg.savedFacilityStationCtg.stationCategoryId);
	    }

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveFacilityStationCategory', true);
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
    			$('#AddNewFacilityStnCtgModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				facilityStationCtg.callUpdateFacilityStationCategory();
    		}
		};
		facilityStationCtg.savedFacilityStationCtg = null;
		xhr.send(formData);
		return false;
	}
	
	this.getFacilityStationCtgById = function(stationCategoryId) {
	    document.getElementById('errorMessageDiv').style.display = 'none';
	    document.getElementById('successMessageDiv').style.display = 'none';

	    //printerCategory.getPrinterCtgType().then(() => {
	        $('#processingModal').modal('show');
	        var formData = new FormData();
	        formData.append('stationCategoryId', stationCategoryId);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getFacilityStationCtgById', true);
	        xhr.onload = function () {
	            $('#processingModal').modal('hide');
	            var result = JSON.parse(xhr.response);
	            if (result.errorMessages) {
	                var errorMessage = result.errorMessages.join("<br/>");
	                document.getElementById('errorMessage').innerHTML = errorMessage;
	                document.getElementById('errorMessageDiv').style.display = '';
	            } else {
	            	facilityStationCtg.savedFacilityStationCtg = result.facilityStationCategory;
	            	
	                document.getElementById('facilityStnCtgName').value = facilityStationCtg.savedFacilityStationCtg.stationCategoryNm;
	                document.getElementById('activeFl').checked = (facilityStationCtg.savedFacilityStationCtg.activeFl === 'Y');
	                $("#AddNewFacilityStnCtgForm").removeClass('was-validated');
	                $('#AddNewFacilityModalLabelId').text("Edit Facility Station Category");
	                $('#AddNewFacilityStnCtgModal').modal('show');
	                facilityStationCtg.callUpdateFacilityStationCategory();
	            }
	        };

	        xhr.send(formData);

	    return false; // Prevent default form submission
	}
	
	this.callUpdateFacilityStationCategory = function(){
		$.ajax({
			url: '/admin/getUpdatedFacilityStationCategory',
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
	
	this.deleteFacilityStationCategory = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('stationCategoryId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteFacilityStationCategory', true);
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
				facilityStationCtg.callUpdateFacilityStationCategory();
    		}
    		else{
    			facilityStationCtg.callUpdateFacilityStationCategory();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
}

function displayEditFacilityStnCtgModal(id){

	facilityStationCtg.getFacilityStationCtgById(id);

}

function confirmDelete(facilityStnCtgId)
{
  var x = confirm("Are you sure you want to delete label printer category?");
  if (x)
	  facilityStationCtg.deleteFacilityStationCategory(facilityStnCtgId);
  else
    return false;
}

var facilityStationCtg = new FacilityStationCategory();