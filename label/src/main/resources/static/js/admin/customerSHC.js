
	var customerSHCTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	CustomerSHC.callUpdateCustomerSHC();
	document.getElementById('addButton').addEventListener('click', CustomerSHC.displayAddNewCodeModal);
	document.getElementById('addCode').addEventListener('click', CustomerSHC.addUpdateCode);
	document.getElementById('saveCode').addEventListener('click', CustomerSHC.addUpdateCode);
	document.getElementById('cancelButton').addEventListener('click', CustomerSHC.close);
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewCodeModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	customerSHCTable = $('#customerSHCTable').DataTable(
			{
				paging : true,
				info : false,
				searching : false,									
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "customerSHCCode"
						},
						{
							targets : 1, className: "text-center",
							data : "customerSHCTypeID"
						},
					
						{targets: 2, className: "text-center", orderable: false, data: "customerSHCID", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditCodeModal('+data+')"/>';
				        	}
				        },
				        {targets: 3, className: "text-center", orderable: false, data: "customerSHCID", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	customerSHCTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.customerSHCs.length;i++){
		dataset
		.push({
			customerSHCID : resultnew.customerSHCs[i].customerSHCID,
			customerSHCCode : resultnew.customerSHCs[i].customerSHCCode,
			customerSHCTypeID : resultnew.customerSHCs[i].customerSHCTypeID
		});
	}

	customerSHCTable.rows.add(dataset);
	
	customerSHCTable.order([ 0, "asc" ]);
	customerSHCTable.draw();

}

function displayEditCodeModal(id){

	CustomerSHC.getCodeById(id);

}
function confirmDelete(customerSHCID)
{
  var x = confirm("Are you sure that you want to delete the Customer SHC?");
  if (x)
	  CustomerSHC.deleteCustomerSHC(customerSHCID);
  else
    return false;
}
CustomerSHC = function(){
	var customerSHCTable;
	var savedCode;

	
	this.displayAddNewCodeModal = function() {
		$('#AddNewCodeModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('saveCode').style.display = 'none';
		document.getElementById('addCode').style.display = '';
		$('#AddNewCodeModal').modal('show');
		$('#AddNewCodeModal').trigger("reset");
		$('#AddNewCodeModalLabel').text("Add SHC Code");
		$("#AddNewCodeModal").removeClass('was-validated');
		
	}
	this.addUpdateCode = function() {
		var shcStatus=document.getElementById('customerSHCTypeID').value.trim();	
		for(var i = 0; i<resultnew.activeCustomerSHCId.length;i++){
			var activeSHCType = resultnew.activeCustomerSHCId[i];
		if(shcStatus == activeSHCType)
			{
			CustomerSHC.close();
			document.getElementById('errorMessage').innerHTML = 'This SHC Type is currently inactive';
			document.getElementById('errorMessageDiv').style.display = '';
			return false;
			}
		}
		CustomerSHC.saveUpdateCode();
	}
	this.saveUpdateCode = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	    var form = $("#AddNewCodeForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('customerSHCCode', document.getElementById('customerSHCCode').value.trim());	    
	    formData.append('customerSHCTypeID', document.getElementById('customerSHCTypeID').value.trim());
	    if(CustomerSHC.savedCode != null && CustomerSHC.savedCode != undefined){
	    	formData.append('customerSHCID', CustomerSHC.savedCode.customerSHCID);
	    }
	    CustomerSHC.close();
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveCustomerSHC', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			$('#AddNewCodeModal').modal('hide');
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewCodeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				CustomerSHC.callUpdateCustomerSHC();
    		}
		};
		CustomerSHC.savedCode = null;
		xhr.send(formData);
		return false;
	}
	
	this.getCodeById = function(customerSHCID) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('customerSHCID', customerSHCID);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getCustomerSHCByID', true);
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
    			CustomerSHC.savedCode = result.customerSHC;
 
    			document.getElementById('customerSHCCode').value = CustomerSHC.savedCode.customerSHCCode;
    			document.getElementById('customerSHCTypeID').value = CustomerSHC.savedCode.customerSHCTypeID;
    			document.getElementById('addCode').style.display = 'none';
    			document.getElementById('saveCode').style.display = '';
    			$("#AddNewCodeForm").removeClass('was-validated');
    			$('#AddNewCodeModalLabel').text("Edit Code");
    			$('#AddNewCodeModal').modal('show');
    			CustomerSHC.callUpdateCustomerSHC();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteCustomerSHC = function(customerSHCID){
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('customerSHCID', customerSHCID);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteCustomerSHC', true);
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
    			$('#AddNewCodeModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    			CustomerSHC.callUpdateCustomerSHC();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewCodeModal').modal('hide');
	}
	
	this.callUpdateCustomerSHC = function(){
		$.ajax({
			  url: '/admin/getUpdatedCustomerSHC',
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

var CustomerSHC = new CustomerSHC();