extends  Node

static var _first := true
enum _available_signals {DRAW_LINE}



signal draw_line_changed(bool)


var draw_line: set = set_draw_line


func _process(_delta: float) -> void:
	if Input.is_action_just_pressed("DrawLine"):
		draw_line = true
	elif Input.is_action_just_released("DrawLine"):
		draw_line = false

func _init() -> void:
	print("Initializing InputController")
	if not _first:
		push_error("InputControl was created outside expected scope. If this is intended, set the 'first' parameter to true")
	else:
		_first = false

func set_draw_line(new_val: bool):
	draw_line = new_val
	emit_available_signal(_available_signals.DRAW_LINE)

func emit_available_signal(signal_enum: int):
	match signal_enum:
		_available_signals.DRAW_LINE:
			draw_line_changed.emit()
