package com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging;

import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogField;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.annotations.LogMethod;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.column.Column;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.column.ColumnResolver;
import com.hawhamburg.wcw569.proceduralpolygongeneration.backendserver.helper.data.logging.writer.RowWriter;
import com.hawhamburg.wcw569.proceduralpolygongeneration.general.marker.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class used to log arbitrary data annotated with {@link LogField} or
 * {@link LogMethod} into different data formats. Logs are not thread-safe.
 * @param <T> The class to log. Must contain at least one {@link LogField} or {@link LogMethod} member in its hierarchy.
 */
public abstract class DataLogger<T> implements AutoCloseable{
    private final List<Column> columns;
    private final RowWriter writer;

    /**
     * @param template the class to log, only used to read the annotations
     * @param writer the destination. Closed by {@link #close()} or on failures
     * @throws IllegalArgumentException if {@code template} has no loggable members or an invalid setup
     */
    public DataLogger(Class<T> template, @NotNull RowWriter writer) throws IOException {
        this.writer = writer;
        try {
            this.columns = ColumnResolver.resolve(template);
            writer.writeHeader(this.getHeaders());
        } catch (IOException | RuntimeException e) {
            try {
                writer.close();
            } catch (IOException closeFailure) {
                e.addSuppressed(closeFailure);
            }

            throw e;
        }
    }

    /**
     * Appends one entry. The whole row is computed before anything is written,
     * failing methods do not leave half-written lines behind
     * @param loggable the new entry
     */
    public void log(@NotNull T loggable) throws IOException {
        List<String> row = new ArrayList<>(this.columns.size());
        for (Column column : this.columns) {
            row.add(column.render(loggable));
        }

        this.writer.writeRow(row);
    }

    /**
     * Writes all accumulated data to the designated output file
     */
    private void flush() throws IOException {
        this.writer.flush();
    }

    @Override
    public void close() throws IOException {
        this.flush();
        this.writer.close();
    }

    /**
     * @return a list of all attribute's names handled by this logger
     */
    private List<String> getHeaders(){
        return this.columns.stream().map(Column::name).toList();
    }
}
