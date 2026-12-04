package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import hookedontyping.model.TypingStatistics;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * The eight typing statistics from spec 3.1.12, shown as tiles in a grid of
 * four per row. Used on the Player Screen (W8) and Player
 * Progress/Statistics (W14).
 *
 * <p>How to use it:</p>
 * <pre>
 * StatTiles tiles = new StatTiles();
 * tiles.showFor(context.getCurrentPlayer());   // call again whenever the stats change
 * </pre>
 *
 * <p>A player who hasn't typed anything yet sees "N/A" in the typing tiles
 * and the line "Play a stage to see your stats" (W8e). Their high score and
 * highest level are still shown, since those are progress, not typing
 * stats.</p>
 *
 * @author Juvan Sulevani
 */
public final class StatTiles extends GridPane {

    /** Shown under the tiles when the player has no typing stats yet. */
    public static final String NO_DATA_MESSAGE = "Play a stage to see your stats";

    private final Tile averageWpm = new Tile("Average WPM");
    private final Tile peakWpm = new Tile("Peak WPM");
    private final Tile accuracy = new Tile("Accuracy");
    private final Tile errors = new Tile("Errors");
    private final Tile timePlayed = new Tile("Time Played");
    private final Tile highScore = new Tile("High Score");
    private final Tile highestLevel = new Tile("Highest Level");
    private final Tile wordsTyped = new Tile("Words Typed");
    private final Label noDataMessage = new Label(NO_DATA_MESSAGE);

    /**
     * Makes the tiles, all showing "N/A" until showFor() is called.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me create
     * the statistic tiles.</p>
     */
    public StatTiles() {
        getStyleClass().add("stat-tiles");
        setAlignment(Pos.CENTER);
        addRow(0, averageWpm, peakWpm, accuracy, errors);
        addRow(1, timePlayed, highScore, highestLevel, wordsTyped);
        noDataMessage.getStyleClass().add("stat-note");
        noDataMessage.setMaxWidth(Double.MAX_VALUE);
        noDataMessage.setAlignment(Pos.CENTER);
        add(noDataMessage, 0, 2, 4, 1);
        highScore.value.getStyleClass().add("high-score");
        showFor(null);
    }

    /**
     * Fills in the tiles for one player. Call it again whenever their stats
     * change.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me write the
     * code that updates the statistic tiles.</p>
     *
     * @param account the player, or null to show "N/A" everywhere
     */
    public void showFor(PlayerAccount account) {
        TypingStatistics stats = account == null ? null : account.getTypingStatistics();
        boolean hasData = stats != null && stats.hasData();
        noDataMessage.setVisible(!hasData);
        noDataMessage.setManaged(!hasData);

        averageWpm.show(hasData ? StatsText.wpm(stats.getWPM()) : StatsText.NOT_AVAILABLE);
        peakWpm.show(hasData ? StatsText.wpm(stats.getPeakWPM()) : StatsText.NOT_AVAILABLE);
        accuracy.show(hasData ? StatsText.accuracy(stats.getAccuracy()) : StatsText.NOT_AVAILABLE);
        errors.show(hasData ? String.valueOf(stats.getErrors()) : StatsText.NOT_AVAILABLE);
        timePlayed.show(hasData ? StatsText.timePlayed(stats.getTotalPlayedSec()) : StatsText.NOT_AVAILABLE);
        wordsTyped.show(hasData ? String.valueOf(stats.getWordsTyped()) : StatsText.NOT_AVAILABLE);

        // High score and highest level are progress, so they show even with no typing stats.
        if (account == null) {
            highScore.show(StatsText.NOT_AVAILABLE);
            highestLevel.show(StatsText.NOT_AVAILABLE);
        } else {
            highScore.show(String.valueOf(account.getHighestScore()));
            highestLevel.show(StatsText.stageName(account.getSavedProgress().getHighestUnlockedLevel()));
        }
    }

    /**
     * One tile: a big value with a small name under it.
     */
    private static final class Tile extends VBox {

        private final Label value = new Label();
        /** The tile's name, also used for the screen reader. */
        private final String title;

        /**
         * Makes a tile.
         *
         * @param title the name under the value, for example "Average WPM"
         */
        Tile(String title) {
            this.title = title;
            Label name = new Label(title);
            name.getStyleClass().add("stat-title");
            value.getStyleClass().add("stat-value");
            value.setWrapText(true);
            getStyleClass().add("stat-tile");
            setAlignment(Pos.CENTER);
            getChildren().addAll(value, name);
        }

        /**
         * Sets the number on the tile, and what a screen reader reads out.
         *
         * @param text the new value
         */
        void show(String text) {
            value.setText(text);
            setAccessibleText(title + ": " + text);
        }
    }
}
