package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

//TODO: better documentation

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;

import java.util.List;
import java.util.Set;

/**
 * Generates new polygons in 2 steps.
 * 1. Generate Edge-directions
 * 2. Solve the polygon using {@link PolygonLengthSolver}
 */
public class PolygonSplitterGenerator extends HalfEdgeMeshGenerator {
    protected PolygonSplitterGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected Set<IdTile> extractRepresentation() {
        return Set.of();
    }

    @Override
    protected HalfEdgeMesh buildMesh(List<List<Integer>> generatedOutput) {
        return null;
    }
}
