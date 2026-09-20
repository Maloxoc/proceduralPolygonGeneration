extends Line2D

class_name SimpleLine

var point_scene := preload("res://features/polygon_editor/visuals/helper/ball.tscn")
var point_balls: Array[Ball] = []

func _process(_delta: float) -> void:
	pass

func add_point_at_mouse() -> void:
	add_new_point(get_local_mouse_position())

func add_new_point(point: Vector2) -> void:
	super.add_point(point)
	_add_point_ball(point)

func reposition_last_point() -> void:
	var index := size() - 1
	if index == -1:
		return
		
	var mouse_pos := get_local_mouse_position()
	set_point_position(index, mouse_pos)
	var ball := point_balls[index]
	
	_set_ball_pos(ball, mouse_pos)


func fixate_last_point() -> void:
	point_balls[size() - 1].fixed = true


func size() -> int:
	return self.points.size()


func reset() -> void:
	super.clear_points()
	for point in point_balls:
		self.remove_child(point)
	
	self.point_balls = []


func _add_point_ball(point: Vector2) -> void:
	var ball: Ball = point_scene.instantiate()
	_set_ball_pos(ball, point)
	add_child(ball)
	
	point_balls.append(ball)

func _set_ball_pos(b: Ball, pos: Vector2) -> void:
	b.position = pos - (b.size / 2) * b.scale
