package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.algorithms.wfc.helper.dataloader;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.TestIOUtility;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.Symmetry;
import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper.dataloader.TilesetLoader;
import com.hawhamburg.wcw569.proceduralpolygongeneration.datastore.Tile;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.helper.Tuple;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TilesetLoaderTest {
    private static final String DIRECTORY = "tilesets";
    private static final String EXTENSION = ".xml";
    private final List<File> xmlFiles;

    TilesetLoaderTest(){
        this.xmlFiles = TestIOUtility.getFiles(TestIOUtility.availablePath.resolve(DIRECTORY), EXTENSION);
    }

    @Test
    void loadTiles_loadsTilesAndNeighbors() throws IOException, SAXException {
        Tuple<List<Tile>, Map<String, Set<String>>> result = TilesetLoader.loadTiles(xmlFiles.getFirst().toPath());

        List<Tile> tiles = result.getFirst();
        Map<String, Set<String>> neighbors = result.getSecond();

        assertEquals(3, tiles.size());

        assertEquals(Set.of("B", "C"), neighbors.get("A"));
        assertEquals(Set.of("C"), neighbors.get("B"));
        assertFalse(neighbors.containsKey("C"));
    }

    @Test
    void loadTiles_readsExplicitTileAttributes() throws IOException, SAXException {
        File file = xmlFiles.get(1);
        Tuple<List<Tile>, Map<String, Set<String>>> result = TilesetLoader.loadTiles(file.toPath());

        Tile tile = result.getFirst().getFirst();

        assertAll(
                () -> assertEquals("Grass", tile.getTileName()),
                () -> assertEquals(Symmetry.F, tile.getSymmetry()),
                () -> assertEquals(3.5, tile.getWeight()),
                () -> assertEquals(file.getName(), tile.getParentName() + EXTENSION)
        );
    }

    @Test
    void loadTiles_appliesDocumentedTileDefaults() throws IOException, SAXException {
        File file = xmlFiles.get(2);
        Tuple<List<Tile>, Map<String, Set<String>>> result = TilesetLoader.loadTiles(file.toPath());

        Tile tile = result.getFirst().getFirst();

        assertAll(
                () -> assertEquals("name", tile.getTileName()),
                () -> assertEquals(Symmetry.NONE, tile.getSymmetry()),
                () -> assertEquals(1.0, tile.getWeight()),
                () -> assertEquals(file.getName(), tile.getParentName() + EXTENSION)
        );
    }

    @Test
    void loadTiles_setsUniqueFieldForEveryTile() throws IOException, SAXException {
        List<Tile> tiles = TilesetLoader.loadTiles(xmlFiles.get(3).toPath()).getFirst();

        assertEquals(2, tiles.size());
        assertTrue(tiles.get(0).isUniqueField());
        assertTrue(tiles.get(1).isUniqueField());
    }

    @Test
    void loadTiles_defaultsUniqueFieldToFalse() throws IOException, SAXException {
        Tile tile = TilesetLoader.loadTiles(xmlFiles.get(4).toPath()).getFirst().getFirst();
        assertFalse(tile.isUniqueField());
    }

    @Test
    void loadTiles_mergesNeighborsFromMultipleSections() throws IOException, SAXException {

        Map<String, Set<String>> neighbors =
                TilesetLoader.loadTiles(xmlFiles.get(5).toPath()).getSecond();

        assertEquals(Set.of("B", "C"), neighbors.get("A"));
        assertEquals(Set.of("C"), neighbors.get("B"));
    }

    @Test
    void loadTiles_doesNotDuplicateNeighbors() throws IOException, SAXException {

        Map<String, Set<String>> neighbors = TilesetLoader.loadTiles(xmlFiles.get(6).toPath()).getSecond();

        assertEquals(Set.of("B"), neighbors.get("A"));
    }

    @Test
    void loadTiles_returnsEmptyCollectionsForEmptyTileset() throws IOException, SAXException {
        Tuple<List<Tile>, Map<String, Set<String>>> result = TilesetLoader.loadTiles(xmlFiles.get(7).toPath());

        assertNotNull(result.getFirst());
        assertNotNull(result.getSecond());
        assertTrue(result.getFirst().isEmpty());
        assertTrue(result.getSecond().isEmpty());
    }

    @Test
    void loadTiles_throwsForMissingFile() {
        Path missing = Path.of("missing.xml");
        assertThrows(
                IOException.class,
                () -> TilesetLoader.loadTiles(missing)
        );
    }

    @Test
    void loadTiles_throwsForMalformedXml() {
        assertThrows(
                SAXException.class,
                () -> TilesetLoader.loadTiles(xmlFiles.get(8).toPath())
        );
    }
}