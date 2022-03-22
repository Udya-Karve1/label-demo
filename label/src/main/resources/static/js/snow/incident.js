//Snow automation code
var screenshot = '';
function removeScrnShot(){
	 jq("#Screenshot_container img").remove();
}

function createIncModal(){
   jq("#alert_error").hide('');
   jq("#alert_success").hide('');
	  jq.ajax({
		  	url : '/label/fetchServiceNowURL',
		    type: "POST",
		    dataType: "html",
		    success: function(data, textStatus, jqXHR)
		    {
		        var obj = JSON.parse(data);
		    	jq("#snowURL").val(obj.SnowUrl);
		    	jq("#snowUserName").val(obj.snowUserName);
                jq("#snowPassword").val(obj.snowPassword);
                jq("#avnetEmpId").val(obj.avnetEmpId);
		    	takeScreenShot();
               $('#createIncModalDiv').modal('show');
		        return false;
		    },
		    error: function (jqXHR, textStatus, errorThrown)
		    {
		          alert(errorThrown);
		          return false;
		    }
		});
}
function createIncidents() {
    jq("#alert_error").hide();
    jq("#alert_success").hide();
    //var user = JSON.parse(sessionStorage.getItem("currentUser"));
    //var user_id = user.id;
    var user_id = jq("#avnetEmpId").val();
    //var API_URL = 'https://tavt.service-now.com/';
    var API_URL = jq("#snowURL").val();
    /*var user_name = 'infosys';
    var password = 'Avn3t2o2o';*/
    var user_name =  jq("#snowUserName").val();
    var password = jq("#snowPassword").val();
    var short_description = jq("#short_description").val();
    var impact = jq("#impact").val();
    var urgency = jq("#urgency").val();
    var description = jq("#description").val();
    var attachments = jq('#attachments').prop('files');

    if (short_description == '') {
        console.log('entered');
        jq("#alert_error").html('Please provide short description.');
        jq("#alert_error").show();
//        jq(el.target).prop('disabled', false);
        return false;
    } else if (impact == '') {
        jq("#alert_error").html('Please provide impact.');
        jq("#alert_error").show();
//        jq(el.target).prop('disabled', false);
        return false;
    } else if (urgency == '') {
        jq("#alert_error").html('Please provide urgency.');
        jq("#alert_error").show();
//        jq(el.target).prop('disabled', false);
        return false;
    } else if (description == '') {
        jq("#alert_error").show();
        jq("#alert_error").html('Please provide description.');
//        jq(el.target).prop('disabled', false);
        return false;
    }
    jq("#alert_error").hide();
    
    var post_data = {
        "short_description": short_description,
        "impact": impact,
        "urgency": urgency,
        "caller_id": user_id,
//      QC48864 Start
        "category": "Applications",
        "subcategory": "EM Applications-MS",
        "business_service": "Logistics-ALPS-AMER",
        "assignment_group": "ALPS-AVNET-LABEL-PRINTING-SYSTEM-AMER",
        "description": description,
        "contact_type":"Self-service",
        "u_escalate_to_support":"true"
    };
// QC48864 END
    jq.ajax({
        url: API_URL + "api/now/table/incident",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(post_data),
        beforeSend: function (xhr) {
            xhr.setRequestHeader("Authorization", "Basic " + btoa(user_name + ":" + password));
        },
        success: function (response) {
            var sys_id = response.result.sys_id;
            var incident_number = response.result.number;
            if (attachments.length > 0) {

                var i;
                for (i = 0; i < attachments.length; i++) {
                    let file = attachments[i];
                    let fileReader = new FileReader();
                    fileReader.readAsArrayBuffer(file);
                    fileReader.onload = function () {
                        let imageData = fileReader.result;
                        jq.ajax({
                            url: API_URL + "api/now/attachment/file?table_sys_id=" + sys_id + "&table_name=incident&file_name="
                                + file.name,
                            type: "POST",
                            data: imageData,
                            cache: false,
                            processData: false,
                            async: false,
                            contentType: "APPLICATION/DOWNLOAD",
                            beforeSend: function (xhr) {
                                xhr.setRequestHeader("Authorization", "Basic " + btoa(user_name + ":" + password));
                            },
                            success: function (result) {
                                console.log(result);
                            }
                        });

                    }

                }
            }
            if (screenshot != '') {
                var fileReaderScreen = new FileReader();
                fileReaderScreen.readAsArrayBuffer(screenshot);
                fileReaderScreen.onload = function () {
                    var imageData = fileReaderScreen.result;
                    jq.ajax({
                        url: API_URL + "api/now/attachment/file?table_sys_id=" + sys_id + "&table_name=incident&file_name=screenshot.png",
                        type: "POST",
                        data: imageData,
                        cache: false,
                        processData: false,
                        contentType: "APPLICATION/DOWNLOAD",
                        beforeSend: function (xhr) {
                            xhr.setRequestHeader("Authorization", "Basic " + btoa(user_name + ":" + password));
                        },
                        success: function (result) {

                        }
                    });

                }
            }
            jq("#short_description").val('');
            jq("#impact").val('');
            jq("#urgency").val('');
            jq("#description").val('');
            jq("#attachments").val('');
            jq("#alert_success").html('Incident <a href="' + API_URL + 'nav_to.do?uri=task.do?sys_id=' + sys_id + '"target="_blank">' + incident_number + '</a> has been created successfully.');
            jq("#alert_success").show();
//            jq(el.target).prop('disabled', false);
        }
    });


}

function b64toBlob(b64Data, contentType, sliceSize) {
    contentType = contentType || '';
    sliceSize = sliceSize || 512;

    var byteCharacters = atob(b64Data);
    var byteArrays = [];

    for (var offset = 0; offset < byteCharacters.length; offset += sliceSize) {
        var slice = byteCharacters.slice(offset, offset + sliceSize);

        var byteNumbers = new Array(slice.length);
        for (var i = 0; i < slice.length; i++) {
            byteNumbers[i] = slice.charCodeAt(i);
        }

        var byteArray = new Uint8Array(byteNumbers);

        byteArrays.push(byteArray);
    }

    var blob = new Blob(byteArrays, { type: contentType });
    return blob;
}
function takeScreenShot() {
	jq("#short_description").val('');
    jq("#impact").val('');
    jq("#urgency").val('');
    jq("#description").val('');
    jq("#attachments").val('');
    jq("#alert_error").hide('');
    jq("#alert_success").hide('');
    jq("#Screenshot_container img").remove();
    //console.log("Hi"+jq(document.querySelector("body")).attr("class"));
    //console.log(jq(document.querySelector("body")).html());
    html2canvas(document.querySelector("body.screenshot")).then(canvas => {
        var imgString = canvas.toDataURL("image/png");
        jq("#Screenshot_container").append('<img src="' + imgString + '" height="200" style="width:100%;">');
        //jq("#remove_attachment_link").show();
        var block = imgString.split(";");
        // Get the content type of the image
        // get the real base64 content of the file
        var realData = block[1].split(",")[1];
        //console.log("RealData"+realData);
        var blob = b64toBlob(realData, "image/png");
        screenshot = blob;
        //console.log(screenshot);
    });
}
function removeAttachment() {
    jq("#Screenshot_container img").remove();
    jq("#remove_attachment_link").hide();
    screenshot = '';
}
function closeIncModal(){
	$('#createIncModalDiv').modal('hide');
}