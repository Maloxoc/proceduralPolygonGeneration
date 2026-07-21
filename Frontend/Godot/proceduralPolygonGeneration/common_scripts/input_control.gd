extends  Node

static var _first := true
enum _available_signals {DRAW_LINE, ZOOM_IN, ZOOM_OUT, PAN, ROTATE, MIRROR_X, MIRROR_Y}



signal draw_line_changed
signal zoom_in
signal zoom_out
signal pan_changed
signal rotate
signal mirror_x
signal mirror_y


var draw_line: set = _set_draw_line
var pan: set = _set_pan

func _process(_delta: float) -> void:
	if Input.is_action_just_pressed("DrawLine"):
		draw_line = true
	elif Input.is_action_just_released("DrawLine"):
		draw_line = false
	
	if Input.is_action_just_pressed("zoom_in"):
		emit_available_signal(_available_signals.ZOOM_IN)
	
	if Input.is_action_just_pressed("zoom_out"):
		emit_available_signal(_available_signals.ZOOM_OUT)
	
	if Input.is_action_just_pressed("pan"):
		pan = true
		Input.set_default_cursor_shape(Input.CURSOR_MOVE)
	elif Input.is_action_just_released("pan"):
		pan = false
		Input.set_default_cursor_shape(Input.CURSOR_ARROW)
		

func _init() -> void:
	print("Initializing InputController")
	if not _first:
		push_error("InputControl was created outside expected scope. If this is intended, set the 'first' parameter to true")
	else:
		_first = false

func _set_draw_line(new_val: bool):
	draw_line = new_val
	emit_available_signal(_available_signals.DRAW_LINE)

func _set_pan(new_val: bool):
	pan = new_val
	emit_available_signal(_available_signals.PAN)

func emit_available_signal(signal_enum: int):
	match signal_enum:
		_available_signals.DRAW_LINE:
			draw_line_changed.emit()
		_available_signals.ZOOM_IN:
			zoom_in.emit()
		_available_signals.ZOOM_OUT:
			zoom_out.emit()
		_available_signals.PAN:
			pan_changed.emit()
		_available_signals.ROTATE:
			rotate.emit()
		_available_signals.MIRROR_X:
			mirror_x.emit()
		_available_signals.MIRROR_Y:
			mirror_y.emit()
