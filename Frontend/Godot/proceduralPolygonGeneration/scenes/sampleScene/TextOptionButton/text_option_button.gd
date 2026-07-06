class_name TextOptionButton
extends OptionButton
## An OptionsButton that sorts its text options after fixed initial options

@export var _fixed_options : Array[String]
var _min_search := 0
var popup: PopupMenu

func _ready() -> void:
	popup = self.get_popup()
	for elem in _fixed_options:
		insert_item(elem, _min_search)
		_min_search += 1
		
	sort()

## Returns the index the item WOULD have, if it was in the options list. 
## Combine with get_item_text(idx) == n to check if the item is in the options list
func get_id_by_name(n: String) -> int: 
	var fixed_index := _fixed_options.find(n)
	if fixed_index >= 0:
		return fixed_index
	
	n = n.to_lower()
		
	var min_idx := _min_search
	var max_idx := get_item_count()
	
	while max_idx > min_idx:
		@warning_ignore("integer_division")
		var half := min_idx + int((max_idx - min_idx) / 2)
		
		var text_at := get_item_text(half).to_lower()
		if n > text_at:
			min_idx = half + 1
		elif n < text_at:
			max_idx = half
		else:
			return half
		
	return min_idx

## If the Buttons contains an option with the name n, it is selected
func select_by_name(n: String) -> void:
	var idx := get_id_by_name(n)
	if idx >= 0 and idx < item_count and get_item_text(idx).to_lower() == n.to_lower():
		select(idx)

## adds an text option after the fixed options and sorts it in.
func add_option(label: String):
	var idx := get_id_by_name(label)
	insert_item(label, idx)

## adds an item to the fixed options
func add_fixed_item(label: String) -> void:
	insert_item(label, _fixed_options.size())
	_fixed_options.append(label)
	_min_search += 1

## clears the options list without removing the fixed options
func clear_options() -> void:
	super.clear()
	for elem in _fixed_options:
		super.add_item(elem)

func insert_item(label: String, index: int = -1):
	popup.add_item(label)
	if index >= 0:
		var src := popup.item_count - 1
		popup.set_item_index(src, index)

func sort() -> void:
	var current_selected := ""
	if self.selected >= 0:
		current_selected = get_item_text(self.selected)
	var opts := []
	for item in range(_min_search, self.get_item_count()):
		opts.append(self.get_item_text(item))
	
	opts.sort()
	self.clear_options()
	for elem in opts:
		self.add_item(elem)
	
	select_by_name(current_selected)

func remove_option(n: String) -> void:
	var idx := get_id_by_name(n)
	if idx >= 0 and idx < item_count and get_item_text(idx).to_lower() == n.to_lower():
		remove_item(idx)
