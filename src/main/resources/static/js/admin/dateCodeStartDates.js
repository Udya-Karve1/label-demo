
	var dateCodeStartDatesTable;
	var resultnew;
	var dataset = [];
	$(document).ready(function(){
	DateCodeStartDates.callUpdatedDateCodeStartDates();
	document.getElementById('addButton').addEventListener('click', DateCodeStartDates.displayAddNewYearStartDateModal);
	document.getElementById('saveDateCode').addEventListener('click', DateCodeStartDates.saveUpdateStartDate);
	document.getElementById('cancelButton').addEventListener('click', DateCodeStartDates.close);
	dateCodeStartDatesTable = $('#dateCodeStartDatesTable').DataTable(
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
							data : "year",
							orderable : false								
						},
						{
							targets : 1, className: "text-center",
							data : "startingDate",
							orderable : false								
						},
						{targets: 2, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditDateCodeModal('+data+')"/>';
				        	}
				        },
				        {targets: 3, className: "text-center", orderable: false, data: "id", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	dateCodeStartDatesTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.startDates.length;i++){
		dataset
		.push({
			id : resultnew.startDates[i].id,
			year : resultnew.startDates[i].year,
			startingDate : resultnew.startDates[i].startDate
		});
	}

	dateCodeStartDatesTable.rows.add(dataset);
	
	dateCodeStartDatesTable.order([ 0, "asc" ]);
	dateCodeStartDatesTable.draw();

}

function displayEditDateCodeModal(id){

	DateCodeStartDates.getDateCodeStartDateById(id);

}
function confirmDelete(id)
{
  var x = confirm("Are you sure you want to delete Date Code Start Date?");
  if (x)
	  DateCodeStartDates.deleteDateCodeStartDate(id);
  else
    return false;
}
DateCodeStartDates = function(){
	var dateCodeStartDatesTable;
	var savedDateCode;

	
	this.displayAddNewYearStartDateModal = function() {
		$('#AddNewYearStartDateModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#AddNewYearStartDateModalLabel').text("Add Date Code Start Date");
		$('#saveDateCode').text("Add");
		$('#AddNewYearStartDateModal').modal('show');
		$('#AddNewYearStartDateModal').trigger("reset");
		$("#AddNewYearStartDateModal").removeClass('was-validated');
		
	}
	this.saveUpdateStartDate = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	    var form = $("#AddNewYearStartDateForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('year', document.getElementById('year').value.trim());
	    formData.append('startingDate', document.getElementById('startingDate').value.trim());
	    if(DateCodeStartDates.savedDateCode != null && DateCodeStartDates.savedDateCode != undefined){
	    	formData.append('id', DateCodeStartDates.savedDateCode.id);
	    }
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveDateCodeStartDate', true);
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
    		if (result.successMessages) {
    			$('#AddNewYearStartDateModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				DateCodeStartDates.callUpdatedDateCodeStartDates();
    		}
		};
		DateCodeStartDates.savedDateCode = null;
		xhr.send(formData);
		return false;
	}
	
	this.getDateCodeStartDateById = function(id) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	//	document.getElementById('EditPackagingErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('id', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getDateCodeStartDateById', true);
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
    			DateCodeStartDates.savedDateCode = result.startDate;
    		
    			document.getElementById('year').value = DateCodeStartDates.savedDateCode.year;
    			document.getElementById('startingDate').value = DateCodeStartDates.savedDateCode.startingDate;
    			$("#AddNewYearStartDateForm").removeClass('was-validated');
    			$('#AddNewYearStartDateModalLabel').text("Edit Date Code Start Date");
    			$('#saveDateCode').text("Save");
    			$('#AddNewYearStartDateModal').modal('show');
    			DateCodeStartDates.callUpdatedDateCodeStartDates();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteDateCodeStartDate = function(id){
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('id', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteDateCodeStartDate', true);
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
    			$('#AddNewYearStartDateModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				DateCodeStartDates.callUpdatedDateCodeStartDates();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewYearStartDateModal').modal('hide');
	}
	
	this.callUpdatedDateCodeStartDates= function(){
		$.ajax({
			  url: '/admin/getUpdatedDateCodeStartDates',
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

var DateCodeStartDates = new DateCodeStartDates();