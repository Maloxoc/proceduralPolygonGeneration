extends HTTPRequest

signal next_descriptors_available(descriptors: Array[String])

var url := "http://localhost:8080/cache/mesh/descriptors/next"
var custom_header: Array[String] = ["Content-Type: application/json"]

func get_next_descriptors(current_descriptors: Array[String]) -> void:
	request(url, custom_header, HTTPClient.Method.METHOD_GET, JSON.stringify(current_descriptors))


func _on_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	var str_array: Array[String] = []
	if result == OK and response_code == 200:
		var json := JSON.new()
		var err := json.parse(body.get_string_from_utf8())
		if err == OK:
			str_array.append_array(json.data)
			next_descriptors_available.emit(str_array)
		
	else:
		next_descriptors_available.emit(str_array)
		
