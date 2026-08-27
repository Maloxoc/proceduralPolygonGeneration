extends HTTPRequest

var url := "http://localhost:8080/edges"
var custom_header = []

func delete_edges() -> void:
	request(url, custom_header, HTTPClient.Method.METHOD_DELETE)
	
