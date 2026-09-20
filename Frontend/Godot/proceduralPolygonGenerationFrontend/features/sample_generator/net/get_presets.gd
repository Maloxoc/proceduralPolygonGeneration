extends HTTPRequest

const URL := "http://localhost:8080/samples/presets"
var custom_header: Array[String] = []

func get_presets() -> void:
	request(URL, custom_header, HTTPClient.METHOD_GET, "")
