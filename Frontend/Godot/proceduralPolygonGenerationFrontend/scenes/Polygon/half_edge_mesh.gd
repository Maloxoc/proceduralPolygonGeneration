## represents a custom Half Edge Mesh datastructure. 
## Vertices are indexed because they should only exist 
## once and Godot does not allow custom Hash-functions 
## like e.g. Java. Similar reason for storing edges separately
extends Node2D

class_name HalfEdgeMesh

signal new_edge_created(p1: Vector2, p2: Vector2)

const point_scene := preload("res://scenes/Polygon/Helper/ball.tscn")
const simple_line_scene := preload("res://scenes/Polygon/Helper/simple_line.tscn")
@export var first_color := Color.WHITE
@export var second_color := Color.BLACK

var polygon_representations: Array[HalfEdge] = []		# Facets
var vertices: Dictionary[int, HalfEdgeVertex] = {}		# All Vertices
var edges: Array[HalfEdge] = []							# All Half Edges

var vertex_set: Dictionary[Vector2, int]
var edge_set: Dictionary[Vector2i, HalfEdge]		# Vector2i stores starting and ending points of edges

var poly_count := 0
var vertex_count := 0
var edge_count := 0

var mouse_at_legal_position := false
var selected_vertex := -1

var children: Array[Node] = []

# BUG: when using edges, a polygon is sometimes not recognized correctly. Maybe temporarily recalculate every single point if an edge is added?
func add_edge(p1: Vector2, p2: Vector2) -> void:
	p1 = p1.round()
	p2 = p2.round()
	if _update_edges(p1, p2):
		new_edge_created.emit(p1, p2)

func _update_edges(p1: Vector2, p2: Vector2) -> bool:
	var new_edges := _insert_edges(p1, p2)
	if new_edges.size() != 2:
		return false
	print("==================")
	print(p2-p1)
	print((p2-p1).normalized())
	print("==================")
	
	var new_edge := new_edges[0]
	var new_edge_op := new_edges[1]
	
	_update_next_pointers(new_edge, new_edge_op)
	return true

func _insert_edges(p1: Vector2, p2: Vector2) -> Array[HalfEdge]:
	if p1 == p2:
		return []
		
	var idx1 := _add_vertex(p1)
	var idx2 := _add_vertex(p2)
	var possible_edge := Vector2i(idx1, idx2)
	var possible_edge_op := Vector2i(idx2, idx1)
	
	# Check if the edge or its opposite already exists
	if possible_edge in edge_set or possible_edge_op in edge_set:
		return []
	
	# Create new half-edges
	var new_edge := HalfEdge.new().with(idx1)
	var new_edge_op := HalfEdge.new().with(idx2)
	
	new_edge.opposite = new_edge_op
	new_edge_op.opposite = new_edge
	
	edges.append(new_edge)
	edges.append(new_edge_op)
	
	vertices[idx1].add_new_edge(new_edge)
	vertices[idx2].add_new_edge(new_edge_op)
	
	edge_set[possible_edge] = new_edge
	edge_set[possible_edge_op] = new_edge_op
	edge_count += 2
	_add_lines(p1, p2)
	
	return [new_edge, new_edge_op]

func _add_vertex(v: Vector2) -> int:
	v = v.round()
	var idx: int = vertex_set.get(v, -1)
	if idx != -1:
		return idx
	
	var new_vertex := HalfEdgeVertex.new().with(self, v)
	
	vertex_set[v] = vertex_count
	vertices[vertex_count] = new_vertex
	
	var ball := point_scene.instantiate()
	ball.position = v - (ball.size / 2) * ball.scale
	ball.fixed = true
	ball.index = vertex_count
	self.add_child(ball)
	ball.visible = true
	
	ball.selection_changed.connect(_handle_selection_changed)
	
	children.append(ball)
	
	vertex_count += 1
	return vertex_count - 1

func _add_lines(p1: Vector2, p2: Vector2) -> void:
	var line1 := simple_line_scene.instantiate()
	var line2 := simple_line_scene.instantiate()
	
	line1.default_color = first_color
	line2.default_color = second_color
	
	var l1 := p2 - p1
	var perpendicular := Vector2(-l1.y, l1.x)
	
	perpendicular /= perpendicular.length()
	perpendicular *= 2
	
	line1.width = 1
	line2.width = 1
	
	line1.add_point(p1 + perpendicular)
	line1.add_point(p2 + perpendicular)
	
	line2.add_point(p2 - perpendicular)
	line2.add_point(p1 - perpendicular)
	
	add_child(line1)
	add_child(line2)
	
	children.append_array([line1, line2])

