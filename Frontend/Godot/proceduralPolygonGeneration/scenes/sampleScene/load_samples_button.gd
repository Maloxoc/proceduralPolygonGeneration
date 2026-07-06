extends TextOptionButton

signal load_signal(name: String)

func _on_item_selected(index: int) -> void:
	if index > 0:
		load_signal.emit(self.get_item_text(index))
		select(0)
