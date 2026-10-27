package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.analysis.logic.api;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.dataaccess.entity.SampleEntity;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator;

import java.nio.file.Path;

/**
 * API for Measuring related tasks
 */
public interface GeneratorMeasurementService {
    /**
     * Measures the specified generator
     * @param halfEdgeMeshGenerator the generator to use
     * @param dataPath the path the data will be written to
     * @param imagePath the path the images will be written to
     * @param runs how many runs will be conducted
     * @param template the template used for generation
     * @param sample the sample-instructions to use
     * @return an arbitrary generated {@link HalfEdgeMesh}. The method tries to select a simple, changed mesh.
     * Should no such meshes be generated, the last generated mesh will be returned. If no meshes were generated, null is returned
     */
    HalfEdgeMesh analyzeGenerator(Class<? extends HalfEdgeMeshGenerator> halfEdgeMeshGenerator, Path dataPath, Path imagePath, int runs, HalfEdgeMesh template, SampleEntity sample);
}
