extends Control

var react := false
var connected := false
var is_drawing := false
var starting := true

var starting_point := Vector2(0, 0)

var polygon := Polygon.new()

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	if visible:
		InputControl.draw_line_changed.connect(on_draw_line_changed)
		connected = true
		react = true

# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	if is_drawing:
		$Test.set_point_position($Test.get_point_count() - 1, get_local_mouse_position())

func on_draw_line_changed():
	if react:
		if starting and InputControl.draw_line:
			polygon.add_point(get_local_mouse_position())
			$Test.add_point(get_local_mouse_position())
			$Test.add_point(get_local_mouse_position())
			$StartInfo.visible = false
			starting = false
			is_drawing = true
			return
		
		# should start drawing
		if InputControl.draw_line and mouse_at_legal_position():
			starting_point = get_local_mouse_position()
			$Test.add_point(get_local_mouse_position())
			is_drawing = true
		
		# should stop drawing
		elif is_drawing and not InputControl.draw_line:
			polygon.add_point(get_local_mouse_position())
			is_drawing = false
			print(polygon.get_angle_sum())
			
			

func mouse_at_legal_position() -> bool:
	return true


func _on_visibility_changed() -> void:
	if visible and not connected:
		InputControl.draw_line_changed.connect(on_draw_line_changed)
		connected = true
	elif connected:
		InputControl.draw_line_changed.disconnect(on_draw_line_changed)
		connected = false


func _on_mouse_entered() -> void:
	react = true

func _on_mouse_exited() -> void:
	react = false
	polygon.finish()
	print(polygon.get_angle_sum())
