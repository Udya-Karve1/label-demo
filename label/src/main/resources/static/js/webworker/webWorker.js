var ws = null;
//var url = "ws://"+ip+":"+port;
//var url = "ws://10.164.28.44:8088";
self.addEventListener("connect", function(e) {
    var port = e.ports[0]
    port.addEventListener("message", function(e) {
			if (e.data[0] === "connect") {
		        if (ws === null) {
		            ws = new WebSocket(e.data[1]);
		            port.postMessage("Starting connection to " + e.data[1]);
		        } else {		        	
		        	ws.close();
		        	ws = null;
					ws = new WebSocket(e.data[1]);
					port.postMessage("Reconnecting connection to " + e.data[1]);
		        }
		    }
			if (e.data === "disconnect") {
				ws.close();
				ws = null;
				port.postMessage("Disconnected successfully!!");
		    }
			if (e.data[0] === "send") {
				ws.send(e.data[1]);
				port.postMessage("Sent Load No successfully!!");
		    }
		    if(ws != null){
		    	ws.onmessage = function(data){
		    		 port.postMessage("Id received from server: "+data.data);
		    	}
		    	ws.onopen = function(data){
		    		 port.postMessage("Connected with AOI Machine");
		    	}
		    	ws.onerror = function(data){
		    		 port.postMessage("Error in connecting with AOI Machine");
		    	}
		    }
			
    }, false);
    port.start();
}, false);
