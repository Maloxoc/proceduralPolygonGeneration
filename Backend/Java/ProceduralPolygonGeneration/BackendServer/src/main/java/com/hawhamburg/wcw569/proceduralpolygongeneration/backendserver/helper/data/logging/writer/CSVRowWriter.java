package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.writer;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Writes rows as CSV. Cells containing the separator, a quote or a line break are quoted, quotes inside are doubled.
 */
public class CSVRowWriter implements RowWriter {
    public static final char DEFAULT_SEPARATOR = ';';

    private final Writer out;
    private final char separator;
    private final boolean emitHeader;

    /**
     * @param out           destination, closed by {@link #close()}
     * @param separator     cell separator
     * @param emitHeader    whether {@link #writeHeader(List)} actually writes
     */
    private CSVRowWriter(Writer out, char separator, boolean emitHeader) {
        if (separator == '"' || separator == '\n' || separator == '\r') throw new IllegalArgumentException("Illegal CSV separator: " + separator);

        this.out = out;
        this.separator = separator;
        this.emitHeader = emitHeader;
    }

    /**
     * Opens {@code path} for appending, creating missing parent directories.
     * The header is only written, if the file does not exist yet or is empty.
     * Repeated runs don't litter the data with header lines.
     * It is not checked if the existing headers match.
     * @param path the path to the file
     * @param separator the separator to use to mark the end of an entry
     * @return the RowWriter which has opened the file
     * @throws IOException if an error occurs while opening the file
     */
    public static CSVRowWriter open(Path path, char separator) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);

        boolean fresh = Files.notExists(path) || Files.size(path) == 0;
        Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        return new CSVRowWriter(writer, separator, fresh);
    }

    @Override
    public void writeHeader(List<String> headers) throws IOException {
        if (emitHeader) writeLine(headers);
    }

    @Override
    public void writeRow(List<String> values) throws IOException {
        writeLine(values);
    }

    @Override
    public void flush() throws IOException {
        this.out.flush();
    }

    @Override
    public void close() throws IOException {
        this.out.close();
    }

    /**
     * Appends a single line to the opened file
     * @param values the values to write
     * @throws IOException if an error occurs while writing to the file
     */
    private void writeLine(List<String> values) throws IOException {
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) out.write(separator);
            out.write(escape(values.get(i)));
        }
        this.out.write(System.lineSeparator());
    }

    /**
     * Escapes a single value
     * @param value the value to escape
     * @return the value or the escaped value, if it needs escaping
     */
    private String escape(String value) {
        boolean needsQuotes = value.indexOf(this.separator) >= 0 ||
                value.indexOf('"') >= 0 ||
                value.indexOf('\n') >= 0 ||
                value.indexOf('\r') >= 0;
        if (needsQuotes) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        else return value;
    }
}
