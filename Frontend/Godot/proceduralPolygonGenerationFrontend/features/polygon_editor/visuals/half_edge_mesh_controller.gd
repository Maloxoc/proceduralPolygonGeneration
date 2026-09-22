## Visual controller for half-edge meshes
extends Node2D

class_name HalfEdgeMeshController

signal new_edge_created(p1: Vector2, p2: Vector2)

const point_scene := preload("res://features/polygon_editor/visuals/helper/ball.tscn")
const simple_line_scene := preload("res://features/polygon_editor/visuals/helper/simple_line.tscn")
@export var first_color := Color.WHITE
@export var second_color := Color.BLACK

var mesh := HalfEdgeMesh.new()
var children: Array[Node] = []

func _ready() -> void:
	self.mesh.new_vertex_created.connect(self._handle_new_vertex_created)
	self.mesh.new_edge_created.connect(self._handle_new_edge_created)

# BUG: when using edges, a polygon is sometimes not recognized correctly. Maybe temporarily recalculate every single point if an edge is added?
func add_edge(p1: Vector2, p2: Vector2) -> void:
	self.mesh.add_edge(p1, p2)

func reset() -> void:
	self.mesh.reset()
	
	for child in children:
		remove_child(child)
	
	children.clear()

func load_from_dto(dto: DTO.MeshDTO) -> void:
	self.reset()
	var vertices := _gather_vertex_positions(dto)
	self.mesh.load_from_vertices(vertices)
	
	for vertex_pair in vertices:
		var v := Vector2(vertex_pair.x, vertex_pair.y)
		var v_op := Vector2(vertex_pair.z, vertex_pair.w)
		_add_lines(v, v_op)
	
	


func _gather_vertex_positions(dto: DTO.MeshDTO) -> Array[Vector4]:
	var out: Array[Vector4] = []
	
	for edge: DTO.EdgeDTO in dto.edges:
		var idx := edge.startingVertex
		var idx_op := dto.edges[edge.oppositeIndex].startingVertex

		var start := dto.vertices[idx]
		var end := dto.vertices[idx_op]
		
		out.append(Vector4(start.x, start.y, end.x, end.y))
	
	return out

func fill_visible_polygon() -> void:
	var local_mouse_position := get_local_mouse_position()
	var polygon: Array[Vector2] = self.mesh.get_best_polygon(local_mouse_position)
	$Polygon2D.polygon = polygon

func clear_visible_polygon() -> void:
	$Polygon2D.polygon = []

func _to_string() -> String:
	return str(self.mesh)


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

func _handle_new_edge_created(p1: Vector2, p2: Vector2) -> void:
	_add_lines(p1, p2)
	self.new_edge_created.emit(p1, p2)

func _handle_new_vertex_created(v: Vector2) -> void:
	var ball := point_scene.instantiate()
	ball.position = v - (ball.size / 2) * ball.scale
	ball.fixed = true
	ball.index = self.get_vertex_count()
	self.add_child(ball)
	ball.visible = true

	ball.selection_changed.connect(self.mesh._handle_selection_changed)

	children.append(ball)


func mouse_is_at_legal_position() -> bool:
	return self.mesh.mouse_at_legal_position

func get_selected_coordinates() -> Vector2:
	var selected_idx := self.mesh.selected_vertex
	if selected_idx == -1:
		return Vector2.INF

	return self.mesh.vertices[selected_idx].coordinate

func get_coordinates() -> Array[Vector2]:
	return self.mesh.vertex_set.keys()

func get_vertex_count() -> int:
	return self.mesh.vertex_count

func get_mesh() -> HalfEdgeMesh:
	return self.mesh
