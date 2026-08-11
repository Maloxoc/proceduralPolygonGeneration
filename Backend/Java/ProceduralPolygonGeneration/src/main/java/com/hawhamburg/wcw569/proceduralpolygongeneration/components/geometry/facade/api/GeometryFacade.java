package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto.PolygonSampleDTO;

/**
 * API for exposed Geometry Tasks
 */
public interface GeometryFacade {
    /**
     * invokes a WebSocket Message to test the connection
     * TODO: remove testConnection
     * @param responseID the Message to respond to
     */
    @SuppressWarnings("unused")
    void testConnection(int responseID);

    /**
     * generates a new polygon given a sample
     * @param polygonSampleDTO the sample to generate for
     * @return a newly generated mesh
     */
    @SuppressWarnings("unused")
    HalfEdgeMeshDTO generateNewMesh(PolygonSampleDTO polygonSampleDTO);
}
