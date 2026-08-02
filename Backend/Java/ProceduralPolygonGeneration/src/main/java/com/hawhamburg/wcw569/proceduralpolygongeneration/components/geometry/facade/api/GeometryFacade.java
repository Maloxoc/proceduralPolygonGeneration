package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;

/**
 * API for exposed Geometry Tasks
 */
public interface GeometryFacade {
    /**
     * invokes a WebSocket Message to test the connection
     * TODO remove
     * @param responseID the Message to respond to
     */
    @SuppressWarnings("unused")
    void testConnection(int responseID);

    /**
     * transforms a half edge mesh by switching the x and y coordinates
     * TODO: rename
     * @param halfEdgeMeshDTO the mesh to transform
     * @return a transformed half edge mesh as DTO
     */
    @SuppressWarnings("unused")
    HalfEdgeMeshDTO testHalfEdgeMesh(HalfEdgeMeshDTO halfEdgeMeshDTO);
}
