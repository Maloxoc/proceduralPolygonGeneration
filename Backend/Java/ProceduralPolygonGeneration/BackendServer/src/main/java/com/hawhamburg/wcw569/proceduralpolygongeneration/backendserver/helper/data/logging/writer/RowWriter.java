package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.writer;

import java.io.Closeable;
import java.io.IOException;
import java.util.List;

/**
 * Output format of a {@link com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.DataLogger}.
 * New Formats need to be implemented via this interface.
 */
public interface RowWriter extends Closeable {

    /**
     * Called at most once, before the first row. May be skipped, e.g. when appending to an existing file
     * @param headers the headers to write
     * @throws IOException if an error occur while writing to the file
     */
    void writeHeader(List<String> headers) throws IOException;

    /**
     * Appends the given values to a file
     * @param values the values to append
     * @throws IOException if an error occurs while writing to the file
     */
    void writeRow(List<String> values) throws IOException;

    /**
     * Flushes all buffered changes to the disk
     * @throws IOException if an error occurs while writing buffered changes
     */
    void flush() throws IOException;
}