#TODO: remove pointer, if new edge invalidates polygon
func _update_next_pointers(edge: HalfEdge, edge_op: HalfEdge) -> void:
	var start_vertex := vertices[edge.start]
	var end_vertex := vertices[edge_op.start]
	
	start_vertex.update_pointers()
	end_vertex.update_pointers()
	
	_update_polygonal_status(edge)
	_update_polygonal_status(edge_op)

func _update_polygonal_status(edge: HalfEdge) -> void:
	var loop_info := _check_loop_closure(edge)
	
	# No loop, no further action required
	if not loop_info[0]:
		return
		
	if not loop_info[1]:
		if not (_is_counter_clockwise(edge) and is_correct_polygon(edge)):
			return
			
		edge.represents_polygon = poly_count
		polygon_representations.append(edge)
		poly_count += 1
		print("new loop detected. Current count: ", poly_count)
	
	elif not is_correct_polygon(edge):
		_demote_polygon(edge)

## checks if a loop has been closed ([0]) and if it is already marked as a polygon ([1]).
## outputs:
## [false, false]	= The Edge does not form a loop and none of the edges is therefore not representing a polygon
## [false, true]	= Illegal State, can not be reached
## [true, false]	= A Loop is closed an not representing a polygon
func _check_loop_closure(edge: HalfEdge) -> Array[bool]:
	var current_edge := edge.next
	var visited_edges: Dictionary[HalfEdge, bool]= {}
	
	while current_edge != edge:
		if current_edge == null or current_edge in visited_edges:
			return [false, false]
		
		if current_edge.represents_polygon != -1:
			return [true, true]
		
		visited_edges[current_edge] = true
		current_edge = current_edge.next
	
	return [true, false]

func _handle_selection_changed(idx: int, new_val: bool):
	self.mouse_at_legal_position = new_val
	if new_val:
		selected_vertex = idx
	else:
		selected_vertex = -1
	
func _is_counter_clockwise(edge: HalfEdge) -> bool:
	var face := edge.get_polygon()
	var n := face.size()
	if n < 3:
		return false  # Not a valid polygon
	
	# shoelace-formula for signed are (pos = CCW, neg = CW)
	# A = 1/2 sum_(i=1)^n(x_i * y_(i+1) - x_(i+1) * y_i)
	
	var sum := 0.0
	for i in range(n):
		var p1 := vertices[face[i]].coordinate
		var p2 := vertices[face[(i + 1) % n]].coordinate
		sum += p1.x * p2.y - p2.x * p1.y

	# usually, if sum > 0, polygon is CCW. 1/2 not needed as only signage is important.
	# However since y-axis is inverted, uses negative y values to mimic correct y behaviour
	return sum > 0

static func point_in_polygon(polygon: Array[Vector2], point: Vector2) -> bool:
	var x := point.x
	var y := point.y
	
	var inside := false
	var n := polygon.size()
	var j := n - 1
	
	for i in range(n):
		var p_i := polygon[i]
		var p_j := polygon[j]
		
		var x_i: float = p_i.x
		var y_i: float = p_i.y
		var x_j: float = p_j.x
		var y_j: float = p_j.y
		# Check if the point's y-coord is between the edge's y-coords
		# AND if the ray extending to the right intersects the edge
		if ((y_i > y) != (y_j > y)) and (x < ((x_j - x_i) * (y - y_i) / (y_j - y_i) + x_i)):
			inside = not inside
		
		j = i
	
	if inside:
		pass
	
	return inside
	
# TODO: I currently don't know, why this is working, but apparently it is.
# You should not expect much when trying to change this code
func get_best_polygon(v: Vector2) -> Array[Vector2]:
	for e in polygon_representations:
		var polygon_idxs := e.get_polygon()
		var polygon: Array[Vector2] = []
		for idx in polygon_idxs:
			polygon.append(vertices[idx].coordinate)
		
		if point_in_polygon(polygon, v) and _is_counter_clockwise(e):
			return polygon
	
	return []

func is_correct_polygon(polygonal_repr: HalfEdge) -> bool:
	var next := polygonal_repr
	
	var angle_sum := 0.0
	while true:
		if next == null:
			return false
			
		var current_angle := get_angle_to_next(next)
		angle_sum += current_angle
		next = next.next
		if next == polygonal_repr:
			break
	
	# A Polygon has a sum of exterior angles of 360° (= 2PI = TAU).
	# Since float, use a threshold
	return abs(angle_sum - TAU) < 0.001

