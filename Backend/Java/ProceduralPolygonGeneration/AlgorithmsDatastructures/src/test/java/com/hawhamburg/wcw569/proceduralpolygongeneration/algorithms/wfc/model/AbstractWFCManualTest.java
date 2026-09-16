package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.SampleLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.provider.Arguments;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class AbstractWFCManualTest {
    private static final String SAMPLES = "samples";
    private static final String TILESETS = "tilesets";
    static final Path TILESET_PATH = TestIOUtility.wfcPath.resolve(TILESETS);
    static final Path SAMPLE_PATH = TestIOUtility.wfcPath.resolve(SAMPLES);

    final Path outputDirectory;

    private final TestIOUtility testIOUtility;
    private final int sizeFactor;
    final List<File> files;

    AbstractWFCManualTest(String outputName, int sizeFactor, List<File> files) {
        this.outputDirectory = TestIOUtility.wfcOutput.resolve(outputName);
        this.testIOUtility = new TestIOUtility(outputDirectory);
        this.sizeFactor = sizeFactor;
        this.files = files;
    }

    @BeforeAll
    void setUp() throws IOException {
        testIOUtility.clearGeneratedDirectory();
    }

    @AfterAll
    void tearDown() throws IOException {
        if (!keepGeneratedOutput()) {
            testIOUtility.clearGeneratedDirectory();
        }
    }

    /**
     * checks if the keepWFCOutput variable has been set
     */
    private boolean keepGeneratedOutput() {
        return Boolean.getBoolean("keepWFCOutput");
    }

    /**
     * Checks for simple property-violations of the generated image
     * @param filename name of the generated image
     * @param expectedWidth the expected width of the image
     * @param expectedHeight the expected height of the image
     */
    void assertImageDimensions(String filename, int expectedWidth, int expectedHeight) {
        if (!filename.endsWith(".png")) filename += ".png";
        Path imagePath = outputDirectory.resolve(filename);

        assertTrue(Files.exists(imagePath), "Expected output image does not exist: " + imagePath);

        int[][] bitmap;

        try {
            bitmap = BitmapMapIO.load(outputDirectory, filename);
        } catch (IOException e) {
            fail("Could not load generated image: " + imagePath, e);
            return;
        }

        assertEquals(expectedHeight, bitmap.length);
        assertTrue(bitmap.length > 0, "Generated image has no rows");

        assertEquals(expectedWidth, bitmap[0].length);

        for (int[] row : bitmap) {
            assertEquals(expectedWidth, row.length, "Generated image has inconsistent row widths");
        }
    }

    Stream<Arguments> getKnownSamples() throws IOException, SAXException {
        List<Sample> samples = SampleLoader.loadSamples(TestIOUtility.getFiles(SAMPLE_PATH, ".xml").getFirst().toPath());
        List<Sample> generatedSamples = new ArrayList<>();

        int counter = 0;
        for (Sample currentSample : samples) {
            int id = counter++;

            for (File file : this.files) {
                Sample newSample = new Sample();
                newSample.copyValues(currentSample);

                newSample.setName(file.getName().substring(0, file.getName().lastIndexOf('.')));
                newSample.setSampleName(newSample.getName() + "-" + id);
                newSample.setSize(currentSample.getSize() * sizeFactor);
                newSample.setWidth(newSample.getSize());
                newSample.setHeight(newSample.getSize());
                generatedSamples.add(newSample);
            }
        }

        return generatedSamples.stream().map(Arguments::of);
    }
}