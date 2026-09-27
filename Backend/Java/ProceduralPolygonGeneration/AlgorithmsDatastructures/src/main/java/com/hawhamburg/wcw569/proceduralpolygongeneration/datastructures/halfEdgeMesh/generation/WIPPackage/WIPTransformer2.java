package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.WIPPackage;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.Heuristic;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model.SimpleTiledIdModel;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.id.IdTileManager;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.dictionary.NumberIdDictionary;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicClass;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.PublicConstructor;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.hierarchicalNaming.TypeHierarchy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * TODO:
 *      WARNING, THIS IS STILL WIP AND SHOULD BE REPLACED WITH A REAL IMPLEMENTATION
 */
@TypeHierarchy("WIP2")
@PublicClass
public class WIPTransformer2 /*extends HalfEdgeMeshGenerator*/ {
    /*private static HalfEdgeMesh outMesh = new HalfEdgeMesh();

    private final NumberIdDictionary directionDictionary;

    //Use a list as storage for possible lengths per direction to account for frequency
    private final Map<Long, List<Double>> possibleLengths;
    private Map<Long, Set<Long>> neighbourhood;

    private final Random random;

    @PublicConstructor
    public WIPTransformer2(HalfEdgeMesh mesh) {
        super(mesh);
        this.possibleLengths = new HashMap<>();

        this.directionDictionary = new NumberIdDictionary(this.getGenerator());
        if (!mesh.equals(outMesh)) {
            this.encode(mesh);
        }
        this.random = new Random();
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        outMesh = mesh;     //difference from WIPTransformer!
        Map<Long, Set<Long>> neighbors = new HashMap<>();

        for (HalfEdge edge : mesh.getEdges()) {
            Vector2D currentVector = edge.getVector();

            Vector2D currentDirection = currentVector.normalize();
            double currentRad = currentDirection.angleTo(new Vector2D(0, 1));

            /*while (currentRad > Math.PI) {
                currentRad -= Math.PI;
            }*//*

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
                }*//*

                long neighborID = this.directionDictionary.getId(neighborRad);

                neighbors.putIfAbsent(currentID, new HashSet<>());
                neighbors.get(currentID).add(neighborID);
            }
        }

        this.setStartingPoint(mesh.getVector());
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

        SimpleTiledIdModel model = new SimpleTiledIdModel(4, 1, false, Heuristic.ENTROPY, idTiles);

        int counter = 0;

        PolygonSolution solution = null;
        Vector2D startPosition = null;
        while (counter < 10000) {
            int num = new Random().nextInt(0, 100000);
            while (!model.run(num, -1) && counter++ < 10000) {
                num = new Random().nextInt(0, 100000);
            }

            System.out.println(counter);

            String out = "%s-%s".formatted("sample_getSampleName()", num);
            Path path = Path.of("src/main/resources/wfc/out/");
            List<Integer> generatedIds;

            try {
                model.save(out, path);
                generatedIds = IdMapIO.load(path, out).getFirst();
            } catch (IOException e) {
                throw new RuntimeException("Can't save data", e);
            }

            Vector2D[] directions = generatedIds.stream()
                    .map(this.directionDictionary::getValue)
                    .map(v -> new Vector2D(1, 0).rotate(v))
                    .toArray(Vector2D[]::new);

            double[] desiredLengths = new double[directions.length];
            for (int i = 0; i < directions.length; i++) {
                List<Double> selectableLengths = this.possibleLengths.get(generatedIds.get(i).longValue());
                int index = this.random.nextInt(0, selectableLengths.size());
                desiredLengths[i] = selectableLengths.get(index);
            }

            List<HalfEdge> polygon = getRandomPolygonWIP().getPolygon();
            int opIndex = polygon.size() / 2;

            HalfEdgeVertex startVertex = polygon.getFirst().getStartVertex();
            HalfEdgeVertex endVertex = polygon.get(opIndex).getEndVertex();

            startPosition = startVertex.getVector();
            Vector2D endPosition = endVertex.getVector();

            Vector2D vector = endPosition.sub(startPosition);

            Vector2D[] polyArray = polygon.stream()
                    .map(HalfEdge::getStartVertex)
                    .map(HalfEdgeVertex::getVector)
                    .toArray(Vector2D[]::new);

            try {
                solution = PolygonLengthSolver.solve(directions, desiredLengths, polyArray, 0.1, vector);
            } catch (IllegalStateException e) {
                continue;
            }
            break;
        }


        HalfEdgeVertex[] vertices = new HalfEdgeVertex[solution.vertices().length];
        int index = 0;
        Vector2D translation = startPosition.sub(solution.vertices()[0]);
        for (Vector2D vertex : solution.vertices()) {
            vertices[index++] = outMesh.addVertex(vertex.add(translation));
        }

        System.out.println(vertices[vertices.length - 1].getVector().sub(vertices[0].getVector()));

        for (int i = 0; i < vertices.length - 1; i++) {
            outMesh.addEdge(vertices[i], vertices[(i + 1)]);
        }

        outMesh.translate(this.getStartingPoint().sub(outMesh.getVector()));
        return outMesh;
    }

    private HalfEdge getRandomPolygonWIP() {
        int maxIndex = outMesh.getPolygons().size();

        int index = random.nextInt(maxIndex);

        Iterator<HalfEdge> iterator = outMesh.getPolygons().iterator();
        while (iterator.hasNext() && index-- > 0) {
            iterator.next();
        }

        return iterator.next();
    }*/
}
