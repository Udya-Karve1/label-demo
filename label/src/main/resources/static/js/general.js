$(document).ready(function() {
	general.dateFormatOptions = { hour: 'numeric', minute: '2-digit', timeZoneName: 'short', month: 'short', day: 'numeric', year: 'numeric' };
	general.locale = window.navigator.userLanguage || window.navigator.language;
});

General = function() {

	var dateFormatOptions;
	var locale;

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

}
var general = new General();