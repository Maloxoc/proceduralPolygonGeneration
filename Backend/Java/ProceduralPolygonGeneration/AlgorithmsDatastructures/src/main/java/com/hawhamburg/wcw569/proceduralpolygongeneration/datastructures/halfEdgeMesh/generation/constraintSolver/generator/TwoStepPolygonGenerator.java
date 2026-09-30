package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.generator;


import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.constraintSolver.polygonSolver.PolygonLengthSolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state.GenerationResult;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.nio.file.Path;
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
public abstract class TwoStepPolygonGenerator extends HalfEdgeMeshGenerator {
    private final NumberIdDictionary directionDictionary;

    //Use a list as storage for possible lengths per direction to account for frequency
    private final Map<Long, List<Double>> possibleLengths;

    static final Vector2D REFERENCE_VECTOR = Vector2D.RIGHT;      // TODO: new Vector2D(0, 1)?

    TwoStepPolygonGenerator(HalfEdgeMesh mesh) {
        super(mesh);

        this.possibleLengths = new HashMap<>();
        this.directionDictionary = new NumberIdDictionary(this.getGenerator());
    }

    //TODO: Nachbarn werden zu großzügig ausgewählt
    @Override
    public HalfEdgeMesh generate(Sample sample, Path path){
        sample.setWidth(8);
        return super.generate(sample, path);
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
            }
        }

        return idTiles;
    }

    /**
     * Extracts the neighborhood from the initial mesh
     * @return the neighborhood
     */
    private Map<Long, Set<Long>> extractNeighbours(Generation generation) {
        Map<Long, Set<Long>> neighbours = new HashMap<>();
        HalfEdgeMesh mould = this.getMould(generation);

        for (HalfEdge edge : mould.getEdges()) {
            Vector2D currentVector = edge.getVector();

            Vector2D currentDirection = currentVector.normalize();
            double currentRad = REFERENCE_VECTOR.angleTo(currentDirection);

            long currentID = this.directionDictionary.getId(currentRad);
            this.possibleLengths.putIfAbsent(currentID, new ArrayList<>());
            this.possibleLengths.get(currentID).add(currentVector.length());

            for (HalfEdge neighbour : edge.getEndVertex().getOutgoingEdges()) {
                if (neighbour == edge.getOppositeEdge()) continue;

                Vector2D neighbourDirection = neighbour.getVector().normalize();
                double neighbourRad = REFERENCE_VECTOR.angleTo(neighbourDirection);

                long neighbourID = this.directionDictionary.getId(neighbourRad);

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
    protected GenerationResult buildMesh(List<List<Integer>> generatedOutput) {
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

        return findSolution(directions, desiredLengths, outMesh);
    }

    /**
     * Finds the solution to the given problem
     * @param directions the directions of the edges
     * @param desiredLengths the desired lengths
     * @param outMesh the mesh to add the generated edges to
     * @return the modified mesh
     */
    abstract GenerationResult findSolution(Vector2D[] directions, double[] desiredLengths, HalfEdgeMesh outMesh);

    /*
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@ GETTER @@@@@@@@@@@@@@@@@@@
    @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
     */

    NumberIdDictionary getDirectionDictionary() {
        return directionDictionary;
    }
}
