package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.dataaccess.entity.Edge;

import java.util.List;

/**
 * API for edge-related tasks
 */
public interface EdgeService {
    /**
     * finds all Edges
     * @return a list of all known edges
     */
    List<Edge> getAllEdges();

    /**
     * registers a new edge, if it doesn't already exist
     * @param edge the edge to register
     * @return true, if it was successful, false otherwise
     */
    boolean registerEdge(Edge edge);

    /**
     * deletes all Edges
     */
    void deleteAllEdges();
}
