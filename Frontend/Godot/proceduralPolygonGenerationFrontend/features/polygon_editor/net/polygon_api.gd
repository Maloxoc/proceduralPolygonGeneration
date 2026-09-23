class_name PolygonAPI

static func mesh_to_dto(mesh: HalfEdgeMesh) -> PolygonDTO.MeshDTO:
	var mesh_dto := PolygonDTO.MeshDTO.new().empty()

	var conversion_table: Dictionary[int, int] = {}

	var counter := 0
	for idx: int in mesh.vertices.keys():
		var vertex: HalfEdgeMesh.HalfEdgeVertex = mesh.vertices.get(idx)
		var vertex_dto := PolygonDTO.VertexDTO.new()

		conversion_table[idx] = counter

		vertex_dto.x = vertex.coordinate.x
		vertex_dto.y = vertex.coordinate.y
		vertex_dto.representationalEdgeIndex = mesh.edges.find(vertex.representational_edge)
		mesh_dto.vertices.append(vertex_dto)
		counter += 1

	for edge: HalfEdgeMesh.HalfEdge in mesh.edges:
		var edge_dto := PolygonDTO.EdgeDTO.new()
		edge_dto.startingVertex = conversion_table[edge.get_starting_point()]
		edge_dto.oppositeIndex = mesh.edges.find(edge.opposite)

		if edge.next == null:
			edge_dto.nextIndex = -1
		else:
			edge_dto.nextIndex = mesh.edges.find(edge.next)

		mesh_dto.edges.append(edge_dto)

	for polygon: HalfEdgeMesh.HalfEdge in mesh.polygon_representations:
		mesh_dto.polygons.append(mesh.edges.find(polygon))
	
	return mesh_dto

static func generate_new_mesh(mesh: HalfEdgeMesh, sample: PolygonDTO.PolygonSample, callback: Callable) -> void:
	var dto := mesh_to_dto(mesh)
	sample.mesh = dto
	APIClient.request_with(APIConfig.endpoint.GENERATE_MESH, sample, callback)
	
static func load_mesh(n: String, i: int, callback: Callable) -> void:
	var endpoint: APIConfig.endpoint
	if i >= 0:
		endpoint = APIConfig.endpoint.GET_MESH
	else:
		endpoint = APIConfig.endpoint.GET_LATEST_MESH

	APIClient.request_with(endpoint, n, callback, i)