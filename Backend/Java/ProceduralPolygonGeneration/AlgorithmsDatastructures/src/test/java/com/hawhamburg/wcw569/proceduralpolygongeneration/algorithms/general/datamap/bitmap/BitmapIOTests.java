package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.bitmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.DatamapTestHelper;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.general.datamap.DatamapTestHelper.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link BitmapMapIO}
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BitmapIOTests {
    private static final String EXTENSION = ".png";
    private final List<File> pngFiles;

    private final Path tempDir;
    private final DatamapTestHelper datamapTestHelper;

    BitmapIOTests(@TempDir Path tempDir) {
        this.tempDir = tempDir;
        this.datamapTestHelper = new DatamapTestHelper(this.tempDir);
        this.pngFiles = this.datamapTestHelper.getFiles(availablePath, EXTENSION);
    }

    @BeforeAll
    void setUp() throws IOException {
        this.datamapTestHelper.createGeneratedDirectory();
    }

    @AfterAll
    void tearDown() throws IOException {
        this.datamapTestHelper.clearGeneratedDirectory();
    }

    private Stream<Arguments> getPNGFiles() {
        return this.pngFiles.stream().map(Arguments::of);
    }

    private static Stream<Arguments> getImageSizes() {
        return Stream.of(
                Arguments.of(100, 100),
                Arguments.of(200, 200)
        );
    }

    @ParameterizedTest
    @MethodSource("getPNGFiles")
    void testLoadAndSave(File pngFile) throws IOException {
        Path inPath = Path.of(pngFile.getParent());
        Path outPath =  this.datamapTestHelper.getPathInGenerated(inPath);

        String name = pngFile.getName();
        int[][] png = BitmapMapIO.load(inPath, name);
        BitmapMapIO.save(png, outPath, name);

        compareImages(pngFile.toPath(), outPath.resolve(name));
    }

    /**
     * Compares two images and throws an assertionError should they differ on a pixel basis
     * @param path1 the path to the first image
     * @param path2 the path to the second image
     */
    private void compareImages(Path path1, Path path2) throws IOException {
        BufferedImage first = ImageIO.read(path1.toFile());
        BufferedImage second = ImageIO.read(path2.toFile());

        assertEquals(first.getWidth(), second.getWidth());
        assertEquals(first.getHeight(), second.getHeight());

        for (int y = 0; y < first.getHeight(); y++) {
            for (int x = 0; x < first.getWidth(); x++) {
                assertEquals(first.getRGB(x, y), second.getRGB(x, y));
            }
        }
    }

    @ParameterizedTest
    @MethodSource("getImageSizes")
    void testSaveAndLoad(int width, int height) throws IOException{
        String imageName = "_temp_random_image";
        BufferedImage image = generateRandomImage(width, height);
        int[][] bitmap = getBitmap(image);

        BitmapMapIO.save(bitmap, this.tempDir, imageName);
        int[][] loadedBitmap = BitmapMapIO.load(this.tempDir, imageName);

        assertEquals(bitmap.length, loadedBitmap.length);
        assertEquals(bitmap[0].length, loadedBitmap[0].length);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                assertEquals(bitmap[y][x], loadedBitmap[y][x]);
            }
        }
    }

    /**
     * Generates an image with random pixel values
     * @param width the width of the image
     * @param height the height of the image
     * @return an Image with a random noise pattern
     */
    private static BufferedImage generateRandomImage(int width, int height) {
        Random random = new Random();

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, random.nextInt(0x000000, 0xFFFFFF + 1));
            }
        }
        return image;
    }

    /**
     * Gathers the rgb pixel data of an arbitrary BufferedImage
     * @param image the image to consider
     * @return the pixel data as 2D array
     */
    private static int[][] getBitmap(BufferedImage image){
        int[][] bitmap = new int[image.getWidth()][image.getHeight()];
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                bitmap[x][y] = image.getRGB(x, y);
            }
        }
        return bitmap;
    }
}
