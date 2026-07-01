extends Button

func test_function() -> void:
	var a = DTO.SomeVal.new()
	print(a.to_json())

func _on_pressed() -> void:
	test_function()
