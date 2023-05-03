$(document).ready(function() {
	general.dateFormatOptions = { hour: 'numeric', minute: '2-digit', timeZoneName: 'short', month: 'short', day: 'numeric', year: 'numeric' };
	general.locale = window.navigator.userLanguage || window.navigator.language;
	// This will pass the numbers hours from UTC.  All dates are stored in the database as UTC.
	general.timezoneOffest = (new Date()).getTimezoneOffset()/60;
	getServerName();
});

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

