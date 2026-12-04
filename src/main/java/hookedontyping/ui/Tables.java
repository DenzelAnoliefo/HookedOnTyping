package hookedontyping.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.function.Function;

/**
 * Helpers for the read-only tables on the High Scores, Parent/Teacher
 * Controls, Player Progress and Reset Password screens, so they all look
 * and work the same way.
 *
 * @author Juvan Sulevani
 */
public final class Tables {

    /** Height of one row, in pixels. */
    private static final double ROW_HEIGHT = 34;

    /** Height of the heading row and borders, in pixels. */
    private static final double HEADING_HEIGHT = 36;

    /** Only static helpers here. */
    private Tables() {
    }

    /**
     * Makes an empty table. The columns stretch to fill the width, and the
     * table grows with its rows up to maxRows, like the W6 wireframe.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me write this
     * reusable table helper and the way it resizes to fit its rows.</p>
     *
     * @param <T>          the type of row
     * @param emptyMessage what to show when there are no rows
     * @param maxRows      the most rows to show before the table scrolls
     * @return the table
     */
    public static <T> TableView<T> table(String emptyMessage, int maxRows) {
        TableView<T> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label(emptyMessage));
        table.setFixedCellSize(ROW_HEIGHT); // every row the same height, so the maths below works

        Runnable resize = () -> {
            // At least 3 rows tall so the empty message fits, at most maxRows before it scrolls.
            int shown = Math.max(3, Math.min(maxRows, table.getItems().size()));
            double height = shown * ROW_HEIGHT + HEADING_HEIGHT;
            // Set min, pref and max so the layout can't stretch or squash it.
            table.setMinHeight(height);
            table.setPrefHeight(height);
            table.setMaxHeight(height);
        };
        table.getItems().addListener((ListChangeListener<T>) change -> resize.run());
        resize.run();
        return table;
    }

    /**
     * Adds a column that shows some text from each row. Columns can't be
     * sorted or dragged around, so the order on screen always means
     * something (for example rank on High Scores).
     *
     * @param <T>   the type of row
     * @param table the table to add it to
     * @param title the column heading
     * @param value how to get the text from a row
     * @return the column
     */
    public static <T> TableColumn<T, String> addColumn(TableView<T> table, String title,
                                                       Function<T, String> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        column.setSortable(false);
        column.setReorderable(false);
        table.getColumns().add(column);
        return column;
    }
}
