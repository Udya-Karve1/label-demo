var resultJSON=[];
var searchResult=[];
$(document).ready(function(){
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#jobEditModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});

	functionOption.openJobsTable = $('#openJobsTable').DataTable(
			{
			paging : false,

			// scrollCollapse: true,
			//ordering : false,
			info : false,
			searching : false,
			//orderable : false										
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
					{
						targets : 0, className: "text-center",
						data : "jobId"
					},
					{
						targets : 1, className: "text-center",
						data : "deliveryNo"
					},
					{
						targets : 2, className: "text-center",
						data : "deliveryLineNo", 
						orderable : false								
					},
					{
						targets : 3, className: "text-center",
						data : "userName",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "startDate",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "minutesOpen",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "jobId",
						orderable : false,
						render : function ( data, type, row, meta ) {
						    return '<input type="button" id="'+data+'" class="btn btn-primary" onclick="completebtn(this)" value="Complete"/>&nbsp;&nbsp;<input type="button" id="'+data+'" class="btn btn-primary ml-2" onclick="cancelbtn(this)" value="Cancel"/>';
						    
					    }								
					}
				]

			});

	functionOption.joxmTable = $('#joxmTable').DataTable(
			{
			paging : false,
	
			// scrollCollapse: true,
			//ordering : false,
			info : false,
			searching : false,
			//orderable : false										
			language : {
				url : "/getDatatableLanguage"
			},
			order : [ [ 0, "asc" ] ],
			columnDefs : [
				{
					targets : 0, className: "text-center",
					data : "jobId",
					render : function ( data, type, row, meta ) {
						var onclick = ' onClick = "functionOption.jobEditModal(\''+data+'\')"';
						var href = ' href="#"';
						
					    return '<a ' +href + onclick + '>'+data+'</a>';
				    }
				},
				{
					targets : 1, className: "text-center",
					data : "deliveryNo"
				},
				{
					targets : 2, className: "text-center",
					data : "deliveryLineNo", 
					orderable : false								
				},
				{
					targets : 3, className: "text-center",
					data : "userName",
					orderable : false								
				},
				{
					targets : 4, className: "text-center",
					data : "startDate",
					orderable : false								
				},
				{
					targets : 5, className: "text-center",
					data : "completionDate",
					orderable : false								
				},
				{
					targets : 6, className: "text-center",
					data : "minDiff",
					orderable : false								
				}
			]

			});
	changeFunctionOption();
});

function changeFunctionOption(Obj){
	var functionTypeId = $(Obj).val();
	if (functionTypeId == 'openJobs') {
		functionOption.openJobsGo();
	}
	
	else if (functionTypeId == 'joxm') {
		functionOption.joxmGo();
	}
}

function completebtn(Obj){
	var id = $(Obj).attr("id");
	for(var i=0;i<resultJSON.length;i++){
		if (id == resultJSON[i].jobId){
			var jobId = resultJSON[i].jobId;
			var deliveryNo = resultJSON[i].deliveryNo;
			var deliveryLineNo = resultJSON[i].deliveryLineNo;
			functionOption.completePrint(jobId,deliveryNo,deliveryLineNo);
			break;
		}
	}
}

function cancelbtn(Obj){
	var id = $(Obj).attr("id");
	functionOption.cancel(id);
}

