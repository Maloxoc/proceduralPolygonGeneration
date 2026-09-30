package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

/**
 * Generates a single polygon
 */
@PublicClass
@TypeHierarchy("generator")
public class OuterPolygonGenerator extends TwoStepPolygonGenerator{

    @PublicConstructor
    public OuterPolygonGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    GenerationResult findSolution(Vector2D[] directions, double[] desiredLengths, HalfEdgeMesh outMesh) {
        try {
            PolygonSolution solution = PolygonLengthSolver.solve(directions, desiredLengths, 0.1);
            HalfEdgeVertex[] vertices = new HalfEdgeVertex[solution.vertices().length];
            int counter = 0;
            for (Vector2D vertex : solution.vertices()) {
                vertices[counter++] = outMesh.addVertex(vertex);
            }

            for (int i = 0; i < vertices.length - 1; i++){
                outMesh.addEdge(vertices[i], vertices[i + 1]);
            }
        } catch (IllegalStateException e){
            return GenerationResult.retry();
        }
        return GenerationResult.success(outMesh);
    }
}
