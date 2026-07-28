extends Node2D

signal new_edge_created(p1: Vector2, p2: Vector2)

var mesh: HalfEdgeMesh
var drawline: SimpleLine
var local_position: Node2D
var test_dto_delete: HTTPRequest

var edge: Node = null

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	mesh = $PositionAbstraction/HalfEdgeMesh
	drawline = $PositionAbstraction/DrawLine
	local_position = $PositionAbstraction
	test_dto_delete = $testDTO_delete_this_node


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	# INFO: Muss überarbeitet werden
	if edge:
		edge.move_to_point(local_position.get_local_mouse_position())
		if mesh.vertex_count > 0:
			var nearest_point := Vector2.INF
			var snapping_point := Vector2.INF
			var min_dist := INF
			
			var dists1 := mesh.vertex_set.keys()
			var dists2 := mesh.vertex_set.keys()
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
		if mesh.mouse_at_legal_position:
			drawline.set_point_position(1, get_selected_point())
	
	if drawline.size() == 0:
		mesh.fill_visible_polygon()
	
	else:
		mesh.clear_visible_polygon()
	

func _handle_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	self.new_edge_created.emit(p1, p2)

func get_drawline() -> SimpleLine:
	return drawline

func is_mouse_at_legal_point() -> bool:
	return mesh.mouse_at_legal_position

func add_edge():
	mesh.add_edge(drawline.points[0], drawline.points[1])

func set_edge(e: Node) -> void:
	if edge:
		local_position.remove_child(edge)
	self.edge = e
	local_position.add_child(e)

func place_edge() -> void:
	if edge:
		mesh.add_edge(edge.point1, edge.point2)
		edge.disconnect_from_events()
		local_position.remove_child(edge)
		edge = null

func move(vec: Vector2) -> void:
	local_position.position += vec

func zoom(scale_ratio: float) -> void:
	var c = local_position.get_viewport_rect().size * 0.5

	var old_scale = local_position.scale
	var new_scale = old_scale * scale_ratio

	local_position.position = c + (local_position.position - c) * scale_ratio

	local_position.scale = new_scale

func test_dto() -> void:
	test_dto_delete.test_mesh_dto_delete_this_function(mesh)

func get_selected_point() -> Vector2:
	var selected_idx := self.mesh.selected_vertex
	if selected_idx == -1:
		return Vector2.INF
	
	return self.mesh.vertices[selected_idx].coordinate


func _on_test_dto_delete_this_node_new_mesh_received(new_mesh: DTO.MeshDTO) -> void:
	mesh.load_from_dto(new_mesh)
