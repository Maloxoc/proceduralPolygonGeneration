extends Control

signal new_edge_created(p1: Vector2, p2: Vector2)

var polygon_scene := preload("res://scenes/Polygon/polygon.tscn")
var polygons := []
var _mouse_at_legal_position_count := 0
var edge : Node = null

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	add_empty_polygon()


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	# INFO: Muss überarbeitet werden
	if edge:
		edge.move_to_point(get_local_mouse_position())
		var nearest_point := Vector2.INF
		var min_dist := INF
		for poly in polygons:
			var nearest_for_poly: Vector2 = poly.get_nearest_point_to_edge(edge.point1, edge.point2)
			var min_dist_poly := minf(nearest_for_poly.distance_to(edge.point1), nearest_for_poly.distance_to(edge.point2))
			if min_dist_poly < min_dist:
				nearest_point = nearest_for_poly
				min_dist = min_dist_poly
		
		if min_dist < 50:
			if nearest_point.distance_to(edge.point1) < nearest_point.distance_to(edge.point2):
				edge.move_to_point(nearest_point + edge.center)
			else:
				edge.move_to_point(nearest_point - edge.center)
				

func _handle_point_selections(val: int) -> void:
	_mouse_at_legal_position_count += val

func _handle_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	new_edge_created.emit(p1, p2)

func add_empty_polygon():
	var polygon := polygon_scene.instantiate()
	polygon.selection_update.connect(_handle_point_selections)
	polygon.new_edge_created.connect(_handle_new_edge_created)
	polygons.append(polygon)
	add_child(polygon)

func get_best_polygon(_pos: Vector2) -> Polygon:
	return polygons[-1]

func is_mouse_at_legal_point() -> bool:
	return _mouse_at_legal_position_count

func set_edge(e: Node) -> void:
	self.edge = e
	self.add_child(e)

func place_polygon() -> void:
	if edge:
		get_best_polygon(Vector2.ZERO).add_from_edge(edge.point1, edge.point2)
		remove_child(edge)
		edge = null

func move(vec: Vector2) -> void:
	position += vec
	#for poly: Polygon in polygons:
#		poly.local_transform(vec)
