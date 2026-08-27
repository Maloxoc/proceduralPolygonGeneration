extends SpinBox

var is_anchored := false

func _on_linked_value_changed(new_val : int) -> void:
	if is_anchored:
		self.value = new_val

func _on_link_status_changed(new_val: bool) -> void:
	self.is_anchored = new_val
	self.value_changed.emit(self.value)
