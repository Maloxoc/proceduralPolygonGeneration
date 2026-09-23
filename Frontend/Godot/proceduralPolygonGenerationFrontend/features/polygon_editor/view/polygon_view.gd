extends Control

@export
var zoom_factor := 0.9

static var edge_representation := preload("res://features/polygon_editor/view/side_panel/edge_representation.tscn")

enum State { IDLE, DRAWING, CARRYING_EDGE, PANNING }
var state: State = State.IDLE

@onready var drawline: SimpleLine = $HalfEdgeContainer.get_drawline()
var last_mouse_pos : Vector2

func _ready() -> void:
	last_mouse_pos = get_global_mouse_position()
	set_process(visible)

func _on_visibility_changed() -> void:
	set_process(visible)

# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	var current_mouse_pos := get_global_mouse_position()
	match state:
		State.DRAWING: drawline.reposition_last_point()
		State.PANNING: $HalfEdgeContainer.move(current_mouse_pos - last_mouse_pos)
		_: pass
	last_mouse_pos = current_mouse_pos

func _gui_input(event: InputEvent) -> void:
	if (not $HalfEdgeContainer.is_mesh_empty()):
		if (event.is_action("zoom_in")):
			_on_zoom_in()
		elif (event.is_action("zoom_out")):
			_on_zoom_out()

func _unhandled_input(event: InputEvent) -> void:
	match self.state:
		State.IDLE:				_handle_idle_input(event)
		State.DRAWING:			_handle_drawing_input(event)
		State.CARRYING_EDGE:	_handle_carrying_edge_input(event)
		State.PANNING:			_handle_panning_input(event)
	
func _handle_idle_input(event: InputEvent) -> void:
	if event.is_action_pressed("pan"):
		_set_state(State.PANNING)
	elif event.is_action_pressed("DrawLine"):
		_start_drawing()

func _start_drawing() -> void:
	if $HalfEdgeContainer.is_mesh_empty():
		drawline.add_point_at_mouse()
		drawline.fixate_last_point()
		drawline.add_point_at_mouse()
	else:
		if not $HalfEdgeContainer.is_mouse_at_legal_point():
			return
		
		var selected_point: Vector2 = $HalfEdgeContainer.get_selected_point()
		if selected_point == Vector2.INF:
			return
		
		drawline.add_new_point(selected_point)
		drawline.add_point_at_mouse()
	
	_set_state(State.DRAWING)

func _handle_drawing_input(event: InputEvent) -> void:
	if event.is_action_released("DrawLine"):
		$HalfEdgeContainer.add_edge()
		drawline.reset()
		_set_state(State.IDLE)

func _handle_carrying_edge_input(event: InputEvent) -> void:
	if event.is_action_pressed("DrawLine"):
		$HalfEdgeContainer.place_edge()
		_set_state(State.IDLE)

func _handle_panning_input(event: InputEvent) -> void:
	if event.is_action_released("pan"):
		_set_state(State.IDLE)

func _set_state(new_state: State) -> void:
	if new_state == state:
		return
	
	_exit_state(state)
	state = new_state
	_enter_state(state)
	_update_start_info_visibility()

func _enter_state(s: State) -> void:
	if s == State.PANNING:
		Input.set_default_cursor_shape(Input.CURSOR_MOVE)

func _exit_state(s: State) -> void:
	if s == State.PANNING:
		Input.set_default_cursor_shape(Input.CURSOR_ARROW)

func _update_start_info_visibility() -> void:
	$StartInfo.visible = (state in [State.IDLE, State.CARRYING_EDGE, State.PANNING]) and$HalfEdgeContainer.is_mesh_empty()

func _on_zoom_in() -> void:
	$HalfEdgeContainer.zoom(1.0 / zoom_factor)
	

func _on_zoom_out() -> void:
	$HalfEdgeContainer.zoom(zoom_factor)

func _handle_edge_selected(p1: Vector2, p2:Vector2) -> void:
	$SideControls/knownEdgesControler._on_menu_toggle_toggled()
	var edge := edge_representation.instantiate()
	edge.set_points(p1, p2)
	edge.activate_inputs()
	$HalfEdgeContainer.set_edge(edge)
	_set_state(State.CARRYING_EDGE)

func _on_reset_pressed() -> void:
	$HalfEdgeContainer/PositionAbstraction/HalfEdgeMeshController.reset()
	$HalfEdgeContainer.delete_edge()
	_set_state(State.IDLE)
	_update_start_info_visibility()
	

func _on_reset_backend_pressed() -> void:
	_on_reset_pressed()
	$SideControls/knownEdgesControler.reset()

func _on_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	$SideControls/knownEdgesControler.create_new_edge(p1, p2)


func _on_generate_pressed() -> void:
	$HalfEdgeContainer.generate_new($PolygonGenerationMenu.get_sample())


func _on_polygon_generation_menu_load_generated_pressed(n: String, index: int) -> void:
	$HalfEdgeContainer.load_mesh(n, index)
