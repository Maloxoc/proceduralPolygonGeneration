extends HTTPRequest

const URL := "http://localhost:8080/samples/delete"
var custom_header: Array[String] = ["Content-Type: text/plain"]

var last_deleted: String

func delete(n: String) -> void:
	last_deleted = n
	request(URL, custom_header, HTTPClient.METHOD_DELETE, n)
