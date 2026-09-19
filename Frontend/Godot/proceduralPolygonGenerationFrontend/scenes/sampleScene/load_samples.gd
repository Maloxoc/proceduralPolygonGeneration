extends HTTPRequest

const URL := "http://localhost:8080/samples"
var custom_header: Array[String] = ["Content-Type: application/json"]

func load_samples() -> void:
	request(URL, custom_header, HTTPClient.METHOD_GET, "")
