package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.facade.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.common.datatype.AnalysisTaskDTO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;

import java.util.NoSuchElementException;

/**
 * API for tasks related to measuring the currently selected generator.
 */
public interface GeneratorMeasurementFacade {

    /**
     * Measures the specified generator a specified amount of runs. The output will be written into the specified location
     * @see AnalysisTaskDTO
     * @param analysisTaskDTO the task to analyze
     * @return an arbitrary generated {@link HalfEdgeMesh}. The method tries to select a simple, changed mesh.
     * Should no such meshes be generated, the last generated mesh will be returned. If no meshes were generated, null is returned
     * @throws NoSuchElementException if the specified generator does not exist
     */
    HalfEdgeMesh analyzeGenerator(AnalysisTaskDTO analysisTaskDTO) throws NoSuchElementException;
}
