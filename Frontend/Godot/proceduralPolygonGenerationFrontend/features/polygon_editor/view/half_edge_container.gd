extends Node2D

signal new_edge_created(p1: Vector2, p2: Vector2)
signal new_mesh_received

var mesh_controller: HalfEdgeMeshController
var drawline: SimpleLine
var local_position: Node2D

var local_mouse_pos: Label
var global_mouse_pos: Label
var selected_node_pos: Label
var print_mesh_button: Button

var edge: Node = null

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	mesh_controller = $PositionAbstraction/HalfEdgeMeshController
	drawline = $PositionAbstraction/DrawLine
	local_position = $PositionAbstraction
	
	if GlobalConsts.MOUSE_DEBUG:
		local_mouse_pos = $PanelContainer/VBoxContainer/LocalMousePosition
		global_mouse_pos = $PanelContainer/VBoxContainer/GlobalMousePosition
	else:
		$PanelContainer/VBoxContainer.remove_child($PanelContainer/VBoxContainer/LocalMousePosition)
		$PanelContainer/VBoxContainer.remove_child($PanelContainer/VBoxContainer/GlobalMousePosition)
	
	if GlobalConsts.POS_DEBUG:
		selected_node_pos = $PanelContainer/VBoxContainer/SelectedNodePosition
	else:
		$PanelContainer/VBoxContainer.remove_child($PanelContainer/VBoxContainer/SelectedNodePosition)
	
	if GlobalConsts.MESH_DEBUG:
		print_mesh_button = $PanelContainer/VBoxContainer/debug_print
	else:
		$PanelContainer/VBoxContainer.remove_child($PanelContainer/VBoxContainer/debug_print)
	
	if !(local_mouse_pos or global_mouse_pos or selected_node_pos or print_mesh_button):
		remove_child($PanelContainer)


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	if edge:
		edge.move_to_point(local_position.get_local_mouse_position())
		if mesh_controller.get_vertex_count() > 0:
			var nearest_point := Vector2.INF
			var snapping_point := Vector2.INF
			var min_dist := INF
			
			var dists1 := mesh_controller.get_coordinates()
			var dists2 := mesh_controller.get_coordinates()
			dists1.sort_custom(func (a, b): return a.distance_to(edge.point1) < b.distance_to(edge.point1))
			dists2.sort_custom(func (a, b): return a.distance_to(edge.point2) < b.distance_to(edge.point2))
			
			if dists1[0].distance_to(edge.point1) > dists2[0].distance_to(edge.point2):
				nearest_point = dists2[0]
				snapping_point = edge.point2
			else:
				nearest_point = dists1[0]
				snapping_point = edge.point1
			
			min_dist = nearest_point.distance_to(snapping_point)
		
			if min_dist < 50:
				if nearest_point.distance_to(edge.point1) < nearest_point.distance_to(edge.point2):
					edge.move_to_point(nearest_point + edge.center)
				else:
					edge.move_to_point(nearest_point - edge.center)
	
	if drawline.size() == 2:
		if self.is_mouse_at_legal_point():
			drawline.set_point_position(1, get_selected_point())
	
	if drawline.size() == 0:
		mesh_controller.fill_visible_polygon()
	
	else:
		mesh_controller.clear_visible_polygon()
	
	if GlobalConsts.MOUSE_DEBUG:
		set_local_mouse_pos()
		set_global_mouse_pos()
	
	if GlobalConsts.POS_DEBUG:
		set_selected_node_pos()

func _handle_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	self.new_edge_created.emit(p1, p2)

func get_drawline() -> SimpleLine:
	return drawline

func is_mouse_at_legal_point() -> bool:
	return mesh_controller.mouse_is_at_legal_position()

func add_edge():
	mesh_controller.add_edge(drawline.points[0], drawline.points[1])

func set_edge(e: Node) -> void:
	if edge:
		local_position.remove_child(edge)
	self.edge = e
	local_position.add_child(e)

func place_edge() -> void:
	if edge:
		mesh_controller.add_edge(edge.point1, edge.point2)
		delete_edge()

func move(vec: Vector2) -> void:
	local_position.position += vec

func zoom(scale_ratio: float) -> void:
	var c := local_position.get_viewport_rect().size * 0.5

	var old_scale := local_position.scale
	var new_scale := old_scale * scale_ratio

	local_position.position = c + (local_position.position - c) * scale_ratio

	local_position.scale = new_scale

func generate_new(sample: PolygonDTO.PolygonSample) -> void:
	PolygonAPI.generate_new_mesh(self.mesh_controller.get_mesh(), sample, _on_new_mesh_received)

func get_selected_point() -> Vector2:
	return self.mesh_controller.get_selected_coordinates()

func set_local_mouse_pos() -> void:
	var mouse_pos := local_position.get_local_mouse_position()
	var text := "Local Mouse Position:\n" + _to_coordinate_string(mouse_pos)
	local_mouse_pos.text = text
	
func set_global_mouse_pos() -> void:
	var mouse_pos := get_local_mouse_position()
	var text := "Global Mouse Position:\n" + _to_coordinate_string(mouse_pos)
	global_mouse_pos.text = text

func set_selected_node_pos() -> void:
	var selected_pos := self.get_selected_point()
	if selected_pos == Vector2.INF:
		selected_node_pos.visible = false
		return
	
	selected_node_pos.visible = true
		
	var text := "Global Node Position:\n" + _to_coordinate_string(selected_pos)
	selected_node_pos.text = text

func _to_coordinate_string(p: Vector2) -> String:
	var out := "    x: {0}\n    y: {1}".format([p.x, p.y])
	return out

func load_mesh(n: String, i: int) -> void:
	PolygonAPI.load_mesh(n, i, _on_new_mesh_received)

func is_mesh_empty() -> bool:
	return mesh_controller.get_vertex_count() == 0

func delete_edge():
	if edge:
		local_position.remove_child(edge)
		edge.deactivate_inputs()
		edge.queue_free()
		edge = null
	

func _on_new_mesh_received(json_data: Dictionary) -> void:
	var new_mesh := PolygonDTO.MeshDTO.new().from_json(json_data)
	mesh_controller.load_from_dto(new_mesh)
	self.new_mesh_received.emit()


func _on_debug_print_pressed() -> void:
	print(mesh_controller.to_string())
