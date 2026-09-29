package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

//TODO: better documentation
//TODO: Splitter leaves outer polygon

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.Iterator;
import java.util.List;

/**
 * Generates new polygons in 2 steps.
 * 1. Generate Edge-directions
 * 2. Solve the polygon using {@link PolygonLengthSolver}
 */
@TypeHierarchy("splitter")
@PublicClass
public class PolygonSplitGenerator extends TwoStepPolygonGenerator {
    public PolygonSplitGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    GenerationResult findSolution(Vector2D[] directions, double[] desiredLengths, HalfEdgeMesh outMesh) {
        addAllEdges(outMesh);
        List<HalfEdge> polygon = getRandomPolygon().getPolygon();
        int opIndex = polygon.size() / 2;

        HalfEdgeVertex startVertex = polygon.getFirst().getStartVertex();
        HalfEdgeVertex endVertex = polygon.get(opIndex).getEndVertex();

        Vector2D startVector = startVertex.getVector();
        Vector2D endVector = endVertex.getVector();

        Vector2D vector = endVector.sub(startVector);

        Vector2D[] polyArray = polygon.stream()
                .map(HalfEdge::getStartVertex)
                .map(HalfEdgeVertex::getVector)
                .toArray(Vector2D[]::new);

        try {
            PolygonSolution solution = PolygonLengthSolver.solve(directions, desiredLengths, polyArray, 0.1, vector);
            HalfEdgeVertex[] vertices = new HalfEdgeVertex[solution.vertices().length];
            int index = 0;
            Vector2D translation = startVector.sub(solution.vertices()[0]);
            for (Vector2D vertex : solution.vertices()) {
                vertices[index++] = outMesh.addVertex(vertex.add(translation));
            }

            for (int i = 0; i < vertices.length - 1; i++) {
                outMesh.addEdge(vertices[i], vertices[i + 1]);
            }
        } catch (IllegalStateException e){
            return GenerationResult.retry();
        }

        return GenerationResult.success(outMesh);
    }

    /**
     * Adds all edges from the initial mesh to the specified mesh
     * @param outMesh the mesh to alter
     */
    private void addAllEdges(HalfEdgeMesh outMesh) {
        HalfEdgeMesh mesh = this.getMesh();

        for (HalfEdge edge : mesh.getEdges()) {
            HalfEdgeVertex startVertex = outMesh.addVertex(edge.getStartVertex().getVector());
            HalfEdgeVertex endVertex = outMesh.addVertex(edge.getEndVertex().getVector());

            outMesh.addEdge(startVertex, endVertex);
        }
    }

    /**
     * Selects a random polygon to split
     * @return the selected polygon as a representative edge
     */
    private HalfEdge getRandomPolygon() {
        int maxIndex = this.getMesh().getPolygons().size();

        int index = this.getRandom().nextInt(maxIndex);

        Iterator<HalfEdge> iterator = this.getMesh().getPolygons().iterator();
        while (iterator.hasNext() && index-- > 0) {
            iterator.next();
        }

        return iterator.next();
    }
}