function validateInput() {
	var numberRegex = /^[0-9]+$/;
	var inputValue=document.getElementById('entrxmin').value.trim();
	if (inputValue == ''){
		document.getElementById('errorMessage').innerHTML = 'Please enter minutes to search a job.';
		document.getElementById('joxmDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = '';
		document.getElementById('entrxmin').focus();
		return false;
	}
	if(!(numberRegex.test(inputValue)))
    {
          document.getElementById('errorMessage').innerHTML = 'Please enter only numeric values!!';
          document.getElementById('joxmDiv').style.display = 'none';
   		  document.getElementById('errorMessageDiv').style.display = '';
          document.getElementById('entrxmin').focus();
          return false;
    }
	return true;
}

function validateDateAndRsn(dateValue,rsnValue,startDt) {
	var dateTimeRegex = /^(0[1-9]|1[0-2])\/(0[1-9]|1\d|2\d|3[01])\/(19|20)\d{2}(\s([0-1]\d|[2][0-3])(\:[0-5]\d){1,2})$/;
	if (dateValue == ''){
		document.getElementById('updateJobErrorMessage').innerHTML = 'Please enter New Completion Date!!';
		document.getElementById('updateJobErrorMessageDiv').style.display = '';
		document.getElementById('newCompDt').value = '';
		document.getElementById('newCompDt').focus();
		return false;
	}
	if(!(dateTimeRegex.test(dateValue)))
    {
		document.getElementById('updateJobErrorMessage').innerHTML = 'Please enter a valid Date!!';
		document.getElementById('updateJobErrorMessageDiv').style.display = '';
   		document.getElementById('newCompDt').value = '';
        document.getElementById('newCompDt').focus();
        return false;
    }
	if (rsnValue == ''){
		document.getElementById('updateJobErrorMessage').innerHTML = 'Please enter Reason for Change!!';
		document.getElementById('updateJobErrorMessageDiv').style.display = '';
		document.getElementById('rsnChnge').focus();
		return false;
	}
	var utcDateValue = new Date(dateValue);
	var timezoneOffset = utcDateValue.getTimezoneOffset();
	utcDateValue.setMinutes(utcDateValue.getMinutes()+timezoneOffset);
	var utcStartDate = new Date(startDt);
	utcStartDate.setHours( utcStartDate.getHours()+7);
	if (utcDateValue <= utcStartDate){
		document.getElementById('updateJobErrorMessage').innerHTML = 'Please enter a Date and Time greater than Start Date!!';
		document.getElementById('updateJobErrorMessageDiv').style.display = '';
   		document.getElementById('newCompDt').value = '';
        document.getElementById('newCompDt').focus();
        return false;
	}
	return true;
}

UpdateJob = function(){
	
	this.openJobsGo = function() {
		$('#processingModal').modal('show');
		document.getElementById("showfilter").style.display = "none";
		document.getElementById("joxmDiv").style.display = "none";
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		functionOption.openJobsTable.clear();
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getopenJobs', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			resultJSON = result.jobDataList;
			if (result.jobDataList && result.jobDataList.length > 0) {
				functionOption.openJobsTable.rows.add(result.jobDataList);
				functionOption.openJobsTable.order([ 1, "asc" ]);
				functionOption.openJobsTable.draw();
				document.getElementById('openJobsDiv').style.display ='';
				document.getElementById('errorMessageDiv').style.display = 'none';
			}
			else {
				document.getElementById('openJobsDiv').style.display ='none';
			}
    		if (result.errorMessages) {
				document.getElementById('errorMessage').innerHTML = result.errorMessages;
				document.getElementById('errorMessageDiv').style.display = '';
				
    		}
		};
		xhr.send();
		return false;
	}
	
	this.joxmGo = function() {
		$('#processingModal').modal('show');
//		functionOption.joxmTable.clear();
//		functionOption.openJobsTable.clear();
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		
		var html = "";
		$('#processingModal').modal('hide');
		html +='<div class="card col-md-9 p-1"><div class="card-body p-1">';
		// Enter 'X' Minutes
		html +='<div class="form-row mb-1"><div class="form-group col-md-8 mb-0">';
		html +='<label for="enterXMin" class="font-weight-bold">Enter "X" Minutes</label>&nbsp';
		html +='<input type="text" id="entrxmin">&nbsp';
		// Search button
		html +='<button type="button" class="btn btn-primary" id="searchbtn">Search</button>';
		html +='</div></div></div></div>';
		$('#showfilter').html(html);
		document.getElementById("openJobsDiv").style.display = "none";
		document.getElementById("joxmDiv").style.display = "none";
		document.getElementById("showfilter").style.display = "";
		document.getElementById('searchbtn').addEventListener('click', functionOption.searchbtn);
	}
	
	this.completePrint = function(jobId, delivery, deliveryLine) {

		$('#processingModal').modal('show');
		var formData = new FormData();
		jobId = $.trim(jobId);
		delivery = $.trim(delivery);
		deliveryLine = $.trim(deliveryLine);
		if (delivery == '' || deliveryLine == '' || jobId =='' ) {
			document.getElementById('printErrorMessageDiv').style.display = '';
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
		} else {
			formData.append('jobId', jobId);
			formData.append('deliveryNo', delivery);
			formData.append('deliveryLineNo', deliveryLine);
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/label/completePrint', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if(result.successMessages != null &&  result.successMessages !=''){
					changeFunctionOption("#functionTypeId");
					document.getElementById('printSuccessMessage').innerHTML = 'Job Complete successfully!!';
					document.getElementById('printSuccessMessageDiv').style.display = '';
					document.getElementById('printErrorMessageDiv').style.display = 'none';
				}
			}

			xhr.send(formData);
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
			document.getElementById('printErrorMessageDiv').style.display = 'none';
			return false;

		}
	}
	
	this.cancel = function(jobId) {
		if (confirm("Are you sure you want to Cancel the Job?")) {
			document.getElementById('printSuccessMessageDiv').style.display = 'none';
			document.getElementById('printErrorMessageDiv').style.display = 'none';
			$('#processingModal').modal('show');
			var formData = new FormData();
			jobId = $.trim(jobId);
			if (jobId =='' )  {
				document.getElementById('printErrorMessageDiv').style.display = '';
				document.getElementById('printSuccessMessageDiv').style.display = 'none';
			} else {
				formData.append('jobId', jobId);
				var xhr = new XMLHttpRequest();
				xhr.open('POST', '/label/deleteJobByAdmin', true);
				xhr.onload = function() {
					$('#processingModal').modal('hide');
					var result = JSON.parse(xhr.response);
					if(result.successMessages != null &&  result.successMessages !=''){
						changeFunctionOption("#functionTypeId");
						document.getElementById('printSuccessMessage').innerHTML = 'Job Cancelled successfully!!';
						document.getElementById('printSuccessMessageDiv').style.display = '';
						document.getElementById('printErrorMessageDiv').style.display = 'none';
					}
					if(result.errorMessages != null &&  result.errorMessages !=''){
						document.getElementById('printErrorMessage').innerHTML = result.errorMessages;
						document.getElementById('printSuccessMessageDiv').style.display = 'none';
						document.getElementById('printErrorMessageDiv').style.display = '';
					}
				}
				xhr.send(formData);
				return false;

			}
		}
	}
	
	this.searchbtn = function(){
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		functionOption.joxmTable.clear();
		if (validateInput()){
			var data = document.getElementById('entrxmin').value.trim();
			var formData = new FormData();
			formData.append('xMin', data);
			$('#processingModal').modal('show');
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/getJobsOverXMin', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.jobDataList && result.jobDataList.length > 0) {
					searchResult = result.jobDataList;
					functionOption.joxmTable.rows.add(result.jobDataList);
					functionOption.joxmTable.order([ 1, "asc" ]);
					functionOption.joxmTable.draw();
					document.getElementById('joxmDiv').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
					document.getElementById('errorMessage').innerHTML = result.errorMessages;
					document.getElementById('errorMessageDiv').style.display = '';
					document.getElementById('joxmDiv').style.display ='none';
	    		}
			};
			xhr.send(formData);
			return false;
		}
		
	}
	
	this.jobEditModal = function(jobId){
		$('#processingModal').modal('show');
		document.getElementById('printErrorMessageDiv').style.display = 'none';
		document.getElementById('printSuccessMessageDiv').style.display = 'none';
		if (searchResult != null) {
			for(var i=0;i<searchResult.length;i++){
				if (jobId == searchResult[i].jobId){
					document.getElementById('jobId').value = searchResult[i].jobId;
					document.getElementById('do').value = searchResult[i].deliveryNo;
					document.getElementById('doln').value = searchResult[i].deliveryLineNo;
					document.getElementById('userNm').value = searchResult[i].userName;
					document.getElementById('startDt').value = searchResult[i].startDate;
					document.getElementById('origCompDt').value = searchResult[i].completionDate;
					break;
				}
			}
			
		}
		$('#processingModal').modal('hide');
		document.getElementById('updateJobErrorMessageDiv').style.display ='none';
		$('#jobEditModal').modal('show');
		document.getElementById('saveUpdateJobButton').addEventListener('click', functionOption.saveUpdateJob);
		$('#jobEditModal').on('hidden.bs.modal', function () {
		    $('#jobEditModal form')[0].reset();
		    });
	    jSuites.calendar(document.getElementById('newCompDt'), {
	        time:true,
	        format:'MM/DD/YYYY HH24:MI',
	        readonly: false,
	    });
	    $('#rsnChnge').on("keyup",function() {
	    	  var maxLength = $(this).attr("maxlength");
	    	  if(maxLength == $(this).val().length) {
	    	    alert("You can't write more than " + maxLength +" chacters")
	    	  }
	    	})
	}
	
	this.saveUpdateJob = function() {
		var jobId = document.getElementById('jobId').value.trim();
		var delivery = document.getElementById('do').value.trim();
		var doln = document.getElementById('doln').value.trim();
		var origCompDt = document.getElementById('origCompDt').value.trim();
		var newCompDt = document.getElementById('newCompDt').value.trim();
		var rsnChnge = document.getElementById('rsnChnge').value.trim();
		var startDt = document.getElementById('startDt').value.trim();
		if (validateDateAndRsn(newCompDt,rsnChnge,startDt)){
			document.getElementById('updateJobErrorMessageDiv').style.display = 'none';
			var formData = new FormData();
			formData.append('jobId', jobId);
			formData.append('deliveryNo', delivery);
			formData.append('deliveryLineNo', doln);
			formData.append('origCompDt', origCompDt);
			formData.append('newCompDt', newCompDt);
			formData.append('changeRsn', rsnChnge);
			$('#processingModal').modal('show');
			var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/saveUpdateJob', true);
			xhr.onload = function () {
			var result = JSON.parse(xhr.response);
			if(result.successMessages != null &&  result.successMessages !=''){
				document.getElementById('printSuccessMessage').innerHTML = 'Job Completion Time changed successfully!!';
				document.getElementById('printSuccessMessageDiv').style.display = '';
				document.getElementById('printErrorMessageDiv').style.display = 'none';
			}
			if(result.errorMessages != null &&  result.errorMessages !=''){
				document.getElementById('printErrorMessage').innerHTML = result.errorMessages;
				document.getElementById('printSuccessMessageDiv').style.display = 'none';
				document.getElementById('printErrorMessageDiv').style.display = '';
			}
			$('#jobEditModal').modal('hide');
	    	$('#processingModal').modal('hide');
	    	
			};
			xhr.send(formData);
		}
	}
	
}
var functionOption = new UpdateJob();