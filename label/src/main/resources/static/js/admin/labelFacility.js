
var facilityTable;
var resultnew;

$(document).ready(function(){
	labelFacility.callUpdateFacility();
	document.getElementById('addButtonFacility').addEventListener('click', labelFacility.displayAddNewFacilityModal);
	document.getElementById('saveFacilityId').addEventListener('click', labelFacility.saveUpdateLabelFacility);
	document.getElementById('cancelButton').addEventListener('click', labelFacility.close);
	
	facilityTable = $('#facilityTable').DataTable(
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
							data : "facilityName"
						},
						
						{
							targets : 1, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						
						{targets: 2, className: "text-center", orderable: false, data: "facilityId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditFacilityModal('+data+')"/>';
				        	}
				        },
				        {targets: 3, className: "text-center", orderable: false, data: "facilityId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	
	
});

function fillData(resultnew){
	facilityTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.labelFacility.length;i++){
		dataset
		.push({
			facilityId : resultnew.labelFacility[i].facilityId,
			facilityName : resultnew.labelFacility[i].facilityName,
			activeFl : resultnew.labelFacility[i].activeFl
		});
	}

	facilityTable.rows.add(dataset);
	facilityTable.order([ 0, "asc" ]);
	facilityTable.draw();
}

LabelFacility = function(){
	var facilityTable;
	var savedFacility;
	
	this.displayAddNewFacilityModal = function() {
		$('#AddNewFacilityModal').find('form').trigger('reset');
		$('#AddNewFacilityModal').modal('show');
		$('#AddNewFacilityModal').trigger("reset");
		document.getElementById('activeFl').checked = true;
		$("#AddNewFacilityModal").removeClass('was-validated');

	}
	
	this.saveUpdateLabelFacility = function() {
		document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewFacilityForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('facilityName', document.getElementById('facilityName').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    
	    if(labelFacility.savedFacility != null && labelFacility.savedFacility != undefined){
	    	formData.append('facilityId', labelFacility.savedFacility.facilityId);
	    }

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveLabelFacility', true);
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
    			$('#AddNewFacilityModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				labelFacility.callUpdateFacility();
    		}
		};
		labelFacility.savedFacility = null;
		xhr.send(formData);
		return false;
	}
	
	this.getFacilityById = function(facilityId) {
	    document.getElementById('errorMessageDiv').style.display = 'none';
	    document.getElementById('successMessageDiv').style.display = 'none';

	    //printerCategory.getPrinterCtgType().then(() => {
	        $('#processingModal').modal('show');
	        var formData = new FormData();
	        formData.append('facilityId', facilityId);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getFacilityById', true);
	        xhr.onload = function () {
	            $('#processingModal').modal('hide');
	            var result = JSON.parse(xhr.response);
	            if (result.errorMessages) {
	                var errorMessage = result.errorMessages.join("<br/>");
	                document.getElementById('errorMessage').innerHTML = errorMessage;
	                document.getElementById('errorMessageDiv').style.display = '';
	            } else {
	            	labelFacility.savedFacility = result.labelFacility;
	            	
	                document.getElementById('facilityName').value = labelFacility.savedFacility.facilityName;
	                document.getElementById('activeFl').checked = (labelFacility.savedFacility.activeFl === 'Y');
	                $("#AddNewFacilityForm").removeClass('was-validated');
	                $('#AddNewFacilityModalLabelId').text("Edit Facility");
	                $('#AddNewFacilityModal').modal('show');
	                labelFacility.callUpdateFacility();
	            }
	        };

	        xhr.send(formData);

	    return false; // Prevent default form submission
	}
	
	this.callUpdateFacility = function(){
		$.ajax({
			  url: '/admin/getUpdatedFacility',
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
	
	this.deleteFacility = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('facilityId', id);
		var xhr = new XMLHttpRequest();
		//xhr.open('POST', '/admin/deletePrinterCategory', true);
		xhr.open('POST', '/admin/deleteFacility', true);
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
				labelFacility.callUpdateFacility();
    		}
    		else{
    			labelFacility.callUpdateFacility();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
}

function displayEditFacilityModal(id){

	labelFacility.getFacilityById(id);

}

function confirmDelete(facilityId)
{
	console.log(facilityId);
  var x = confirm("Are you sure you want to delete label printer category?");
  if (x)
	  labelFacility.deleteFacility(facilityId);
  else
    return false;
}

var labelFacility = new LabelFacility();