package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import lombok.Getter;
import lombok.Setter;

/**
 * Data used to conduct experiments on {@link com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator}s
 */
@Getter
@Setter
public class AnalysisTaskDTO {

    /**
     * The specified generators descriptor
     */
    private String generatorDescriptor;

    /**
     * The path to where the gathered data will be written
     */
    private String path;

    /**
     * How many runs will be conducted
     */
    private int runs;

    /**
     * The template mesh to use
     */
    private HalfEdgeMesh mesh;

    /**
     * The sample to use
     */
    private SampleEntity sample;
}
