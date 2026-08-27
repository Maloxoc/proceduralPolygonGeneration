extends Control

@export
var zoom_factor := 0.9

static var edge_representation := preload("res://scenes/PolygonView/SidePanel/edge_representation.tscn")

var react := false
var connected := false
var is_drawing := false
var starting := true
var carrying_edge := false

var panning := false
var last_mouse_pos : Vector2

# TODO: Polygon is reduced to a single line. Rename + remove unneccesary code
@onready var drawline: SimpleLine = $HalfEdgeContainer.get_drawline()

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	last_mouse_pos = get_global_mouse_position()
	if visible:
		_connect_to_signals()
		react = true

# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	var current_mouse_pos := get_global_mouse_position()
	if is_drawing:
		drawline.reposition_last_point()
	elif panning:
		$HalfEdgeContainer.move(current_mouse_pos - last_mouse_pos)
	
	last_mouse_pos = current_mouse_pos
		

func _on_draw_line_changed():
	if react and not panning:
		if carrying_edge:
			if InputControl.draw_line:
				$HalfEdgeContainer.place_edge()
				carrying_edge = false
				
				starting = false
				$StartInfo.visible = false
			
			return
			
		if starting and InputControl.draw_line:
			drawline.add_point_at_mouse()
			drawline.fixate_last_point()
			
			drawline.add_point_at_mouse()
			
			$StartInfo.visible = false
			starting = false
			is_drawing = true
			return
		
		# should start drawing
		if InputControl.draw_line and $HalfEdgeContainer.is_mouse_at_legal_point():
			var selected_point: Vector2 = $HalfEdgeContainer.get_selected_point()
			if selected_point == Vector2.INF:
				return
			
			drawline.add_new_point(selected_point)
			
			drawline.add_point_at_mouse()
			is_drawing = true
		
		# should stop drawing
		elif is_drawing and not InputControl.draw_line:
			is_drawing = false
			$HalfEdgeContainer.add_edge()
			drawline.reset()

func _on_pan_changed() -> void:
	if not react:
		return
	
	if is_drawing:
		return
	
	if InputControl.pan:
		Input.set_default_cursor_shape(Input.CURSOR_MOVE)
		panning = true
	else:
		Input.set_default_cursor_shape(Input.CURSOR_ARROW)
		panning = false

func _on_zoom_in() -> void:
	$HalfEdgeContainer.zoom(1.0 / zoom_factor)
	

func _on_zoom_out() -> void:
	$HalfEdgeContainer.zoom(zoom_factor)

func _on_visibility_changed() -> void:
	if visible and not connected:
		_connect_to_signals()
	elif connected:
		_disconnect_from_signals()

func _connect_to_signals() -> void:
	InputControl.draw_line_changed.connect(_on_draw_line_changed)
	InputControl.pan_changed.connect(_on_pan_changed)
	InputControl.zoom_in.connect(_on_zoom_in)
	InputControl.zoom_out.connect(_on_zoom_out)
	connected = true

func _disconnect_from_signals() -> void:
	InputControl.draw_line_changed.disconnect(_on_draw_line_changed)
	InputControl.pan_changed.disconnect(_on_pan_changed)
	InputControl.zoom_in.disconnect(_on_zoom_in)
	InputControl.zoom_out.disconnect(_on_zoom_out)
	connected = false


func _handle_edge_selected(p1: Vector2, p2:Vector2) -> void:
	$SideControls/knownEdgesControler._on_menu_toggle_toggled()
	var edge := edge_representation.instantiate()
	edge.set_points(p1, p2)
	edge.connect_to_events()
	$HalfEdgeContainer.set_edge(edge)
	carrying_edge = true
	
	$StartInfo.visible = false


func _on_mouse_entered() -> void:
	react = true

func _on_mouse_exited() -> void:
	react = false


func _on_reset_pressed() -> void:
	$HalfEdgeContainer/PositionAbstraction/HalfEdgeMesh.reset()
	self.starting = true
	$StartInfo.visible = true

func _on_reset_backend_pressed() -> void:
	_on_reset_pressed()
	$SideControls/knownEdgesControler.reset()

func _on_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	$SideControls/knownEdgesControler.create_new_edge(p1, p2)


func _on_generate_pressed() -> void:
	$HalfEdgeContainer.generate_new($PolygonGenerationMenu.get_sample())


func _on_polygon_generation_menu_load_generated_pressed(n: String, index: int) -> void:
	$HalfEdgeContainer.load_mesh(n, index)
