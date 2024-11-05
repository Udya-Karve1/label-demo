
	var shcTypeTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	SHCType.callUpdateSHCType();
	document.getElementById('addButton').addEventListener('click', SHCType.displayAddNewSHCTypeModal);
	document.getElementById('saveSHCType').addEventListener('click', SHCType.saveUpdateSHCCode);
	document.getElementById('addSHCType').addEventListener('click', SHCType.saveUpdateSHCCode);
	document.getElementById('cancelButton').addEventListener('click', SHCType.close);
	shcTypeTable = $('#shcTypeTable').DataTable(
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
							data : "shcTypeId",
							orderable : false								
						},
						{
							targets : 1, className: "text-center",
							data : "nameTx",
							orderable : false								
						},
						{
							targets : 2, className: "text-center",
							data : "approvedPartTypeNameTx",
							orderable : false								
						},
						{
							targets : 3, className: "text-center",
							data : "activeFl",
							orderable : false								
						},						
						{targets: 4, className: "text-center", orderable: false, data: "shcTypeId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditSHCCodeModal('+data+')"/>';
				        	}
				        },
				        {targets: 5, className: "text-center", orderable: false, data: "shcTypeId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	shcTypeTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.shcTypes.length;i++){
		dataset
		.push({
			shcTypeId : resultnew.shcTypes[i].shcTypeId,
			nameTx : resultnew.shcTypes[i].nameTx,
			approvedPartTypeNameTx : resultnew.shcTypes[i].approvedPartTypeNameTx,		// Added as part of QC#56428
			activeFl : resultnew.shcTypes[i].activeFl
		});
	}

	shcTypeTable.rows.add(dataset);
	
	shcTypeTable.order([ 0, "asc" ]);
	shcTypeTable.draw();

}

function displayEditSHCCodeModal(id){

	SHCType.getSHCTypeById(id);

}
function confirmDelete(shcTypeId)
{
  var x = confirm("Are you sure that you want to delete SHC Code?");
  if (x)
	  SHCType.deleteSCHTpye(shcTypeId);
  else
    return false;
}
SHCType = function(){
	var shcTypeTable;
	var savedSHCType;

	
	this.displayAddNewSHCTypeModal = function() {
		$('#AddNewSHCTypeModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('EditSHCTypeModalLabel').style.display = 'none';
		document.getElementById('AddNewSHCTypeModalLabel').style.display = '';
		document.getElementById('saveSHCType').style.display = 'none';
		document.getElementById('addSHCType').style.display = '';
		$('#AddNewSHCTypeModal').modal('show');
		$('#AddNewSHCTypeModal').trigger("reset");
		document.getElementById('activeFl').checked = true;
		$("#AddNewSHCTypeModal").removeClass('was-validated');
		
	}
	this.saveUpdateSHCCode = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	    var form = $("#AddNewSHCTypeForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('nameTx', document.getElementById('nameTx').value.trim());
	    formData.append('approvedPartTypeId', document.getElementById('approvedPartTypeDropdown').value);		// Added as part of QC#56428
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    if(SHCType.savedSHCType != null && SHCType.savedSHCType != undefined){
	    	formData.append('shcTypeId', SHCType.savedSHCType.shcTypeId);
	    }
	    SHCType.close();
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveSHCType', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			$('#AddNewSHCTypeModal').modal('hide');
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewSHCTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				SHCType.callUpdateSHCType();
    		}
		};
		SHCType.savedSHCType = null;
		xhr.send(formData);
		return false;
	}
	
	this.getSHCTypeById = function(shcTypeId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('shcTypeId', shcTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getSHCTypeById', true);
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
    			SHCType.savedSHCType = result.shcType;
    		
    			document.getElementById('nameTx').value = SHCType.savedSHCType.nameTx;    			
    			document.getElementById('approvedPartTypeDropdown').value = SHCType.savedSHCType.approvedPartTypeId;
    			document.getElementById('activeFl').checked = (SHCType.savedSHCType.activeFl == 'Y' ? true : false);
    			$("#AddNewSHCTypeForm").removeClass('was-validated');
    			document.getElementById('AddNewSHCTypeModalLabel').style.display = 'none';
    			document.getElementById('EditSHCTypeModalLabel').style.display = '';
    			document.getElementById('addSHCType').style.display = 'none';
    			document.getElementById('saveSHCType').style.display = '';
    			$('#AddNewSHCTypeModal').modal('show');
    			SHCType.callUpdateSHCType();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteSCHTpye = function(id){
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('shcTypeId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteSCHTpye', true);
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
    			$('#AddNewSHCTypeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				SHCType.callUpdateSHCType();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewSHCTypeModal').modal('hide');
	}
	
	this.callUpdateSHCType = function(){
		$.ajax({
			  url: '/admin/getUpdatedSHCType',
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

var SHCType = new SHCType();