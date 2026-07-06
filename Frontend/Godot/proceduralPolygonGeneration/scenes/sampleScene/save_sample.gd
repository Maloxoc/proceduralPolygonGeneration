extends HTTPRequest

const URL := "http://localhost:8080/samples/add"
var custom_header = ["Content-Type: application/json"]

var last_saved: DTO.Sample

func save(sample: DTO.Sample) -> void:
	last_saved = sample.copy()
	var json = sample.to_json()
	print(json)
	
	request(URL, custom_header, HTTPClient.METHOD_POST, json)
