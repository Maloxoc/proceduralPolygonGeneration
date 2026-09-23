extends PanelContainer

signal edge_selected(p1: Vector2, p2: Vector2)

var edge_container_scene := preload("res://features/polygon_editor/view/side_panel/edge_container.tscn")
var menu_open := false

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	APIClient.request(APIConfig.endpoint.GET_EDGES, self._on_edge_requester_request_completed)


func create_new_edge(p1: Vector2, p2: Vector2) -> void:
	APIClient.request_with(APIConfig.endpoint.ADD_EDGES, DTO.Edge.new().with(p1, p2), func (response): _on_edge_registerer_edge_added(response, p1, p2))

func add_edge(p1: Vector2, p2: Vector2) -> void:
	var edge := edge_container_scene.instantiate()
	edge.set_points(Vector2.ZERO, p2 - p1) # = p1 - p1, p2 - p1
	edge.select.connect(_handle_selection)
	
	$Seperator/AvailableEdges/EdgeList.add_child(edge)

func reset() -> void:
	APIClient.request_typed(APIConfig.endpoint.DELETE_EDGES, APIConfig.parse_options.RAW, _on_edge_deleter_request_completed)


func _handle_selection(p1: Vector2, p2: Vector2):
	edge_selected.emit(p1, p2)


func _on_menu_toggle_toggled() -> void:
	menu_open = !menu_open
	if menu_open:
		$Seperator/MenuToggle.text = ">"
	else:
		$Seperator/MenuToggle.text = "<"
	
	$Seperator/AvailableEdges.visible = menu_open
		


func _on_edge_requester_request_completed(json_data: Array) -> void:
	for elem in json_data:
		var p1 := Vector2(elem["x1"], elem["y1"])
		var p2 := Vector2(elem["x2"], elem["y2"])
		add_edge(p1, p2)


func _on_edge_registerer_edge_added(json_data: bool, p1: Vector2, p2: Vector2) -> void:
	if json_data == true:
		add_edge(p1, p2)

func _on_edge_deleter_request_completed(json_data: PackedByteArray) -> void:
	if json_data.is_empty():
		for c: Node in $Seperator/AvailableEdges/EdgeList.get_children():
			$Seperator/AvailableEdges/EdgeList.remove_child(c)
