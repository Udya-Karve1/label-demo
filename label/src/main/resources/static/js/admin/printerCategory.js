
var printerCategoryTable;
var resultnew;

$(document).ready(function(){
	printerCategory.callUpdatePrinterCategory();
	document.getElementById('addButtonCtg').addEventListener('click', printerCategory.displayAddNewPrinterCtgModal);
	document.getElementById('savePrinterCategory').addEventListener('click', printerCategory.saveUpdateLabelPrinterCtg);
	document.getElementById('cancelButton').addEventListener('click', printerCategory.close);
	
	printerCategoryTable = $('#printerCategoryTable').DataTable(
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
							data : "categoryName"
						},
						
						{
							targets : 1, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						
						{targets: 2, className: "text-center", orderable: false, data: "labelPrinterCategoryId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditCategoryModal('+data+')"/>';
				        	}
				        },
				        {targets: 3, className: "text-center", orderable: false, data: "labelPrinterCategoryId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});
	
	
});

function fillData(resultnew){
	printerCategoryTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.labelPrinterCategory.length;i++){
		dataset
		.push({
			labelPrinterCategoryId : resultnew.labelPrinterCategory[i].labelPrinterCategoryId,
			categoryName : resultnew.labelPrinterCategory[i].categoryName,
			activeFl : resultnew.labelPrinterCategory[i].activeFl
		});
	}

	printerCategoryTable.rows.add(dataset);
	
	printerCategoryTable.order([ 0, "asc" ]);
	printerCategoryTable.draw();

}

PrinterCategory = function(){
	var printerCategoryTable;
	var savedPrinterCategory;
	
	this.displayAddNewPrinterCtgModal = function() {
		$('#AddNewPrinterCategoryModal').find('form').trigger('reset');
		$('#AddNewPrinterCategoryModal').modal('show');
		$('#AddNewPrinterCategoryModal').trigger("reset");
	//	$('#AddNewPrinterCategoryModal').text("Edit Printer Category");
		document.getElementById('activeFl').checked = true;
		$("#AddNewPrinterCategoryModal").removeClass('was-validated');

	}
	
	this.saveUpdateLabelPrinterCtg = function() {
		document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = 'none';
		
	    var form = $("#AddNewPrinterCategoryForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('categoryName', document.getElementById('printerCategoryName').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    
	    if(printerCategory.savedPrinterCategory != null && printerCategory.savedPrinterCategory != undefined){
	    	formData.append('labelPrinterCategoryId', printerCategory.savedPrinterCategory.labelPrinterCategoryId);
	    }

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/savePrinterCategory', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('AddNewPrinterErrorMessage').innerHTML = errorMessage;
				document.getElementById('AddNewPrinterCtgErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewPrinterCategoryModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				printerCategory.callUpdatePrinterCategory();
    		}
		};
		printerCategory.savedPrinterCategory = null;
		xhr.send(formData);
		return false;
	}
	
	this.getPrinterCtgById = function(categoryId) {
	    document.getElementById('errorMessageDiv').style.display = 'none';
	    document.getElementById('successMessageDiv').style.display = 'none';

	    //printerCategory.getPrinterCtgType().then(() => {
	        $('#processingModal').modal('show');
	        var formData = new FormData();
	        formData.append('categoryId', categoryId);
	        
	        var xhr = new XMLHttpRequest();
	        xhr.open('POST', '/admin/getPrinterCategoryById', true);
	        
	        xhr.onload = function () {
	            $('#processingModal').modal('hide');
	            var result = JSON.parse(xhr.response);
	            if (result.errorMessages) {
	                var errorMessage = result.errorMessages.join("<br/>");
	                document.getElementById('errorMessage').innerHTML = errorMessage;
	                document.getElementById('errorMessageDiv').style.display = '';
	            } else {
	            	printerCategory.savedPrinterCategory = result.printerCategory;
	            	
	            console.log(printerCategory.savedPrinterCategory);
	            console.log(printerCategory.savedPrinterCategory.activeFl);
	               // document.getElementById("printerType").value = labelPrinter.savedPrinter.printerTypeId || "";
	                document.getElementById('printerCategoryName').value = printerCategory.savedPrinterCategory.categoryName;
	                document.getElementById('activeFl').checked = (printerCategory.savedPrinterCategory.activeFl === 'Y');
	                $("#AddNewPrinterCategoryForm").removeClass('was-validated');
	                $('#AddNewPrinterCtgModalLabel').text("Edit Printer Category");
	                $('#AddNewPrinterCategoryModal').modal('show');
	                printerCategory.callUpdatePrinterCategory();
	            }
	        };

	        xhr.send(formData);

	    return false; // Prevent default form submission
	}
	
	this.callUpdatePrinterCategory = function(){
		$.ajax({
			  url: '/admin/getUpdatedPrinterCategory',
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
	
	this.deletePrinterCategory = function(id){
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('labelPrinterCategoryId', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deletePrinterCategory', true);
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
				labelPrinter.callUpdatePrinter();
    		}
    		else{
    			printerCategory.callUpdatePrinterCategory();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
}

function displayEditCategoryModal(id){

	printerCategory.getPrinterCtgById(id);

}

function confirmDelete(labelPrinterCategoryId)
{
	console.log(labelPrinterCategoryId);
  var x = confirm("Are you sure you want to delete label printer category?");
  if (x)
	  printerCategory.deletePrinterCategory(labelPrinterCategoryId);
  else
    return false;
}

var printerCategory = new PrinterCategory();