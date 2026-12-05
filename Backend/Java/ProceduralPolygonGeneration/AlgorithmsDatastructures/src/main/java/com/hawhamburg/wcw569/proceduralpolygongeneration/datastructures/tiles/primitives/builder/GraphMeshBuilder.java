package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.tiles.primitives.builder;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;

import java.util.ArrayList;
import java.util.List;

/**
 * Tries to build a concrete graph drawing from an instance of {@link GraphDrawing}
 */
public class GraphMeshBuilder {

    /**
     * @return the mesh encoded by drawing
     */
    public static HalfEdgeMesh build(GraphDrawing drawing){
        HalfEdgeMesh halfEdgeMesh = new HalfEdgeMesh();
        List<HalfEdgeVertex> vertices = new ArrayList<>();

        for (Vector2D position : drawing.positions()){
            vertices.add(halfEdgeMesh.addVertex(position));
        }

        for (Tuple<Integer, Integer> edges : drawing.edges()){
            HalfEdgeVertex a = vertices.get(edges.getFirst());
            HalfEdgeVertex b = vertices.get(edges.getSecond());
            halfEdgeMesh.addEdge(a, b);
        }

        return halfEdgeMesh;
    }
}
