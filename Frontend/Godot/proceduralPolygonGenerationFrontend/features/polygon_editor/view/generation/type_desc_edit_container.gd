extends VBoxContainer
# BUG: When Overlay reaches Seperator, Seperator can be moved through Overlay

signal text_changed(new_val: String)

var text := ""

@onready var _item_selection := $TypeDescEdit/Overlay/ItemSelection
@onready var _overlay := $TypeDescEdit/Overlay
@onready var _type_desc_edit := $TypeDescEdit
@onready var _timer := $TextChangeTimer

func _ready() -> void:
	pass


func _reset_item_selection() -> void:
	_item_selection.clear()

func _add_empty_description() -> void:
	_reset_item_selection()
	_item_selection.add_item("<No matching descriptors found>")
	_item_selection.set_item_disabled(0, true)

func _add_decriptors(descriptors: Array[String]) -> void:
	_reset_item_selection()
	for s in descriptors:
		if s.is_empty():
			continue
		_item_selection.add_item(s)
	
	_item_selection.add_item("..")
	self._check_item_selection_position.call_deferred()

func _check_item_selection_position():
	var global_rect: Rect2 = _item_selection.get_global_rect()
	if global_rect.position.y <= 0:
		_overlay.set_anchors_and_offsets_preset(PRESET_BOTTOM_WIDE, PRESET_MODE_MINSIZE)
		_item_selection.set_anchors_and_offsets_preset(PRESET_TOP_WIDE, PRESET_MODE_MINSIZE)
	else:
		_item_selection.set_anchors_and_offsets_preset(PRESET_BOTTOM_WIDE, PRESET_MODE_MINSIZE)
		_overlay.set_anchors_and_offsets_preset(PRESET_TOP_WIDE, PRESET_MODE_MINSIZE)
	
	_overlay.force_update_transform()
	_item_selection.force_update_transform()
	

func _on_type_desc_edit_text_changed(new_text: String, time_sec: float = 0.5) -> void:
	self._set_text(new_text)
	_timer.start(time_sec)

func _on_text_change_timer_timeout() -> void:
	var data := JSON.stringify(text.split("."))
	APIClient.request_with(APIConfig.endpoint.GET_POSSIBLE_DESCRIPTORS, data, _on_request_next_descriptors_next_descriptors_available)
	
func _on_request_next_descriptors_next_descriptors_available(json_data: Array) -> void:
	var descriptors: Array[String] = []
	descriptors.append_array(json_data)	#JSON Data is not an Array[String], conversion neccessary
	
	if descriptors.is_empty():
		_add_empty_description()
	else:
		_add_decriptors(descriptors)


func _on_item_selection_item_selected(index: int) -> void:
	var txt: String = _item_selection.get_item_text(index)
	
	if txt == "..":
		var latest_dot_index := self.text.rfind('.', -2)
		_type_desc_edit.text = self.text.substr(0, latest_dot_index + 1)
	else:
		_type_desc_edit.text += txt
		
	self._set_text(_type_desc_edit.text)
	
	_type_desc_edit.grab_focus()
	_type_desc_edit.caret_column = self.text.length()


func _on_type_desc_edit_editing_toggled(toggled_on: bool) -> void:
	if toggled_on:
		_on_text_change_timer_timeout()
	
	# prevents the overlay from being hidden before a button can be selected in _item_selection
	_overlay.set_deferred("visible", toggled_on)


func _on_seperator_drag_ended() -> void:
	_check_item_selection_position()

func _on_item_selection_resized() -> void:
	if _item_selection != null:
		_check_item_selection_position()

func _set_text(new_val: String):
	self.text = new_val
	self.text_changed.emit(new_val)
