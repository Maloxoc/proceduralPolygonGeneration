package com.hawhamburg.wcw569.proceduralpolygongeneration.algorithms.wfc.helper;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.bitmap.BitmapMapIO;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Utility for converting bitmaps from 1D to 2D representations.
 */
public class BitmapConverter {

    /**
     * converts a 1D bitmap into a 2D bitmap
     * @param bitmapData the 1D bitmap to convert
     * @param width the desired width
     * @param height the desired height
     * @return a 2D bitmap
     */
    private static int[][] to2D(int[] bitmapData, int width, int height) {
        int[][] bitmap = new int[height][width];
        int prev = 0;
        int counter = 0;
        for (int pack = width; counter < height; pack += width){
            System.arraycopy(bitmapData, prev, bitmap[counter], 0, width);
            counter++;
            prev = pack;
        }

        return bitmap;
    }

    /**
     * saves a bitmap to a specified location
     * @param bitmap the bitmap to store
     * @param path the path to the files directory
     * @param filename the name of the file
     * @throws IOException if an error occurs while saving the bitmap
     */
    private static void saveBitmap(int[][] bitmap, Path path, String filename) throws IOException {
        try {
            BitmapMapIO.save(bitmap, path, filename);
        } catch (IOException ioe){
            throw new IOException("Failed to save bitmap %s".formatted(filename), ioe);
        }
    }

    /**
     * @see #saveBitmap(int[][], Path, String)
     * @see #to2D(int[], int, int)
     */
    public static void saveBitmap(int[] bitmap, int width, int height, Path path, String filename) throws IOException {
        saveBitmap(to2D(bitmap,  width, height), path, filename);
    }
}
