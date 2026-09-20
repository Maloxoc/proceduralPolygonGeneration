extends HTTPRequest

var url := "http://localhost:8080/edges"
var custom_header: Array[String] = ["Content-Type: application/json"]

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func get_edges() -> void:
	request(url, custom_header, HTTPClient.Method.METHOD_GET)
	
