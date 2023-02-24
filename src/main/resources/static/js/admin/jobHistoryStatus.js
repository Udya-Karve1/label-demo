$(document).ready(function(){
	document.getElementById('jobHistoryStatusGo').addEventListener('click', jobHistoryStatus.search);
	general.addEnterEvent('searchloadid', jobHistoryStatus.search);
	

	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});


	jobHistoryStatus.statusTable = $('#statusTable').DataTable(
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
						data : "jobId"
					},
					
					{
						targets : 1, className: "text-center",
						data : "dlvryNo",
						orderable : false								
					},
					{
						targets : 2, className: "text-center",
						data : "dlvryLnNo",
						orderable : false									
					},
					{
						targets : 3, className: "text-center",
						data : "loadNmbr",
						orderable : false								
					},
					{
						targets : 4, className: "text-center",
						data : "currentStatus",
						orderable : false								
					},
					{
						targets : 5, className: "text-center",
						data : "createUserNm",
						orderable : false								
					},
					{
						targets : 6, className: "text-center",
						data : "createDateNew",
						orderable : true								
					},
					{
						targets : 7, className: "text-center",
						data : "completeUserNm",
						orderable : false								
					},
					{
						targets : 8, className: "text-center",
						data : "completedDateNew",
						orderable : true								
					},
					{targets: 9, className: "text-center", orderable: false, data: "jobId", 
			        	render: function (data, type, row, meta) {
			        		 return '<input type="button" id="'+data+'" data1="'+row.currentStatus+'" class="btn btn-primary" onclick="completestatusbtn(this)" value="Complete"/>&nbsp;&nbsp;<input type="button" id="'+data+'" data1="'+row.currentStatus+'" class="btn btn-primary ml-2" onclick="cancelstatusbtn(this)" value="Cancel"/>';
			        	}
			        },
			      ]

			});

});

function changeStatusFunction(Obj){
	document.getElementById('successMessageDiv').style.display = 'none';
	document.getElementById('errorMessageDiv').style.display = 'none';
	var functionValue = $(Obj).val();
	jobHistoryStatus.search();
}


function completestatusbtn(Obj){
	document.getElementById('successMessageDiv').style.display = 'none';
	document.getElementById('errorMessageDiv').style.display = 'none';
	var id = $(Obj).attr("id");
	var status=$(Obj).attr("data1");
			if (status == 'Completed') {
				this.alertComplete();
				return;
			}
			else{
			var jobId = id;
			var statuschangeId = 1;	//1 is complete		
			jobHistoryStatus.completeStatus(jobId,statuschangeId);
			return;
			}
	
}

function cancelstatusbtn(Obj) {
	document.getElementById('successMessageDiv').style.display = 'none';
	document.getElementById('errorMessageDiv').style.display = 'none';
	var id = $(Obj).attr("id");
	var status=$(Obj).attr("data1");
			if (status == 'Cancelled') {
				this.alertCancel();
				return;
			} else {
				var jobId = id;
				var statuschangeId = 2;
				jobHistoryStatus.completeStatus(jobId, statuschangeId);
				return;
			}

}
function alertComplete(){
	alert("The Current Status of this JobId is already set as 'Completed'"); 
}
function alertCancel(){
	alert("The Current Status of this JobId is already set as 'Cancelled'"); 
}

JobHistoryStatus = function() {
	
	this.search = function() {
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		var formData = new FormData();
		formData.append('loadNmbrSearch',document.getElementById('searchloadid').value.trim());
		jobHistoryStatus.statusTable.clear();
		var xhr = new XMLHttpRequest();
			xhr.open('POST', '/admin/getJobHistoryStatustable', true);
			xhr.onload = function () {
				$('#processingModal').modal('hide');
				var result = JSON.parse(xhr.response);
				if (result.errorMessages) {
	    			var errorMessage = '';
	    			document.getElementById('statusDiv').style.display ='none';
	    			for (var i=0;i<result.errorMessages.length;i++) {
	    				errorMessage += result.errorMessages[i] + "<br/>";
	    			}
					document.getElementById('errorMessage').innerHTML = errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
	    		}
				else{
				resultStatus = result.status;
				for(j=0;j<resultStatus.length;j++)
					{
					var date = resultStatus[j];
					var date1 = (date.createDt).substring(0,10);
					var date2 = (date.completeDt).substring(0,10);
					date["createDateNew"] = date1;
					date["completedDateNew"] = date2;
					}

				if (result.status && result.status.length > 0) {
					jobHistoryStatus.statusTable.rows.add(result.status);
					jobHistoryStatus.statusTable.order([ 0, "asc" ]);
					jobHistoryStatus.statusTable.draw();
					document.getElementById('statusDiv').style.display ='';
					document.getElementById('errorMessageDiv').style.display = 'none';
				}
	    		
			}
			};
		xhr.send(formData);
		return false;
	}
	
this.completeStatus = function(jobId,statuschangeId) {
	document.getElementById('successMessageDiv').style.display = 'none';
	document.getElementById('errorMessageDiv').style.display = 'none';
	$('#processingModal').modal('show');
	var formData = new FormData();
	jobId = $.trim(jobId);
	statuschangeId = $.trim(statuschangeId);
	if (statuschangeId == '' ||jobId =='' ) {
		document.getElementById('successMessageDiv').style.display = '';
		document.getElementById('errorMessageDiv').style.display = 'none';
	} else {
		formData.append('jobId', jobId);
		formData.append('statuschangeId', statuschangeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/changeStatus', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
				changeStatusFunction("#functionValue");
				document.getElementById('successMessage').innerHTML = 'Status changed successfully!!';
				document.getElementById('successMessageDiv').style.display = '';
				document.getElementById('errorMessageDiv').style.display = 'none';
		}

		xhr.send(formData);
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		return false;

	}
}

}
var jobHistoryStatus = new JobHistoryStatus();