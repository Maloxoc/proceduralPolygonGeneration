package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.idmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.DatamapTestHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap.IdMapIO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.DatamapTestHelper.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link IdMapIO}.
 * @implNote does NOT test if multiple possible entries (the 3rd dimension)
 * are stored correctly, only if IdMapIO can store arrays like this.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IdMapIOTests {
    private static final String EXTENSION = ".txt";
    private final List<File> txtFiles;

    private final Path tempDir;
    private final DatamapTestHelper datamapTestHelper;

    IdMapIOTests(@TempDir Path tempDir) {
        this.tempDir = tempDir;
        this.datamapTestHelper = new DatamapTestHelper(this.tempDir);
        this.txtFiles = this.datamapTestHelper.getFiles(availablePath, EXTENSION);
    }

    @BeforeAll
    void setUp() throws IOException {
        this.datamapTestHelper.createGeneratedDirectory();
    }

    @AfterAll
    void tearDown() throws IOException {
        this.datamapTestHelper.clearGeneratedDirectory();
    }

    private Stream<Arguments> getTXTFiles() {
        return this.txtFiles.stream().map(Arguments::of);
    }

    private static Stream<Arguments> getImageSizes() {
        return Stream.of(
                Arguments.of(0, 0, 0, 0),
                Arguments.of(10, 10, 0, 0),
                Arguments.of(100, 100, -20, 20),
                Arguments.of(200, 200, -40, 40)
        );
    }

    @ParameterizedTest
    @MethodSource("getTXTFiles")
    void testLoadAndSave(File txtFile) throws IOException {
        Path inPath = Path.of(txtFile.getParent());
        Path outPath =  this.datamapTestHelper.getPathInGenerated(inPath);

        String name = txtFile.getName();
        List<List<Integer>> map = IdMapIO.load(inPath, name);
        IdMapIO.save(convertMap(map), outPath, name);

        compareFiles(txtFile.toPath(), outPath.resolve(name));
    }

    /**
     * Compares two files and throws an assertionError should they differ on a Byte basis
     * @param path1 the path to the first file
     * @param path2 the path to the second file
     */
    private void compareFiles(Path path1, Path path2) throws IOException {
        byte[] data1 = Files.readAllBytes(path1);
        byte[] data2 = Files.readAllBytes(path2);

        assertEquals(data1.length, data2.length);
        for (int i = 0; i < data1.length; i++) {
            assertEquals(data1[i], data2[i]);
        }
    }

    @ParameterizedTest
    @MethodSource("getImageSizes")
    void testSaveAndLoad(int width, int height, long minId, long maxId) throws IOException{
        String fileName = "_temp_random_ids";
        long[][][] data = generateRandomData(width, height, minId, maxId);
        IdMapIO.save(data, this.tempDir, fileName);
        long[][][] loadedData = convertMap(IdMapIO.load(this.tempDir, fileName));

        assertEquals(data.length, loadedData.length);
        if (data.length > 0) assertEquals(data[0].length, loadedData[0].length);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int l = data[y][x].length;
                assertEquals(l, loadedData[y][x].length);
                for (int z = 0; z < l; z++) {
                    assertEquals(data[y][x][z], loadedData[y][x][z]);
                }
            }
        }
    }

    /**
     * Generates a random datamap
     * @param width the width of the datamap
     * @param height the height of the datamap
     * @param minId the minimal possible ID
     * @param maxId the maximal possible ID
     * @return a random datamap
     */
    private static long[][][] generateRandomData(int width, int height, long minId, long maxId){
        Random random = new Random();
        long[][][] data = new long[width][height][1];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                data[y][x][0] = random.nextLong(minId, maxId + 1);
            }
        }
        return data;
    }

    /**
     * Converts a 2D Integer-List into a 3D long array
     * @param map the map to convert
     * @return the converted array
     */
    private static long[][][] convertMap(List<List<Integer>> map) {
        int height = map.size();
        if (height == 0) return new long[0][][];

        int width = map.getFirst().size();
        long[][][] data = new long[height][width][1];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                data[y][x][0] = map.get(y).get(x);
            }
        }

        return data;
    }
}
