class_name Polygon

var points := []
var edges := []

var is_finished := false

func add_point(point: Vector2):
	if not is_finished:
		points.append(point)
		
		if size() > 1:
			edges.append(points[-1] - points[-2])

func finish():
	if is_finished:
		return
	
	var first: Vector2 = points[0]
	var last: Vector2 = points[-1]
	if not last.is_equal_approx(first):
		edges.append(last - first)
	
	is_finished = true

func size() -> int:
	return self.points.size()

func get_angle_sum() -> float:
	if edges.size() > 1:
		var current_angle := 0.0
		var last_edge: Vector2 = edges[0]
		for edge : Vector2 in edges.slice(1):
			current_angle += edge.angle_to(last_edge)
			last_edge = edge
		
		if is_finished:
			current_angle += last_edge.angle_to(edges[0])
		
		return rad_to_deg(current_angle)
	else:
		return -1
		
