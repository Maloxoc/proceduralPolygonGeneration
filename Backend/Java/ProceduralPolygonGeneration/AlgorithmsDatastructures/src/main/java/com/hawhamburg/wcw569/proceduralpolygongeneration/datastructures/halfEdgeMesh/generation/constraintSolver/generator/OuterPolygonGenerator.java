package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.NoFeasibleSolutionException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

/**
 * Generates a single polygon
 * TODO: sometimes seems to generate infinite edges
 */
@PublicClass
@TypeHierarchy("generator")
public class OuterPolygonGenerator extends TwoStepPolygonGenerator{

    @PublicConstructor
    public OuterPolygonGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Generation generation) throws NoFeasibleSolutionException {
        return PolygonLengthSolver.solve(directions, desiredLengths, 0.1);
    }
}
