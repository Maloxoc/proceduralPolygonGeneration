package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;

/**
 * API for Geometry related tasks
 */
public interface GeometryService {
    /**
     * Sends a "test" message to the Frontend
     * @param responseID the message to respond to
     */
    void testConnection(int responseID);

    /**
     * transforms a half edge mesh by switching the x and y coordinates
     * TODO: HalfEdgeMeshDTO -> HalfEdgeMesh oder irgendwas anderes
     * @param halfEdgeMeshDTO the mesh to transform
     * @return a transformed half edge mesh as DTO
     */
    HalfEdgeMeshDTO transformHalfEdgeMesh(HalfEdgeMeshDTO halfEdgeMeshDTO);
}
