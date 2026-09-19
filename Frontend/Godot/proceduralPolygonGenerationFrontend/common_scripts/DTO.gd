class_name DTO

const excluded_names: Array[String] = ["RefCounted", "script", "Built-in script", "dto.gd"]

#WARNING: very unstable function, may break any minute
func from_json(json_data) -> DTO:
	var mould = self.get_script().new()
	self.empty()
	
	for elem in self.get_property_list():
		var prop_name: String = elem["name"]
		if not prop_name in excluded_names:
			var prop = mould.get(prop_name)
			if prop is DTO:
				self.set(prop_name, prop.from_json(json_data[prop_name]))
			elif prop is Array:
				var element_type = null
				if prop.size() > 0:
					element_type = prop[0]
				self.get(prop_name).append_array(_collect_json(json_data[prop_name], element_type))
			elif prop is Dictionary:
				
				# type not inferable
				var collected = _collect_json(json_data[prop_name])
				var self_prop = self.get(prop_name)
				for key in collected:
					self_prop[key] = collected[key]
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

func empty() -> DTO:
	for elem in self.get_property_list():
		var prop_name: String = elem["name"]
		if not prop_name in excluded_names:
			var prop = self.get(prop_name)
			if prop is Array:
				prop.clear()
			elif prop is Dictionary:
				prop.clear()
	
	return self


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

func _collect_json(json, p_element_type = null):
	if json is Array:
		var arr := []
		for elem in json:
			arr.append(_collect_json(elem, p_element_type))
		return arr
	elif p_element_type != null and p_element_type is DTO:
		var instance = p_element_type.get_script().new()
		instance = instance.from_json(json)
		return instance
		
	elif json is Dictionary:
		print("WARNING: MAY NOT WORK AS EXPECTED")
		var dic := {}
		for elem in json.keys():
			dic[elem] = _collect_json(json[elem])
		return dic
	else:
		return json

func copy() -> DTO:
	var instance: DTO = get_script().new()

	for elem in get_property_list():
		var prop_name: String = elem["name"]

		if prop_name in excluded_names:
			continue

		var value = get(prop_name)
		
		if value is Array:
			var target: Array = instance.get(prop_name)
			target.clear()
			
			for item in value:
				target.append(_copy_value(item))

		elif value is Dictionary:
			var target: Dictionary = instance.get(prop_name)
			target.clear()
			
			for key in value:
				target[key] = _copy_value(value[key]);
		else:
			instance.set(prop_name, value)

	return instance

func _copy_value(value):
	if value is DTO:
		return value.copy()
	
	if value is Array:
		var result := []
		
		for item in value:
			result.append(_copy_value(item))
		
		return result
	
	if value is Dictionary:
		var result := {}
		
		for key in value:
			result[key] = _copy_value(value[key])
			
		return result
	
	return value
	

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
	@warning_ignore("shadowed_global_identifier")
	var seed := -1
	var limit := -1
	
	var periodic := false
	var periodicInput := true
	var ground := false
	var blackBackground := false
	var deletable := false
	
	var modelType := "overlapping"
	var heuristic := "entropy"

class PolygonSample extends DTO:
	var sampleName := "Polygon"
	
	@warning_ignore("shadowed_global_identifier")
	var seed := -1
	var sizeChange := 1.0
	var heuristic := "entropy"
	
	var mesh := MeshDTO.new().empty()
	

class ImagePreset extends DTO:
	var presetName := ""
	var standalone := false

class MeshDTO extends DTO:
	var vertices: Array[VertexDTO] = [VertexDTO.new()]
	var edges: Array[EdgeDTO] = [EdgeDTO.new()]
	var polygons: Array[float] = [-1.0]

class VertexDTO extends DTO:
	var x := 0.0
	var y := 0.0
	var representationalEdgeIndex := -1.0

class EdgeDTO extends DTO:
	var startingVertex := -1.0;
	var oppositeIndex := -1.0;
	var nextIndex := -1.0;
	
