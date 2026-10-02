package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;

/**
 * API for Geometry related tasks
 */
public interface GeometryService {

    /**
     * generates a new Mesh
     * @param mesh the mesh to transform
     * @param sample the sample to use
     * @param requestedDescriptor the descriptor of the generator to be sent
     * @return a newly generated half edge mesh
     */
    HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample, String requestedDescriptor);
}
