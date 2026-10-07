package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.geometry.common.datatype.helper;

import java.io.*;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utility class exposing functionality to compress directories into ZIP-files
 */
public class Compressor {


    /**
     * Compresses the contents of a directory into a ZIP-file.
     *
     * @param dirToZip   the directory to compress
     * @param outputDir  the directory to store the created file in
     * @param namePrefix the prefix the file should have
     */
    public static void compress(Path dirToZip, Path outputDir, String namePrefix) throws IOException {
        String fileName = namePrefix + getTimeString() + ".zip";

        Path outputFile = outputDir.resolve(fileName);
        try (FileOutputStream fos = new FileOutputStream(outputFile.toFile()); ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipDirectory(dirToZip.toFile(), null, zos);
        }
    }
    /**
     * Recursively adds directories and files to the ZIP-output-stream
     * @param directoryToZip the file instance to zip
     * @param fileName the name of the current file
     * @param zos the ZIP-output-stream
     * @throws IOException if an error occurs while writing
     */
    private static void zipDirectory(File directoryToZip, String fileName, ZipOutputStream zos) throws IOException {
        if (!directoryToZip.isDirectory()) return;
        for (File f : Objects.requireNonNull(directoryToZip.listFiles())) {
            String currentName = fileName == null ? f.getName() : fileName + "/" + f.getName();
            if (f.isDirectory()) {
                zipDirectory(f, currentName, zos);
            }
            else zipFile(f, currentName, zos);
        }
    }

    /**
     * Adds a file (not a directory) to the specified ZIP-output-stream
     * @param file the file to add
     * @param currentName the files name
     * @param zos the ZIP-output-stream
     */
    private static void zipFile(File file, String currentName, ZipOutputStream zos) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            ZipEntry entry = new ZipEntry(currentName);
            zos.putNextEntry(entry);
            byte[] data = new byte[4096];
            int len;
            while ((len = fis.read(data)) >= 0) {
                zos.write(data, 0, len);
            }
        }
    }


    /**
     * Converts <code>LocalDateTime.now()</code> into a String that can be used in files
     * @return the converted datetime-string
     */
    private static String getTimeString() {
        LocalDateTime now = LocalDateTime.now();
        return now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss.SSS"));
    }
}