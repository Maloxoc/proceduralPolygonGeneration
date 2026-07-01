extends VBoxContainer

var last_request_sent := Time.get_unix_time_from_system()
var required_id := -1

func _on_button_new_request(id: int) -> void:
	$InfoLabel.change_text("New Request with id " + str(id) + " sent")
	required_id = id
	last_request_sent = Time.get_unix_time_from_system()
	$ConnectionTester.test_connection(id)
	
	#await get_tree().create_timer(0.5).timeout
	#_on_connection_tester_request_received(id)

func _on_request_handler_request_received(id: int) -> void:
	if id == required_id:
		var duration = Time.get_unix_time_from_system() - last_request_sent
		$InfoLabel.change_text("Connection Successfully tested after %0.2fs" % duration)


func _on_test_functionality_pressed() -> void:
	pass # Replace with function body.
