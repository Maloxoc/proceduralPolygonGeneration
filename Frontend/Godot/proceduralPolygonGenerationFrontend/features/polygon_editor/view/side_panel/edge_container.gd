extends Control

signal select(p1: Vector2, p2: Vector2)

static var edge_rep_scene := preload("res://features/polygon_editor/view/side_panel/edge_representation.tscn")

var edge : Node
var point1 : Vector2
var point2 : Vector2

@export
var goal_size := Vector2(100, 100) 

func _init() -> void:
	edge = edge_rep_scene.instantiate()
	self.add_child(edge)

func set_points(p1: Vector2, p2: Vector2) -> void:
	point1 = p1
	point2 = p2
	var needed_area: Vector2 = edge.set_points(p1, p2)
	
	var max_stretch := maxf(needed_area.x, needed_area.y)
	var stretch := goal_size / Vector2(max_stretch, max_stretch)
	
	var center_line := (p2 - p1) / 2
	var center := goal_size / 2
	edge.position = center - center_line * stretch + (self.size - self.goal_size) / 2
	edge.scale = stretch
	


func _on_button_pressed() -> void:
	select.emit(point1, point2)
	get_viewport().gui_release_focus()
