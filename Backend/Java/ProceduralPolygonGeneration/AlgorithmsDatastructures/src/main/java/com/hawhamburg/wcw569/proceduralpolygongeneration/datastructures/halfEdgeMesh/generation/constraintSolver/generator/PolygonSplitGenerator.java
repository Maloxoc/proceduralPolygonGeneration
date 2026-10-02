package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

//TODO: better documentation

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.NoFeasibleSolutionException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;

import static java.util.Arrays.copyOfRange;

/**
 * Generates new polygons in 2 steps.
 * 1. Generate Edge-directions
 * 2. Solve the polygon using {@link PolygonLengthSolver}
 */
@TypeHierarchy("splitter")
@PublicClass
public class PolygonSplitGenerator extends TwoStepPolygonGenerator {
    @PublicConstructor
    public PolygonSplitGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected SimpleTiledIdModel createModel(Generation generation) {
        PartGeneration partGeneration = (PartGeneration) generation;
        SimpleTiledIdModel model = super.createModel(partGeneration);

        long firstID = directionID(partGeneration.getStartVector());
        long lastID = directionID(partGeneration.getEndVector());
        model.observe(0, 0, firstID);
        model.observe(generation.getSample().getWidth() - 1, 0, lastID);
        return model;
    }

    @Override
    PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Generation generation) throws NoFeasibleSolutionException {
        PartGeneration partGeneration = (PartGeneration) generation;
        Vector2D vector = partGeneration.getVector();

        Vector2D[] polyArray = partGeneration.getPolygon().stream()
                .map(HalfEdge::getStartVertex)
                .map(HalfEdgeVertex::getVector)
                .toArray(Vector2D[]::new);

        //remove the edges last and first edge to preserve local neighborhood
        directions = copyOfRange(directions, 1, directions.length - 1);
        desiredLengths = copyOfRange(desiredLengths, 1, desiredLengths.length - 1);

        return PolygonLengthSolver.solve(directions, desiredLengths, polyArray, 0.1, vector);
    }

    @Override
    HalfEdgeMesh getMould(Generation generation) {
        return super.getMould(generation);
    }

    @Override
    void addPolyline(HalfEdgeMesh outMesh, Vector2D[] vertices, Vector2D offset){
        this.addAllEdges(outMesh);
        super.addPolyline(outMesh, vertices, offset);
    }

    @Override
    Vector2D offset(Generation generation, PolygonSolution solution) {
        PartGeneration partGeneration = (PartGeneration) generation;
        Vector2D startPoint = partGeneration.getStartPoint();
        return startPoint.sub(solution.vertices()[0]);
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

    @Override
    protected Generation createGeneration(Sample sample, Path path){
        return new PartGeneration(sample, path, this.getRandomPolygon());
    }


    private static class PartGeneration extends SteppedGeneration {
        private final List<HalfEdge> polygon;
        private final Vector2D startVector;
        private final Vector2D endVector;
        private final Vector2D vector;
        private final Vector2D startPoint;

        PartGeneration(Sample sample, Path path, HalfEdge polygon) {
            super(sample, path);
            this.polygon = polygon.getPolygon();

            int opIndex = this.polygon.size() / 2;

            HalfEdge startEdge = this.polygon.getFirst();
            HalfEdge endEdge = this.polygon.get(opIndex);
            this.startVector = startEdge.getVector();
            this.endVector = endEdge.getVector();

            this.startPoint = startEdge.getStartVertex().getVector();
            Vector2D endPoint = endEdge.getEndVertex().getVector();

            this.vector = endPoint.sub(this.startPoint);
        }

        List<HalfEdge> getPolygon() {
            return polygon;
        }

        Vector2D getStartVector() {
            return startVector;
        }

        Vector2D getEndVector() {
            return endVector;
        }

        Vector2D getStartPoint() {
            return startPoint;
        }

        Vector2D getVector() {
            return vector;
        }
    }
}
