package com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.components.proceduralGeneration.dataaccess.entity.Sample;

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
     * generates a new Mesh
     * @param mesh the mesh to transform
     * @param sample the sample to use
     * @return a newly generated half edge mesh
     */
    HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, Sample sample);
}
