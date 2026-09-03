package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.representation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMeshTransformer;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.IdTiles.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.IdTiles.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.BitmapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.IdMapHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.model.SimpleTiledIdModel;

import java.util.*;

/**
 * TODO:
 *      WARNING, THIS IS STILL WIP AND SHOULD BE REPLACED WITH A REAL IMPLEMENTATION
 */
@TypeHierarchy("WIP")
public class WIPTransformer extends HalfEdgeMeshTransformer<Object> {
    private static HalfEdgeMesh outMesh = new HalfEdgeMesh();
    private final BitmapHelper bitmapHelper;
    private final IdMapHelper idMapHelper;

    private final NumberIdDictionary directionDictionary;

    //Use a list as storage for possible lengths per direction to account for frequency
    private final Map<Long, List<Double>> possibleLengths;
    private Map<Long, Set<Long>> neighbourhood;

    private final Random random;

    public WIPTransformer(HalfEdgeMesh mesh, BitmapHelper bitmapHelper, IdMapHelper idMapHelper) {
        super(mesh);
        this.bitmapHelper = bitmapHelper;
        this.idMapHelper = idMapHelper;
        this.possibleLengths = new HashMap<>();

        this.directionDictionary = new NumberIdDictionary(this.getGenerator());
        if (!mesh.equals(outMesh)) {
            this.encode(mesh);
        }
        this.random = new Random();
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        outMesh = new HalfEdgeMesh();
        Map<Long, Set<Long>> neighbors = new HashMap<>();

        for (HalfEdge edge : mesh.getEdges()) {
            Vector2D currentVector = edge.getVector();

            Vector2D currentDirection = currentVector.normalize();
            double currentRad = currentDirection.angleTo(new Vector2D(0, 1));

            /*while (currentRad > Math.PI) {
                currentRad -= Math.PI;
            }*/

            long currentID = this.directionDictionary.getId(currentRad);
            this.possibleLengths.putIfAbsent(currentID, new ArrayList<>());
            this.possibleLengths.get(currentID).add(currentVector.length());

            for(HalfEdge neighbor : edge.getStartVertex().getOutgoingEdges()) {
                if (neighbor == edge){
                    continue;
                }

                Vector2D neighborDirection = neighbor.getVector().normalize();
                double neighborRad = neighborDirection.angleTo(new Vector2D(0, 1));

                /*while (neighborRad > Math.PI) {
                    neighborRad -= Math.PI;
                }*/

                long neighborID = this.directionDictionary.getId(neighborRad);

                neighbors.putIfAbsent(currentID, new HashSet<>());
                neighbors.get(currentID).add(neighborID);
            }
        }

        this.startingPoint = mesh.getCenter();
        this.neighbourhood = neighbors;
    }

    @Override
    public HalfEdgeMesh decode(List<Object> representation) {
        IdTileManager manager = new IdTileManager();
        Set<IdTile> idTiles = new HashSet<>();

        for (Long id : this.neighbourhood.keySet()) {
            idTiles.add(manager.getOrCreateTile(id));
            for (Long neighborID : this.neighbourhood.get(id)) {
                manager.addNeighbourTo(id, neighborID, 3);
                manager.addNeighbourTo(neighborID, id, 1);
            }
        }

        SimpleTiledIdModel model = new SimpleTiledIdModel(12, 1, false, Heuristic.ENTROPY, idTiles, bitmapHelper, idMapHelper);

        int counter = 0;
        while (!model.run(new Random().nextInt(0, 100000), -1) && counter++ < 10000){
        }

        System.out.println(counter);

        String out = "%s-%s".formatted("sample_getSampleName()", counter);
        model.save(out);

        List<Integer> generatedIds = idMapHelper.loadIdMap("src/main/resources/wfc/out/" + out).getFirst();
        Vector2D[] directions = generatedIds.stream()
                .map(this.directionDictionary::getValue)
                .map(v -> new Vector2D(1, 0).rotate(v))
                .toArray(Vector2D[]::new);

        checkAngle(directions);

        double[] desiredLengths = new double[directions.length];
        for (int i = 0; i < directions.length; i++) {
            List<Double> selectableLengths = this.possibleLengths.get(generatedIds.get(i).longValue());
            int index = this.random.nextInt(0, selectableLengths.size());
            desiredLengths[i] = selectableLengths.get(index);
        }

        PolygonSolution solution = PolygonLengthSolver.solve(directions, desiredLengths, 0.1);

        HalfEdgeVertex[] vertices = new HalfEdgeVertex[solution.vertices().length];
        int counter2 = 0;
        for (Vector2D vertex : solution.vertices()){
            vertices[counter2++] = outMesh.addVertex(vertex);;
        }

        for (int i = 0; i < vertices.length; i++){
            outMesh.addEdge(vertices[i], vertices[(i + 1) % vertices.length]);
        }

        outMesh.translate(this.startingPoint.sub(outMesh.getCenter()));
        return outMesh;
    }

    private void checkAngle(Vector2D[] directions){
        Vector2D currentDirection = directions[0];

        double angle = 0.0;
        for (int i = 1; i <= directions.length; i++){
            Vector2D nextDirection = directions[i % directions.length];
            angle += currentDirection.angleTo(nextDirection);
            currentDirection = nextDirection;
        }

        double degrees = Math.toDegrees(angle);

        System.out.println("angle: " + angle);
        System.out.println("angle (degrees): )" + degrees);
        System.out.println("angle / 360: " + degrees / 360);
    }
}
