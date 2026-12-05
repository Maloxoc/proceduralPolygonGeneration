package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;


import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.PolygonSample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.LinearHalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.exception.NoFeasibleSolutionException;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
import java.util.*;

/**
 * Generates new polygons in 2 steps.
 * 1. Generate Edge-directions
 * 2. Solve the polygon using {@link PolygonLengthSolver}
 */
@TypeHierarchy("stepped")
@PublicClass
public abstract class TwoStepPolygonGenerator extends LinearHalfEdgeMeshGenerator {

    // lines have a minimal length of 5 to avoid rounding errors (points are snapped to nearest integer value).
    // a value > sqrt(2) should suffice, but to account for floating point errors encountered while solving for the polygon, 5 will be enough
    static final double lowerBound = 5.0;
    private final NumberIdDictionary directionDictionary;
    private static final Vector2D REFERENCE_VECTOR = Vector2D.RIGHT;

    TwoStepPolygonGenerator(HalfEdgeMesh mesh) {
        super(mesh);
        this.directionDictionary = new NumberIdDictionary(this.getGenerator());
    }

    @Override
    protected Set<IdTile> extractRepresentation(Generation generation) {
        Map<Long, Set<Long>> neighbourhood = this.extractNeighbours(generation);

        IdTileManager manager = new IdTileManager();
        Set<IdTile> idTiles = new HashSet<>();

        for (Long id : neighbourhood.keySet()) {
            idTiles.add(manager.getOrCreateTile(id));
            for (Long neighborID : neighbourhood.get(id)) {
                manager.addNeighbourTo(id, neighborID, IdTileManager.Direction.LEFT);
                manager.addNeighbourTo(neighborID, id, IdTileManager.Direction.RIGHT);
                manager.addNeighbourTo(id, id, IdTileManager.Direction.UP);
                manager.addNeighbourTo(id, id, IdTileManager.Direction.DOWN);
            }
        }

        return idTiles;
    }

    /**
     * Extracts the neighborhood from the initial mesh
     * @return the neighborhood
     */
    private Map<Long, Set<Long>> extractNeighbours(Generation generation) {
        SteppedGeneration steppedGeneration = (SteppedGeneration) generation;
        Map<Long, Set<Long>> neighbours = new HashMap<>();

        HalfEdgeMesh mould = this.getMould(generation);

        for (HalfEdge edge : mould.getEdges()) {
            Vector2D currentVector = edge.getVector();

            Vector2D currentDirection = currentVector.normalize();

            long currentID = this.directionID(currentDirection);
            steppedGeneration.addPossibleLength(currentID, currentVector.length());

            for (HalfEdge neighbour : edge.getEndVertex().getOutgoingEdges()) {
                if (neighbour == edge.getOppositeEdge()) continue;

                Vector2D neighbourDirection = neighbour.getVector().normalize();

                long neighbourID = this.directionID(neighbourDirection);

                neighbours.putIfAbsent(currentID, new HashSet<>());
                neighbours.get(currentID).add(neighbourID);
            }
        }

        return neighbours;
    }

    /**
     * Selects a preset to use for a single generation.
     * @param generation the generation specific parameters
     * @return the {@link HalfEdgeMesh} used as preset for this generation
     */
    HalfEdgeMesh getMould(Generation generation) {
        return this.getMesh();
    }

    @Override
    protected GenerationResult buildMesh(List<List<Long>> generatedOutput, Generation generation) {
        SteppedGeneration steppedGeneration = (SteppedGeneration) generation;
        HalfEdgeMesh outMesh = new HalfEdgeMesh();
        if (generatedOutput.size() > 1) System.out.println("WARNING: Multiple lines are not supported");

        List<Long> generatedLine = generatedOutput.getFirst();
        Vector2D[] directions = generatedLine.stream()
                .map(this.directionDictionary::getValue)
                .map(REFERENCE_VECTOR::rotate)
                .toArray(Vector2D[]::new);

        double[] desiredLengths = new double[directions.length];
        for (int i = 0; i < directions.length; i++) {
            List<Double> selectableLengths = steppedGeneration.getPossibleLengths(generatedLine.get(i));
            int index = this.getRandom().nextInt(0, selectableLengths.size());
            desiredLengths[i] = selectableLengths.get(index);
        }

        return findSolution(directions, desiredLengths, outMesh, generation);
    }

    /**
     * Finds the solution to the given problem
     * @param directions the directions of the edges
     * @param desiredLengths the desired lengths
     * @param outMesh the mesh to add the generated edges to
     * @param generation the generation-specific data
     * @return the modified mesh
     */
    private GenerationResult findSolution(Vector2D[] directions, double[] desiredLengths, HalfEdgeMesh outMesh, Generation generation) {
        PolygonSolution solution;
        try {
            solution = solve(directions, desiredLengths, generation);
        } catch (NoFeasibleSolutionException e){
            return GenerationResult.retry();
        }

        addPolyline(outMesh, solution.vertices());
        return GenerationResult.success(outMesh);
    }

    /**
     * Adds the calculated Solution to the outgoing {@link HalfEdgeMesh}
     * @param outMesh the outgoing mesh
     * @param vertices the ordered list of vertices
     */
    void addPolyline(HalfEdgeMesh outMesh, Vector2D[] vertices) {
        int index = 0;
        HalfEdgeVertex[] halfEdgeVertices = new HalfEdgeVertex[vertices.length];
        for (Vector2D vertex : vertices) {
            halfEdgeVertices[index++] = outMesh.addVertex(vertex);
        }

        for (int i = 0; i < vertices.length - 1; i++) {
            outMesh.addEdge(halfEdgeVertices[i], halfEdgeVertices[i + 1]);
        }
    }

    /**
     * Tries to find a suitable polygon solution with the given inputs
     * @param directions the directions of the polygon edges
     * @param desiredLengths the lengths each edge should reach
     * @param generation the generation-specific data
     * @return the solution to the given problem
     * @throws NoFeasibleSolutionException if no solution can be found
     */
    abstract PolygonSolution solve(Vector2D[] directions, double[] desiredLengths, Generation generation) throws NoFeasibleSolutionException;

    /**
     * calculates the ID of a given direction
     * @param direction the absolute direction
     * @return the ID of the direction
     */
    private long directionID(Vector2D direction) {
        return this.directionDictionary.getId(REFERENCE_VECTOR.angleTo(direction));
    }

    @Override
    protected Generation createGeneration(PolygonSample sample, Path path){
        return new SteppedGeneration(sample, path);
    }

    static class SteppedGeneration extends Generation {
        //Use a list as storage for possible lengths per direction to account for frequency
        private final Map<Long, List<Double>> possibleLengths;

        SteppedGeneration(PolygonSample sample, Path path) {
            super(sample, path);
            this.possibleLengths = new HashMap<>();
        }

        void addPossibleLength(long id, double length) {
            this.possibleLengths.computeIfAbsent(id, _ -> new ArrayList<>()).add(length);
        }

        List<Double> getPossibleLengths(long id) {
            return this.possibleLengths.get(id);
        }
    }
}