func get_angle_to_next(edge: HalfEdge) -> float:
	var next := edge.next
	
	if next == null:
		return INF
	
	var p1 := vertices[edge.get_starting_point()].coordinate
	var p2 := vertices[next.get_starting_point()].coordinate
	var p3 := vertices[next.get_ending_point()].coordinate
	
	var v1 := p2 - p1
	var v2 := p3 - p2
	
	return v1.angle_to(v2)

func _demote_polygon(edge: HalfEdge) -> void:
	var next := edge.next
	
	while next != edge:
		var poly_index := next.represents_polygon
		if poly_index != -1:
			_remove_polygon(poly_index)
			return
		
		next = next.next
	
	print("Error occured while trying to demote a polygon")

func _remove_polygon(index: int) -> void:
	for i in range(poly_count - index):
		polygon_representations[i + index].represents_polygon -= 1
	
	polygon_representations[index].represents_polygon = -1
	polygon_representations.remove_at(index)
	poly_count -= 1
	print("removed polygon at index ", index)
	print("Current count: ", poly_count)

func reset() -> void:
	self.polygon_representations.clear()
	self.poly_count = 0
	
	self.edges.clear()
	self.edge_count = 0
	self.edge_set.clear()
	
	self.vertices.clear()
	self.vertex_count = 0
	self.vertex_set.clear()
	
	for child in children:
		remove_child(child)
	
	children.clear()

func load_from_dto(dto: DTO.MeshDTO) -> void:
	reset()
	for edge: DTO.EdgeDTO in dto.edges:
		var idx := edge.startingVertex
		var idx_op := dto.edges[edge.oppositeIndex].startingVertex
		
		var start := dto.vertices[idx]
		var end := dto.vertices[idx_op]
		
		var v := Vector2(start.x, start.y)
		var v_op := Vector2(end.x, end.y)
		
		self._update_edges(v, v_op)

## Deprecated Version of load from DTO. Loads a half edge mesh from an DTO.
## is more efficient but can sometimes lead to incorrect states
func load_from_dto_deprecated(dto: DTO.MeshDTO) -> void:
	reset()
	
	
	for vertex: DTO.VertexDTO in dto.vertices:
		var coord := Vector2(vertex.x, vertex.y)
		self._add_vertex(coord)
	
	var edges_to_entities: Dictionary[int, HalfEdge] = {}
	var counter := 0
	for edge: DTO.EdgeDTO in dto.edges:
		var opposite := dto.edges[edge.oppositeIndex]
		var v1 := dto.vertices[edge.startingVertex]
		var v2 := dto.vertices[opposite.startingVertex]
		
		var p1 := Vector2(v1.x, v1.y)
		var p2 := Vector2(v2.x, v2.y)
		
		var added_edges := self._insert_edges(p1, p2)
		if added_edges.size() == 2:
			edges_to_entities[counter] = added_edges[0]
			edges_to_entities[counter + 1] = added_edges[1]
		elif added_edges.size() == 1:
			printerr("An unexpected state was reached during unpacking of MeshDTO")
		else:
			var idx0 := self.vertex_set[p1]
			var idx1 := self.vertex_set[p2]
			var v := Vector2i(idx0, idx1)
			var v_op := Vector2i(idx1, idx0)
			edges_to_entities[counter] = self.edge_set[v]
			edges_to_entities[counter + 1] = self.edge_set[v_op]
			
		counter += 2
			
	
	#BUG: When generating a new chain, edges can directly go backward, effectively creating dangling edges. This is probably wanted, should be analysed though.
	counter = 0
	for vertex: DTO.VertexDTO in dto.vertices:
		var coord := Vector2(vertex.x, vertex.y)
		var idx := self._add_vertex(coord)
		var rep_edge_idx := int(vertex.representationalEdgeIndex)
		var v := self.vertices[idx]
		if v.representational_edge == null:
			v.representational_edge = self.edges[rep_edge_idx]
	
	counter = 0
	for edge: DTO.EdgeDTO in dto.edges:
		edges_to_entities[counter].next = edges_to_entities.get(int(edge.nextIndex))
		counter += 1
	
	for poly: int in dto.polygons:
		var edge_dto: DTO.EdgeDTO = dto.edges[poly]
		var opposite := dto.edges[edge_dto.oppositeIndex]
		
		var v1 := edge_dto.startingVertex
		var v2 := opposite.startingVertex
		
		@warning_ignore("narrowing_conversion")
		var edge: HalfEdge = edge_set[Vector2i(v1, v2)]
		
		if not self.is_correct_polygon(edge):
			edge = edge.opposite
		
		edge.represents_polygon = poly_count
		self.polygon_representations.append(edge)
		self.poly_count += 1

