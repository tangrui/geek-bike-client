var stompClient = null

options = {
    debug: true
}

function connect() {
    var socket = new SockJS('/geekbike', null, options)
    stompClient = Stomp.over(socket)
    // stompClient.debug = null
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame)
        stompClient.subscribe('/ws/acc', function(message) {
            console.log("Acc: " + message.body)
        });
        stompClient.subscribe('/ws/yaw', function(message) {
            console.log("Yaw: ", message.body)
        })
    })

    document.getElementById('connect').disabled = true
    document.getElementById('disconnect').disabled = false
}

function disconnect() {
    if(stompClient != null) {
        stompClient.disconnect();
    }
    console.log("Disconnected");

    document.getElementById('connect').disabled = false
    document.getElementById('disconnect').disabled = true
}
