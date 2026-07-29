extends PanelContainer

signal edge_selected(p1: Vector2, p2: Vector2)

var edge_container_scene := preload("res://scenes/PolygonView/SidePanel/edge_container.tscn")
var menu_open := false

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	$EdgeRequester.get_edges()


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func create_new_edge(p1: Vector2, p2: Vector2) -> void:
	$EdgeRegisterer.register_edge(p1, p2)

func add_edge(p1: Vector2, p2: Vector2) -> void:
	var edge := edge_container_scene.instantiate()
	edge.set_points(Vector2.ZERO, p2 - p1) # = p1 - p1, p2 - p1
	edge.select.connect(_handle_selection)
	
	$Seperator/AvailableEdges/EdgeList.add_child(edge)

func reset() -> void:
	$EdgeDeleter.delete_edges()


func _handle_selection(p1: Vector2, p2: Vector2):
	edge_selected.emit(p1, p2)


func _on_menu_toggle_toggled() -> void:
	menu_open = !menu_open
	if menu_open:
		$Seperator/MenuToggle.text = ">"
	else:
		$Seperator/MenuToggle.text = "<"
	
	$Seperator/AvailableEdges.visible = menu_open
		


func _on_edge_requester_request_completed(_result: int, _response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	var json = JSON.new()
	var err := json.parse(body.get_string_from_utf8())
	
	if err == OK:
		for elem in json.data:
			
			var edge := DTO.Edge.new().from_json(elem)
			var p1 := Vector2(elem["x1"], elem["y1"])
			var p2 := Vector2(elem["x2"], elem["y2"])
			add_edge(p1, p2)


func _on_edge_registerer_edge_added(body: PackedByteArray, p1: Vector2, p2: Vector2) -> void:
	var json = JSON.new()
	var err := json.parse(body.get_string_from_utf8())
	if err == OK:
		if json.data:
			add_edge(p1, p2)

func _on_edge_deleter_request_completed(result: int, response_code: int, _headers: PackedStringArray, _body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		for c: Node in $Seperator/AvailableEdges/EdgeList.get_children():
			$Seperator/AvailableEdges/EdgeList.remove_child(c)
