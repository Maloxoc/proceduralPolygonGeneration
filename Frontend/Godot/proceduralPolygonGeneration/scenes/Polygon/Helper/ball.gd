extends TextureRect

class_name Ball

signal selection_changed(id: int, selected: bool)

# TODO: remove index
var selected = false : set = change_selected
var fixed := false : set = fixate
var index := -1

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	self.visible = false
	$Ring.visible = false


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func change_selected(new_val: bool) -> void:
	if not fixed:
		return
		
	if selected != new_val:
		selection_changed.emit(index, new_val)
	
	selected = new_val
	$Ring.visible = new_val

func fixate(new_val : bool) -> void:
	if new_val == true && not fixed:
		self.visible = true
		fixed = true
		self.mouse_entered.connect(_on_mouse_entered)
		self.mouse_exited.connect(_on_mouse_exited)
		

func _on_mouse_entered() -> void:
	selected = true

func _on_mouse_exited() -> void:
	selected = false
