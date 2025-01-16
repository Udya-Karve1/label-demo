
	var approvedPartTable;
	var resultnew;
	var approvedPartTypeRecord;
	var partTypeNameTx = document.getElementById('partTypeNameTxValue').value;
	var ApprovedPartTypeList=[];
	var ApprovedPartTypeIdList=[];
	var ApprovedPartTypeOption='';
	var dataset = [];
	$(document).ready(function(){
	ApprovedPart.callUpdateApprovedPart();
	ApprovedPart.getApprovedById();
	document.getElementById('addButton').addEventListener('click', ApprovedPart.displayAddNewPartModal);
	document.getElementById('savePart').addEventListener('click', ApprovedPart.addUpdatePart);
	document.getElementById('addPart').addEventListener('click', ApprovedPart.addUpdatePart);
	document.getElementById('cancelButton').addEventListener('click', ApprovedPart.close);
	document.getElementById('exportBtn').addEventListener('click', ApprovedPart.exportActiveApprovedPartsToCSV);//QC53749
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	
	$('#AddNewPartModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
	approvedPartTable = $('#approvedPartTable').DataTable(
			{
				paging : false,
				info : false,
				searching : true,									
				language : {
					url : "/getDatatableLanguage"
				},
				order : [ [ 0, "asc" ] ],
				columnDefs : [
						{
							targets : 0, className: "text-center",
							data : "partNumber"
						},
						/*{
							targets : 1, className: "text-center",
							data : "approvedPartTypeId"
						},*/
						{
							targets : 1, className: "text-center",
							data : "partMfgId"
						},
						{
							targets : 2, className: "text-center",
							data : "custPartNo"							
						},
						{
							targets : 3, className: "text-center",
							data : "supplierCode"							
						},	
						{
							targets : 4, className: "text-center",
							data : "activeFl",
							orderable : false								
						},
						{targets: 5, className: "text-center", orderable: false, data: "approvedPartId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="far fa-edit click-edit" onClick= "displayEditPartModal('+data+')"/>';
				        	}
				        },
				        {targets: 6, className: "text-center", orderable: false, data: "approvedPartId", 
				        	render: function (data, type, row, meta) {
				        		return '<i class="fas fa-trash-alt" onClick = "confirmDelete('+data+')"/>';
				        	}
				        }
	
				]

			});

	
	

});

function fillData(resultnew){
	approvedPartTable.clear();
	dataset = [];
	
	for(var i = 0; i<resultnew.approvedParts.length;i++){
		dataset
		.push({
			approvedPartId : resultnew.approvedParts[i].approvedPartId,
			partNumber : resultnew.approvedParts[i].partNumber,
			approvedPartTypeId : resultnew.approvedParts[i].approvedPartTypeId,
			partMfgId : resultnew.approvedParts[i].partMfgId,
			custPartNo : resultnew.approvedParts[i].custPartNo,
			activeFl : resultnew.approvedParts[i].activeFl,
			supplierCode : resultnew.approvedParts[i].supplierCode
		});
	}

	approvedPartTable.rows.add(dataset);
	
	approvedPartTable.order([ 0, "asc" ]);
	approvedPartTable.draw();

}

