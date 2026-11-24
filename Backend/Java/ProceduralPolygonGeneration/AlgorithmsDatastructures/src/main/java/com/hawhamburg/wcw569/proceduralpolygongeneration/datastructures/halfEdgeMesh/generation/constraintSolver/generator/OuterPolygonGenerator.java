package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.GlobalConstraintIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.NoFeasibleSolutionException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.Set;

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
    protected SimpleTiledIdModel createModel(Generation generation) {
        Set<IdTile> representation = this.extractRepresentation(generation);
        PolygonSample sample = generation.getSample();

        return new GlobalConstraintIdModel(sample.getWidth(), sample.isPeriodic(), sample.getHeuristic(), representation, this.directionDictionary);
    }

    @Override
    PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Generation generation) throws NoFeasibleSolutionException {
        return PolygonLengthSolver.solve(directions, desiredLengths, lowerBound);
    }
}
