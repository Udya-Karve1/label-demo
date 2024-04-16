//QC49750
	var messagesArray = [];
	var index = 1;
	var clear;
	var lastAPICal;
	var URL;
	var tickrNotfnFreq;
	var alpstickrNotfnFreq;
	var tickerAPIFreq;
$(document).ready(function() {
	general.dateFormatOptions = { hour: 'numeric', minute: '2-digit', timeZoneName: 'short', month: 'short', day: 'numeric', year: 'numeric' };
	general.locale = window.navigator.userLanguage || window.navigator.language;
	// This will pass the numbers hours from UTC.  All dates are stored in the database as UTC.
	general.timezoneOffest = (new Date()).getTimezoneOffset()/60;
	getServerName();
	//QC49750 Run the ticker API call in every "WebshiptickerAPIFreq" minutes
	
	messagesArray = [];
	jq.ajax({
		url: '/admin/getTickerNotificationDetails',
		type: "GET",
	   	contentType: "application/json",
	    dataType: 'json',
	    success: function(response){
	     	if(response != null) {
	       				tickerAPIFreq = response.tickerAPIFreq;
	       				tickrNotfnFreq = response.tickerNotiFreq;
	       	   	}
	    	}
	})
	.done(function(response){
		if(tickerAPIFreq != 0 && tickrNotfnFreq !=0)
			{
		var alpstickerAPIFreq = parseInt(tickerAPIFreq) * 60000;
		
		setInterval(function getTickerNotifications() {
						getTickerMessages();
							 },alpstickerAPIFreq);
	getTickerMessages();
			}
	})
	
	
	
	$('#openTickerDiv').modal({
		keyboard: false, // block escape from hiding modal
		show: false, // do not show modal in this call
		backdrop: 'static' // do not hide modal when user clicks screen
	});
});

	
	function getTickerMessages()
	{
		messagesArray = [];
		jq.ajax({
			url: '/admin/getTickerData',
			type: "GET",
		   	contentType: "application/json",
		    dataType: 'json',
		    success: function(response){
		     	if(response.tickerResponse != null) {
		       			if(response.tickerResponse.sysNotifyDocResponse.Messages != null){
		       	   			messagesArray = response.tickerResponse.sysNotifyDocResponse.Messages;
		       	   			
		       			}
		       	   	}
		    	}
		})
		.done(function(response){
		if(messagesArray.length==0)  {  
			document.getElementById("ui-app-header-ticker").style.display = 'none';
		}else if(messagesArray.length==1) {
			document.getElementById("ui-app-header-ticker").style.display = 'block';
			  document.getElementById("nextTickerMsg").disabled = true;
			  let element = document.getElementById("nextTickerMsg");
		      element.style.opacity="0.5"
		 }else {
			  document.getElementById("ui-app-header-ticker").style.display = 'block';
			  document.getElementById("nextTickerMsg").disabled = false;
			  let element = document.getElementById("nextTickerMsg");
		      element.style.opacity="1"
		}
		
		var currentTime = gettimezone('-7')
		var monthLatest = 1+currentTime.getMonth();
		currentTime = currentTime.getFullYear()+"-" +extractdate(monthLatest)+"-"+extractdate(currentTime.getDate())+"T"+extractdate(currentTime.getHours())+":"+extractdate(currentTime.getMinutes())+":"+extractdate(currentTime.getSeconds());
	    if(sessionStorage.getItem("lastTime")) {
	   		lastAPICal=sessionStorage.getItem("lastTime");  
	    }
	    else {
	   		lastAPICal = currentTime;
	    }
	    clearInterval(clear);
		index=1; 
		sessionStorage.setItem("lastTime", currentTime);
		if(messagesArray.length>0) {
			let messageTxt = (finalMessage(messagesArray[0].urgent,messagesArray[0].messageSummary,messagesArray[0].updatedate)).split(":");
		  	document.getElementById('messagebox').innerHTML = "<b>"+messageTxt[0]+":"+"</b>"+messageTxt[1];
	      	clearInterval(clear);
		  	callNext();
		}
		document.getElementById("prevTickerMsg").disabled = true;
		let element = document.getElementById("prevTickerMsg");
	    element.style.opacity="0.5";
		});
			
	}
		
		function loadNextMsg() {	
	        clearInterval(clear);
	        callNext();
	        if(index==0){
			    document.getElementById("prevTickerMsg").disabled = true;
			    let element = document.getElementById("prevTickerMsg");
		        element.style.opacity="0.5"
			  
	        }else {
				document.getElementById("prevTickerMsg").disabled = false;
				let element = document.getElementById("prevTickerMsg");
			    element.style.opacity="1"
	        } 
	        if(messagesArray.length>1) {
				document.getElementById("nextTickerMsg").disabled = false;
	        	let element = document.getElementById("nextTickerMsg");
	        	element.style.opacity="1"
	        	let messageTxt = (finalMessage(messagesArray[index].urgent,messagesArray[index].messageSummary,messagesArray[index].updatedate)).split(":")
		    	document.getElementById('messagebox').innerHTML = "<b>"+messageTxt[0]+":"+"</b>"+messageTxt[1];
		    	index=index+1;
	        }
		    if(messagesArray.length==index) {
				document.getElementById("nextTickerMsg").disabled = true;
				let element = document.getElementById("nextTickerMsg");
			    element.style.opacity="0.5"
		    }
		}
		
		function finalMessage(urgency,message,updatedate) {
			updatedate
			let latestUpdateDate = new Date(updatedate);
		    var isnew = getLastTimeDifference(latestUpdateDate,lastAPICal);
			if((urgency == "true")) {
				if(isnew){
					let element = document.getElementById('messagebox');
					element.style.color = 'red';
			      	return  "New! Urgent! Alert : " +  message; 
				}
				else {
					let element = document.getElementById('messagebox');
					element.style.color = 'red';
			        return "Urgent! Alert : " + message;
				}
			}
			else if(isnew) {
				let element = document.getElementById('messagebox');
				element.style.color = 'black';
			    return "New! Alert : " + message;
			}
			else {
				let element = document.getElementById('messagebox');
				element.style.color = 'black';
			    return "Alert : " + message;
			}
		}	
		
		function populateData() {
	    	var container = document.querySelector(".container");
		    while(container.firstChild) {
		    	container.firstChild.remove();
		    }
		    				
			messagesArray.forEach(users => {
			  var usersBox = document.createElement("div");
			  usersBox.className = "usersBox";
			  var alertId = document.createElement("div");
			  var urgent = document.createElement("div");
			  var summary = document.createElement("p");
			  var description = document.createElement("p");
			  var underLine = document.createElement("hr");		  
			  summary.id="alertsummaryID"
			  summary.innerText = "Summary : " + users.messageSummary ;
			  description.innerText = "Description : " +users.messagedescription;
			  urgent.innerText = "URGENT!!";
			  urgent.style.color = 'red';
		
			  if(users.urgent == "true"){
				   usersBox.appendChild(alertId);
				   usersBox.appendChild(urgent)
				   usersBox.appendChild(summary);
			  }
			   else {
				   usersBox.appendChild(summary)
			   }
			  usersBox.appendChild(description);
			  usersBox.appendChild(underLine);
			  container.appendChild(usersBox);
			  
			})
		}
		
		function loadPrevMsg() {
			clearInterval(clear);
	        callNext();
			index = index - 1;
			document.getElementById("nextTickerMsg").disabled = false;
			let element1 = document.getElementById("nextTickerMsg");
	        element1.style.opacity = "1"
			let messageTxt = (finalMessage(messagesArray[index-1].urgent,messagesArray[index-1].messageSummary,messagesArray[index-1].updatedate)).split(":")
			document.getElementById('messagebox').innerHTML = "<b>"+messageTxt[0]+":"+"</b>"+messageTxt[1];
	        if(index==1) {
				document.getElementById("prevTickerMsg").disabled = true;
			    let element = document.getElementById("prevTickerMsg");
			    element.style.opacity = "0.5"
	        }
		}
		
		function callNext() {
		//	var tickrNotfnFreq = 10; //in seconds
			var alpstickrNotfnFreq = parseInt(tickrNotfnFreq) * 1000;
			clear = setInterval(() => {
		    	if(index==messagesArray.length) {
		    		index=0;
		    	}
		    	loadNextMsg();
			}, alpstickrNotfnFreq);
		}
		
		//function to compare last API call time message update date 		    
		function getLastTimeDifference(updateDate,currentTime) {
			let updatedt = new Date(updateDate)
		    let currenttm = new Date(currentTime)
		    if(updatedt>currenttm) {
		    	return true
		    }
		    else {
		    	return false;
		    } 
		 }

	//function to append 0 if digit is lessthan 10
		function extractdate(date) {
			if(date >= 10) {
				return date;
			}
			return "0" + date;
		}
		
	//function to return time in arizona time zone
		function gettimezone(offset) {
			const currentDate = new Date(); //get current time to calculate the UTC time
		    let utc = currentDate.getTime() + (currentDate.getTimezoneOffset() * 60000) //calculates the UTC time
		    let nd = new Date(utc + (3600000*offset)) // get the current timezone with the offset
		    return nd
		}
		
		//QC49750 ALPS Ticker code
		
	
