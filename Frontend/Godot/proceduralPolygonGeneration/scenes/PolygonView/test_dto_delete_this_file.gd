extends HTTPRequest

signal new_mesh_received(mesh: DTO.MeshDTO)

var url := "http://localhost:8080/geometry/mesh"
var custom_header = ["Content-Type: application/json"]

# Called when the node enters the scene tree for the first time.
func _ready() -> void:
	pass # Replace with function body.


# Called every frame. 'delta' is the elapsed time since the previous frame.
func _process(_delta: float) -> void:
	pass

func test_mesh_dto_delete_this_function(mesh: HalfEdgeMesh):
	var mesh_dto = DTO.MeshDTO.new().empty()
	
	var conversion_table: Dictionary[int, int] = {}
	
	var counter := 0
	for idx: int in mesh.vertices.keys():
		var vertex: HalfEdgeMesh.HalfEdgeVertex = mesh.vertices.get(idx)
		var vertex_dto := DTO.VertexDTO.new()
		
		conversion_table[idx] = counter
		
		vertex_dto.x = vertex.coordinate.x
		vertex_dto.y = vertex.coordinate.y
		vertex_dto.representationalEdgeIndex = mesh.edges.find(vertex.representational_edge)
		mesh_dto.vertices.append(vertex_dto)
		counter += 1
	
	for edge: HalfEdgeMesh.HalfEdge in mesh.edges:
		var edge_dto := DTO.EdgeDTO.new()
		edge_dto.startingVertex = conversion_table[edge.get_starting_point()]
		edge_dto.oppositeIndex = mesh.edges.find(edge.opposite)
		
		if edge.next == null:
			edge_dto.nextIndex = -1
		else:
			edge_dto.nextIndex = mesh.edges.find(edge.next)
		
		mesh_dto.edges.append(edge_dto)
		
	for polygon: HalfEdgeMesh.HalfEdge in mesh.polygon_representations:
		mesh_dto.polygons.append(mesh.edges.find(polygon))
	
	var json_mesh := mesh_dto.to_json()
	request(url, custom_header, HTTPClient.Method.METHOD_POST, json_mesh)
	


func _on_request_completed(result: int, response_code: int, _headers: PackedStringArray, body: PackedByteArray) -> void:
	if result == OK and response_code == 200:
		var json := JSON.new()
		var err := json.parse(body.get_string_from_utf8())
		if err == OK:
			var mesh = DTO.MeshDTO.new().from_json(json.data)
		
			new_mesh_received.emit(mesh)
