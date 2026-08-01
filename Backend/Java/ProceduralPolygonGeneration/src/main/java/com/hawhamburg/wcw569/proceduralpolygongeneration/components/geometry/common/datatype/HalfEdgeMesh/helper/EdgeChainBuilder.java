package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.HalfEdgeMesh.dto.HalfEdgeVertexDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.Vector2D;

import java.util.List;

/**
 * Builds HalfEdge Chains by putting together edge-Vectors
 */
public class EdgeChainBuilder {
    private HalfEdgeMeshDTO mesh;
    private List<HalfEdgeVertexDTO> vertices;
    private List<HalfEdgeDTO> edges;

    private Vector2D currentPosition;
    private final Vector2D startPosition;
    private final Rounder rounder;

    public EdgeChainBuilder(Vector2D start) {
        this.rounder = Rounder.get(0);
        this.startPosition = rounder.round(start);
        reset();
    }

    /**
     * Adds the first Vertex to the mesh
     */
    private void addFirstVertex() {
        HalfEdgeVertexDTO first = new HalfEdgeVertexDTO();
        first.setX(this.currentPosition.x());
        first.setY(this.currentPosition.y());
        first.setRepresentationalEdgeIndex(edges.size());
        vertices.add(first);
    }

    /**
     * adds a new Edge from the last added Vertex in a give direction
     * @param direction the direction (and length) to go
     */
    public void addEdge(Vector2D direction){
        this.currentPosition = rounder.round(this.currentPosition.add(direction));

        // create Edges
        HalfEdgeDTO edge = new HalfEdgeDTO();
        HalfEdgeDTO opposite = new HalfEdgeDTO();

        // set their starting vertices
        edge.setStartingVertex(vertices.size() - 1);
        opposite.setStartingVertex(vertices.size());

        // set their opposite indices
        edge.setOppositeIndex(edges.size() + 1);
        opposite.setOppositeIndex(edges.size());

        // set their next indices
        edge.setNextIndex(edges.size() + 2);
        opposite.setNextIndex(edges.size() - 1);

        // create the next vertex
        HalfEdgeVertexDTO end = new HalfEdgeVertexDTO();
        end.setX(this.currentPosition.x());
        end.setY(this.currentPosition.y());
        end.setRepresentationalEdgeIndex(edges.size());
        vertices.add(end);

        edges.add(edge);
        edges.add(opposite);
    }

    /**
     * Finishes the construction of the mesh and resets the builder
     * @return the finished mesh
     */
    public HalfEdgeMeshDTO finish(){
        edges.get(1).setNextIndex(-1);
        edges.get(edges.size() - 2).setNextIndex(-1);
        HalfEdgeMeshDTO out = this.mesh;
        reset();

        return out;
    }

    /**
     * resets/ initializes the builder
     */
    private void reset(){
        this.mesh = new HalfEdgeMeshDTO();
        this.vertices = this.mesh.getVertices();
        this.edges = this.mesh.getEdges();
        this.currentPosition = this.startPosition;
        this.addFirstVertex();
    }
}
