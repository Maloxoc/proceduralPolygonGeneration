extends Control

var current_sample := DTO.Sample.new()


# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass


func _on_name_text_changed() -> void:
	self.current_sample.sampleName = $SampleControlPanel/SampleCreationPanel/Name.text


func _on_n_value_changed(value: float) -> void:
	self.current_sample.n = int(value)


func _on_width_value_changed(value: float) -> void:
	self.current_sample.width = int(value)


func _on_height_value_changed(value: float) -> void:
	self.current_sample.height = int(value)


func _on_symmetry_value_changed(value: float) -> void:
	self.current_sample.symmetry = int(value)


func _on_seed_value_changed(value: float) -> void:
	if $SampleControlPanel/SampleCreationPanel/SeedContainer/fixed.button_pressed:
		self.current_sample.seed = int(value)


func _on_fixed_seed_toggled(toggled_on: bool) -> void:
	if toggled_on:
		self.current_sample.seed = -1
	else:
		self.current_sample.seed = $SampleControlPanel/SampleCreationPanel/SeedContainer/seed.value


func _on_limit_value_changed(value: float) -> void:
	if $SampleControlPanel/SampleCreationPanel/LimitContainer/fixed.button_pressed:
		self.current_sample.seed = int(value)


func _on_fixed_limit_toggled(toggled_on: bool) -> void:
	if toggled_on:
		self.current_sample.limit = -1
	else:
		self.current_sample.limit = $SampleControlPanel/SampleCreationPanel/LimitContainer/Limit.value


func _on_periodic_toggled(toggled_on: bool) -> void:
	self.current_sample.periodic = toggled_on


func _on_periodic_input_toggled(toggled_on: bool) -> void:
	self.current_sample.periodicInput = toggled_on


func _on_ground_toggled(toggled_on: bool) -> void:
	self.current_sample.ground = toggled_on


func _on_black_background_toggled(toggled_on: bool) -> void:
	self.current_sample.blackBackground = toggled_on
	#for elem in current_sample.get_property_list():
	#	print(elem["name"], ": ", current_sample.get(elem["name"]))


func _on_heuristic_item_selected(index: int) -> void:
	self.current_sample.heuristic = $SampleControlPanel/SampleCreationPanel/HeuristicContainer/Heuristic.get_item_text(index)


func _on_model_type_item_selected(index: int) -> void:
	self.current_sample.modelType = $SampleControlPanel/SampleCreationPanel/ModelTypeControler/ModelType.get_item_text(index)


func _on_sample_name_item_selected(index: int) -> void:
	self.current_sample.name = $SampleControlPanel/SampleCreationPanel/SampleContainer/SampleName.get_item_text(index)


func _on_generate_from_sample_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		_set_image_from_bytes_array(body)

func _set_image_from_bytes_array(bytes: PackedByteArray) -> void:
	var image := Image.new()
	var error = image.load_png_from_buffer(bytes)
	if error == OK:
		_display_image(image)
	else:
		print("Failed to load image from bytes: ", error)

func _display_image(img: Image) -> void:
	var texture := ImageTexture.create_from_image(img)
	$SampleControlPanel/SampleViewPanel/Container/GeneratedTexture.texture = texture
	
	


func _on_generate_pressed() -> void:
	$GenerateFromSample.generate(current_sample)
