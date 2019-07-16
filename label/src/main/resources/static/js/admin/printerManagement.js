
	var printerTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	labelPrinter.callUpdatePrinter();
	document.getElementById('addButton').addEventListener('click', labelPrinter.displayAddNewPrinterModal);
	document.getElementById('savePrinter').addEventListener('click', labelPrinter.saveUpdateLabelPrinter);
	document.getElementById('cancelButton').addEventListener('click', labelPrinter.close);
	printerTable = $('#printerTable').DataTable(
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
							data : "printerNm"
						},
						{
							targets : 1, className: "text-center",
							data : "networkNm"
						},
						{
							targets : 2, className: "text-center",
							data : "networkIpAddr"
						},
						{
							targets : 3, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{
							targets : 4, className: "text-center",
							data : "notesTx",
							orderable : false								
						},	
						{targets: 5, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditPrinterModal('+data+')"/>';
				        	}
				        } ,
				        {targets: 6, className: "text-center", orderable: false, data: "labelPrinterId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	printerTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.labelPrinters.length;i++){
		dataset
		.push({
			labelPrinterId : resultnew.labelPrinters[i].labelPrinterId,
			printerNm : resultnew.labelPrinters[i].printerNm,
			networkNm : resultnew.labelPrinters[i].networkNm,
			networkIpAddr : resultnew.labelPrinters[i].networkIpAddr,
			activeFl : resultnew.labelPrinters[i].activeFl,
			notesTx : resultnew.labelPrinters[i].notesTx
		});
	}

	printerTable.rows.add(dataset);
	
	printerTable.order([ 0, "asc" ]);
	printerTable.draw();

}

function displayEditPrinterModal(id){

	labelPrinter.getPrinterById(id);

}
function confirmDelete(labelPrinterId)
{
  var x = confirm("Are you sure you want to delete label printer?");
  if (x)
	  labelPrinter.deleteLabelPrinter(labelPrinterId);
  else
    return false;
}
LabelPrinter = function(){
	var printerTable;
	var savedPrinter;

	
	this.displayAddNewPrinterModal = function() {
		$('#AddNewPrinterModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#AddNewPrinterModal').modal('show');
		$('#AddNewPrinterModal').trigger("reset");
	//	$('#AddNewPrinterModal').text("Edit Printer");
		document.getElementById('activeFl').checked = true;
		$("#AddNewPrinterModal").removeClass('was-validated');
		
	}
	this.saveUpdateLabelPrinter = function() {
		document.getElementById('AddNewPrinterErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewPrinterForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('printerNm', document.getElementById('name').value.trim());
	    
	    formData.append('networkNm', document.getElementById('networkname').value.trim());
	    formData.append('networkIpAddr', document.getElementById('networkIpAddress').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    formData.append('notesTx', document.getElementById('notes').value.trim());
	    if(labelPrinter.savedPrinter != null && labelPrinter.savedPrinter != undefined){
	    	formData.append('labelPrinterId', labelPrinter.savedPrinter.labelPrinterId);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveLabelPrinter', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewPrinterErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewPrinterErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewPrinterModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				labelPrinter.callUpdatePrinter();
    		}
		};
		labelPrinter.savedPrinter = null;
		xhr.send(formData);
		return false;
	}
	
	this.getPrinterById = function(labelPrinterId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('labelPrinterId', labelPrinterId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getPrinterById', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			var result = JSON.parse(xhr.response);
			console.log('PRINTER VALUES',result);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		} else {
    			labelPrinter.savedPrinter = result.labelPrinters;
    		
    			document.getElementById('name').value = labelPrinter.savedPrinter.printerNm;
    			document.getElementById('networkname').value = labelPrinter.savedPrinter.networkNm;
    			document.getElementById('networkIpAddress').value = labelPrinter.savedPrinter.networkIpAddr;
    			document.getElementById('activeFl').checked = (labelPrinter.savedPrinter.activeFl == 'Y' ? true : false);
    			document.getElementById('notes').value = labelPrinter.savedPrinter.notesTx;
    			$("#AddNewPrinterForm").removeClass('was-validated');
    			$('#AddNewPrinterModalLabel').text("Edit Printer");
    			$('#AddNewPrinterModal').modal('show');
    			labelPrinter.callUpdatePrinter();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteLabelPrinter = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('labelPrinterId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteLabelPrinter', true);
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
    			labelPrinter.callUpdatePrinter();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewPrinterModal').modal('hide');
	}
	
	this.callUpdatePrinter = function(){
		$.ajax({
			  url: '/admin/getUpdatedLabelPrinter',
			  method: 'POST'

			}).done(function(response) {
				

				resultnew = response;
				console.log("value of result",resultnew);
				fillData(resultnew);
			
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
}

var labelPrinter = new LabelPrinter();