$(document).ready(function(){
	//$('.editButton').click(displayEditPackagingModal);
	document.getElementById('addButton').addEventListener('click', labelPackagingType.displayAddNewPackagingModal);
	document.getElementById('savePackagingType').addEventListener('click', labelPackagingType.saveUpdateLabelPackagingType);
	//document.getElementById('editButton').addEventListener('click',displayEditPackagingModal);
	//document.getElementById('DeleteButton').addEventListener('click',ConfirmDelete);

});

function displayAddNewPackagingModal() {
		// document.getElementById('errorMessageDiv').style.display = 'none';
		// document.getElementById('successMessageDiv').style.display = 'none';
		// document.getElementById('AddNewPackagingErrorMessageDiv').style.display = 'none';
		// document.getElementById("AddNewPackagingForm").reset();
		// $("#AddNewPackagingForm").removeClass('was-validated');
		$('#AddNewPackagingModal').modal('show');
	}
	
function displayEditPackagingModal(id){
	//var rowTR = $(this).closest('tr');
	//var rowData = $('#packagingTypeTable').row(rowTR).data();
	labelPackagingType.getPackagingTypeById(id);
	//$('#EditPackagingModal').modal('show');
}
function confirmDelete(id)
{
  var x = confirm("Are you sure you want to delete label packaging type ?");
  if (x)
	  labelPackagingType.deletePackagingType(id);
  else
    return false;
}
LabelPackagingType = function(){
	var savedPackagingType;
	this.displayAddNewPackagingModal = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		//document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		$('#AddNewPackagingModal').modal('show');
		$('#AddNewPackagingForm').trigger("reset");
		//document.getElementById("AddNewPackagingForm").reset();
		document.getElementById('activeFl').checked = true;
		$("#AddNewPackagingForm").removeClass('was-validated');
		
	}
	this.saveUpdateLabelPackagingType = function() {
		document.getElementById('AddNewPackagingErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewPackagingForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('packagingTypeName', document.getElementById('name').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');	
	    if(labelPackagingType.savedPackagingType != null && labelPackagingType.savedPackagingType != undefined){
	    	formData.append('id', labelPackagingType.savedPackagingType.id);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/savePackagingTypes', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewPackagingErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewPackagingErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewPackagingModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    		}
		};
		 labelPackagingType.savedPackagingType = null;
		xhr.send(formData);
		return false;
	}
	
	this.getPackagingTypeById = function(packagingTypeId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('packagingTypeId', packagingTypeId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getPackagingTypeById', true);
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
    			
    			labelPackagingType.savedPackagingType = result.packagingType;
    			
    			document.getElementById('name').value = labelPackagingType.savedPackagingType.packagingTypeName;
    			document.getElementById('activeFl').checked = (labelPackagingType.savedPackagingType.activeFl == 'Y' ? true : false);
    			
    			$("#AddNewPackagingForm").removeClass('was-validated');
    			$('#AddNewPackagingModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deletePackagingType = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('packagingTypeId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deletePackagingType', true);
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
		};
		xhr.send(formData);
		return false;
		
	}
}

var labelPackagingType = new LabelPackagingType();