function displayEditPartModal(id){

	ApprovedPart.getPartById(id);

}
function confirmDelete(approvedPartId)
{
  var x = confirm("Are you sure that you want to inactive the part?");
  if (x)
	  ApprovedPart.deleteApprovedPart(approvedPartId);
  else
    return false;
}
ApprovedPart = function(){
	var approvedPartTable;
	var savedPart;

	
	this.displayAddNewPartModal = function() {
		$('#AddNewPartModal').find('form').trigger('reset');
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('savePart').style.display = 'none';
		document.getElementById('addPart').style.display = '';
		$('#AddNewPartModal').modal('show');
		$('#ApprovedPartTypeDrop').html(ApprovedPartTypeOption);
		$('#AddNewPartModal').trigger("reset");
		$('#AddNewPartModalLabel').text("Add Part");
		document.getElementById('activeFl').checked = true;
		$("#AddNewPartModal").removeClass('was-validated');
		
	}
	this.addUpdatePart = function() {
		var approvedStatus= document.getElementById('approvedPartSelected').options[document.getElementById('approvedPartSelected').selectedIndex].value.trim();	
		for(var i = 0; i<resultnew.activeApprovedPartTypeId.length;i++){
			var activeApprovedPartType = resultnew.activeApprovedPartTypeId[i];
		if(approvedStatus == activeApprovedPartType)
			{
			ApprovedPart.close();
			document.getElementById('errorMessage').innerHTML = 'This Approved Part Type is currently inactive';
			document.getElementById('errorMessageDiv').style.display = '';
			return false;
			}
		}
		ApprovedPart.saveUpdatePart();
	}
	this.saveUpdatePart = function() {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
	    if (document.getElementById("approvedPartSelected").value == "0") {
	            //If the "Please Select" option is selected display error.
	            alert("Please select Approved Part Type!");
	            return ;
	        }
	    var form = $("#AddNewPartForm");
	    if (form[0].checkValidity() === false) {
	    	form.addClass('was-validated');
	    	return;
	    }
	    
	    var formData = new FormData();
	    
	    formData.append('partNumber', document.getElementById('partNumber').value.trim());	    
	    formData.append('approvedPartTypeId', document.getElementById('approvedPartSelected').options[document.getElementById('approvedPartSelected').selectedIndex].value);			
	    formData.append('activeFl', document.getElementById('activeFl').checked ? 'Y' : 'N');
	    formData.append('partMfgId', document.getElementById('partMfgId').value.trim());
	    formData.append('custPartNo', document.getElementById('custPartNo').value.trim());
	    formData.append('supplierCode', document.getElementById('supplierCode').value.trim());
	    //QC53722 start
	    const selectedStatus = document.querySelector('input[name="approvalStatus"]:checked');
	    if(selectedStatus){
	    	formData.append('approvedPartCd', selectedStatus.value);
	    }
	    //QC53722 end
	    if(ApprovedPart.savedPart != null && ApprovedPart.savedPart != undefined){
	    	formData.append('approvedPartId', ApprovedPart.savedPart.approvedPartId);
	    }
	    ApprovedPart.close();
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/saveApprovedPart', true);
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			
			var result = JSON.parse(xhr.response);
    		if (result.errorMessages) {
    			$('#AddNewPartModal').modal('hide');
    		//	$('#ApprovedPartTypeDrop').hide();
    			var errorMessage = '';
    			for (var i=0;i<result.errorMessages.length;i++) {
    				errorMessage += result.errorMessages[i] + "<br/>";
    			}
				document.getElementById('errorMessage').innerHTML = errorMessage;
				document.getElementById('errorMessageDiv').style.display = '';
    		}
    		if (result.successMessages) {
    			$('#AddNewPartModal').modal('hide');
    		//	$('#ApprovedPartTypeDrop').hide();
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
				ApprovedPart.callUpdateApprovedPart();
    		}
		};
		ApprovedPart.savedPart = null;
		xhr.send(formData);
		return false;
	}
	
	this.getPartById = function(approvedPartId) {
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('successMessageDiv').style.display = 'none';
		
		$('#processingModal').modal('show');
		
		var formData = new FormData();
		formData.append('approvedPartId', approvedPartId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/getApprovedPartById', true);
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
    			ApprovedPart.savedPart = result.approvedPart;
    			$('#ApprovedPartTypeDrop').html(ApprovedPartTypeOption);
    			document.getElementById('partNumber').value = ApprovedPart.savedPart.partNumber;
    			if(ApprovedPartTypeIdList.includes(ApprovedPart.savedPart.approvedPartTypeId)){
    				document.getElementById('approvedPartSelected').value=ApprovedPart.savedPart.approvedPartTypeId;
    			}
    				//document.getElementById("approvedPartSelected").selectedIndex=ApprovedPart.savedPart.approvedPartTypeId;
    			else
    				document.getElementById("approvedPartSelected").selectedIndex=0;
    			document.getElementById('activeFl').checked = (ApprovedPart.savedPart.activeFl == 'Y' ? true : false);
    			document.getElementById('partMfgId').value = ApprovedPart.savedPart.partMfgId;
    			document.getElementById('custPartNo').value = ApprovedPart.savedPart.custPartNo;
    			document.getElementById('supplierCode').value = ApprovedPart.savedPart.supplierCode;
    			//QC53722 start
    			if(ApprovedPart.savedPart.approvedPartCd == "A"){
    				document.getElementById('approved').checked = true;
    			}else if(ApprovedPart.savedPart.approvedPartCd == "R"){
    				document.getElementById('rejected').checked = true;
    			}else if(ApprovedPart.savedPart.approvedPartCd == "O"){
    				document.getElementById('oneTimeException').checked = true;
    			}else{
    				document.getElementById('notReviewed').checked = true;
    			}
    			//QC53722 end
    			document.getElementById('addPart').style.display = 'none';
    			document.getElementById('savePart').style.display = '';
    			$("#AddNewPartForm").removeClass('was-validated');
    			$('#AddNewPartModalLabel').text("Edit Part");
    			$('#AddNewPartModal').modal('show');
    			$('#ApprovedPartTypeDrop').show();
    			ApprovedPart.callUpdateApprovedPart();
    			
    		}
		};
		xhr.send(formData);
		return false;
	}
	
	this.deleteApprovedPart = function(approvedPartId){
		document.getElementById('successMessageDiv').style.display = 'none';
		document.getElementById('errorMessageDiv').style.display = 'none';
		$('#processingModal').modal('show');
		var formData = new FormData();
		formData.append('approvedPartId', approvedPartId);
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/admin/deleteApprovedPart', true);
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
    			$('#AddNewPartModal').modal('hide');
    			
    			var successMessage = '';
    			for (var i=0;i<result.successMessages.length;i++) {
    				successMessage += result.successMessages[i] + "<br/>";
    			}
				document.getElementById('successMessage').innerHTML = successMessage;
				document.getElementById('successMessageDiv').style.display = '';
    			ApprovedPart.callUpdateApprovedPart();
    		}
		};
		xhr.send(formData);
		return false;
		
	}
	
	this.close = function(){
		$('#AddNewPartModal').modal('hide');
	}
	
	this.callUpdateApprovedPart = function(){
		$.ajax({
			  url: '/admin/getUpdatedApprovedPart',
			  method: 'POST',
			  data: {
				  partTypeNameTx: partTypeNameTx
			  }

			}).done(function(response) {
				

				resultnew = response;
				
				fillData(resultnew);
			  
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
	this.getApprovedById=function(){
		$.ajax({
			  url: '/admin/getAllApprovedPartType',
			  method: 'POST',
			  data: {
				  partTypeNameTx: partTypeNameTx
			  }

			}).done(function(response) {
				
				//ApprovedPartTypeList=[];
				//ApprovedPartTypeIdList=[];	
				//ApprovedPartTypeList.push(response.approvedPartType);
				approvedPartTypeRecord = response.approvedPartType;
				ApprovedPartTypeOption +='<select id="approvedPartSelected" class="form-control" required disabled>';
				//ApprovedPartTypeOption +="<option value='0' >Select Type</option>" 	
				ApprovedPartTypeOption +="<option value="+approvedPartTypeRecord.approvedPartTypeId+">"+approvedPartTypeRecord.approvedPartTypeId+"-"+approvedPartTypeRecord.partTypeName+"</option>"
				//for (const type of ApprovedPartTypeList[0]){
				//	ApprovedPartTypeIdList.push(type.approvedPartTypeId);		
				//	ApprovedPartTypeOption +="<option value="+type.approvedPartTypeId+">"+type.approvedPartTypeId+"-"+type.partTypeName+"</option>" 		
				//}		 
			}).fail(function( jqXHR, textStatus ) {
				  console.log( "Request failed: " + textStatus );
			}).catch(function( e ) {
				  console.log( e );
			});

	}
	//QC53749 start
	this.exportActiveApprovedPartsToCSV=function(){
		var formData = new FormData();
		formData.append('partTypeNameTx', partTypeNameTx);
		var xhr = new XMLHttpRequest();
		generateCSV(xhr,'/admin/getActiveApprovedPartCSV');
		xhr.send(formData);
		return false;
	}
	function generateCSV(xhr,url){
		xhr.open('POST', url, true);
//		xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
		xhr.setRequestHeader('Accept','text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3');
		xhr.onload = function () {
			$('#processingModal').modal('hide');
			if (this.status === 200) {var filename = "";
		    var disposition = xhr.getResponseHeader('Content-Disposition');
		    if (disposition && disposition.indexOf('attachment') !== -1) {
		        var filenameRegex = /filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/;
		        var matches = filenameRegex.exec(disposition);
		        if (matches != null && matches[1]) filename = matches[1].replace(/['"]/g, '');
		    }
		    var type = xhr.getResponseHeader('Content-Type');

		    var blob;
		    if (typeof File === 'function') {
		        try {
		            blob = new File([this.response], filename, { type: type });
		        } catch (e) { /* Edge */ }
		    }
		    if (typeof blob === 'undefined') {
		        blob = new Blob([this.response], { type: type });
		    }

		    if (typeof window.navigator.msSaveBlob !== 'undefined') {
		        // IE workaround for "HTML7007: One or more blob URLs were revoked by closing the blob for which they were created. These URLs will no longer resolve as the data backing the URL has been freed."
		        window.navigator.msSaveBlob(blob, filename);
		    } else {
		        var URL = window.URL || window.webkitURL;
		        var downloadUrl = URL.createObjectURL(blob);

		        if (filename) {
		            // use HTML5 a[download] attribute to specify filename
		            var a = document.createElement("a");
		            // safari doesn't support this yet
		            if (typeof a.download === 'undefined') {
		                window.location = downloadUrl;
		            } else {
		                a.href = downloadUrl;
		                a.download = filename;
		                a.click();
		            }
		        } else {
		            window.location = downloadUrl;
		        }

		        //setTimeout(function () { URL.revokeObjectURL(downloadUrl); }, 100); // cleanup
		    }}
		};
	}
	//QC53749 end
}

var ApprovedPart = new ApprovedPart();