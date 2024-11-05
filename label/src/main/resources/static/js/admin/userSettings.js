// Example starter JavaScript for disabling form submissions if there are invalid fields
(function() {
  'use strict';
  window.addEventListener('load', function() {
	  var defaultPrinterFl= document.getElementById("useDefaultPrinterFl").value;
		if(defaultPrinterFl === 'Y'){
			document.getElementById('defaultLabelPrinterDiv').style.display = '';
			document.getElementById('packagingTypeLabelPrinterDiv').style.display = 'none';
			document.getElementById('useDefaultPrinterFl').checked = true;
		}else{
			document.getElementById('defaultLabelPrinterDiv').style.display = 'none';
			document.getElementById('packagingTypeLabelPrinterDiv').style.display = '';
			document.getElementById('useDefaultPrinterFl').checked = false;
		}
    // Fetch all the forms we want to apply custom Bootstrap validation styles to
    var forms = document.getElementsByClassName('needs-validation');
    // Loop over them and prevent submission
    var validation = Array.prototype.filter.call(forms, function(form) {
      form.addEventListener('submit', function(event) {
        if (form.checkValidity() === false) {
          event.preventDefault();
          event.stopPropagation();
        }
        form.classList.add('was-validated');
      }, false);
    });
  }, false);
})();
//QC51303 added new method
function toggleCheckbox() {
	var defaultPrinterFl= document.getElementById("useDefaultPrinterFl").checked ? 'Y' : 'N';
	if(defaultPrinterFl === 'Y'){
		document.getElementById('defaultLabelPrinterDiv').style.display = '';
		document.getElementById('packagingTypeLabelPrinterDiv').style.display = 'none';
		document.getElementById('useDefaultPrinterFl').value = 'Y';
	}else{
		document.getElementById('defaultLabelPrinterDiv').style.display = 'none';
		document.getElementById('packagingTypeLabelPrinterDiv').style.display = '';
		document.getElementById('useDefaultPrinterFl').value = 'N';
	}
}