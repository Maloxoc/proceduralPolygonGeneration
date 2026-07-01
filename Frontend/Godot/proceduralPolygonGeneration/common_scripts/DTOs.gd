class_name DTO

const excluded_names = ["RefCounted", "script", "Built-in script", "DTOs.gd"]

func from_json(json_data) -> DTO:
	for elem in self.get_property_list():
		var prop_name: String = elem["name"]
		if not prop_name in excluded_names:
			var prop = self.get(prop_name)
			if prop is DTO:
				self.set(prop_name, prop.from_json(json_data[prop_name]))
			elif prop is Array or prop is Dictionary:
				self.set(prop_name, _collect_json(json_data[prop_name]))
			else:
				self.set(prop_name, json_data[prop_name])
				
	return self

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

func _collect_json(json):
	if json is Array:
		var arr := []
		for elem in json:
			arr.append(_collect_json(elem))
	elif json is Dictionary:
		var dic := {}
		for elem in json.keys():
			dic[elem] = _collect_json(json[elem])
	else:
		return json


#class SomeVal extends DTO:
#	var a := "someString"
#	var b := 1.2
#	var c := SomeOtherVal.new()
#	var d := [SomeOtherVal.new(), {"nested": SomeOtherVal.new()}]

#class SomeOtherVal extends DTO:
#	var val := [1, 2, ["a", 5, [3]]]

class Edge extends DTO:
	var x1 := 0.0
	var x2 := 0.0
	var y1 := 0.0
	var y2 := 0.0
	
	func with(p1: Vector2, p2: Vector2) -> Edge:
		self.x1 = p1.x
		self.x2 = p2.x
		self.y1 = p1.y
		self.y2 = p2.y
		return self

class Sample extends DTO:
	var name := "Summer"
	var sampleName := ""
	
	var n := 3
	var size := 48
	var width := size
	var height := size
	var symmetry := 8
	var seed := -1
	var limit := -1
	
	var periodic := false
	var periodicInput := true
	var ground := false
	var blackBackground := false
	
	var modelType := "overlapping"
	var heuristic := "entropy"
