extends Line2D

class_name Polygon

signal selection_update(change: int)
signal new_edge_created(p1: Vector2, p2: Vector2)

var ball_scene = preload("res://scenes/Polygon/Helper/ball.tscn")

var point_balls := []
var selected_points := {}
var edges := []

var is_finished := false

func _process(_delta: float) -> void:
	pass

func add_new_point(point: Vector2) -> void:
	if not is_finished:
		super.add_point(point)
		_add_point_ball(point)

func _add_point_ball(point: Vector2) -> void:
	var ball = ball_scene.instantiate()
	selected_points[point_balls.size()] = false
	ball.index = point_balls.size()
	point_balls.append(ball)
	
	ball.selection_changed.connect(_handle_point_selections)
	
	_reposition_ball(ball, point)
	
	self.add_child(ball)

func _handle_point_selections(index: int, selected: bool) -> void:
	# if the new value is not equal to the stored value, emit selection update
	if selected_points[index] != selected:
		if selected:
			selection_update.emit(1)
		else:
			selection_update.emit(-1)
		
		selected_points[index] = selected
	
	
func _reposition_ball(ball: Node, point: Vector2) -> void:
	ball.position = point - (ball.size / 2) * ball.scale

func finish():
	if is_finished:
		return
	
	var first: Vector2 = points[0]
	var last: Vector2 = points[-1]
	if not last.is_equal_approx(first):
		create_new_edge(last, first)
	
	is_finished = true
	
	$Polygon.polygon = self.points
	$Polygon.visible = true

func create_new_edge(p1: Vector2, p2: Vector2) -> void:
	var edge := p2 - p1
	edges.append(edge)
	new_edge_created.emit(p1, p2)

func size() -> int:
	return self.points.size()

func get_angle_sum() -> float:
	if edges.size() > 1:
		var current_angle := 0.0
		var last_edge: Vector2 = edges[0]
		for edge : Vector2 in edges.slice(1):
			current_angle += edge.angle_to(last_edge)
			last_edge = edge
		
		if is_finished:
			current_angle += last_edge.angle_to(edges[0])
		
		return rad_to_deg(current_angle)
	else:
		return -1

func add_point_at_mouse() -> void:
	add_new_point(get_local_mouse_position())

func reposition_last_point() -> void:
	var index := size() - 1
	var mouse_pos := get_local_mouse_position()
	
	for p in selected_points:
		if selected_points[p] == true:
			mouse_pos = self.points[p]
			break
	
	set_point_position(index, mouse_pos)
	_reposition_ball(point_balls[index], mouse_pos)

func add_from_edge(p1: Vector2, p2: Vector2):
	if size() == 0:
		add_new_point(p1)
		add_new_point(p2)
		edges.append(p2 - p1)
		point_balls[-2].fixed = true
		point_balls[-1].fixed = true
	else:
		var point := get_nearest_point_to_edge(p1, p2)
		if p1.distance_to(point) > p2.distance_to(point):
			var tmp := p1
			p1 = p2
			p2 = tmp
		
		add_point(p2)
		_add_point_ball(p2)
		point_balls[-1].fixed = true

func fixate_last_point() -> void:
	point_balls[-1].fixed = true
		
	if size() > 1:
		create_new_edge(points[-2], points[-1])

func get_nearest_to_point(p: Vector2) -> Vector2:
	var nearest := Vector2.INF
	var min_dist := INF
	for point in points:
		var dist := p.distance_to(point)
		if dist < min_dist:
			min_dist = dist
			nearest = point
	
	return nearest

func reset() -> void:
	self.is_finished = false
	self.edges = []
	self.selected_points = {}
	
	super.clear_points()
	for point in point_balls:
		self.remove_child(point)
	
	self.point_balls = []
	

func get_nearest_point_to_edge(p1: Vector2, p2: Vector2) -> Vector2:
	var nearest_p1 := get_nearest_to_point(p1)
	var nearest_p2 := get_nearest_to_point(p2)
	
	if p1.distance_to(nearest_p1) < p2.distance_to(nearest_p2):
		return nearest_p1
	else:
		return nearest_p2

func local_transform(vec: Vector2) -> void:
	self.position += vec
	#for i in range(points.size()):
	#	points[i] += vec
