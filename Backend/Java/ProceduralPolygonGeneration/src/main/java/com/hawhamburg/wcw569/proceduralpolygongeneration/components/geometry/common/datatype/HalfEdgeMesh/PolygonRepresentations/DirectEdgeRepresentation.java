package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.PolygonRepresentations;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.*;

/**
 * Represents a polygonal Mesh directly by Edges. Does not work properly
 */

@SuppressWarnings("CommentedOutCode")
@Deprecated
public class DirectEdgeRepresentation extends PolygonRepresentation{
    private final Map<Vector2D, Long> directionToId = new HashMap<>();
    private final Map<Long, Vector2D> idToDirection = new HashMap<>();
    private long nextId = 0;

    private final Vector2D startingPos;

    public DirectEdgeRepresentation(HalfEdgeMeshDTO halfEdgeMeshDTO) {
        super(halfEdgeMeshDTO);
        HalfEdgeVertexDTO first = halfEdgeMeshDTO.getVertices().getFirst();
        startingPos = new Vector2D(first.getX(), first.getY());
        encode(halfEdgeMeshDTO);
    }

    @Override
    protected void encode(HalfEdgeMeshDTO mesh) {
        Set<HalfEdgeDTO> visited = new HashSet<>();

        for (HalfEdgeDTO edge : mesh.getEdges()){
            if (visited.contains(edge)){
                continue;
            }

            List<HalfEdgeDTO> polygon = this.meshHelper.getPolygon(edge);
            if (!polygon.isEmpty()){
                List<Long> row = new ArrayList<>();
                List<Long> opRow = new ArrayList<>();

                for (HalfEdgeDTO e : polygon){
                    addIdToRows(visited, row, opRow, e);
                }

                representation.add(row);
                representation.add(opRow);
            }
        }

        for (HalfEdgeDTO edge : mesh.getEdges()){
            if (visited.contains(edge)){
                continue;
            }

            HalfEdgeDTO next = this.meshHelper.getEarliest(edge);

            List<Long> row = new ArrayList<>();
            List<Long> opRow = new ArrayList<>();

            while (!(next == null)){
                addIdToRows(visited, row, opRow, next);

                next = this.meshHelper.getNext(next);
            }

            row.add(-1L);
            opRow.add(-1L);

            representation.add(row);
            representation.add(opRow);
        }
    }

    private void addIdToRows(Set<HalfEdgeDTO> visited, List<Long> row, List<Long> opRow, HalfEdgeDTO e) {
        visited.add(e);
        visited.add(this.meshHelper.getOpposite(e));

        HalfEdgeVertexDTO s = this.meshHelper.getStart(e);
        HalfEdgeVertexDTO t = this.meshHelper.getEnd(e);

        Vector2D v = new Vector2D(
                t.getX() - s.getX(),
                t.getY() - s.getY()
        );

        Vector2D v2 = new Vector2D(
                s.getX() - t.getX(),
                s.getY() - t.getY()
        );

        long id = directionToId.computeIfAbsent(v, k -> {
            idToDirection.put(nextId, k);
            return nextId++;
        });

        long opID = directionToId.computeIfAbsent(v2, k -> {
            idToDirection.put(nextId, k);
            return nextId++;
        });

        row.add(id);
        opRow.add(opID);
    }

