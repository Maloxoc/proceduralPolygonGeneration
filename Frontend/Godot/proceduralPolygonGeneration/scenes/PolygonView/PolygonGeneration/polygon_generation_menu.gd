extends PanelContainer

class_name PolygonGenerationMenu

@onready var options := $Seperator/Options
@onready var extend_button := $Seperator/Extend

func _ready() -> void:
	pass

var extended := false: set = _set_extended


func _on_extend_pressed() -> void:
	extended = not extended

func _set_extended(new_val: bool) -> void:
	if new_val == true:
		extend_button.text = "v"
	else:
		extend_button.text = "^"
	
	extended = new_val
	options.visible = extended
	print("now {0}".format([extended]))
