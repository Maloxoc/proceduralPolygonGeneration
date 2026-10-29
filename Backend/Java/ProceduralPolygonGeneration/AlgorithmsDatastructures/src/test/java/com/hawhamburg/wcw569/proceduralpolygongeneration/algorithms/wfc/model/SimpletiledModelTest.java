package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.model;

import com.hawhamburg.wcw569.proceduralpolygongeneration.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.TilesetLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Sample;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.TileInformation;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.collections.Tuple;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SimpleTiledModel}. Needs manual inspection after running the test
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SimpletiledModelTest extends AbstractWFCManualTest {
    private static final String OUTPUT_DIRECTORY = "simpletiled";
    private static final String EXTENSION = ".xml";

    private final Map<String, Tuple<List<Tile>, Map<String, Set<String>>>> tilesets = new HashMap<>();

    SimpletiledModelTest() throws IOException, SAXException {
        super(OUTPUT_DIRECTORY, 1, TestIOUtility.getFiles(TILESET_PATH, EXTENSION));
        for(File file : this.files) {
            tilesets.put(file.getName(), TilesetLoader.loadTiles(file.toPath()));
        }
    }

    @ParameterizedTest
    @MethodSource("getKnownSamples")
    void testGeneration(Sample sample) throws IOException {
        Tuple<List<Tile>, Map<String, Set<String>>> tileset = tilesets.get(sample.getName() + EXTENSION);
        Set<TileInformation> tiles = tileset.getFirst().stream().map(TileInformation::new).collect(Collectors.toSet());
        SimpleTiledModel model = new SimpleTiledModel(TILESET_PATH, sample.getName(), sample.getSize(), sample.getSize(), sample.isPeriodic(), sample.isBlackBackground(), sample.getHeuristic(), tiles, tileset.getSecond());
        assertTrue(model.run(sample.getSeed(), sample.getSampleLimit()));
        model.save(sample.getSampleName(), this.outputDirectory);

        int expected = sample.getSize() * model.tileSize;
        assertImageDimensions(sample.getSampleName(), expected, expected);
    }
}
