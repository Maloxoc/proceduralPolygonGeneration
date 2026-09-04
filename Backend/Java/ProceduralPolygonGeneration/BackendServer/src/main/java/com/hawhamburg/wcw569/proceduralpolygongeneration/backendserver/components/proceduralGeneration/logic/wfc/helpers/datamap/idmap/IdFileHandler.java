package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap.idmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.components.proceduralGeneration.logic.wfc.helpers.datamap.FileHandler;

import javax.imageio.ImageIO;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes bitmap images using {@link ImageIO}.
 */
final class IdFileHandler implements FileHandler<List<List<long[]>>> {
    private static final String CELL_SEPARATOR = ",";
    private static final String ID_SEPARATOR = "\\|";

    @Override
    public List<List<long[]>> load(Path file) throws IOException {
        List<List<long[]>> map = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                List<long[]> row = new ArrayList<>();

                for (String cell : line.split(CELL_SEPARATOR, -1)) {
                    String[] values = cell.trim().split(ID_SEPARATOR);

                    long[] ids = new long[values.length];

                    for (int i = 0; i < values.length; i++) {
                        ids[i] = Long.parseLong(values[i].trim());
                    }

                    row.add(ids);
                }

                map.add(row);
            }
        } catch (NumberFormatException e) {
            throw new IOException(
                    "Invalid ID in map file: " + file, e);
        }

        return map;
    }

    @Override
    public void save(List<List<long[]>> data, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (List<long[]> datum : data) {
                for (int x = 0; x < datum.size(); x++) {
                    if (x > 0) {
                        writer.write(CELL_SEPARATOR);
                    }

                    long[] ids = datum.get(x);

                    for (int i = 0; i < ids.length; i++) {
                        if (i > 0) {
                            writer.write("|");
                        }

                        writer.write(Long.toString(ids[i]));
                    }
                }

                writer.newLine();
            }
        }
    }
}