General = function() {

	var dateFormatOptions;
	var locale;
	var timezoneOffest;
	
	// Restricts input for the given textbox to the given inputFilter.
	/*
	 * /^-?\d*$/ restricts input to integer numbers
	 * /^\d*$/ restricts input to unsigned integer numbers
	 * /^[0-9a-f]*$/i restricts input to hexadecimal numbers
	 * /^-?\d*[.,]?\d*$/ restricts input to floating point numbers (allowing both . and , as decimal separator)
	 * /^-?\d*[.,]?\d{0,2}$/ restricts input to currency values (i.e. at most two decimal places)
	 */
	this.setInputFilter = function(textbox, inputFilter) {
		[ "input", "keydown", "keyup", "mousedown", "mouseup", "select", "contextmenu", "drop" ].forEach(function(event) {
			textbox.addEventListener(event, function() {
				if (inputFilter(this.value)) {
					this.oldValue = this.value;
					this.oldSelectionStart = this.selectionStart;
					this.oldSelectionEnd = this.selectionEnd;
				} else if (this.hasOwnProperty("oldValue")) {
					this.value = this.oldValue;
					this.setSelectionRange(this.oldSelectionStart, this.oldSelectionEnd);
				}
			});
		});
	}
	
	this.addEnterEvent = function(fiedlId, enterFunction) {
		var field = document.getElementById(fiedlId);
		if (field) field.addEventListener('keypress', function (e) { if ((e.which || e.keyCode) === 13) enterFunction(); });
	}

	this.setCookie = function(cname, cvalue, exdays) {
		var d = new Date();
		d.setTime(d.getTime() + (exdays * 24 * 60 * 60 * 1000));
		var expires = "expires="+d.toUTCString();
		document.cookie = cname + "=" + cvalue + ";" + expires + ";path=/";
	}

	this.getCookie = function(cname) {
		var name = cname + "=";
		var ca = document.cookie.split(';');
		for (var i = 0; i < ca.length; i++) {
			var c = ca[i];
			while (c.charAt(0) == ' ') {
				c = c.substring(1);
			}
			if (c.indexOf(name) == 0) {
				return c.substring(name.length, c.length);
			}
		}
		return "";
	}
	
	this.dateStringToDate = function(dtString) {
		// 2019-01-07T17:46:53.000+0000
		// I have to do this for IE
		var date = new Date(
				dtString.substring(0, 4),
				(dtString.substring(5, 7) - 1),
				dtString.substring(8, 10),
				dtString.substring(11, 13),
				dtString.substring(14, 16),
				dtString.substring(17, 19));
		date.setHours(date.getHours() - general.timezoneOffest);
		return date;
	}
	
}
var general = new General(); 

//QC 53052 added a display for the current server name onto the nav bar
function getServerName() {
	$.ajax({
		  url: '/admin/getServerName',
		  dataSrc:"serverName",
		  type:'GET',
		  dataType:'html',
		  success: function(dataSrc){
			  const server = JSON.parse(dataSrc);
			  document.getElementById("server").innerHTML = server.serverName;
		  }
			  
	});

}

function openAlert() {
	$('#openTickerDiv').modal('show');
	populateData();
	}
	
function closeShowAll()  {
	$('#openTickerDiv').modal('hide');
	}


