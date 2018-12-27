$(document).ready(function(){
	document.getElementById('DOSHCSearchButton').addEventListener('click', labelPrintHistory.search);
	
	general.addEnterEvent('deliveryNo', labelPrintHistory.search);
	general.addEnterEvent('deliveryLineNo', labelPrintHistory.search);
	
	$('#processingModal').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});

	document.getElementById('deliveryNo').focus();
	
	// labelPrintHistoryTable - START
	labelPrintHistory.labelPrintHistoryTable = $('#labelPrintHistoryTable').DataTable( {
		language: { url: "/getDatatableLanguage" },
		order: [[ 2, "desc" ]],
    	columnDefs: [ 
	        {targets: 0, data: "label.name"},
    		{targets: 1, data: "", orderable: false,
	        	render: function (data, type, row, meta) {
	        		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
	        		if (searchLabelTypeCode == 'DOSHC') {
	        			return row.deliveryNo + ' ' + row.deliveryLineNo;
	        		} else {
	        			return '';
	        		}
	        	}
	        },
    		{targets: 2, data: "createDt", 
	        	render: function (data, type, row, meta) {
	        		if (type === 'display' || type === 'filter') {
	        			try {
	        				var date = new Date(data);
	        				return date.toLocaleDateString(general.locale, general.dateFormatOptions);
	        			} catch (error) {}
	        			return data;
	        		}
        			try { return new Date(data); } catch (error) {}
        			return data;
	        	}
	        },
    		{targets: 3, data: "createUser", 
	        	render: function (data, type, row, meta) {
	        		return data.avnetGlobalUserId + '-' + data.firstNm + ' ' + data.lastNm;
	        	}
	        }
        ]
    } );
	// labelPrintHistoryTable - END
});

LabelPrintHistory = function() {
	
	var labelPrintHistoryTable;

	this.search = function() {
		
		document.getElementById('errorMessageDiv').style.display = 'none';
		document.getElementById('labelPrintHistoryTableDiv').style.display = 'none';
		
		var formData = new FormData();
		var valid = true;
		
		var searchLabelTypeCode = document.getElementById('searchLabelTypeCode').options[document.getElementById('searchLabelTypeCode').selectedIndex].value;
		formData.append('searchLabelTypeCode', searchLabelTypeCode);
		if (searchLabelTypeCode == 'DOSHC') {
			var deliveryNo = document.getElementById('deliveryNo').value.trim();
			var deliveryLineNo = document.getElementById('deliveryLineNo').value.trim();
			if (deliveryNo == '') {
				valid = false;
			} else {
				formData.append('deliveryNo', deliveryNo);
				formData.append('deliveryLineNo', deliveryLineNo);
			}
		}

		if (!valid) {
			document.getElementById('errorMessage').innerHTML = document.getElementById('enter.search.value').value;
			document.getElementById('errorMessageDiv').style.display = '';
			return;
		}
		var sss = (new Date()).getTimezoneOffset()/60;
		formData.append('timezoneOffest', (new Date()).getTimezoneOffset()/60);
		
		$('#processingModal').modal('show');
		
		var xhr = new XMLHttpRequest();
		xhr.open('POST', '/report/getLabelPrintHistory', true);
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
    			document.getElementById('labelPrintHistoryTableDiv').style.display = '';
    			labelPrintHistory.labelPrintHistoryTable.clear();
    			labelPrintHistory.labelPrintHistoryTable.rows.add(result.historyList);
    			labelPrintHistory.labelPrintHistoryTable.order([ 2, "desc" ]);
    			labelPrintHistory.labelPrintHistoryTable.draw();
    		}
		};
		xhr.send(formData);
		return false;
	}
}
var labelPrintHistory = new LabelPrintHistory();