extends DTO
class_name PolygonDTO

class PolygonSample extends DTO:
	var sampleName := "Polygon"

	@warning_ignore("shadowed_global_identifier")
	var seed := -1
	var sampleLimit := -1
	var i := 1
	var j := 1
	var closurePriority := 1.0
	var sizeChange := 1.0
	var heuristic := "entropy"

	var mesh := MeshDTO.new().empty()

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
