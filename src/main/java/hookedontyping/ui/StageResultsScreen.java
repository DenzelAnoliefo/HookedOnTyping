package hookedontyping.ui;

import hookedontyping.model.Game;
import hookedontyping.model.GameState;
import hookedontyping.model.Stage;
import hookedontyping.model.StageCatalog;
import hookedontyping.model.StageProgress;
import hookedontyping.model.TypingStatistics;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The Stage Results screen (wireframes W11 to W11d): how the stage went and
 * what to do next. GameplayScreen does the saving, so this screen only
 * shows the results.
 *
 * <p>Shortcuts: R = Retry, N = Next Stage (only after clearing a stage when
 * the next one is unlocked), P = Player Screen.</p>
 *
 * <p>Written with help from Claude Code.</p>
 *
 * @author Denzel
 */
public class StageResultsScreen extends BaseScreen {

    private final Game game;
    private Button defaultButton;

    /**
     * Makes the results screen for a finished stage.
     *
     * @param screens the screen manager
     * @param game    the finished stage
     */
    public StageResultsScreen(ScreenManager screens, Game game) {
        super(screens, "Stage Results", false);
        this.game = game;
    }

    /**
     * Builds the heading, the results table and the buttons.
     *
     * <p>Claude Code helped us work out which button should be the default
     * for each result.</p>
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Stage stage = game.getStage();
        boolean cleared = game.getState() == GameState.COMPLETE;
        boolean lastStage = stage.getNumber() == StageCatalog.getStages().size();
        boolean outOfLives = game.getLives() <= 0;

        Label heading = new Label(cleared ? "Stage Complete!" : outOfLives ? "Out of lives!" : "Time's up!");
        heading.getStyleClass().add("results-heading");
        VBox box = new VBox(16, heading);
        box.setAlignment(Pos.CENTER);

        if (game.isNewHighScore()) {
            box.getChildren().add(badge("★ New High Score!"));
        }
        if (cleared && lastStage) {
            box.getChildren().add(badge("You finished every pond!"));
        }
        if (!cleared) {
            String tip = outOfLives
                    ? "Tip: slow down a little. Each fish only allows 3 mistakes."
                    : "Tip: deeper fish are worth more points, so try the Up and Down keys.";
            Label safe = new Label("Don't worry, your unlocked stages are safe. " + tip);
            safe.getStyleClass().add("muted");
            box.getChildren().add(safe);
        }

        TypingStatistics stats = game.getStats();
        GridPane table = new GridPane();
        table.setHgap(40);
        table.setVgap(8);
        table.setAlignment(Pos.CENTER);
        addRow(table, 0, "Score", game.getScore() + " / " + stage.getTargetScore());
        addRow(table, 1, "High Score", String.valueOf(game.getHighScore()));
        addRow(table, 2, "Fish Caught", String.valueOf(game.getCaughtFish().size()));
        addRow(table, 3, "WPM", stats.hasData() ? String.valueOf(Math.round(stats.getWPM())) : "N/A");
        addRow(table, 4, "Accuracy", stats.hasData() ? Math.round(stats.getAccuracy()) + "%" : "N/A");
        addRow(table, 5, "Coins Earned", "+" + game.getCoinsEarned());
        box.getChildren().add(table);

        Button retry = UiKit.button("Retry", 'R');
        Button home = UiKit.button("Player Screen", 'P');
        retry.setOnAction(e -> screens.replace(new GameplayScreen(screens, stage)));
        home.setOnAction(e -> screens.back());
        addShortcut(KeyCode.R, retry);
        addShortcut(KeyCode.P, home);
        HBox buttons = new HBox(16, retry, home);
        defaultButton = cleared ? home : retry;

        boolean nextUnlocked = !lastStage && context.getCurrentPlayer()
                .getSavedProgress().isUnlocked(stage.getNumber() + 1);
        if (cleared && nextUnlocked) {
            Button next = UiKit.button("Next Stage", 'N');
            next.setOnAction(e -> screens.replace(
                    new GameplayScreen(screens, StageCatalog.getStage(stage.getNumber() + 1))));
            addShortcut(KeyCode.N, next);
            buttons.getChildren().add(1, next);
            defaultButton = next;
        } else if (cleared && !lastStage) {
            Stage nextStage = StageCatalog.getStage(stage.getNumber() + 1);
            Label hint = new Label(StageProgress.lockedReason(context.getCurrentPlayer(), nextStage));
            hint.getStyleClass().add("muted");
            box.getChildren().add(hint);
        }
        defaultButton.getStyleClass().add("primary");
        buttons.setAlignment(Pos.CENTER);
        buttons.setMaxWidth(640);
        box.getChildren().add(buttons);
        return box;
    }

    /** Puts the keyboard focus on the default button, so Enter picks it. */
    @Override
    public void onShow() {
        defaultButton.requestFocus();
    }

    /**
     * Makes a highlighted badge, like "New High Score!".
     *
     * @param text the badge text
     * @return the badge
     */
    private static Label badge(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("results-badge");
        return label;
    }

    /**
     * Adds one row to the results table.
     *
     * @param table the table
     * @param row   the row number
     * @param name  what the row shows, for example "WPM"
     * @param value the value
     */
    private static void addRow(GridPane table, int row, String name, String value) {
        Label nameLabel = new Label(name);
        Label valueLabel = new Label(value);
        nameLabel.getStyleClass().add("muted");
        valueLabel.getStyleClass().add("game-stat");
        table.addRow(row, nameLabel, valueLabel);
    }
}
