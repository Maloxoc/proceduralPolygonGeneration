extends PanelContainer

class_name PolygonGenerationMenu

signal load_generated_pressed(n: String, index: int)

@onready var options := $Seperator/Options
@onready var extend_button := $Seperator/Extend
@onready var name_edit := $Seperator/Options/GridContainer/HBoxContainer/NameContainer/Name
@onready var size_edit := $Seperator/Options/GridContainer/HBoxContainer/WidthContainer/Size
@onready var size_edit_label := $Seperator/Options/GridContainer/HBoxContainer/WidthContainer/HBoxContainer/Multiplier
@onready var seed_edit := $Seperator/Options/GridContainer/HBoxContainer/SeedContainer/Seed
@onready var heur_edit := $Seperator/Options/GridContainer/HBoxContainer/HeuristicContainer/Heuristic
@onready var type_desc_edit := $Seperator/Options/GridContainer/PlaceholderDeleteLoadPreviousContainer/TypeDescEditContainer
@onready var index_box := $Seperator/Options/GridContainer/PlaceholderDeleteLoadPreviousContainer/IndexBox

var current_sample := DTO.Sample.new()

func _ready() -> void:
	current_sample.name = "Polygon"
	current_sample.ground = false
	current_sample.deletable = true
	current_sample.blackBackground = false
	current_sample.height = 1
	current_sample.limit = -1
	current_sample.modelType = "simpleid"
	current_sample.n = 1
	current_sample.periodic = false
	current_sample.size = -1
	current_sample.symmetry = 0
	
	current_sample.sampleName = name_edit.text
	current_sample.seed = seed_edit.value
	current_sample.width = size_edit.value
	current_sample.heuristic = heur_edit.get_item_text(heur_edit.get_selected_id())
	
	size_edit_label.text = str(current_sample.width)
	options.visible = false

var extended := false: set = _set_extended

func get_sample() -> DTO.Sample:
	return self.current_sample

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
	self.current_sample.width = value
	size_edit_label.text = str(value)

func _on_seed_value_changed(value: float) -> void:
	self.current_sample.seed = int(value)

func _on_heuristic_item_selected(index: int) -> void:
	self.current_sample.heuristic = self.heur_edit.get_item_text(index)


func _on_load_generated_pressed() -> void:
	load_generated_pressed.emit(type_desc_edit.text, int(index_box.value))
