
	var jobStatusTypeTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	JobStatusType.callUpdateJobStatusType();
	document.getElementById('addButton').addEventListener('click', JobStatusType.displayAddNewJobStatusTypeModal);
	document.getElementById('saveJobStatusType').addEventListener('click', JobStatusType.saveUpdateJobStatusType);
	document.getElementById('addJobStatusType').addEventListener('click', JobStatusType.saveUpdateJobStatusType);
	document.getElementById('cancelButton').addEventListener('click', JobStatusType.close);
	jobStatusTypeTable = $('#jobStatusTypeTable').DataTable(
			{
				paging : true,
				info : false,
				searching : true,									
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "jobStatusId",
							orderable : false								
						},
						{
							targets : 1, className: "text-center",
							data : "nameTx",
							orderable : false								
						},
						{
							targets : 2, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{targets: 3, className: "text-center", orderable: false, data: "jobStatusId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditJobStatusTypeModal('+data+')"/>';
				        	}
				        },
				        {targets: 4, className: "text-center", orderable: false, data: "jobStatusId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	jobStatusTypeTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.jobStatusTypes.length;i++){
		dataset
		.push({
			jobStatusId : resultnew.jobStatusTypes[i].jobStatusId,
			nameTx : resultnew.jobStatusTypes[i].nameTx,
			activeFl : resultnew.jobStatusTypes[i].activeFl
		});
	}

	jobStatusTypeTable.rows.add(dataset);
	
	jobStatusTypeTable.order([ 0, "asc" ]);
	jobStatusTypeTable.draw();

}

function displayEditJobStatusTypeModal(id){

	JobStatusType.getJobStatusTypeById(id);

}
function confirmDelete(jobStatusId)
{
  var x = confirm("Are you sure that you want to delete Job Status Type?");
  if (x)
	  JobStatusType.deleteJobStatusTpye(jobStatusId);
  else
    return false;
}
JobStatusType = function(){
	var jobStatusTypeTable;
	var savedJobStatusType;

	
	this.displayAddNewJobStatusTypeModal = function() {
		$('#AddNewJobStatusTypeModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('EditJobStatusTypeModalLabel').style.display = 'none';
		document.getElementById('AddNewJobStatusTypeModalLabel').style.display = '';
		document.getElementById('saveJobStatusType').style.display = 'none';
		document.getElementById('addJobStatusType').style.display = '';
		$('#AddNewJobStatusTypeModal').modal('show');
		$('#AddNewJobStatusTypeModal').trigger("reset");
		document.getElementById('activeFl').checked = true;
		$("#AddNewJobStatusTypeModal").removeClass('was-validated');
		
	}
	this.saveUpdateJobStatusType = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#AddNewJobStatusTypeModal').modal('hide');
	    var form = $("#AddNewJobStatusTypeForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('nameTx', document.getElementById('nameTx').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    if(JobStatusType.savedJobStatusType != null && JobStatusType.savedJobStatusType != undefined){
	    	formData.append('jobStatusId', JobStatusType.savedJobStatusType.jobStatusId);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveJobStatusType', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			$('#AddNewJobStatusTypeModal').modal('hide');
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewJobStatusTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				JobStatusType.callUpdateJobStatusType();
    		}
		};
		JobStatusType.savedJobStatusType = null;
		xhr.send(formData);
		return false;
	}
	
	this.getJobStatusTypeById = function(jobStatusId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('jobStatusId', jobStatusId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getJobStatusTypeById', true);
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
    			JobStatusType.savedJobStatusType = result.jobStatusType;
    		
    			document.getElementById('nameTx').value = JobStatusType.savedJobStatusType.nameTx;
    			document.getElementById('activeFl').checked = (JobStatusType.savedJobStatusType.activeFl == 'Y' ? true : false);
    			$("#AddNewJobStatusTypeForm").removeClass('was-validated');
    			document.getElementById('AddNewJobStatusTypeModalLabel').style.display = 'none';
    			document.getElementById('EditJobStatusTypeModalLabel').style.display = '';
    			document.getElementById('addJobStatusType').style.display = 'none';
    			document.getElementById('saveJobStatusType').style.display = '';
    			$('#AddNewJobStatusTypeModal').modal('show');
    			JobStatusType.callUpdateJobStatusType();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteJobStatusTpye = function(id){
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('jobStatusId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteJobStatusTpye', true);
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
    			$('#AddNewJobStatusTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				JobStatusType.callUpdateJobStatusType();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewJobStatusTypeModal').modal('hide');
	}
	
	this.callUpdateJobStatusType = function(){
		$.ajax({
			  url: '/admin/getUpdatedJobStatusType',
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

var JobStatusType = new JobStatusType();