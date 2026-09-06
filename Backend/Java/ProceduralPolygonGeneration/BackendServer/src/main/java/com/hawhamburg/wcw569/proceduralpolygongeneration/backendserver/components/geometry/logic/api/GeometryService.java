package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;

/**
 * API for Geometry related tasks
 */
public interface GeometryService {

    /**
     * generates a new Mesh
     * @param mesh the mesh to transform
     * @param sample the sample to use
     * @return a newly generated half edge mesh
     */
    HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample);
}
