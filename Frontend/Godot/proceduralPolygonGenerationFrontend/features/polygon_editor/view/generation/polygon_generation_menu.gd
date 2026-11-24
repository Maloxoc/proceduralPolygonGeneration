extends PanelContainer

class_name PolygonGenerationMenu

signal load_generated_pressed(n: String, index: int)
signal edge_selected(p1: Vector2, p2: Vector2)
signal reset_local_pressed
signal reset_global_pressed
signal generate_pressed

@onready var options := $Seperator/Options
@onready var extend_button := $Seperator/PanelContainer/Extend
@onready var name_edit := $Seperator/Options/GridContainer/HBoxContainer/NameContainer/Name
@onready var size_edit := $Seperator/Options/GridContainer/HBoxContainer/WidthContainer/Size
@onready var size_edit_label := $Seperator/Options/GridContainer/HBoxContainer/WidthContainer/HBoxContainer/Multiplier
@onready var seed_edit := $Seperator/Options/GridContainer/HBoxContainer/SeedAndLimitContainer/SeedContainer/Seed
@onready var heur_edit := $Seperator/Options/GridContainer/HBoxContainer/HeuristicContainer/Heuristic
@onready var type_desc_edit := $Seperator/Options/GridContainer/LoadContainer/TypeDescEditContainer
@onready var index_box := $Seperator/Options/GridContainer/LoadContainer/IndexBox
@onready var i_edit := $Seperator/Options/GridContainer/MeshControlls/HBoxContainer/i/i
@onready var j_edit := $Seperator/Options/GridContainer/MeshControlls/HBoxContainer/j/j
@onready var limit_edit := $Seperator/Options/GridContainer/HBoxContainer/SeedAndLimitContainer/LimitContainer/Limit
@onready var priority_edit := $Seperator/Options/GridContainer/MeshControlls/closurePriority/priority
@onready var priority_edit_label := $Seperator/Options/GridContainer/MeshControlls/closurePriority/HBoxContainer/priorityLabel

var current_sample := PolygonDTO.PolygonSample.new()

func _ready() -> void:
	current_sample.sampleName = name_edit.text
	current_sample.seed = seed_edit.value
	current_sample.sizeChange = size_edit.value
	current_sample.heuristic = heur_edit.get_item_text(heur_edit.get_selected_id())
	current_sample.sampleLimit = limit_edit.value
	current_sample.closurePriority = priority_edit.value
	current_sample.i = i_edit.value
	current_sample.j = j_edit.value
	
	size_edit_label.text = str(current_sample.sizeChange)
	priority_edit_label.text = str(current_sample.closurePriority)
	options.visible = false

var extended := false: set = _set_extended

func get_sample() -> PolygonDTO.PolygonSample:
	return self.current_sample

func reset() -> void:
	$Seperator/PanelContainer/SideControls/knownEdgesControler.reset()

func create_new_edge(p1: Vector2, p2: Vector2) -> void:
	$Seperator/PanelContainer/SideControls/knownEdgesControler.create_new_edge(p1, p2)

func _on_extend_pressed() -> void:
	extended = not extended

func _set_extended(new_val: bool) -> void:
	if new_val == true:
		extend_button.text = "v"
	else:
		extend_button.text = "^"
	
	extended = new_val
	options.visible = extended


func _on_name_text_changed() -> void:
	self.current_sample.sampleName = name_edit.text

func _on_size_value_changed(value: float) -> void:
	self.current_sample.sizeChange = value
	size_edit_label.text = str(value)

func _on_seed_value_changed(value: float) -> void:
	self.current_sample.seed = int(value)

func _on_heuristic_item_selected(index: int) -> void:
	self.current_sample.heuristic = self.heur_edit.get_item_text(index)
	
func _on_priority_value_changed(value: float) -> void:
	self.current_sample.closurePriority = value
	priority_edit_label.text = str(value)

func _on_limit_value_changed(value: float) -> void:
	self.current_sample.limit = int(value)

func _on_i_value_changed(value: float) -> void:
	self.current_sample.i = int(value)

func _on_j_value_changed(value: float) -> void:
	self.current_sample.j = int(value)

func _on_load_generated_pressed() -> void:
	load_generated_pressed.emit(type_desc_edit.text, int(index_box.value))


func _on_request_generator_pressed() -> void:
	APIClient.fire_and_forget_with(APIConfig.endpoint.REQUEST_GENERATOR, type_desc_edit.text)


func _on_dump_cache_pressed() -> void:
	APIClient.fire_and_forget(APIConfig.endpoint.DUMP_CACHE)


func _on_reset_local_pressed() -> void:
	self.reset_local_pressed.emit()


func _on_reset_global_pressed() -> void:
	self.reset_global_pressed.emit()


func _on_generate_pressed() -> void:
	self.generate_pressed.emit()


func _on_known_edges_controler_edge_selected(p1: Vector2, p2: Vector2) -> void:
	self.edge_selected.emit(p1, p2)
