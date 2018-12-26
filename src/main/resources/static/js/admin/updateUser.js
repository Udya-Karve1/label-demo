$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateUser.search);
	document.getElementById('addNewUserButton').addEventListener('click', updateUser.displayAddNewUserModal);
	
	document.getElementById('saveUpdateUserButton').addEventListener('click', updateUser.saveUpdateUser);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#updateUserModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	// userTable - START
	updateUser.userTable = $('#userTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
		order: [[ 1, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, data: "avnetGlobalUserId"},
    		{targets: 1, data: "firstNm", 
	        	render: function (data, type, row, meta) {
	        		return row.firstNm + ' ' + row.lastNm;
	        	}
	        },
    		{targets: 2, data: "userRole.name"},
    		{targets: 3, className: "text-center", data: "activeFl"},
    		{targets: 4, className: "text-center", orderable: false, data: "id", 
	        	render: function (data, type, row, meta) {
	        		return "<i class='far fa-edit click-edit' style='cursor: pointer;' />";
	        	}
	        }
        ]
    } );
	
	updateUser.userTable.on('click', 'i.click-edit', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateUser.userTable.row(rowTR).data();
		updateUser.getUser(rowData.avnetGlobalUserId);
    } );
	
	document.getElementById('userTableDiv').style.display = 'none';
	// userTable - END
	
	// userOperationTable - START
	updateUser.userOperationTable = $('#userOperationTable').DataTable( {
		info: false,
		searching: false,
		pageLength: 10,
		bLengthChange : false, // hide the length dropdown
		language: { url: "/getDatatableLanguage" },
		order: [[ 1, "asc" ]],
    	columnDefs: [ 
	        {targets: 0, className: "text-center", data: "selected", 
	        	render: function (data, type, row, meta) {
	        		if (type === 'display' || type === 'filter') {
		        		return "<div class='custom-control custom-checkbox'>" +
		        			"<input type='checkbox' value='Y' class='custom-control-input editor-selected' id='selected-" + row.operationId + "'>" +
		        			"<label class='custom-control-label' for='selected-" + row.operationId + "'>&nbsp;</label>" +
		        			"</div>";
	        		}
	        		return data; // this will be used for sorting
	        	}
	        },
    		{targets: 1, data: "operationNm"}
        ],
        rowCallback: function (row, data) {
        	// Set the checked state of the checkbox in the table
        	$('input.editor-selected', row).prop('checked', data.selected == 'Y');
        }
    } );
	
	updateUser.userOperationTable.on('change', 'input.editor-selected', function () {
		var rowTR = $(this).closest('tr');
		var rowData = updateUser.userOperationTable.row(rowTR).data();
		rowData.selected = $(this).prop('checked') ? 'Y' : 'N';
		updateUser.userOperationTable.row(rowTR).data(rowData).draw(false);
    } );
	// userOperationTable - END
	
	// Load the list of user operations from the HTML
	updateUser.operationList = JSON.parse(document.getElementById('operationList').value);
});

UpdateUser = function() {
	
	var userTable;
	var userOperationTable;
	var operationList;
	var savedUser;
	
	this.search = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		updateUser.userTable.clear();
		updateUser.savedUser = null;
		document.getElementById('userTableDiv').style.display = 'none';
		
		var avnetGlobalUserId = document.getElementById('searchAvnetGlobalUserId').value.trim();
		var lastNm = document.getElementById('searchLastName').value.trim();
		
		if (avnetGlobalUserId == '' && lastNm == '') {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		
		var formData = new FormData();
		formData.append('avnetGlobalUserId', avnetGlobalUserId);
		formData.append('lastNm', lastNm);

		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateUserSearch', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
			if (result.userList && result.userList.length > 0) {
				updateUser.userTable.rows.add(result.userList);
				updateUser.userTable.order([ 1, "asc" ]);
				updateUser.userTable.draw();
				document.getElementById('userTableDiv').style.display = '';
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
	
	this.displayAddNewUserModal = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		document.getElementById("updateUserForm").reset();
		updateUser.savedUser = null;
		updateUser.updateUserOperationTable();
		$("#updateUserForm").removeClass('was-validated');
		$('#updateUserModal').modal('show');
	}
	
	this.updateUserOperationTable = function() {
		updateUser.userOperationTable.clear();
		for (var i = 0; i < updateUser.operationList.length; i++) {
	    	var data = {
	    		operationId: updateUser.operationList[i].id,
	    		operationNm: updateUser.operationList[i].name,
	    		selected: 'N'
        	}
			if (updateUser.savedUser != null) {
				for (var f=0;f<updateUser.savedUser.operationList.length;f++) {
					if (updateUser.savedUser.operationList[f].id == updateUser.operationList[i].id) {
						data.selected = 'Y';
						break;
					}
				}
			}
	    	updateUser.userOperationTable.row.add(data);
		}
		updateUser.userOperationTable.order([ 1, "asc" ]);
		updateUser.userOperationTable.draw();
	}
	
	this.saveUpdateUser = function() {
		document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		
	    var form = $("#updateUserForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    if (updateUser.savedLabel != null) formData.append('id', updateUser.savedLabel.id);
	    formData.append('labelType.id', document.getElementById('updateUserTypeId').options[document.getElementById('updateUserTypeId').selectedIndex].value);
	    formData.append('name', document.getElementById('updateUserName').value.trim());
	    formData.append('defaultLabelFl', document.getElementById('defaultLabelFl').checked ? 'Y' : 'N');

		var labelFieldList = [];
		var idx = 0;
		updateUser.labelTypeFieldTable.rows().eq(0).each(function (index) {
			var rowData = updateUser.labelTypeFieldTable.row(index).data();
			if (rowData.selected == 'Y') {
				labelFieldList.push({
					"labelTypeField.id": rowData.labelTypeFieldId,
					"fieldMaxOccurrenceQt": rowData.fieldMaxOccurrenceQt,
					"dataRequiredFl": rowData.dataRequiredFl
	        	});
				idx++;
			}
		});
		formData.append('labelFieldListJSON', JSON.stringify(labelFieldList));
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateUserSave', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('updateUserErrorMessage').innerHTML = errorMessage;
				document.getElementById('updateUserErrorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#updateUserModal').modal('hide');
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
	
	this.getUser = function(avnetGlobalUserId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('avnetGlobalUserId', avnetGlobalUserId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getUser', true);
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
    			updateUser.savedUser = result.user;
    			updateUser.updateUserOperationTable();
    			document.getElementById('avnetGlobalUserId').value = updateUser.savedUser.avnetGlobalUserId;
    			document.getElementById('firstNm').value = updateUser.savedUser.firstNm;
    			document.getElementById('lastNm').value = updateUser.savedUser.lastNm;
    			document.getElementById('userRoleId').value = updateUser.savedUser.userRole.id;
    			document.getElementById('activeFl').checked = (updateUser.savedUser.activeFl == 'Y' ? true : false);
    			
    			$("#updateUserForm").removeClass('was-validated');
    			$('#updateUserModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var updateUser = new UpdateUser();