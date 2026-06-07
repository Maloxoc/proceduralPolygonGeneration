extends HTTPRequest

var url := "http://localhost:8080/geometry/test"

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func test_connection(id: int) -> void:
	var custom_header = ["Content-Type: application/json"]
	var json = JSON.stringify(id)
	request(url, custom_header, HTTPClient.Method.METHOD_POST, json)
