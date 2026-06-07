extends Node

signal request_received(id: int)

@export
var websocket_url := "ws://localhost:8080/ws/backToFront"
var ws := WebSocketPeer.new()

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	set_process(false)
	try_connecting()



# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	process_socket()

func try_connecting() -> void:
	print("trying to connect to " + websocket_url)
	
	# Initiate connection to the given URL.
	var err = ws.connect_to_url(websocket_url)
	if err == OK:
		print("Connecting to %s..." % websocket_url)
		set_process(true)
	else:
		push_error("Unable to connect. ERR: " + str(err))
		set_process(false)
		
func process_socket():
	# Data transfer and state updates will only happen when calling this function.
	ws.poll()

	var state = ws.get_ready_state()

	# `WebSocketPeer.STATE_OPEN` means the socket is connected and ready
	# to send and receive data.
	if state == WebSocketPeer.STATE_OPEN:
		while ws.get_available_packet_count():
			var packet = ws.get_packet()
			if ws.was_string_packet():
				var packet_text = packet.get_string_from_utf8()
				print("< Got text data from server: %s" % packet_text)
			else:
				print("< Got binary data from server: %d bytes" % packet.size())
				process_binary_data(packet)
				

	# `WebSocketPeer.STATE_CLOSING` means the socket is closing.
	# It is important to keep polling for a clean close.
	elif state == WebSocketPeer.STATE_CLOSING:
		pass

	# `WebSocketPeer.STATE_CLOSED` means the connection has fully closed.
	# It is now safe to stop polling.
	elif state == WebSocketPeer.STATE_CLOSED:
		# The code will be `-1` if the disconnection was not properly notified by the remote peer.
		var code = ws.get_close_code()
		print("WebSocket closed with code: %d. Clean: %s" % [code, code != -1])
		set_process(false) # Stop processing.
		try_connecting()

func process_binary_data(data: PackedByteArray):
	var json_string = data.get_string_from_utf8()
	var deserializer = JSON.new()
	var parse_result = deserializer.parse(json_string)
	if parse_result == OK:
		var id = int(deserializer.data)
		request_received.emit(id)
		
	else:
		print("FAILED TO PARSE JSON: ", deserializer.get_error_message())
