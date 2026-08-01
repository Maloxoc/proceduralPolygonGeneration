package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.representation.polygonal;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.helper.hierarchicalNaming.TypeHierarchy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Represents a polygonal Mesh directly by Edges. Does not work properly
 */
// IS DEPRECATED. NOT DELETED FOR POSSIBLE CODE REFERENCES
@SuppressWarnings("ALL")
@Deprecated
@TypeHierarchy("deprecated_directEdge")
public class DirectEdgeRepresentation extends PolygonRepresentation{
    private static final Logger log = LoggerFactory.getLogger(DirectEdgeRepresentation.class);
    private final Map<Vector2D, Long> directionToId = new HashMap<>();
    private final Map<Long, Vector2D> idToDirection = new HashMap<>();
    private long nextId = 0;

    private final Vector2D startingPos;

    public DirectEdgeRepresentation(HalfEdgeMesh halfEdgeMesh) {
        super(halfEdgeMesh);
        HalfEdgeVertex first = halfEdgeMesh.getVertices().iterator().next();
        startingPos = first.getPosition();
        encode(halfEdgeMesh);
    }

    @Override
    protected void encode(HalfEdgeMesh mesh) {
        Set<HalfEdge> visited = new HashSet<>();

        for (HalfEdge edge : mesh.getEdges()){
            if (visited.contains(edge)){
                continue;
            }

            List<HalfEdge> polygon = edge.getPolygon();
            if (!polygon.isEmpty()){
                List<Long> row = new ArrayList<>();
                List<Long> opRow = new ArrayList<>();

                for (HalfEdge e : polygon){
                    addIdToRows(visited, row, opRow, e);
                }

                representation.add(row);
                representation.add(opRow);
            }
        }

        for (HalfEdge edge : mesh.getEdges()){
            if (visited.contains(edge)){
                continue;
            }

            HalfEdge next = edge.getEarliest();

            List<Long> row = new ArrayList<>();
            List<Long> opRow = new ArrayList<>();

            while (!(next == null)){
                addIdToRows(visited, row, opRow, next);

                next = next.getNext();
            }

            row.add(-1L);
            opRow.add(-1L);

            representation.add(row);
            representation.add(opRow);
        }
    }

    private void addIdToRows(Set<HalfEdge> visited, List<Long> row, List<Long> opRow, HalfEdge e) {
        visited.add(e);
        visited.add(e.getOppositeEdge());

        HalfEdgeVertex s = e.getStartVertex();
        HalfEdgeVertex t = e.getEndVertex();

        Vector2D v = t.getPosition().sub(s.getPosition());

        Vector2D v2 = s.getPosition().sub(t.getPosition());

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
    public HalfEdgeMesh decode(List<List<Long>> representation) {
        log.error("Class is deprecated. Please use another implementation instead. Returning empty Mesh instead.");
        return new HalfEdgeMesh();
    }
        /*HalfEdgeMesh mesh = new HalfEdgeMesh();

        List<HalfEdgeVertex> vertices = mesh.getVertices();
        List<HalfEdge> edges = mesh.getEdges();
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

        /*
            double x = startingPos.x();
            double y = startingPos.y();

            HalfEdgeVertex first = new HalfEdgeVertex();
            first.setX(x);
            first.setY(y);

            vertices.add(first);
            vertexSet.add(startingPos);
            forwardVertices[0] = vertices.size() - 1;

            for (int i = 0; i < edgeCount; i++) {

                Vector2D dir = idToDirection.get(forward.get(i));

                x += dir.x();
                y += dir.y();

                HalfEdgeVertex v = new HalfEdgeVertex();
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

        /*
            for (int i = 0; i <= edgeCount; i++) {
                //HalfEdgeVertexDTO src = vertices.get(forwardVertices[edgeCount - i]);
                //backwardVertices[i] = vertices.indexOf(src);
                backwardVertices[i] = forwardVertices[(i + 1) % edgeCount];
            }

            int forwardOffset = edges.size();

            /*
             * Forward half edges
             */

        /*
            for (int i = 0; i < edgeCount; i++) {

                HalfEdge e = new HalfEdge();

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

        /*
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

        /*
            for (int i = 0; i < edgeCount; i++) {

                edges.get(forwardOffset + i)
                        .setOppositeIndex(backwardOffset + i);

                edges.get(backwardOffset + i)
                        .setOppositeIndex(forwardOffset + i);
            }

            /*
             * Representative edges.
             */

        /*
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

         */
}
