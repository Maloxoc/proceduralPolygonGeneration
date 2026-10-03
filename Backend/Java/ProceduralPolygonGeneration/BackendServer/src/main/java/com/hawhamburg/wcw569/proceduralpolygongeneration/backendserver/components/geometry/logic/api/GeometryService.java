package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.PolygonSampleDTO;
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
     * @return a newly generated half edge mesh
     */
    HalfEdgeMesh generateNewMesh(HalfEdgeMesh mesh, SampleEntity sample);

    /**
     * Registers a generator whose output should be returned by calling {@link #generateNewMesh(HalfEdgeMesh, SampleEntity)}
     * @param generatorDescriptor the descriptor of the generator to use in the future
     */
    void setRequestedGenerator(String generatorDescriptor);
}