    //Only works with single polygons
    @Override
    public HalfEdgeMeshDTO decode(List<List<Long>> representation) {
        HalfEdgeMeshDTO mesh = new HalfEdgeMeshDTO();

        List<HalfEdgeVertexDTO> vertices = mesh.getVertices();
        List<HalfEdgeDTO> edges = mesh.getEdges();
        List<Integer> polygons = mesh.getPolygons();

        Set<Vector2D> vertexSet = new HashSet<>();

        for (int r = 0; r < representation.size(); r += 2) {

            List<Long> forward = representation.get(r);

            boolean chain = !forward.isEmpty() && forward.getLast() == -1L;

            int edgeCount = chain ? forward.size() - 1 : forward.size();

            int[] forwardVertices = new int[edgeCount + 1];
            int[] backwardVertices = new int[edgeCount + 1];

            /*
             * Build the forward geometry.
             */

            double x = startingPos.x();
            double y = startingPos.y();

            HalfEdgeVertexDTO first = new HalfEdgeVertexDTO();
            first.setX(x);
            first.setY(y);

            vertices.add(first);
            vertexSet.add(startingPos);
            forwardVertices[0] = vertices.size() - 1;

            for (int i = 0; i < edgeCount; i++) {

                Vector2D dir = idToDirection.get(forward.get(i));

                x += dir.x();
                y += dir.y();

                HalfEdgeVertexDTO v = new HalfEdgeVertexDTO();
                v.setX(x);
                v.setY(y);

                Vector2D vertexVec = new Vector2D(x, y);
                if (vertexSet.add(vertexVec)) {
                    vertices.add(v);

                    forwardVertices[i + 1] = vertices.size() - 1;
                }
                else {
                    forwardVertices[i + 1] = vertices.indexOf(v);
                }
            }

            /*
             * Build opposite vertices.
             */

            for (int i = 0; i <= edgeCount; i++) {
                //HalfEdgeVertexDTO src = vertices.get(forwardVertices[edgeCount - i]);
                //backwardVertices[i] = vertices.indexOf(src);
                backwardVertices[i] = forwardVertices[(i + 1) % edgeCount];
            }

            int forwardOffset = edges.size();

            /*
             * Forward half edges
             */

            for (int i = 0; i < edgeCount; i++) {

                HalfEdgeDTO e = new HalfEdgeDTO();

                e.setStartingVertex(forwardVertices[i]);

                if (chain) {
                    e.setNextIndex(i == edgeCount - 1
                            ? -1
                            : forwardOffset + i + 1);
                } else {
                    e.setNextIndex(forwardOffset + (i + 1) % edgeCount);
                }

                edges.add(e);
            }

            int backwardOffset = edges.size();

            /*
             * Backward half edges
             */

            for (int i = 0; i < edgeCount; i++) {

                HalfEdgeDTO e = new HalfEdgeDTO();

                e.setStartingVertex(backwardVertices[i]);

                if (chain) {
                    e.setNextIndex(i == edgeCount - 1
                            ? -1
                            : backwardOffset + i + 1);
                } else {
                    // Muss i = 0 --> 5, i = 1 --> 3, i = 2 --> 4 sein
                    e.setNextIndex(backwardOffset + edgeCount - (i + 1) % edgeCount);
                }

                edges.add(e);
            }

            /*
             * Pair opposites.
             */

            for (int i = 0; i < edgeCount; i++) {

                edges.get(forwardOffset + i)
                        .setOppositeIndex(backwardOffset + i);

                edges.get(backwardOffset + i)
                        .setOppositeIndex(forwardOffset + i);
            }

            /*
             * Representative edges.
             */

            for (int i = 0; i < edgeCount; i++) {

                vertices.get(forwardVertices[i])
                        .setRepresentationalEdgeIndex(forwardOffset + i);
            }

            if (!chain) {
                polygons.add(forwardOffset);
            }
        }

        return mesh;
    }

    /*
    @Override
    public HalfEdgeMeshDTO transformToMesh(List<List<Long>> representation) {
        Vector2D currentPos = startingPos;
        HalfEdgeMeshDTO mesh = new HalfEdgeMeshDTO();
        Map<Vector2D, HalfEdgeVertexDTO> vertices = new HashMap<>();
        Map<Vector2D, Long> vertexToId = new HashMap<>();
        AtomicLong vertexId = new AtomicLong(0);
//
//        HalfEdgeVertexDTO currentVertex = new HalfEdgeVertexDTO();
//        currentVertex.setX(currentPos.x());
//        currentVertex.setY(currentPos.y());
//        currentVertex.setRepresentationalEdgeIndex(0);
//        vertices.put(currentPos, currentVertex);
//        vertexToId.put(currentPos, vertexId.getAndIncrement());
//
//        mesh.getVertices().add(currentVertex);


        for (int y = 0; y < representation.size(); y += 2){
            List<Long> row1 = representation.get(y);
            List<Long> row2 = representation.get(y + 1).reversed();

            for (int x = 0; x <= row1.size(); x++){
                long id = row1.get(x % row1.size());
                if (id == -1) break;

                Vector2D v = this.idToDirection.get(id);
                Vector2D finalCurrentPos = currentPos;

                vertices.computeIfAbsent(currentPos, k -> {
                    HalfEdgeVertexDTO vertex = new HalfEdgeVertexDTO();
                    vertex.setX(finalCurrentPos.x());
                    vertex.setY(finalCurrentPos.y());

                    vertexToId.put(k, vertexId.getAndIncrement());

                    mesh.getVertices().add(vertex);

                    return vertex;
                });

                Vector2D finalCurrentPos2 = currentPos.add(v);
                vertices.computeIfAbsent(currentPos.add(v), k -> {
                    HalfEdgeVertexDTO vertex = new HalfEdgeVertexDTO();
                    vertex.setX(finalCurrentPos2.x());
                    vertex.setY(finalCurrentPos2.y());

                    vertexToId.put(k, vertexId.getAndIncrement());

                    mesh.getVertices().add(vertex);

                    return vertex;
                });

                HalfEdgeDTO halfEdge = new HalfEdgeDTO();
                HalfEdgeDTO op = new HalfEdgeDTO();
                halfEdge.setStartingVertex(Math.toIntExact(vertexToId.get(currentPos)));

                halfEdge.setOppositeIndex(mesh.getEdges().size() + 1);
                op.setOppositeIndex(mesh.getEdges().size());

                currentPos = currentPos.add(v);
                op.setStartingVertex(Math.toIntExact(vertexToId.get(currentPos)));

                long nextId = row1.get(x % (row1.size() + 1));
                if (nextId != -1) {
                    halfEdge.setNextIndex(halfEdge.getOppositeIndex() + 1);
                }

                long nextOpId = row2.get(row1.size() - x);
                if (nextOpId != -1) {
                    op.setNextIndex();
                }

                mesh.getEdges().add(halfEdge);
                mesh.getEdges().add(op);
            }
        }
        return mesh;
    }*/
}
