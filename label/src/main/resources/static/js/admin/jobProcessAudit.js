$(document).ready(function(){
	document.getElementById('jobProcessAuditGO').addEventListener('click', jobProcessAudit.search);
	general.addEnterEvent('searchAuditId', jobProcessAudit.search);
	general.addEnterEvent('searchloadnumber', jobProcessAudit.search);
	general.addEnterEvent('searchdeliverynumber', jobProcessAudit.search);
	

	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});


	$("#fromdatepicker").datepicker();
	$("#todatepicker").datepicker();
	$('.fromdatepicker').click(function() {
	  $("#fromdatepicker").focus();
	});
	$('.todatepicker').click(function() {
	    $("#todatepicker").focus();
	});
	document.getElementById('auditDiv').style.display ='none';

	jobProcessAudit.auditTable = $('#auditTable').DataTable(
			{
			paging : true,
	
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
						data : "processAuditId"
					},
					
					{
						targets : 1, className: "text-center",
						data : "transactionDt",
						orderable : false								
					},
					{
						targets : 2, className: "text-center",
						data : "transactionUser",
						orderable : false									
					},
					{
						targets : 3, className: "text-center",
						data : "jobId",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "doNo",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "loadNo",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "nameTx",
						orderable : false								
					},
					{
						targets : 7, className: "text-center",
						data : "notesTx",
						orderable : false								
					}
			      ]

			});

});


function validateDate(){
	var date_regex = /^(0[1-9]|1[0-2])\/(0[1-9]|1\d|2\d|3[01])\/(19|20)\d{2}$/;
	var fromdate=document.getElementById('fromdatepicker').value.trim();
	var todate=document.getElementById('todatepicker').value.trim();
	if(fromdate==''){
		document.getElementById('errorMessage').innerHTML = 'Please select Start Date';
		document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}if(todate==''){
		document.getElementById('errorMessage').innerHTML = 'Please select End Date';
		document.getElementById('errorMessageDiv').style.display = '';
		return false;
	}
	if(!(date_regex.test(fromdate)))
       {
              document.getElementById('errorMessage').innerHTML = 'Stat Date should be in MM/DD/YYYY format';
      		  document.getElementById('errorMessageDiv').style.display = '';
              document.getElementById('fromdatepicker').focus();
              return false;
       }
	if(!(date_regex.test(todate)))
       {
			  document.getElementById('errorMessage').innerHTML = 'End Date should be in MM/DD/YYYY format';
		      document.getElementById('errorMessageDiv').style.display = '';
              document.getElementById('todatepicker').focus();
              return false;
       }
}
function generateCSV(xhr,url){
	xhr.open('POST', url, true);
	//xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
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

JobProcessAudit = function() {
	
	this.search = function() {
		validateDate();
		var  action=$('input[name="datatoshow"]:checked').val();
		var formData = new FormData();
		formData.append('processAuditTypeID', document.getElementById('searchAuditId').options[document.getElementById('searchAuditId').selectedIndex].value);
		formData.append('loadNumberSearch',document.getElementById('searchloadnumber').value.trim());
		formData.append('doNumber',document.getElementById('searchdeliverynumber').value.trim());
		formData.append('fromdatepicker', document.getElementById('fromdatepicker').value.trim());
		formData.append('todatepicker', document.getElementById('todatepicker').value.trim());
		formData.append('datatoshow', action);
		validateDate();
		jobProcessAudit.auditTable.clear();
		var xhr = new XMLHttpRequest();
		if(action=='showauditcsv'){
			generateCSV(xhr,'/admin/getexporttocsv');
		}
		else{
			xhr.open('POST', '/admin/getJobProcessAudittable', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.audit && result.audit.length > 0) {
					jobProcessAudit.auditTable.rows.add(result.audit);
					jobProcessAudit.auditTable.order([ 0, "asc" ]);
					jobProcessAudit.auditTable.draw();
					document.getElementById('auditDiv').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('auditDiv').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
			};
		}
		xhr.send(formData);
		return false;
	}
}
var jobProcessAudit = new JobProcessAudit();