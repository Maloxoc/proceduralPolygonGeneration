extends VBoxContainer
# TODO: instead of ItemSelection: TreeSelection

var text := ""

@onready var _item_selection = $ItemSelection
@onready var _type_desc_edit = $TypeDescEdit
@onready var _requester = $RequestNextDescriptors
@onready var _timer = $TextChangeTimer


func _reset_item_selection() -> void:
	_item_selection.clear()

func _add_empty_description() -> void:
	_reset_item_selection()
	_item_selection.add_item("<No matching descriptors found>")
	_item_selection.set_item_disabled(0, true)

func _add_decriptors(descriptors: Array[String]) -> void:
	_reset_item_selection()
	for s in descriptors:
		_item_selection.add_item(s)

func _on_type_desc_edit_text_changed(new_text: String) -> void:
	self.text = new_text
	_timer.start()

func _on_text_change_timer_timeout() -> void:
	_requester.get_next_descriptors(text.split("."))
	
func _on_request_next_descriptors_next_descriptors_available(descriptors: Array[String]) -> void:
	if descriptors.is_empty():
		_add_empty_description()
	else:
		_add_decriptors(descriptors)


func _on_item_selection_item_selected(index: int) -> void:
	var txt: String = _item_selection.get_item_text(index)
	_type_desc_edit.text += txt + "."
	_on_type_desc_edit_text_changed(_type_desc_edit.text)
