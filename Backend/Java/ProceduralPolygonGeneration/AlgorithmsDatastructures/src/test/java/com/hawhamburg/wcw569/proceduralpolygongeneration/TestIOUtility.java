package com.hawhamburg.wcw569.proceduralpolygongeneration;

import org.junit.jupiter.api.TestInstance;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Utility class for file related tests
 */
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public final class TestIOUtility {
    private static final Path basePath = Path.of("src/test/resources/test/");
    public static final Path availablePath = basePath.resolve("availableResources");
    public static final Path wfcPath = basePath.resolve("wfcResources");
    public static final Path wfcOutput = basePath.resolve("wfcOutput");

    private final Path tempDir;
    public TestIOUtility(Path tempDir) {
        this.tempDir = tempDir;
    }

    /**
     * Creates the src/test/resources/test/generatedResources directory and clears it, should it not exist
     * @throws IOException if an error occurs during creation
     */
    public void createGeneratedDirectory() throws IOException {
        File generatedDirectory = this.tempDir.toFile();
        if (!generatedDirectory.exists()) {
            Files.createDirectories(generatedDirectory.toPath());
        }
        clearGeneratedDirectory();
    }

    /**
     * Clears the src/test/resources/test/generatedResources directory.
     * @throws IOException if an error occurs while opening the directory
     */
    public void clearGeneratedDirectory() throws IOException {
        File generatedDirectory = this.tempDir.toFile();
        clearDirectory(generatedDirectory);
    }

    /**
     * Deletes all files in the specified directory
     * @param directory the directory to delete
     * @throws IOException if an error occurs during purge
     */
    private void clearDirectory(File directory) throws IOException {
        if (!directory.exists()) return;
        if (!directory.isDirectory()) throw new IOException("Not a directory: " + directory.getAbsolutePath());

        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (file.isDirectory()) clearDirectory(file);

            if (file.getName().equals("README")) continue;

            if (!file.delete()){
                System.out.println("Could not delete file: " + file.getAbsolutePath());
            }
        }
    }

    /**
     * Gathers all files in a specified directory and its subdirectories with an extension
     * @param directory the directory to gather its files
     * @param extension the extension to look for
     * @return a list of Files in the given directory having the given extension
     */
    public static List<File> getFiles(Path directory, String extension) {
        File directoryFile = directory.toFile();
        if (!directoryFile.isDirectory()) directoryFile = directoryFile.getParentFile();

        List<File> files = new ArrayList<>();

        for (File file : Objects.requireNonNull(directoryFile.listFiles())) {
            if (file.isDirectory()) {
                files.addAll(getFiles(file.toPath(), extension));
            }
            else if (file.getName().endsWith(extension)) {
                files.add(file);
            }
        }

        return files;
    }

    /**
     * Calculates the path a file would have in the generatedResources directory
     * @param path the path to a file in the availableResources directory
     * @return the path the file would have in the generated resources path
     */
    public Path getPathInGenerated(Path path) {
        // Normalize all paths to avoid issues with separators or relative components
        Path normalizedPath = path.toAbsolutePath().normalize();
        Path normalizedAvailablePath = availablePath.toAbsolutePath().normalize();
        Path normalizedGeneratedPath = this.tempDir.toAbsolutePath().normalize();

        Path relativePath = normalizedAvailablePath.relativize(normalizedPath);
        return normalizedGeneratedPath.resolve(relativePath);
    }
}
