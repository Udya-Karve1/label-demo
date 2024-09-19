
	var packagingTypeTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
		labelFieldType.displayTable();
	//$('.editButton').click(displayEditPackagingModal);
	document.getElementById('addButton').addEventListener('click', labelFieldType.displayAddNewLabelFieldModal);
	document.getElementById('saveLabelTypeField').addEventListener('click', labelFieldType.saveUpdateLabelTypeField);
	document.getElementById('cancelButton').addEventListener('click',labelFieldType.close);
	document.getElementById('maxOccField').addEventListener("change", labelFieldType.maxOccFieldChange);
	//document.getElementById('DeleteButton').addEventListener('click',ConfirmDelete);
	labelTypeTable = $('#labelTypeFieldTable').DataTable(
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
				order : [ [2, "asc"], [1, "asc"] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "id"
						},
						{
							targets : 1, className: "text-center",
							data : "displayFieldNm"
															
						},
						{
							targets : 2, className: "text-center",
							data : "typeName",
							orderable : true								
						},
						{
							targets : 3, className: "text-center",
							data : "javaFieldNm",
							orderable : false								
								
						},
						{
							targets : 4, className: "text-center",
							data : "labelApplicationFieldNm"
															
								
						},
						{
							targets : 5, className: "text-center",
							data : "userInputRequiredFl",
							orderable : false								
								
						},
						{
							targets : 6, className: "text-center",
							data : "maximumOccurrenceFl",
							orderable : false,
							visible : false
							
						},
						{
							targets : 7, className: "text-center",
							data : "displayFieldHelpTx",
							orderable : false								
								
						},
						{targets: 8, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditLabelTypeFieldModal('+data+')"/>';
				        	}
				        } ,
				        {targets: 9, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	

	
	

});

function displayAddNewLabelFieldModal() {
		$('#AddNewLabelTypeFieldModal').modal('show');
}

function fillData(resultnew){
	labelTypeTable.clear();
	dataset = [];
	for(var i = 0; i<resultnew.labelTypeFields.length;i++){
	
		dataset
		.push({
			id : resultnew.labelTypeFields[i].id,
			displayFieldNm : resultnew.labelTypeFields[i].displayFieldNm,
			typeName : resultnew.labelTypeFields[i].labelType.name,
			javaFieldNm : resultnew.labelTypeFields[i].javaFieldNm,
			labelApplicationFieldNm : resultnew.labelTypeFields[i].labelApplicationFieldNm,
			userInputRequiredFl : resultnew.labelTypeFields[i].userInputRequiredFl,
			maximumOccurrenceFl : resultnew.labelTypeFields[i].maximumOccurrenceFl,
			displayFieldHelpTx : resultnew.labelTypeFields[i].displayFieldHelpTx
		});
	}

	labelTypeTable.rows.add(dataset);
	
	labelTypeTable.order([ 1, "asc" ]);
	labelTypeTable.draw();

}