func fill_visible_polygon() -> void:
	var mouse_pos := get_local_mouse_position()
	$Polygon2D.polygon = get_best_polygon(mouse_pos)

func clear_visible_polygon() -> void:
	$Polygon2D.polygon = []

func _to_string() -> String:
	var out := ""
	
	out += "Half Edge Mesh:\n"
	out += "\tVertices:\n"
	for i: int in range(self.vertex_count):
		var vertex := self.vertices[i]
		out += "\t\t{0}: {1}\n".format([i, vertex])
	
	out += "\tEdges: \n"
	for i: int in range(self.edge_count):
		var edge := self.edges[i]
		out += "\t\t{0}: {1}\n".format([i, edge])
	
	out += "\tPolygons: \n"
	for i: int in range(self.poly_count):
		var repr := self.polygon_representations[i]
		out += "\t\t{0}: {1}\n".format([i, repr])
	
	return out



class HalfEdgeVertex:
	var parent: HalfEdgeMesh = null
	var coordinate := Vector2.ZERO
	
	# Mesh is created dynamically and Half Edges need to be updated frequently
	var outgoing_edges: Array[HalfEdge] = []
	var angles: Dictionary[float, int] = {}
	var representational_edge: HalfEdge = null
	
	func with(mesh: HalfEdgeMesh, pos: Vector2) -> HalfEdgeVertex:
		self.parent = mesh
		self.coordinate = pos
		return self
	
	func add_new_edge(e: HalfEdge) -> void:
		var angle := _calc_abs_angle(e)
		angles[angle] = outgoing_edges.size()
		outgoing_edges.append(e)
		if representational_edge == null:
			representational_edge = e
	
	func update_pointers() -> void:
		var outgoing_angles: Array[float] = self.angles.keys()
		outgoing_angles.sort()
		
		var last_angle := outgoing_angles[-1]
		for angle in outgoing_angles:
			var current_incoming_edge := outgoing_edges[angles[angle]].opposite
			var last_outgoing_edge := outgoing_edges[angles[last_angle]]
			if current_incoming_edge.opposite == last_outgoing_edge:
				continue
			
			current_incoming_edge.next = last_outgoing_edge
			last_angle = angle
	
	func _calc_abs_angle(e: HalfEdge) -> float:
		var s_p := e.get_starting_point()
		var e_p := e.get_ending_point()
		var from := parent.vertices[s_p].coordinate
		var to := parent.vertices[e_p].coordinate
		
		return _normalize_angle((to - from).angle())
	
	func _normalize_angle(angle: float) -> float:
		while angle < 0:
			angle += TAU
		while angle >= TAU:
			angle -= TAU
		return angle
	
	func _to_string() -> String:
		return "Position: {0}; represented by {1}".format([self.coordinate, self.representational_edge])



class HalfEdge:
	var opposite: HalfEdge = null
	var next: HalfEdge = null
	var start: int = 0
	
	# the index of the polygon this HalfEdge marks. -1 If no polygon is marked by this edge
	var represents_polygon := -1
	
	func with(starting_point: int) -> HalfEdge:
		self.start = starting_point
		return self
	
	func get_polygon() -> PackedInt32Array:
		var polygon: PackedInt32Array = []
		var current_edge := self
		
		while true:
			if current_edge == null:
				return []
			polygon.append(current_edge.start)
			current_edge = current_edge.next
			if current_edge == self:
				break
		
		return polygon
	
	func get_pred() -> HalfEdge:
		return self.opposite.next.opposite
	
	func get_ending_point() -> int:
		return opposite.start
	
	func get_starting_point() -> int:
		return start
	
	func _to_string() -> String:
		var next_string: String
		if self.next == null:
			next_string = "N/A"
		else:
			next_string = "{0}-{1}".format([next.get_starting_point(), next.get_ending_point()])
		# Usually, {0}-{1}; op: {1}-{0} should suffice, for debug reasons, it is explicitly retrieved though
		return "From/to: {0}-{1}; op: {2}-{3}; next: {4}".format([self.get_starting_point(), self.get_ending_point(), opposite.get_starting_point(), opposite.get_ending_point(), next_string])
