extends HTTPRequest

const URL := "http://localhost:8080/wfc/generate/fromSample"
var custom_header: Array[String] = ["Content-Type: application/json"]

func generate(sample: DTO.Sample) -> void:
	var json := sample.to_json()
	
	request(URL, custom_header, HTTPClient.METHOD_POST, json)
