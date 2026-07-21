extends Control

var center := Vector2.ZERO
var point1 := Vector2.ZERO
var point2 := Vector2.ZERO
var v1 := Vector2.ZERO
var v2 := Vector2.ZERO

func _ready() -> void:
	pass
	# set_points(Vector2(500, 500), Vector2(600, 600))

func move_to_point(p: Vector2) -> void:
	position = p - center
	point1 = position
	point2 = position + 2 * center

func set_points(p1: Vector2, p2: Vector2) -> Vector2:
	# Somehow, p1 must be (0,0) in order to work properly (e.g. when snapping the points together).
	# Therefore, everything is moved, so that p1 becomes (0, 0)
	p2 += -p1
	p1 = Vector2.ZERO
	
	$Line2D.set_point_position(0, p1)
	$Line2D.set_point_position(1, p2)
	
	center = p1 + (p2 - p1) / 2
	point1 = p1
	point2 = p2
	v1 = p1
	v2 = p2
	
	var ring1 := $Line2D/Point1
	var ring2 := $Line2D/Point2
	
	ring1.position = p1 - (ring1.size / 2) * ring1.scale
	ring2.position = p2 - (ring2.size / 2) * ring2.scale
	
	return (p2 - p1).abs() + ring1.size * ring1.scale

func connect_to_events() -> void:
	InputControl.rotate.connect(_rotate_45_deg)
	InputControl.mirror_x.connect(mirror_x)
	InputControl.mirror_y.connect(mirror_y)

func disconnect_from_events() -> void:
	InputControl.rotate.disconnect(_rotate_45_deg)
	InputControl.mirror_x.disconnect(mirror_x)
	InputControl.mirror_y.disconnect(mirror_y)

func _rotate_45_deg() -> void:
	rotate(deg_to_rad(45))

func rotate(rad: float) -> void:
	var new_p1 := (v1 - center).rotated(rad)
	var new_p2 := (v2 - center).rotated(rad)
	
	set_points(new_p1, new_p2)
	
func mirror_x() -> void:
	var new_p1 := Vector2(2 * center.x - v1.x, v1.y)
	var new_p2 := Vector2(2 * center.x - v2.x, v2.y)
	
	set_points(new_p1, new_p2)

func mirror_y() -> void:
	var new_p1 := Vector2(v1.x, 2 * center.y - v1.y)
	var new_p2 := Vector2(v2.x, 2 * center.y - v2.y)
	
	set_points(new_p1, new_p2)
