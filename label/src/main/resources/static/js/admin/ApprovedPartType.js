var ApprovedTable;
var resultnew;
var dataset = [];
$(document).ready(function(){
	ApprovedPartType.callUpdateApproved();
	document.getElementById('addButton').addEventListener('click', ApprovedPartType.displayAddNewApprovedModal);
	document.getElementById('addApproved').addEventListener('click', ApprovedPartType.saveUpdateApprovedPartType);
	document.getElementById('saveApproved').addEventListener('click', ApprovedPartType.saveUpdateApprovedPartType);
	document.getElementById('cancelButton').addEventListener('click', ApprovedPartType.close);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewApprovedModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	ApprovedTable = $('#ApprovedTable').DataTable(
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
						data : "approvedPartTypeId"
					},
					{
						targets : 1, className: "text-center",
						data : "partTypeName",
						render: function (data, type, row, meta) {
							return '<a href="/admin/getApprovedPart?partTypeNameTx='+data+'" th:text="#{'+data+'}">'+data+'</a>';							
						}
					},
					{
						targets : 2, className: "text-center",
						data : "approvalGroupEmail", //QC53722 added
						orderable : false
					},
					{
						targets : 3, className: "text-center",
						data : "activeFl",
						orderable : false
					},
					{targets: 4, className: "text-center", orderable: false, data: "approvedPartTypeId",
						render: function (data, type, row, meta) {
							return '<i class="far fa-edit click-edit" onClick= "displayEditApprovedModal('+data+')"/>';
						}
					},
					{targets: 5, className: "text-center", orderable: false, data: "approvedPartTypeId",
						render: function (data, type, row, meta) {
							return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
						}
					}

					]



			});







});



function fillData(resultnew){
	ApprovedTable.clear();
	dataset = [];

	for(var i = 0; i<resultnew.approvedPartTypes.length;i++){
		dataset
		.push({
			approvedPartTypeId : resultnew.approvedPartTypes[i].approvedPartTypeId,
			partTypeName : resultnew.approvedPartTypes[i].partTypeName,
			approvalGroupEmail : resultnew.approvedPartTypes[i].approvalGroupEmail, //QC53722
			activeFl : resultnew.approvedPartTypes[i].activeFl,
		});
	}



	ApprovedTable.rows.add(dataset);

	ApprovedTable.order([ 0, "asc" ]);
	ApprovedTable.draw();



}



function displayEditApprovedModal(id){



	ApprovedPartType.getApprovedById(id);



}
function confirmDelete(approvedPartTypeId)
{
	var x = confirm("Are you sure that you want to delete the Approved Part Type?");
	if (x)
		ApprovedPartType.deleteApprovedPartType(approvedPartTypeId);
	else
		return false;
}
ApprovedPartType = function(){
	var ApprovedTable;
	var savedApproved;




	this.displayAddNewApprovedModal = function() {
		$('#AddNewApprovedModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('saveApproved').style.display = 'none';
		document.getElementById('addApproved').style.display = '';
		$('#AddNewApprovedModal').modal('show');
		$('#AddNewApprovedModal').trigger("reset");
		$('#AddNewApprovedModalLabel').text("Add Approved Part Type");
		document.getElementById('activeFl').checked = true;
		$("#AddNewApprovedModal").removeClass('was-validated');

	}
	this.saveUpdateApprovedPartType = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';

		var form = $("#AddNewApprovedForm");
		if (form[0].checkValidity() === false) {
			form.addClass('was-validated');
			return;
		}

		var formData = new FormData();

		formData.append('partTypeName', document.getElementById('partTypeName').value.trim());
		formData.append('approvalGroupEmail', document.getElementById('approvalGroupEmail').value.trim());  //QC53722 
		formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
		if(ApprovedPartType.savedApproved != null && ApprovedPartType.savedApproved != undefined){
			formData.append('approvedPartTypeId', ApprovedPartType.savedApproved.approvedPartTypeId);
		}
		ApprovedPartType.close();
		$('#processingModal').modal('show');

		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveApprovedPartType', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');

			var result = JSON.parse(xhr.response);
			if (result.errorMessages) {
				$('#AddNewApprovedModal').modal('hide');
				var errorMessage = '';
				for (var i=0;i<result.errorMessages.length;i++) {
					errorMessage += result.errorMessages[i] + "<br/>";
				}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
			}
			if (result.successMessages) {
				$('#AddNewApprovedModal').modal('hide');
				var successMessage = '';
				for (var i=0;i<result.successMessages.length;i++) {
					successMessage += result.successMessages[i] + "<br/>";
				}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				ApprovedPartType.callUpdateApproved();
			}
		};
		ApprovedPartType.savedApproved = null;
		xhr.send(formData);
		return false;
	}

	this.getApprovedById = function(approvedPartTypeId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
//		document.getElementById('EditPackagingErrorMessageDiv').style.display =
//		'none';

		$('#processingModal').modal('show');

		var formData = new FormData();
		formData.append('approvedPartTypeId', approvedPartTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getApprovedById', true);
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
				ApprovedPartType.savedApproved = result.approvedPartType;

				document.getElementById('partTypeName').value = ApprovedPartType.savedApproved.partTypeName;
				document.getElementById('approvalGroupEmail').value = ApprovedPartType.savedApproved.approvalGroupEmail; //QC53722
				document.getElementById('activeFl').checked = (ApprovedPartType.savedApproved.activeFl == 'Y' ? true : false);
				document.getElementById('addApproved').style.display = 'none';
    			document.getElementById('saveApproved').style.display = '';
				$("#AddNewApprovedForm").removeClass('was-validated');
				$('#AddNewApprovedModalLabel').text("Edit Approved Part Type");
				$('#AddNewApprovedModal').modal('show');
				ApprovedPartType.callUpdateApproved();

			}
		};
		xhr.send(formData);
		return false;
	}

	this.deleteApprovedPartType = function(approvedPartTypeId){
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('approvedPartTypeId', approvedPartTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteApprovedPartType', true);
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
				$('#AddNewApprovedModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				ApprovedPartType.callUpdateApproved();
			}
		};
		xhr.send(formData);
		return false;

	}

	this.close = function(){
		$('#AddNewApprovedModal').modal('hide');
	}

	this.callUpdateApproved = function(){
		$.ajax({
			url: '/admin/getUpdatedApprovedPartType',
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



var ApprovedPartType = new ApprovedPartType();