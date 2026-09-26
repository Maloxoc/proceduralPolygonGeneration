package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;


import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonSolution;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.util.*;

//TODO: rename
// better documentation
// better typeHierarchy
// Implement MeshBuilder for this kind of generation
/**
 * Generates new polygons in 2 steps.
 * 1. Generate Edge-directions
 * 2. Solve the polygon using {@link PolygonLengthSolver}
 */
@TypeHierarchy("stepped")
@PublicClass
public class TwoStepPolygonGenerator extends HalfEdgeMeshGenerator {
    private final NumberIdDictionary directionDictionary;

    //Use a list as storage for possible lengths per direction to account for frequency
    private final Map<Long, List<Double>> possibleLengths;

    protected TwoStepPolygonGenerator(HalfEdgeMesh mesh) {
        super(mesh);

        this.possibleLengths = new HashMap<>();
        this.directionDictionary = new NumberIdDictionary(this.getGenerator());
    }

    @Override
    protected Set<IdTile> extractRepresentation() {
        Map<Long, Set<Long>> neighbourhood = this.extractNeighbours();

        IdTileManager manager = new IdTileManager();
        Set<IdTile> idTiles = new HashSet<>();

        for (Long id : neighbourhood.keySet()) {
            idTiles.add(manager.getOrCreateTile(id));
            for (Long neighborID : neighbourhood.get(id)) {
                manager.addNeighbourTo(id, neighborID, 3);
                manager.addNeighbourTo(neighborID, id, 1);
            }
        }

        return idTiles;
    }

    /**
     * Extracts the neighborhood from the initial mesh
     * @return the neighborhood
     */
    private Map<Long, Set<Long>> extractNeighbours(){
        Map<Long, Set<Long>> neighbours = new HashMap<>();
        HalfEdgeMesh mould = this.getMesh();

        Vector2D referenceVector = Vector2D.RIGHT;      // TODO: new Vector2D(0, 1)?

        for (HalfEdge edge : mould.getEdges()) {
            Vector2D currentVector = edge.getVector();

            Vector2D currentDirection = currentVector.normalize();
            double currentRad = currentDirection.angleTo(referenceVector);

            long currentID = this.directionDictionary.getId(currentRad);
            this.possibleLengths.putIfAbsent(currentID, new ArrayList<>());
            this.possibleLengths.get(currentID).add(currentVector.length());

            for (HalfEdge neighbour : edge.getStartVertex().getOutgoingEdges()) {
                if (neighbour == edge) continue;

                Vector2D neighbourDirection = neighbour.getVector().normalize();
                double neighbourRad = neighbourDirection.angleTo(referenceVector);

                long neighbourID = this.directionDictionary.getId(neighbourRad);

                neighbours.putIfAbsent(currentID, new HashSet<>());
                neighbours.get(currentID).add(neighbourID);
            }
        }

        return neighbours;
    }

    @Override
    protected HalfEdgeMesh buildMesh(List<List<Integer>> generatedOutput) {
        HalfEdgeMesh outMesh = new HalfEdgeMesh();
        if (generatedOutput.size() > 1) System.out.println("WARNING: Multiple lines are not supported");

        List<Integer> generatedLine = generatedOutput.getFirst();
        Vector2D[] directions = generatedLine.stream()
                .map(this.directionDictionary::getValue)
                .map(Vector2D.RIGHT::rotate)
                .toArray(Vector2D[]::new);

        double[] desiredLengths = new double[directions.length];
        for (int i = 0; i < directions.length; i++) {
            List<Double> selectableLengths = this.possibleLengths.get(generatedLine.get(i).longValue());
            int index = this.getRandom().nextInt(0, selectableLengths.size());
            desiredLengths[i] = selectableLengths.get(index);
        }

        PolygonSolution solution = PolygonLengthSolver.solve(directions, desiredLengths, 0.1);
        HalfEdgeVertex[] vertices = new HalfEdgeVertex[solution.vertices().length];
        int counter = 0;
        for (Vector2D vertex : solution.vertices()) {
            vertices[counter++] = outMesh.addVertex(vertex);
        }

        for (int i = 0; i < vertices.length - 1; i++){
            outMesh.addEdge(vertices[i], vertices[i + 1]);
        }
        return outMesh;
    }
}
