package com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.idmap;

import com.hawhamburg.wcw569.proceduralpolygongeneration.general.datamap.FileHandler;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reads and writes id maps
 */
final class IdFileHandler extends FileHandler<List<List<List<Long>>>> {
    private static final String CELL_SEPARATOR = ",";
    private static final String ID_SEPARATOR = "|";
    private static final String ID_SEPARATOR_PATTERN = Pattern.quote(ID_SEPARATOR);

    @Override
    public List<List<List<Long>>> load(Path file) throws IOException {
        List<List<List<Long>>> map = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                List<List<Long>> row = new ArrayList<>();

                for (String cell : line.split(CELL_SEPARATOR, -1)) {
                    String[] values = cell.trim().split(ID_SEPARATOR_PATTERN);

                    List<Long> ids = new ArrayList<>(values.length);
                    for (String value : values) {
                        ids.add(Long.parseLong(value.trim()));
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
    public void save(List<List<List<Long>>> data, File file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath())) {
            for (int i = 0; i < data.size(); i++) {
                List<List<Long>> datum = data.get(i);
                for (int x = 0; x < datum.size(); x++) {
                    if (x > 0) {
                        writer.write(CELL_SEPARATOR);
                    }

                    List<Long> ids = datum.get(x);

                    for (int j = 0; j < ids.size(); j++) {
                        if (j > 0) {
                            writer.write(ID_SEPARATOR);
                        }

                        writer.write(Long.toString(ids.get(j)));
                    }
                }

                if (i < data.size() - 1) {
                    writer.newLine();
                }
            }
        }
    }
}
