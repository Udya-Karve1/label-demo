var ws = null;
//var url = "ws://"+ip+":"+port;
//var url = "ws://10.164.28.44:8088";
self.addEventListener("connect", function(e) {
    var port = e.ports[0]
    port.addEventListener("message", function(e) {
			if (e.data[0] === "connect") {
		        //if (ws === null) {
		            ws = new WebSocket(e.data[1]);
		            port.postMessage("started connection to " + e.data[1]);
		       // } else {
		           // port.postMessage("reusing connection to " + e.data[1]);
		       // }
		    }
			if (e.data === "disconnect") {
				ws.close();
				ws = null;
				port.postMessage("Disconnected!!");
		    }
			if (e.data[0] === "send") {
				ws.send(e.data[1]);
				port.postMessage("Inserted record and sent Load No successfully!!");
		    }
		    if(ws != null){
		    	ws.onmessage = function(data){
		    		 port.postMessage("Id received from server: "+data.data);
		    	}
		    	ws.onopen = function(data){
		    		 port.postMessage("Connected from worker");
		    	}
		    	ws.onerror = function(data){
		    		 port.postMessage("Error from worker");
		    	}
		    }
			
    }, false);
    port.start();
}, false);
