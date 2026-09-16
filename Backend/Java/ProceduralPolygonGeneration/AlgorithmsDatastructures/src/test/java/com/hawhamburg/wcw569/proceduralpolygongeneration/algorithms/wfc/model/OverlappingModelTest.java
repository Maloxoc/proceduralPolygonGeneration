package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.SampleLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.SAXException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link OverlappingModel}. Needs manual inspection after running the test
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class OverlappingModelTest {
    private static final String SAMPLES = "samples";
    private static final String OUTPUT_DIRECTORY = "overlapping";
    private static final String UUID_FILE = "UUID";
    private static final String EXTENSION = ".png";
    private static final Path SAMPLE_PATH = TestIOUtility.wfcPath.resolve(SAMPLES);
    private static final Path WFC_OUTPUT = TestIOUtility.wfcOutput.resolve(OUTPUT_DIRECTORY);

    private final TestIOUtility testIOUtility = new TestIOUtility(WFC_OUTPUT);
    private final List<File> images;

    @BeforeAll
    void setUp() throws IOException {
        this.testIOUtility.clearGeneratedDirectory();
    }

    @AfterAll
    @Tag("manualTests")     //is there a "do not run if tag is present" method?
    void tearDown() throws IOException {
        this.testIOUtility.clearGeneratedDirectory();
    }

    OverlappingModelTest() {
        this.images = TestIOUtility.getFiles(SAMPLE_PATH, EXTENSION);
    }

    Stream<Arguments> getKnownSamples() throws IOException, SAXException {
        List<Sample> samples = SampleLoader.loadSamples(TestIOUtility.getFiles(SAMPLE_PATH, ".xml").getFirst().toPath());
        List<UUID> uuids = new ArrayList<>();

        List<Sample> generatedSamples = new ArrayList<>();

        for (Sample currentSample : samples) {
            UUID id = UUID.randomUUID();

            for (File image : images) {
                Sample newSample = new Sample();
                newSample.copyValues(currentSample);

                newSample.setName(image.getName().substring(0, image.getName().lastIndexOf('.')));
                newSample.setSampleName(newSample.getName() + id);
                newSample.setSize(currentSample.getSize() * 10);
                newSample.setWidth(newSample.getSize());
                newSample.setHeight(newSample.getSize());
                generatedSamples.add(newSample);
            }

            uuids.add(id);
        }

        storeUUIDs(uuids);

        return generatedSamples.stream().map(Arguments::of);
    }

    /**
     * Stores the generated UUIDs in the output directory
     * @param uuids the UUIDs to store
     */
    private void storeUUIDs(List<UUID> uuids) {
        try (BufferedWriter writer = Files.newBufferedWriter(WFC_OUTPUT.resolve(UUID_FILE))) {
            for(UUID uuid : uuids){
                writer.write(uuid.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            Assertions.fail(e.getMessage());
        }
    }

    @ParameterizedTest
    @MethodSource("getKnownSamples")
    void testGeneration(Sample sample) throws IOException {
        Model model = new OverlappingModel(SAMPLE_PATH, sample.getName(), sample.getN(), sample.getSize(), sample.getSize(), sample.isPeriodicInput(), sample.isPeriodic(), sample.getSymmetry(), sample.isGround(), sample.getHeuristic());
        assertTrue(model.run(sample.getSeed(), sample.getSampleLimit()));
        model.save(sample.getSampleName(), WFC_OUTPUT);

        assertImageIsPlausible(sample);
    }



    /**
     * Checks for simple properties of the generated image
     * @param sample the sample that was generated
     */
    private void assertImageIsPlausible(Sample sample) {
        int[][] bitmap = new int[][]{};
        try {
            bitmap = BitmapMapIO.load(WFC_OUTPUT, sample.getSampleName() + ".png");
        } catch (IOException e) {
            Assertions.fail(e.getMessage());
        }

        assertEquals(sample.getWidth(), bitmap[0].length);
        assertEquals(sample.getHeight(), bitmap.length);
    }
}
