package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.SampleLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.TilesetLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.TileInformation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.Tuple;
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
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SimpleTiledModel}. Needs manual inspection after running the test
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SimpletiledModelTest {
    private static final String TILESETS = "tilesets";
    private static final String SAMPLES = "samples";
    private static final String OUTPUT_DIRECTORY = "simpletiled";
    private static final String UUID_FILE = "UUID";
    private static final String EXTENSION = ".xml";
    private static final Path TILESET_PATH = TestIOUtility.wfcPath.resolve(TILESETS);
    private static final Path SAMPLE_PATH = TestIOUtility.wfcPath.resolve(SAMPLES);
    private static final Path WFC_OUTPUT = TestIOUtility.wfcOutput.resolve(OUTPUT_DIRECTORY);

    private final TestIOUtility testIOUtility = new TestIOUtility(WFC_OUTPUT);

    private final Map<String, Tuple<List<Tile>, Map<String, Set<String>>>> tilesets = new HashMap<>();
    private final List<File> tilesetFiles;

    @BeforeAll
    void setUp() throws IOException {
        this.testIOUtility.clearGeneratedDirectory();
    }

    @AfterAll
    @Tag("manualTests")
    void tearDown() throws IOException {
        this.testIOUtility.clearGeneratedDirectory();
    }

    SimpletiledModelTest() throws IOException, SAXException {
        this.tilesetFiles = TestIOUtility.getFiles(TILESET_PATH, EXTENSION);
        for(File file : this.tilesetFiles) {
            tilesets.put(file.getName(), TilesetLoader.loadTiles(file.toPath()));
        }
    }

    Stream<Arguments> getKnownGoodSamples() throws IOException, SAXException {
        List<Sample> samples = SampleLoader.loadSamples(TestIOUtility.getFiles(SAMPLE_PATH, EXTENSION).getFirst().toPath());
        List<UUID> uuids = new ArrayList<>();

        List<Sample> generatedSamples = new ArrayList<>();
        for (Sample currentSample : samples) {
            UUID id = UUID.randomUUID();
            for (File file : this.tilesetFiles) {
                Sample newSample = new Sample();
                newSample.copyValues(currentSample);

                newSample.setName(file.getName().substring(0, file.getName().lastIndexOf('.')));
                newSample.setSampleName(newSample.getName());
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
    @MethodSource("getKnownGoodSamples")
    void testGeneration(Sample sample) throws IOException {
        Tuple<List<Tile>, Map<String, Set<String>>> tileset = tilesets.get(sample.getName() + EXTENSION);
        Set<TileInformation> tiles = tileset.getFirst().stream().map(TileInformation::new).collect(Collectors.toSet());
        SimpleTiledModel model = new SimpleTiledModel(TILESET_PATH, sample.getName(), sample.getSize(), sample.getSize(), sample.isPeriodic(), sample.isBlackBackground(), sample.getHeuristic(), tiles, tileset.getSecond());
        assertTrue(model.run(sample.getSeed(), sample.getSampleLimit()));
        model.save(sample.getSampleName(), WFC_OUTPUT);

        assertImageIsPlausible(sample, model.tileSize);
    }

    /**
     * Checks for simple properties of the generated image
     * @param sample the sample that was generated
     * @param tileSize the size of a single tile
     */
    private void assertImageIsPlausible(Sample sample, int tileSize) {
        int[][] bitmap = new int[][]{};
        try {
            bitmap = BitmapMapIO.load(WFC_OUTPUT, sample.getSampleName() + ".png");
        } catch (IOException e) {
            Assertions.fail(e.getMessage());
        }

        assertEquals(sample.getWidth() * tileSize, bitmap[0].length);
        assertEquals(sample.getHeight() * tileSize, bitmap.length);
    }
}
