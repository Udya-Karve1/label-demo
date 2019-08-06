var resultnew;
$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateWarehouse.search);
	document.getElementById('addNewWarehouseButton').addEventListener('click', updateWarehouse.displayAddNewWarehouseModal);
	
	document.getElementById('saveUpdateWarehouseButton').addEventListener('click', updateWarehouse.saveUpdateWarehouse);
	
	general.addEnterEvent('searchWarehouseCd', updateWarehouse.search);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when warehouse clicks screen
	});
	
	$('#updateWarehouseModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when warehouse clicks screen
	});
	
	// warehouseTable - START
	updateWarehouse.warehouseTable = $('#warehouseTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
		order: [[ 1, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, data: "code"},
	        {targets: 1, data: "name"},
    		{targets: 2, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return "<i class='far fa-edit click-edit' style='cursor: pointer;' />";
	        	}
	        }
        ]
    } );
	
	updateWarehouse.warehouseTable.on('click', 'i.click-edit', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateWarehouse.warehouseTable.row(rowTR).data();
		updateWarehouse.getWarehouse(rowData.code);
    } );
	
	document.getElementById('warehouseTableDiv').style.display = 'none';
	// warehouseTable - END
});

UpdateWarehouse = function() {
	
	var warehouseTable;
	var savedWarehouse;
	
	this.search = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		updateWarehouse.warehouseTable.clear();
		updateWarehouse.savedWarehouse = null;
		document.getElementById('warehouseTableDiv').style.display = 'none';
		
		var warehouseCd = document.getElementById('searchWarehouseCd').value.trim();
		
		if (warehouseCd == '') {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		var formData = new FormData();
		formData.append('warehouseCd', warehouseCd);

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateWarehouseSearch', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
			console.log(" upadtae warehouse search"+ result);
			if (result.warehouseList && result.warehouseList.length > 0) {
				updateWarehouse.warehouseTable.rows.add(result.warehouseList);
				updateWarehouse.warehouseTable.order([ 1, "asc" ]);
				updateWarehouse.warehouseTable.draw();
				document.getElementById('warehouseTableDiv').style.display = '';
			}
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
	
	this.displayAddNewWarehouseModal = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateWarehouseErrorMessageDiv').style.display = 'none';
		document.getElementById("updateWarehouseForm").reset();
		updateWarehouse.savedWarehouse = null;
		$("#updateWarehouseForm").removeClass('was-validated');
		$('#updateWarehouseModalLabel').text("Add Warehouse");
		$('#updateWarehouseModal').modal('show');
	}
	
	this.saveUpdateWarehouse = function() {
		document.getElementById('updateWarehouseErrorMessageDiv').style.display = 'none';
		
	    var form = $("#updateWarehouseForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    if (updateWarehouse.savedWarehouse != null) formData.append('id', updateWarehouse.savedWarehouse.id);
	    
	    formData.append('code', document.getElementById('code').value.trim().toUpperCase());
	    formData.append('name', document.getElementById('name').value.trim());
	    formData.append('addressTx01', document.getElementById('addressTx01').value.trim());
	    formData.append('addressTx02', document.getElementById('addressTx02').value.trim());
	    formData.append('addressTx03', document.getElementById('addressTx03').value.trim());
	    formData.append('addressTx04', document.getElementById('addressTx04').value.trim());
	    formData.append('shcUrl', document.getElementById('shcUrl').value.trim());
	    formData.append('sendToLscFl', (document.getElementById('sendToLscFl').checked)?'Y':'N');
	    console.log(document.getElementById('sendToLscFl').checked,"values 1");
	    console.log(document.getElementById('sendToWmsFl').checked,"values 2");
	    formData.append('sendToWmsFl', (document.getElementById('sendToWmsFl').checked)?'Y':'N');
	    formData.append('wmsTypeCd', $('#searchWmsTypeCode').val());
	    
	    formData.append('averageLabelRate', parseFloat(document.getElementById('averageLabelRate').value.trim()));
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateWarehouseSave', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
			console.log("RESULT OF JSON" + result);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			console.log("WAREHOUSE DATA "+result);
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('updateWarehouseErrorMessage').innerHTML = errorMessage;
				document.getElementById('updateWarehouseErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#updateWarehouseModal').modal('hide');
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.getWarehouse = function(warehouseCd) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateWarehouseErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('warehouseCd', warehouseCd);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getWarehouse', true);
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
    			updateWarehouse.savedWarehouse = result.warehouse;
    			console.log('value of wmstype',result);
    			$('#updateWarehouseModalLabel').text('Edit Warehouse');
    			document.getElementById('code').value = updateWarehouse.savedWarehouse.code;
    			document.getElementById('name').value = updateWarehouse.savedWarehouse.name;
    			document.getElementById('addressTx01').value = updateWarehouse.savedWarehouse.addressTx01;
    			document.getElementById('addressTx02').value = updateWarehouse.savedWarehouse.addressTx02;
    			document.getElementById('addressTx03').value = updateWarehouse.savedWarehouse.addressTx03;
    			document.getElementById('addressTx04').value = updateWarehouse.savedWarehouse.addressTx04;
    			document.getElementById('shcUrl').value = updateWarehouse.savedWarehouse.shcUrl;
    			document.getElementById('sendToLscFl').checked
    			
    			$('#sendToLscFl').prop( "checked", (updateWarehouse.savedWarehouse.sendToLscFl == 'Y'));
    			$('#sendToWmsFl').prop( "checked", (updateWarehouse.savedWarehouse.sendToWmsFl == 'Y'));
//    			document.getElementById('sendToLscFl').value = updateWarehouse.savedWarehouse.sendToLscFl;
//    		    document.getElementById('sendToWmsFl').value = updateWarehouse.savedWarehouse.sendToWmsFl;
    		    console.log("result new value", result);
    		    if(updateWarehouse.savedWarehouse.wmsTypeCd != null){
    		    	$('#searchWmsTypeCode').val(updateWarehouse.savedWarehouse.wmsTypeCd);
    		    }
    		    
    		   // document.getElementById('searchWmsTypeCode').selected = updateWarehouse.savedWarehouse.wmsTypeCd;
    		    document.getElementById('averageLabelRate').value = updateWarehouse.savedWarehouse.averageLabelRate;
    			
    			
    			$("#updateWarehouseForm").removeClass('was-validated');
    			$('#updateWarehouseModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var updateWarehouse = new UpdateWarehouse();