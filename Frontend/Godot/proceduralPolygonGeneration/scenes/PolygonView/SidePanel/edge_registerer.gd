extends HTTPRequest

var url := "http://localhost:8080/ids/edges"
var custom_header = ["Content-Type: application/json"]

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func register_edge(p1: Vector2, p2: Vector2):
	var json = JSON.stringify({
		"x1": p1.x,
		"y1": p1.y,
		"x2": p2.x,
		"y2": p2.y
	})
	request(url, custom_header, HTTPClient.Method.METHOD_POST, json)
	
