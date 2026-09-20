extends Control

var current_sample := DTO.Sample.new()
var known_samples := {}
var known_standalones := []
var known_tilesets := []


# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	load_samples()
	$GetPresets.get_presets()


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass
	
func load_samples():
	$LoadSamples.load_samples()

func select_correct_presets() -> void:
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SampleContainer/SampleName.clear_options()
	var selected_elems: Array
	if current_sample.modelType == "simpletiled" or current_sample.modelType == "graph":
		selected_elems = known_tilesets
	else:
		selected_elems = known_standalones
	for elem in selected_elems:
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/SampleContainer/SampleName.add_option(elem)

func load_sample(n: String):
	var new_sample: DTO.Sample = known_samples[n].copy()
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/Name.text = new_sample.sampleName
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/NContainer/N.value = int(new_sample.n)
	
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SizeContainer/AnchorSize.button_pressed = new_sample.width == new_sample.height and new_sample.height == new_sample.size
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SizeContainer/Controls/WidthContainer/Width.value = int(new_sample.width)
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SizeContainer/Controls/HeightContainer/Height.value = int(new_sample.height)
	
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SymmetryContainer/Symmetry.value = int(new_sample.symmetry)
	if new_sample.seed < 0:
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/SeedContainer/fixed.button_pressed = true
	else:
		
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/SeedContainer/seed.value = int(new_sample.seed)
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/SeedContainer/fixed.button_pressed = false

	if new_sample.limit < 0:
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/LimitContainer/fixed.button_pressed = true
	else:
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/LimitContainer/Limit.value = int(new_sample.limit)
		$SampleControlPanel/ScrollContainer/SampleCreationPanel/LimitContainer/fixed.button_pressed = false
	
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/Periodic.button_pressed = bool(new_sample.periodic)
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/PeriodicInput.button_pressed = bool(new_sample.periodicInput)
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/Ground.button_pressed = bool(new_sample.ground)
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/BlackBackground.button_pressed = bool(new_sample.blackBackground)
	
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/HeuristicContainer/Heuristic.select_by_name(new_sample.heuristic)
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/ModelTypeControler/ModelType.select_by_name(new_sample.modelType)
	
	# needs to get correct presets before loading correct preset name
	current_sample = new_sample
	select_correct_presets()
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/SampleContainer/SampleName.select_by_name(new_sample.name)

	check_deletable()

func check_deletable() -> void:
	var new_val : bool
	if self.current_sample.sampleName in known_samples:
		new_val = not known_samples[current_sample.sampleName].deletable
	else:
		new_val = true
	
	$SampleControlPanel/ScrollContainer/SampleCreationPanel/PersistenceContainer/DeleteSample.disabled = new_val

func _on_name_text_changed() -> void:
	self.current_sample.sampleName = $SampleControlPanel/ScrollContainer/SampleCreationPanel/Name.text
	check_deletable()

func _on_n_value_changed(value: float) -> void:
	self.current_sample.n = int(value)


func _on_width_value_changed(value: float) -> void:
	self.current_sample.width = int(value)


func _on_height_value_changed(value: float) -> void:
	self.current_sample.height = int(value)


func _on_symmetry_value_changed(value: float) -> void:
	self.current_sample.symmetry = int(value)


func _on_seed_value_changed(value: float) -> void:
	if not $SampleControlPanel/ScrollContainer/SampleCreationPanel/SeedContainer/fixed.button_pressed:
		self.current_sample.seed = int(value)


func _on_fixed_seed_toggled(toggled_on: bool) -> void:
	if toggled_on:
		self.current_sample.seed = -1
	else:
		self.current_sample.seed = $SampleControlPanel/ScrollContainer/SampleCreationPanel/SeedContainer/seed.value


func _on_limit_value_changed(value: float) -> void:
	if not $SampleControlPanel/ScrollContainer/SampleCreationPanel/LimitContainer/fixed.button_pressed:
		self.current_sample.limit = int(value)


func _on_fixed_limit_toggled(toggled_on: bool) -> void:
	if toggled_on:
		self.current_sample.limit = -1
	else:
		self.current_sample.limit = $SampleControlPanel/ScrollContainer/SampleCreationPanel/LimitContainer/Limit.value


func _on_periodic_toggled(toggled_on: bool) -> void:
	self.current_sample.periodic = toggled_on


func _on_periodic_input_toggled(toggled_on: bool) -> void:
	self.current_sample.periodicInput = toggled_on


func _on_ground_toggled(toggled_on: bool) -> void:
	self.current_sample.ground = toggled_on


func _on_black_background_toggled(toggled_on: bool) -> void:
	self.current_sample.blackBackground = toggled_on


func _on_heuristic_item_selected(index: int) -> void:
	self.current_sample.heuristic = $SampleControlPanel/ScrollContainer/SampleCreationPanel/HeuristicContainer/Heuristic.get_item_text(index)


func _on_model_type_item_selected(index: int) -> void:
	self.current_sample.modelType = $SampleControlPanel/ScrollContainer/SampleCreationPanel/ModelTypeControler/ModelType.get_item_text(index)
	select_correct_presets()


func _on_sample_name_item_selected(index: int) -> void:
	self.current_sample.name = $SampleControlPanel/ScrollContainer/SampleCreationPanel/SampleContainer/SampleName.get_item_text(index)


func _on_generate_from_sample_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		_set_image_from_bytes_array(body)

func _set_image_from_bytes_array(bytes: PackedByteArray) -> void:
	var image := Image.new()
	var error := image.load_png_from_buffer(bytes)
	if error == OK:
		_display_image(image)
	else:
		print("Failed to load image from bytes: ", error)

func _display_image(img: Image) -> void:
	var texture := ImageTexture.create_from_image(img)
	$SampleControlPanel/SampleViewPanel/Container/GeneratedTexture.texture = texture
	
	


func _on_generate_pressed() -> void:
	$GenerateFromSample.generate(current_sample)


func _on_save_sample_pressed() -> void:
	$SaveSample.save(current_sample)


func _on_save_sample_request_completed(result: int, response_code: int, _headers: PackedStringArray, _body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var sample : DTO.Sample= $SaveSample.last_saved
		var sampleName := sample.sampleName
		$LoadSamplesButton.add_option(sampleName)
		self.known_samples[sampleName] = sample


func _on_load_samples_load_signal(sample_name: String) -> void:
	load_sample(sample_name)


func _on_load_samples_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var samples := []
		
		var json := JSON.new()
		var err := json.parse(body.get_string_from_utf8())
		if err == OK:
			for elem in json.data:
				var sample := DTO.Sample.new().from_json(elem)
				samples.append(sample)
		
		$LoadSamplesButton.clear()
		$LoadSamplesButton.add_item("load samples")
		known_samples = {}
		for sample: DTO.Sample in samples:
			known_samples[sample.sampleName] = sample
			$LoadSamplesButton.add_option(sample.sampleName)
		


func _on_delete_sample_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var answer := body.get_string_from_utf8()
		if answer == "true":
			var deleted: String = $DeleteSample.last_deleted
			$LoadSamplesButton.remove_option(deleted)
			known_samples.erase(deleted)
			check_deletable()
		


func _on_delete_sample_pressed() -> void:
	$DeleteSample.delete(current_sample.sampleName)


func _on_get_presets_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var json := JSON.new()
		var err := json.parse(body.get_string_from_utf8())
		if err == OK:
			for elem in json.data:
				var preset := DTO.ImagePreset.new()
				preset = preset.from_json(elem)
				if preset.standalone:
					known_standalones.append(preset.presetName)
				else:
					known_tilesets.append(preset.presetName)
		
		select_correct_presets()
