package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdge;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeVertex;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.Vector2D;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper.Rounder;


/**
 * Builds HalfEdge Chains by putting together edge-Vectors
 * TODO: Generalize as Interface/ Superclass (Interface für Builder hinzufügen, muss mit Polygondarstellung abgestimmt werden)
 */
public class EdgeChainBuilder {
    private HalfEdgeMesh mesh;
    private HalfEdgeVertex lastVertex;
    private HalfEdge lastAdded = null;
    private HalfEdge lastAddedOpposite = null;

    private Vector2D currentPosition;
    private final Vector2D startPosition;
    private final Rounder rounder;

    public EdgeChainBuilder(Vector2D start) {
        int accuracy = 0;
        this.rounder = Rounder.get(accuracy);
        this.startPosition = rounder.round(start);
        reset();
    }

    /**
     * Adds a vertex to the mesh at the current position
     * @return the added Vertex
     */
    private HalfEdgeVertex addVertex() {
        this.lastVertex = this.mesh.addVertex(this.currentPosition);
        return this.lastVertex;
    }

    /**
     * adds a new Edge from the last added Vertex in a give direction
     * @param direction the direction (and length) to go
     */
    public void addEdge(Vector2D direction){
        this.currentPosition = this.rounder.round(this.currentPosition.add(direction));
        HalfEdgeVertex start = this.lastVertex;
        HalfEdgeVertex end = addVertex();
        HalfEdge added = this.mesh.addEdge(start, end);
        HalfEdge opposite = added.getOppositeEdge();

        start.setRepresentative(added);

        if (this.lastAdded != null) {
            this.lastAdded.setNext(added);
            opposite.setNext(this.lastAddedOpposite);
        }

        this.lastAdded = added;
        this.lastAddedOpposite = opposite;
    }

    /**
     * Finishes the construction of the mesh and resets the builder
     * @return the finished mesh
     */
    public HalfEdgeMesh finish(){
        this.lastVertex.setRepresentative(this.lastAddedOpposite);
        HalfEdgeMesh out = this.mesh;
        reset();

        return out;
    }

    /**
     * resets/ initializes the builder
     */
    private void reset(){
        this.mesh = new HalfEdgeMesh();
        this.currentPosition = this.startPosition;
        this.addVertex();
    }
}
