package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link OverlappingModel}. Needs manual inspection after running the test.
 * To run manual Tests, set -DkeepWFCOutput=true to preserve generated images after tests.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OverlappingModelTest extends AbstractWFCManualTest{
    private static final String OUTPUT_DIRECTORY = "overlapping";
    private static final String EXTENSION = ".png";

    OverlappingModelTest() {
        super(OUTPUT_DIRECTORY, 10, TestIOUtility.getFiles(SAMPLE_PATH, EXTENSION));
    }

    @ParameterizedTest
    @MethodSource("getKnownSamples")
    void testGeneration(Sample sample) throws IOException {
        Model model = new OverlappingModel(SAMPLE_PATH, sample.getName(), sample.getN(), sample.getSize(), sample.getSize(), sample.isPeriodicInput(), sample.isPeriodic(), sample.getSymmetry(), sample.isGround(), sample.getHeuristic());
        assertTrue(model.run(sample.getSeed(), sample.getSampleLimit()));
        model.save(sample.getSampleName(), outputDirectory);

        assertImageDimensions(sample.getSampleName(), sample.getWidth(), sample.getHeight());
    }
}
