$(document).ready(function(){
	document.getElementById('searchButton').addEventListener('click', updateUser.search);
	document.getElementById('addNewUserButton').addEventListener('click', updateUser.displayAddNewUserModal);
	
	document.getElementById('saveUpdateUserButton').addEventListener('click', updateUser.saveUpdateUser);
	
	general.addEnterEvent('searchAvnetGlobalUserId', updateUser.search);
	general.addEnterEvent('searchLastName', updateUser.search);
	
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
	getSelectValue = function() 
	{
		updateUser.userOperationTable.clear();
		var selectedValue = document.getElementById("userRoleId").value;

		if (updateUser.savedUser == null) {
		for(var i =0; i < updateUser.operationList.length ; i++ ) {

			if( selectedValue == updateUser.operationList[i].id) {
				var data = {
				operationNm: updateUser.operationList[i].name	
				}
				updateUser.userOperationTable.row.add(data);

			}
			}
		} else {
				for (var k = 0; k < updateUser.operationList.length; k++) {
					if( selectedValue == updateUser.operationList[k].id) {
			    	var data = {
			    			
			    		operationNm: updateUser.operationList[k].name,
			    	}
			    		updateUser.userOperationTable.row.add(data);
		}
		}
		}
		updateUser.userOperationTable.order([ 0, "asc" ]);
		updateUser.userOperationTable.draw();
		
	}
	// userOperationTable - START
	updateUser.userOperationTable = $('#userOperationTable').DataTable( {
		info: false,
		searching: false,
		paging : true,
		pageLength: 10,
		bLengthChange : false, // hide the length dropdown
		language: { url: "/getDatatableLanguage" },
		order: [[ 0, "asc" ]],
    	columnDefs: [ 
    		{targets: 0, data: "operationNm"}
        ],
        rowCallback: function (row, data) {

        }
    } );
	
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
		
		/*if (avnetGlobalUserId == '' && lastNm == '') {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}*/
		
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
		document.getElementById('activeFl').checked = true;
		updateUser.savedUser = null;
		updateUser.userOperationTable.clear();
		getSelectValue();
		$("#updateUserForm").removeClass('was-validated');
		$('#updateUserModalLabel').text("Add User");
		$('#updateUserModal').modal('show');
	}
	
	this.saveUpdateUser = function() {
		document.getElementById('updateUserErrorMessageDiv').style.display = 'none';
		
	    var form = $("#updateUserForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    if (updateUser.savedUser != null) formData.append('id', updateUser.savedUser.id);
	    formData.append('userRole.id', document.getElementById('userRoleId').options[document.getElementById('userRoleId').selectedIndex].value);
	    formData.append('avnetGlobalUserId', document.getElementById('avnetGlobalUserId').value.trim().toUpperCase());
	    formData.append('firstNm', document.getElementById('firstNm').value.trim());
	    formData.append('lastNm', document.getElementById('lastNm').value.trim());
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    $('#updateUserModal').modal('hide');
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/updateUserSave', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			updateUser.search();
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
    			//$('#btnJournalVoucherEditGrid-label').text("Edit Journal Voucher")
    			$('#updateUserModalLabel').text("Edit User");
    			updateUser.userOperationTable.clear();
    			document.getElementById('avnetGlobalUserId').value = updateUser.savedUser.avnetGlobalUserId;
    			document.getElementById('firstNm').value = updateUser.savedUser.firstNm;
    			document.getElementById('lastNm').value = updateUser.savedUser.lastNm;
    			document.getElementById('userRoleId').value = updateUser.savedUser.userRole.id;
    			document.getElementById('activeFl').checked = (updateUser.savedUser.activeFl == 'Y' ? true : false);
    			getSelectValue();
    			$("#updateUserForm").removeClass('was-validated');
    			$('#updateUserModal').modal('show');
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var updateUser = new UpdateUser();