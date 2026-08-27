package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.halfEdgeMesh.dto.PolygonSampleDTO;

/**
 * API for exposed Geometry Tasks
 */
public interface GeometryFacade {

    /**
     * generates a new polygon given a sample
     * @param polygonSampleDTO the sample to generate for
     * @return a newly generated mesh
     */
    @SuppressWarnings("unused")
    HalfEdgeMeshDTO generateNewMesh(PolygonSampleDTO polygonSampleDTO);
}
