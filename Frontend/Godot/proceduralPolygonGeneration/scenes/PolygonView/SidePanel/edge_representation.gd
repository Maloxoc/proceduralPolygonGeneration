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
	$Line2D.set_point_position(0, p1)
	$Line2D.set_point_position(1, p2)
	
	center = (p2 - p1) / 2
	point1 = p1
	point2 = p2
	v1 = p1
	v2 = p2
	
	var ring1 := $Line2D/Point1
	var ring2 := $Line2D/Point2
	
	ring1.position = p1 - (ring1.size / 2) * ring1.scale
	ring2.position = p2 - (ring2.size / 2) * ring2.scale
	
	return (p2 - p1).abs() + ring1.size * ring1.scale
