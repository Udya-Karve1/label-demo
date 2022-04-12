var resultnew;
$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateWarehouse.search);
	document.getElementById('addNewWarehouseButton').addEventListener('click', updateWarehouse.displayAddNewWarehouseModal);
	document.getElementById('searchWmsTypeCode').addEventListener('change',updateWarehouse.displayFreightCarrier);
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
    		},
//    		QC- 48067 start
	        {targets: 3, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
	        	}//QC - 48067 end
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
	updateWarehouse.packagingTypeListTable = $('#packagingTypeListTable').DataTable(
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
							targets : 0,
							className: "text-center",
							data : "packagingTypeName"
						},
						{
							targets : 1,
							className: "text-center",visible : false,
							data : "id"
						},
						
						{
							targets : 2,className: "text-center",
							data : "averageCost",
							orderable : false,
							render: function (data, type, row, meta) {
				        		dispVal = data;
				        		//if (type === 'display' || type === 'filter') {//QC48715
				        				return "<input type='text' id='averageCost-" + row.id + "' value='" + data + "' maxlength='90' class='form-control col-md-10 form-control-sm editor-averageCost'>";
				        			/*} else {
				        				return '';
				        			}*/
				        }
						}	
								]

			});
	updateWarehouse.packagingTypeListTable.on('change', 'input.editor-averageCost', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateWarehouse.packagingTypeListTable.row(rowTR).data();
		rowData.averageCost = $(this).prop('value');
		
    } );
});
//QC- 48067 start
function confirmDelete(id)
{
  var x = confirm("Are you sure you want to delete warehouse?");
  if (x)
	  updateWarehouse.deleteWarehouse(id);
  else
    return false;
}
function fillData(resultnew){
	updateWarehouse.warehouseTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.warehouse.length;i++){
		dataset
		.push({
			id : resultnew.warehouse[i].id,
			code : resultnew.warehouse[i].code,
			name : resultnew.warehouse[i].name
		});
	}

	updateWarehouse.warehouseTable.rows.add(dataset);
	
	updateWarehouse.warehouseTable.order([ 0, "asc" ]);
	updateWarehouse.warehouseTable.draw();

}// QC- 48067 end
UpdateWarehouse = function() {
	
	var warehouseTable;
	var savedWarehouse;
	
	this.search = function() {
		$('#errorWarehouseMessage').hide();
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		updateWarehouse.warehouseTable.clear();
		updateWarehouse.savedWarehouse = null;
		document.getElementById('warehouseTableDiv').style.display = 'none';
		
		var warehouseCd = document.getElementById('searchWarehouseCd').value.trim();
		
		/*if (warehouseCd == '') {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		*/
		var formData = new FormData();
		formData.append('warehouseCd', warehouseCd);

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateWarehouseSearch', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
			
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
		$('#errorWarehouseMessage').hide();
		$('#freightCarrierInfo').hide();
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateWarehouseErrorMessageDiv').style.display = 'none';
		document.getElementById("updateWarehouseForm").reset();
		updateWarehouse.savedWarehouse = null;
		document.getElementById('activeFl').checked = true;//QC45708-ALPS - Add an Active_FL column to the warehouse table
		$("#updateWarehouseForm").removeClass('was-validated');
		updateWarehouse.callUpdateWarehouse();
		$('#updateWarehouseModalLabel').text("Add Warehouse");
		$('#updateWarehouseModal').modal('show');
	}
	
	this.saveUpdateWarehouse = function() {
		$('#errorWarehouseMessage').hide();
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
	    formData.append('activeFlag', document.getElementById('activeFl').checked ? 'Y' : 'N');//QC45708-ALPS - Add an Active_FL column to the warehouse table
	    formData.append('sendToWmsFl', (document.getElementById('sendToWmsFl').checked)?'Y':'N');
	    formData.append('freightCarrierInfo', (document.getElementById('displayFreightCarrierInfo').checked)?'Y':'N');
	    if($('#searchWmsTypeCode').val() != null)
	    	{
	    	formData.append('wmsTypeCd', $('#searchWmsTypeCode').val());
	    	}
	    else{
	    	$('#errorWarehouseMessage').html('Kindly select WMS type');
			
			$('#errorWarehouseMessage').show();
			return;
	    }
	    var fieldList = [];
	    var packagingType
		var idx = 0;
	    updateWarehouse.packagingTypeListTable.rows().eq(0).each(function (index) {
	    	
	    	var rowData = updateWarehouse.packagingTypeListTable.row(index).data();
	    	
	    	fieldList.push({ 
	    		"LabelPackagingType.id" : rowData.id,
				"packagingTypeName": rowData.packagingTypeName,
				"averageCost": rowData.averageCost
        	});
	    	
			idx++;
	});
	    formData.append('fieldListJSON', JSON.stringify(fieldList));
	    
//	   formData.append('PackagingListJSON', JSON.stringify(${activePackagingTypeList}));
	   // formData.append('averageLabelRate', parseFloat(document.getElementById('averageLabelRate').value.trim()));
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateWarehouseSave', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
			
    		if (result.errorMessages) {
    			$('#updateWarehouseModal').modal('hide');//QC- 48067 
    			var errorMessage = '';
    			
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;// QC- 48067
				document.getElementById('errorMessageDiv').style.display = ''; //QC- 48067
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
//	QC- 48067 start
	this.deleteWarehouse = function(id){
		$('#errorWarehouseMessage').hide();
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('id', id);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteWarehouse', true);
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
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
    			updateWarehouse.search();
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    			
    		}
		};
		xhr.send(formData);
		return false;
		
	}//QC-48067 end
	
	this.getWarehouse = function(warehouseCd) {
		$('#errorWarehouseMessage').hide();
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
    			
    			$('#updateWarehouseModalLabel').text('Edit Warehouse');
    			document.getElementById('code').value = updateWarehouse.savedWarehouse.code;
    			document.getElementById('name').value = updateWarehouse.savedWarehouse.name;
    			document.getElementById('addressTx01').value = updateWarehouse.savedWarehouse.addressTx01;
    			document.getElementById('addressTx02').value = updateWarehouse.savedWarehouse.addressTx02;
    			document.getElementById('addressTx03').value = updateWarehouse.savedWarehouse.addressTx03;
    			document.getElementById('addressTx04').value = updateWarehouse.savedWarehouse.addressTx04;
    			document.getElementById('shcUrl').value = updateWarehouse.savedWarehouse.shcUrl;
    		//	document.getElementById('sendToLscFl').checked
    			//QC45708-ALPS - Add an Active_FL column to the warehouse table
    			document.getElementById('activeFl').checked = (updateWarehouse.savedWarehouse.activeFlag == 'Y' ? true : false);
    			$('#sendToLscFl').prop( "checked", (updateWarehouse.savedWarehouse.sendToLscFl == 'Y'));
    			$('#sendToWmsFl').prop( "checked", (updateWarehouse.savedWarehouse.sendToWmsFl == 'Y'));
    			$('#displayFreightCarrierInfo').prop( "checked", (updateWarehouse.savedWarehouse.freightCarrierInfo == 'Y'));
//    			document.getElementById('sendToLscFl').value = updateWarehouse.savedWarehouse.sendToLscFl;
//    		    document.getElementById('sendToWmsFl').value = updateWarehouse.savedWarehouse.sendToWmsFl;
    		    
    		    if(updateWarehouse.savedWarehouse.wmsTypeCd != null){
    		    	$('#searchWmsTypeCode').val(updateWarehouse.savedWarehouse.wmsTypeCd);
    		    }
    		    updateWarehouse.packagingTypeListTable.clear();
    			for (var i = 0; i < result.packagingTypes.length; i++) {
    				
    		    	var data = {
    		    			averageCost: result.packagingTypes[i].averageCost,
    		    			id: result.packagingTypes[i].packagingType.id,
    		    			packagingTypeName: result.packagingTypes[i].packagingType.packagingTypeName
    		    		
    	        	}
    		    	updateWarehouse.packagingTypeListTable.row.add(data);
    			}
    			updateWarehouse.packagingTypeListTable.order([ 1, "asc" ]);
    			updateWarehouse.packagingTypeListTable.draw();
    		   // document.getElementById('searchWmsTypeCode').selected = updateWarehouse.savedWarehouse.wmsTypeCd;
    		//    document.getElementById('averageLabelRate').value = updateWarehouse.savedWarehouse.averageLabelRate;
    			
    			
    			$("#updateWarehouseForm").removeClass('was-validated');
    			$('#updateWarehouseModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
	this.callUpdateWarehouse = function(){
		$.ajax({
			  url: '/admin/updatedWarehouse',
			  method: 'POST'

			}).done(function(response) {
				

				resultnew = response;
				
				updateWarehouse.fillData(resultnew);
			
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
//	QC- 48067 start
	this.callUpdatedWarehouses = function(){
		$.ajax({
			  url: '/admin/getUpdatedWarehouses',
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
//	QC- 48067 end
this.displayFreightCarrier = function(){
var options = document.getElementById('searchWmsTypeCode');
	for (var i=0; i < options.length; i++) {
		if (options[i].selected) {
			if (options[i].value == 'RP2012') {
				$('#freightCarrierInfo').hide();
			//	$('#displayFreightCarrierInfo').hide();
			}
			else {
				$('#freightCarrierInfo').show();
			//	$('#displayFreightCarrierInfoLabel').show();
			}
		}
	}
}
this.fillData = function(result) {
	updateWarehouse.packagingTypeListTable.clear();
	updateWarehouse.packagingTypeListTable.rows.add(result.activePackagingTypeList);
	updateWarehouse.packagingTypeListTable.order([ 0, "asc" ]);
	updateWarehouse.packagingTypeListTable.draw();
		
}
}
var updateWarehouse = new UpdateWarehouse();