function displayEditLabelTypeFieldModal(id){

	labelFieldType.getLabelTypeFieldById(id);

}
function confirmDelete(id)
{
  var x = confirm("Are you sure you want to delete label  type field?");
  if (x)
	  labelFieldType.deleteLabelTypeField(id);
  else
    return false;
}
LabelFieldType = function(){
	
	var savedLabelTypeField;
	
	
	this.displayAddNewLabelFieldModal = function() {
		
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#AddNewLabelTypeFieldModalLabel').text("Add Label Type Field");
		$('#AddNewLabelTypeFieldModal').modal('show');
		$('#AddNewLabelTypeFieldForm').trigger("reset");
		$("#AddNewLabelTypeFieldForm").removeClass('was-validated');
		
	}
	
	this.maxOccFieldChange = function() {
		var options = document.getElementById('maxOccField');
		for (var i=0; i < options.length; i++) {
			if (options[i].selected) {
				if (options[i].value == 'Y') {
					$('#userInputRequiredFL').attr("checked",true);
				}
				else {
					$('#userInputRequiredFL').attr("checked",false);
				}
			}
		}
	}
	
	this.saveUpdateLabelTypeField = function() {
		document.getElementById('AddNewLabelTypeFieldErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewLabelTypeFieldForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    var labelTypeField = {};
	    var labelType = {};
	    labelTypeField.displayFieldNm = document.getElementById('name').value.trim();
	    //formData.append('displayFieldNm', document.getElementById('name').value.trim());
	    labelType.id = $('#labelType').val();
	    labelTypeField.labelType = labelType;
	    //formData.append('labelType', labelType);
	    labelTypeField.javaFieldNm = document.getElementById('method').value.trim();
	    labelTypeField.labelApplicationFieldNm = document.getElementById('applicationFieldNm').value.trim();
	    labelTypeField.displayFieldHelpTx = document.getElementById('helpText').value.trim();
	    labelTypeField.maximumOccurrenceFl= document.getElementById('maxOccField').value.trim();
	    console.log("maximum occurence field",labelFieldType.maximumOccurrenceFl);
	    /*if(labelFieldType.maximumOccurrenceFl == 'Y') {
	    	$('#userInputRequiredFL').attr("checked",true);
	    }*/
	    labelTypeField.userInputRequiredFl = document.getElementById('userInputRequiredFL').checked ? 'Y' : 'N';
	    console.log('labelTypeField',labelTypeField);
	    //formData.append('javaFieldNm', document.getElementById('method').value.trim());
	    //formData.append('labelApplicationFieldNm', document.getElementById('applicationFieldNm').value.trim());
	    //formData.append('displayFieldHelpTx', document.getElementById('helpText').value.trim());
	    //formData.append('userInputRequiredFl', document.getElementById('userInputRequiredFL').checked ? 'Y' : 'N');	
	    if(labelFieldType.savedLabelTypeField != null && labelFieldType.savedLabelTypeField != undefined){
	    	labelTypeField.id = labelFieldType.savedLabelTypeField.id;
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveLabelTypeField', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewLabelFieldErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewLabelTypeFieldErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewLabelTypeFieldModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				labelFieldType.displayTable();
    		}
		};
		labelFieldType.savedLabelTypeField = null;
		xhr.setRequestHeader("Content-Type", "application/json");
		xhr.send(JSON.stringify(labelTypeField));
		return false;
	}
	
	this.getLabelTypeFieldById = function(labelTypeFieldId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('AddNewLabelTypeFieldErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('labelTypeFieldId', labelTypeFieldId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getLabelTypeFieldById', true);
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
    			
    			labelFieldType.savedLabelTypeField = result.labelTypeField;
    			
    			document.getElementById('name').value = labelFieldType.savedLabelTypeField.displayFieldNm;
    			 $("#labelType").val(labelFieldType.savedLabelTypeField.labelType.id);
    			 document.getElementById('method').value = labelFieldType.savedLabelTypeField.javaFieldNm;
    			 document.getElementById('applicationFieldNm').value = labelFieldType.savedLabelTypeField.labelApplicationFieldNm;
    			 document.getElementById('helpText').value = labelFieldType.savedLabelTypeField.displayFieldHelpTx;
    			 document.getElementById('maxOccField').value = labelFieldType.savedLabelTypeField.maximumOccurrenceFl;
    			 document.getElementById('userInputRequiredFL').checked = (labelFieldType.savedLabelTypeField.userInputRequiredFl == 'Y' ? true : false);
    			/*if(document.getElementById('maxOccField').value == 'Y'){
    				$('#userInputRequiredFL').attr("checked",true);
    			}*/
    			$("#AddNewLabelTypeFieldForm").removeClass('was-validated');
    			$('#AddNewLabelTypeFieldModalLabel').text("Edit Label Type Field");
    			$('#AddNewLabelTypeFieldModal').modal('show');
    			labelFieldType.displayTable();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteLabelTypeField = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('labelTypeFieldId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteLabelTypeField', true);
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
    			labelFieldType.displayTable();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewLabelTypeFieldModal').modal('hide');
	}
	
	this.displayTable = function(){
		$.ajax({
			  url: 'getlabeltypefields',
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

var labelFieldType = new LabelFieldType();

