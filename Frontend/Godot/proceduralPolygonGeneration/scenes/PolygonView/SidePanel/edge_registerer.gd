extends HTTPRequest

signal edge_added(body: PackedByteArray, p1: Vector2, p2: Vector2)

var url := "http://localhost:8080/ids/edges"
var custom_header = ["Content-Type: application/json"]
var last_p1 := Vector2.ZERO
var last_p2 := Vector2.ZERO

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func register_edge(p1: Vector2, p2: Vector2):
	last_p1 = p1
	last_p2 = p2
	
	var json = JSON.stringify({
		"x1": p1.x,
		"y1": p1.y,
		"x2": p2.x,
		"y2": p2.y
	})
	request(url, custom_header, HTTPClient.Method.METHOD_POST, json)
	


func _on_request_completed(_result: int, _response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	edge_added.emit(body, last_p1, last_p2)
