
	var partsPendingApprovalQueueTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	PartsPendingApprovalQueue.callUpdateApprovedPart();
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewPartModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	partsPendingApprovalQueueTable = $('#partsPendingApprovalQueueTable').DataTable(
			{
				paging : false,
				info : false,
				searching : true,									
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "partNumber"
						},
						{
							targets : 1, className: "text-center",
							data : "approvedPartTypeName"
						},
						{
							targets : 2, className: "text-center",
							data : "partMfgId"
						},
						{
							targets : 3, className: "text-center",
							data : "custPartNo"							
						},
						{
							targets : 4, className: "text-center",
							data : "supplierCode"							
						},
						{
						    targets: 5,
						    className: "text-center",
						    orderable: false,
						    data: "approvedPartId",
						    render: function (data, type, row, meta) {
						        return `
						            <button class="btn btn-success btn-sm" onclick="PartsPendingApprovalQueue.updateApprovalStatus(${data}, 'A', 'Y')">Approve</button>
						            <button class="btn btn-danger btn-sm" onclick="PartsPendingApprovalQueue.updateApprovalStatus(${data}, 'R', 'N')">Reject</button>
						            <button class="btn btn-warning btn-sm" onclick="PartsPendingApprovalQueue.updateApprovalStatus(${data}, 'O', 'Y')">OTE</button>
						        `;
						    }
						}
	
				]

			});

	
	

});

function fillPartsPendingApprovalQueueTableData(resultnew){
	partsPendingApprovalQueueTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.PartsPendingApprovalQueueList.length;i++){
		dataset
		.push({
			approvedPartId : resultnew.PartsPendingApprovalQueueList[i].id,
			partNumber : resultnew.PartsPendingApprovalQueueList[i].partNumber,
			approvedPartTypeName : resultnew.PartsPendingApprovalQueueList[i].approvedPartTypeName,
			partMfgId : resultnew.PartsPendingApprovalQueueList[i].partMfgId,
			custPartNo : resultnew.PartsPendingApprovalQueueList[i].custPartNo,
			supplierCode : resultnew.PartsPendingApprovalQueueList[i].supplierCode
		});
	}

	partsPendingApprovalQueueTable.rows.add(dataset);
	
	partsPendingApprovalQueueTable.order([ 0, "asc" ]);
	partsPendingApprovalQueueTable.draw();

}

function PartsPendingApprovalQueue(){
	
	this.callUpdateApprovedPart = function(){
		$.ajax({
			  url: '/admin/getPartsPendingApprovalQueueList',
			  method: 'GET',
			  data: {
			  }

			}).done(function(response) {
				

				resultnew = response;
				
				fillPartsPendingApprovalQueueTableData(resultnew);
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
	
	this.updateApprovalStatus = function(id, status, activeFl) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
	    // Logic to approve the part with the given id
	    console.log("Approving part with ID: "+ id+ " Status: "+status);
	    $.ajax({
			  url: '/admin/updatePartApprovalStatus',
			  method: 'POST',
			  data: {
				  approvedPartId : id,
				  approvedPartCd : status,
				  activeFl       : activeFl
			  }

			}).done(function(response) {
				$('#processingModal').modal('hide');
				if(response.successMessage){
					console.log(response.successMessage);
					document.getElementById('successMessage').innerHTML = response.successMessage;
					document.getElementById('successMessageDiv').style.display = '';
					PartsPendingApprovalQueue.callUpdateApprovedPart();
				}else{
					console.log(response.errorMessage);
					document.getElementById('errorMessage').innerHTML = response.errorMessage;
					document.getElementById('errorMessageDiv').style.display = '';
				}
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});
	}
	
}

var PartsPendingApprovalQueue = new PartsPendingApprovalQueue();