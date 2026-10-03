package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.HalfEdgeMeshDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.PolygonSampleDTO;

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

    /**
     * Registers a generator whose output should be returned in the future by calling {@link #generateNewMesh(PolygonSampleDTO)}
     * @param generatorDescriptor the descriptor of the generator to use in the future
     */
    @SuppressWarnings("unused")
    void setRequestedGenerator(String generatorDescriptor);

}
