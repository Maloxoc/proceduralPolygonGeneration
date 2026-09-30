package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;

//TODO: better documentation

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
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
    @PublicConstructor
    public PolygonSplitGenerator(HalfEdgeMesh mesh) {
        super(mesh);
    }

    @Override
    protected SimpleTiledIdModel createModel(Generation generation) {
        PartGeneration partGeneration = (PartGeneration) generation;
        SimpleTiledIdModel model = super.createModel(partGeneration);

        List<HalfEdge> polygon = partGeneration.getPolygon().getPolygon();

        int opIndex = polygon.size() / 2;

        Vector2D startDirection = polygon.getFirst().getVector();
        Vector2D endDirection = polygon.get(opIndex).getVector();

        long firstID = getDirectionDictionary().getId(REFERENCE_VECTOR.angleTo(startDirection));
        long lastID = getDirectionDictionary().getId(REFERENCE_VECTOR.angleTo(endDirection));
        model.observe(0, 0, firstID);
        model.observe(generation.getSample().getWidth() - 1, 0, lastID);
        return model;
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

    @Override
    HalfEdgeMesh getMould(Generation generation) {
        return super.getMould(generation);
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


    protected static class PartGeneration extends Generation {
        private final HalfEdge polygon;

        PartGeneration(Sample sample, Path path, HalfEdge polygon) {
            super(sample, path);
            this.polygon = polygon;
        }

        HalfEdge getPolygon() {
            return polygon;
        }
    }
}
