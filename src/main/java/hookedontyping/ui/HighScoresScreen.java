package hookedontyping.ui;

import hookedontyping.model.LeaderboardEntry;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * The High Scores screen (spec 3.1.9; wireframes W12, W12a, W12b), opened
 * from the Main Menu with H.
 *
 * <p>Shows the top 10 scores with the player, the stage where they got it,
 * and the score. If only the built-in starting scores are on the board, a
 * note says no player has made it yet (W12a). If the scores can't be read,
 * an error is shown instead and Back still works (W12b).</p>
 *
 * @author Juvan Sulevani
 */
public class HighScoresScreen extends BaseScreen {

    /** How many scores the board shows. */
    public static final int TOP_COUNT = 10;

    /** Shown when only the built-in scores are on the board (W12a). */
    public static final String NO_PLAYER_SCORES = "No player scores yet. Play a stage to get on the board!";

    /** Footer from the wireframes for screens with no text boxes. */
    static final String FOOTER =
            "Esc = Back   |   Tab or arrow keys = move   |   Enter = select   |   underlined letter = shortcut";

    /**
     * One row in the table: a rank and the score that goes with it.
     *
     * @param rank  the place on the board, starting at 1
     * @param entry the player, stage and score for that place
     */
    private record Row(int rank, LeaderboardEntry entry) {
    }

    private final TableView<Row> table = Tables.table(NO_PLAYER_SCORES, TOP_COUNT);
    /** Only shown while the board has nothing but the starting scores. */
    private final Label note = new Label(NO_PLAYER_SCORES);
    /** Only shown if the scores can't be loaded. */
    private final Label error = UiKit.fieldError();

    /**
     * Makes the High Scores screen.
     *
     * @param screens the screen manager
     */
    public HighScoresScreen(ScreenManager screens) {
        super(screens, "High Scores", true);
        setFooterText(FOOTER);
    }

    /**
     * Builds the table, the "no player scores" note and the error message.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Label subtitle = new Label("The top " + TOP_COUNT
                + " scores. Finish a stage with a big score to get your name on the board!");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);

        note.getStyleClass().add("info-note");
        note.setMaxWidth(Double.MAX_VALUE);
        // When the note is hidden it also stops taking up space.
        note.managedProperty().bind(note.visibleProperty());

        Tables.addColumn(table, "Rank", row -> "#" + row.rank()).setMaxWidth(90);
        Tables.addColumn(table, "Player", row -> row.entry().getUsername());
        Tables.addColumn(table, "Stage", row -> StatsText.stageName(row.entry().getLevelNumber()));
        Tables.addColumn(table, "Score", row -> String.valueOf(row.entry().getScore())).setMaxWidth(140);
        table.setAccessibleText("High scores");

        VBox page = new VBox(12, subtitle, error, note, table);
        page.getStyleClass().add("wide-page");
        page.setAlignment(Pos.TOP_CENTER);
        VBox outer = new VBox(page);
        outer.setAlignment(Pos.TOP_CENTER);
        return outer;
    }

    /**
     * Reloads the scores each time the screen opens, so new scores show up.
     */
    @Override
    public void onShow() {
        List<LeaderboardEntry> top;
        try {
            top = context.getAccountManager().getLeaderboard().getTopEntries(TOP_COUNT);
        } catch (RuntimeException problem) {
            // Don't crash; show a message and let Back still work.
            showLoadError();
            return;
        }

        // Number the rows and check whether any real player has made the board.
        List<Row> rows = new ArrayList<>();
        boolean onlyBuiltIn = true;
        for (int i = 0; i < top.size(); i++) {
            rows.add(new Row(i + 1, top.get(i)));
            onlyBuiltIn = onlyBuiltIn && top.get(i).isBuiltIn();
        }
        table.getItems().setAll(rows);
        table.setVisible(true);
        note.setVisible(onlyBuiltIn);
        UiKit.showFieldError(error, null);
        table.requestFocus();
    }

    /**
     * Shows an error instead of the table when the scores can't be read (W12b).
     */
    private void showLoadError() {
        table.getItems().clear();
        table.setVisible(false);
        note.setVisible(false);
        UiKit.showFieldError(error,
                "The high scores could not be loaded right now. Press Back and try again.");
    }
}
