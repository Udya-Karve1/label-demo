
	var jobProcessAuditTypeTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	jobProcessAuditType.callUpdateAuditType();
	document.getElementById('addButton').addEventListener('click', jobProcessAuditType.displayAddNewAuditTypeModal);
	document.getElementById('addAuditType').addEventListener('click', jobProcessAuditType.saveUpdateAuditType);
	document.getElementById('saveAuditType').addEventListener('click', jobProcessAuditType.saveUpdateAuditType);
	document.getElementById('cancelButton').addEventListener('click', jobProcessAuditType.close);
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewAuditTypeModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	jobProcessAuditTypeTable = $('#jobProcessAuditTypeTable').DataTable(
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
						data : "processAuditTypeId"
					},
					
					{
							targets : 1, className: "text-center",
							data : "nameTx"
						},	
						{
							targets : 2, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{targets: 3, className: "text-center", orderable: false, data: "processAuditTypeId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditTypeModal('+data+')"/>';
				        	}
				        },
				        {targets: 4, className: "text-center", orderable: false, data: "processAuditTypeId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	jobProcessAuditTypeTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.auditTypes.length;i++){
		dataset
		.push({
			processAuditTypeId : resultnew.auditTypes[i].processAuditTypeId,
            nameTx : resultnew.auditTypes[i].nameTx,
			activeFl : resultnew.auditTypes[i].activeFl
		});
	}

	jobProcessAuditTypeTable.rows.add(dataset);
	
	jobProcessAuditTypeTable.order([ 0, "asc" ]);
	jobProcessAuditTypeTable.draw();

}

function displayEditTypeModal(id){

	jobProcessAuditType.getAuditTypeById(id);

}
function confirmDelete(processAuditTypeId)
{
  var x = confirm("Are you sure that you want to delete the Audit type?");
  if (x)
	  jobProcessAuditType.deleteAuditType(processAuditTypeId);
  else
    return false;
}
JobProcessAuditType = function(){
	var jobProcessAuditTypeTable;
	var savedAuditType;

	
	this.displayAddNewAuditTypeModal = function() {
		$('#AddNewAuditTypeModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('saveAuditType').style.display = 'none';
		document.getElementById('addAuditType').style.display = '';
		$('#AddNewAuditTypeModal').modal('show');
		$('#AddNewAuditTypeModal').trigger("reset");
		$('#AddNewAuditTypeModalLabel').text("Add Audit Type");
		document.getElementById('activeFl').checked = true;
		$("#AddNewAuditTypeModal").removeClass('was-validated');
		
	}
	this.saveUpdateAuditType = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewAuditTypeForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('nameTx', document.getElementById('nameTx').value.trim());	    
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    if(jobProcessAuditType.savedAuditType != null && jobProcessAuditType.savedAuditType != undefined){
	    	formData.append('processAuditTypeId', jobProcessAuditType.savedAuditType.processAuditTypeId);
	    }
	    jobProcessAuditType.close();
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveAuditType', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			$('#AddNewAuditTypeModal').modal('hide');
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewAuditTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				jobProcessAuditType.callUpdateAuditType();
    		}
		};
		jobProcessAuditType.savedAuditType = null;
		xhr.send(formData);
		return false;
	}
	
	this.getAuditTypeById = function(processAuditTypeId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('processAuditTypeId', processAuditTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getAuditTypeById', true);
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
    			jobProcessAuditType.savedAuditType = result.jobProcessAuditType;
 
    			document.getElementById('nameTx').value = jobProcessAuditType.savedAuditType.nameTx;
    			document.getElementById('activeFl').checked = (jobProcessAuditType.savedAuditType.activeFl == 'Y' ? true : false);
    			document.getElementById('addAuditType').style.display = 'none';
    			document.getElementById('saveAuditType').style.display = '';
    			$("#AddNewAuditTypeForm").removeClass('was-validated');
    			$('#AddNewAuditTypeModalLabel').text("Edit Type");
    			$('#AddNewAuditTypeModal').modal('show');
    			jobProcessAuditType.callUpdateAuditType();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteAuditType = function(processAuditTypeId){
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('processAuditTypeId', processAuditTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteAuditType', true);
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
    		else{
    			$('#AddNewAuditTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    			jobProcessAuditType.callUpdateAuditType();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewAuditTypeModal').modal('hide');
	}
	
	this.callUpdateAuditType = function(){
		$.ajax({
			  url: '/admin/getUpdatedProcessAuditTypes',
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

var jobProcessAuditType = new JobProcessAuditType();