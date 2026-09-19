extends HTTPRequest

signal new_mesh_received(mesh: DTO.MeshDTO)

var url := "http://localhost:8080/cache/mesh"

var custom_header: Array[String] = ["Content-Type: text/plain"]

func load_mesh(n: String, i: int):
	var out := url
	if i >= 0:
		out += "/{0}".format([i])
	
	request(out, custom_header, HTTPClient.Method.METHOD_GET, n)
	


func _on_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var json := JSON.new()
		var err := json.parse(body.get_string_from_utf8())
		if err == OK:
			var mesh := DTO.MeshDTO.new().from_json(json.data)
		
			new_mesh_received.emit(mesh)
