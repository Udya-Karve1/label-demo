//var stompClient = null;
 var idleTime = 0;
 var timeInc=false;
//var ws =null;
var worker = new SharedWorker("../js/webworker/webWorker.js");
worker.port.addEventListener("message", function(e) {
	document.getElementById('errorMessageDiv').style.display = 'none';
	document.getElementById('successMessageDiv').style.display = 'none';
	if(e.data.includes('Id received from server')){
		  var idArr =e.data.split(": ");
		  getAOIid(idArr[1]);
	  }
	if(e.data.includes('Connected with AOI Machine'))
	    setConnected(true);
	if(e.data.includes('Error')){
		document.getElementById('errorMessage').innerHTML = e.data;
		document.getElementById('errorMessageDiv').style.display = '';
		setConnected(false);
	}
	else if(timeInc)
	{		
		document.getElementById('successMessage').innerHTML = "No signals sent to AOI for more than 20 mins.";
 		document.getElementById('successMessageDiv').style.display = '';
	}
	else{
		document.getElementById('successMessage').innerHTML = e.data;
		document.getElementById('successMessageDiv').style.display = '';
		
	}
	

    console.log("Got message: " + e.data);
}, false);
worker.onmessage = (event) => {
    console.log("Received message from AOI Machine: "+event);
};

worker.onmessageerror = (event) => {
	document.getElementById('errorMessageDiv').style.display = 'none';
	document.getElementById('successMessageDiv').style.display = 'none';
    console.log("Error receiving message from AOI Machine: "+event);
	document.getElementById('errorMessage').innerHTML = event;
	document.getElementById('errorMessageDiv').style.display = '';
};
worker.onerror = function(err){
	  console.log(err.message);
	  worker.port.close();
}
worker.port.start();

function setConnected(connected) {
	timeInc=false;
    jq("#connect").prop("disabled", connected);
    jq("#disconnect").prop("disabled", !connected);
    jq("#send").prop("disabled", !connected);
    if (connected) {
        jq("#conversation").show();
    }
    else {
        jq("#conversation").hide();
    }
    jq("#greetings").html("");
}


function connect() {
	//ws = new WebSocket('ws://localhost:8080/name'); // ALPS localhost server
	//ws = new WebSocket('ws://10.164.28.44:8088')// Debargha IP;
//	ws = new WebSocket('ws://10.164.28.159:8088');// Ambika IP;
	/*
	var endpoint = jq("#aoiIpAddress").val() + ':' + jq("#aoiPort").val();
	ws = new WebSocket('ws://'+endpoint);
	ws.onmessage = function(data){
		showGreeting(data.data);
	}
	 setConnected(true);*/
	 
	    
	var url = 'ws://' + jq("#aoiIpAddress").val() + ':' + jq("#aoiPort").val();
    worker.port.postMessage(["connect",url]);
    if(document.getElementById('successMessage').innerHTML.includes('Connected with AOI Machine'))
    setConnected(true);
	// console.log("Connected!!");
}

function disconnect() {
    /*if (ws != null) {
        ws.close();
    }*/
	worker.port.postMessage("disconnect");
    setConnected(false);
    //console.log("Disconnected!!");
   /* jq("#aoiIpAddress").val("");
    jq("#aoiPort").val("");*/
}

function sendName() {
  //  ws.send(jq("#name").val());
	//This is needed if you want to pass JSON data
   /* var data = JSON.stringify({
		'name' : jq("#name").val()
		
	})*/
	document.getElementById('errorMessageDiv').style.display = 'none';
	document.getElementById('successMessageDiv').style.display = 'none';
	if(jq("#name").val().trim()=='')
	{
		document.getElementById('errorMessage').innerHTML ='You must enter a DO Number to search';
		document.getElementById('errorMessageDiv').style.display = '';
	}	
	else{	
	timeInc=false;	
	var data = jq("#name").val();
	websocketLoadSearch(data);	
	}
//	ws.send(data);
    
    
}


/*function showGreeting(message) {
    jq("#greetings").append("<span style='font-weight:bold;color:blue'> Message returned from server side - </span>" + message + "<br>");
}*/

function getAoiIpAndPort(){
	  jq.ajax({
		  	url : '/label/getAoiIpAndPort',
		    type: "POST",
		    dataType: "html",
		    success: function(data, textStatus, jqXHR)
		    {
		        var obj = JSON.parse(data);
		    	jq("#aoiIpAddress").val(obj.ip);
		    	jq("#aoiPort").val(obj.port);
		    	connect();
		        return false;
		    },
		    error: function (jqXHR, textStatus, errorThrown)
		    {
		          alert(errorThrown);
		          return false;
		    }
		});
	}
function websocketLoadSearch(loadNo){
	document.getElementById('errorMessageDiv').style.display = 'none';
	document.getElementById('successMessageDiv').style.display = 'none';
	var formData = new FormData();
	formData.append('loadNumber',loadNo);
	formData.append('labelType',jq("#labelType").val());
	var xhr = new XMLHttpRequest();
	xhr.open('POST', '/label/websocketLoadSearch', true);
	xhr.onload = function() {
		$('#processingModal').modal('hide');
		var result = JSON.parse(xhr.response);
		if(result.errorMessages){
			document.getElementById('errorMessage').innerHTML = result.errorMessages;
			document.getElementById('errorMessageDiv').style.display = '';
			return false;
		}
		else{
			worker.port.postMessage(["send",loadNo]);
			document.getElementById('successMessage').innerHTML = 'sent Load No to AOI successfully';
			document.getElementById('successMessageDiv').style.display = '';
			return false;
		}
	}
	xhr.send(formData);
	return false;


	}

jq(function () {
	jq("#send").prop("disabled", true);
    jq("form").on('submit', function (e) {
        e.preventDefault();
    });
    jq( "#connect" ).click(function() { getAoiIpAndPort();});
    jq( "#disconnect" ).click(function() { disconnect(); });
    jq( "#send" ).click(function() { sendName(); });
    
    // Increment the idle time counter every minute.
    var idleInterval = setInterval(timerIncrement, 60000); 

    // Zero the idle timer on mouse movement.
    jq(this).mousemove(function (e) {
        idleTime = 0;
    });
    jq(this).keypress(function (e) {
        idleTime = 0;
    });
});
function timerIncrement() {
    idleTime = idleTime + 1;
    if (idleTime > 20) { // More than 20 minutes send signal to AOI
       // window.location.reload();
    	timeInc=true;
    	console.log("Timer Incremented!!");
    	 worker.port.postMessage(["send","S*"]);
    }
}
function getAOIid(id){
	var formData = new FormData();
	formData.append('id', id);
	var xhr = new XMLHttpRequest();
	xhr.open('POST', '/label/getAOIRecord', true);
	xhr.onload = function() {
		var result = JSON.parse(xhr.response);
	        console.log("Got Load No "+result.LoadNo+" DOQTY "+result.DoQty+" Part No "+result.PN+" from table using id "+id);
	        document.getElementById('successMessage').innerHTML = 'Received '+id+' id from AOI. Fetched row contains '+result.LoadNo+' as Load No and '+result.DoQty+' as DO Qty.' ;
			document.getElementById('successMessageDiv').style.display = '';
	};
	xhr.send(formData);
	return false;
}
