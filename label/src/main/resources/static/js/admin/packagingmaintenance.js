
	var packagingTypeTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
		labelPackagingType.callUpdatePackage();
	//$('.editButton').click(displayEditPackagingModal);
	document.getElementById('addButton').addEventListener('click', labelPackagingType.displayAddNewPackagingModal);
	document.getElementById('savePackagingType').addEventListener('click', labelPackagingType.saveUpdateLabelPackagingType);
	document.getElementById('cancelButton').addEventListener('click',labelPackagingType.close);
	//document.getElementById('DeleteButton').addEventListener('click',ConfirmDelete);
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewPackagingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	packagingTypeTable = $('#packagingTypeTable').DataTable(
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
							data : "packagingTypeName"
						},
						{
							targets : 1, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{
							targets : 2, className: "text-center",
							data : "averageCost",
							orderable : false								
						},
						{ //QC#44423
							targets : 3, className: "text-center",
							data : "aoiLabelTypeID",
							orderable : false								
						},
						{
							targets : 4, className: "text-center",
							data : "createUser",
							orderable : false								
								
						},
						{
							targets : 5, className: "text-center",
							data : "createDt",
							orderable : false,
						render : function(data,type, row, meta) {
							return (moment(data).format('MM-DD-YYYY'));
							
							return data;
						}
															
						},
						{
							targets : 6, className: "text-center",
							data : "updateUser",
							orderable : false								
						},
						{
							targets : 7,className: "text-center",
							data : "updateDt",
							orderable : false,
							render : function(data,type, row, meta) {
								    return (moment(data).format('MM-DD-YYYY'));
								return data; 
							}
						},
						{targets: 8, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditPackagingModal('+data+')"/>';
				        	}
				        } ,
				        {targets: 9, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
				    /*   {targets: 8 className: "text-center"><i
						class="far fa-edit click-edit editButton"
						style="cursor: pointer;"
						id="'editButton'+${packagingType.id}" onClick="|displayEditPackagingModal(${packagingType.id})|"></i> <i
						class="fas fa-trash-alt" style="cursor: pointer;"
						id="'DeleteButton'+${packagingType.id}" onClick="|confirmDelete(${packagingType.id})|"></i>
						
				        }*/
	
				]

			});

	
	

});

function displayAddNewPackagingModal() {
		$('#AddNewPackagingModal').modal('show');
	}

function fillData(resultnew){
	packagingTypeTable.clear();
	dataset = [];
	for(var i = 0; i<resultnew.packagingTypes.length;i++){
	/*resultnew.packagingTypes.map(function(eachrow) {*/
		dataset
		.push({
			id : resultnew.packagingTypes[i].id,
			packagingTypeName : resultnew.packagingTypes[i].packagingTypeName,
			activeFl : resultnew.packagingTypes[i].activeFl,
			averageCost : resultnew.packagingTypes[i].averageCost,
			aoiLabelTypeID : resultnew.packagingTypes[i].aoiLabelTypeID != null ? resultnew.packagingTypes[i].aoiLabelTypeID : '' ,
			createUser : resultnew.packagingTypes[i].createUser != null ? resultnew.packagingTypes[i].createUser.avnetGlobalUserId : '' ,
			createDt : resultnew.packagingTypes[i].createDt,
			updateUser : resultnew.packagingTypes[i].updateUser != null ? resultnew.packagingTypes[i].updateUser.avnetGlobalUserId : '' ,
			updateDt : resultnew.packagingTypes[i].updateDt
		});
	}

	packagingTypeTable.rows.add(dataset);
	
packagingTypeTable.order([ 0, "asc" ]);
packagingTypeTable.draw();

}

function displayEditPackagingModal(id){

	labelPackagingType.getPackagingTypeById(id);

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
	var packagingTypeTable;
	var savedPackagingType;
	//this.table = function(){
	
		/*document.getElementById('dateCodeListDiv').style.display = '';
		$("#dateCodeListTable tbody tr").css('cursor', 'pointer');*/
	
	this.displayAddNewPackagingModal = function() {
		
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		//document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		$('#AddNewPackagingModalLabel').text("Add Packaging Type");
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
	    formData.append('averageCost', document.getElementById('averageCost').value.trim());
	    formData.append('aoiLabelTypeID', document.getElementById('aoiLabelTypeID').value.trim()); //QC#44423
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
				labelPackagingType.callUpdatePackage();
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
    			document.getElementById('averageCost').value = labelPackagingType.savedPackagingType.averageCost;
    			document.getElementById('aoiLabelTypeID').value = labelPackagingType.savedPackagingType.aoiLabelTypeID != null ? labelPackagingType.savedPackagingType.aoiLabelTypeID : '' ; //QC#44423
    			document.getElementById('activeFl').checked = (labelPackagingType.savedPackagingType.activeFl == 'Y' ? true : false);
    			
    			$("#AddNewPackagingForm").removeClass('was-validated');
    			$('#AddNewPackagingModalLabel').text("Edit Packaging Type");
    			$('#AddNewPackagingModal').modal('show');
    			labelPackagingType.callUpdatePackage();
    			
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
    		else{
    			labelPackagingType.callUpdatePackage();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewPackagingModal').modal('hide');
	}
	
	this.callUpdatePackage = function(){
		$.ajax({
			  url: '/admin/getUpdatedPackagingTypes',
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

var labelPackagingType = new LabelPackagingType();

