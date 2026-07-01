class_name DTO

const excluded_names = ["RefCounted", "script", "Built-in script", "DTOs.gd"]

func to_json() -> String:
	return JSON.stringify(self.to_dict())

func to_dict() -> Dictionary:
	var out := {}
	for elem in self.get_property_list():
		var prop_name: String = elem["name"]
		if not prop_name in excluded_names:
			var prop = self.get(prop_name)
			if prop is DTO:
				out[prop_name] = prop.to_dict()
			elif prop is Array or prop is Dictionary:
				out[prop_name] = _collect(prop)
			else:
				out[prop_name] = self.get(prop_name)
	return out

func _collect(prop):
	if prop is Array:
		var arr := []
		for elem in prop:
			arr.append(_collect(elem))
		return arr
	elif prop is Dictionary:
		var dic := {}
		for elem in prop.keys():
			dic[elem] = _collect(prop[elem])
		return dic
	elif prop is DTO:
		return prop.to_dict()
	else:
		return prop

class SomeVal extends DTO:
	var a := "someString"
	var b := 1.2
	var c := SomeOtherVal.new()
	var d := [SomeOtherVal.new(), {"nested": SomeOtherVal.new()}]

class SomeOtherVal extends DTO:
	var val := [1, 2, ["a", 5, [3]]]
	
