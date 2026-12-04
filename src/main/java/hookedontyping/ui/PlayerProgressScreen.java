package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import hookedontyping.model.SavedProgress;
import hookedontyping.model.Stage;
import hookedontyping.model.StageCatalog;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * The Player Progress/Statistics screen (spec 3.1.11, 3.1.12; wireframes
 * W14, W14a), opened from Parent/Teacher Controls with V.
 *
 * <p>A dropdown at the top picks the player (W14a). Under it are the eight
 * stat tiles and a table of all nine stages showing whether each one is
 * locked, unlocked or completed, and the player's best score on it.
 * Back or Esc returns to Parent/Teacher Controls.</p>
 *
 * @author Juvan Sulevani
 */
public class PlayerProgressScreen extends BaseScreen {

    /** The player picked in Parent/Teacher Controls, shown first. */
    private final PlayerAccount firstPlayer;
    private final ComboBox<PlayerAccount> playerPicker = new ComboBox<>();
    private final Label currentStage = new Label();
    private final StatTiles tiles = new StatTiles();
    private final TableView<Stage> stages = Tables.table("No stages to show.", 9);
    /** Only shown if the player's progress can't be loaded. */
    private final Label error = UiKit.fieldError();
    /** Progress of the player on screen, used by the Status column. */
    private SavedProgress shownProgress;
    /** The player on screen, used by the Best score column. */
    private PlayerAccount shownPlayer;

    /**
     * Makes the Player Progress/Statistics screen.
     *
     * @param screens the screen manager
     * @param player  the player to show first (the one picked in Parent/Teacher Controls)
     */
    public PlayerProgressScreen(ScreenManager screens, PlayerAccount player) {
        super(screens, "Player Progress/Statistics", true);
        this.firstPlayer = player;
        setFooterText(HighScoresScreen.FOOTER);
    }

    /**
     * Shows the Parent/Teacher tag on the right of the header.
     *
     * @return the tag
     */
    @Override
    protected Node buildHeaderRight() {
        return parentTeacherTag();
    }

    /**
     * Builds the dropdown, the stat tiles and the stage table.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        playerPicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(PlayerAccount account) {
                return account == null ? "" : account.getUsername();
            }

            @Override
            public PlayerAccount fromString(String text) {
                return null; // the dropdown can't be typed in
            }
        });
        playerPicker.setAccessibleText("Player");
        playerPicker.getStyleClass().add("player-picker");
        playerPicker.valueProperty().addListener((obs, old, now) -> {
            if (now != null) {
                showPlayer(now);
            }
        });
        Label pickerLabel = UiKit.fieldLabel("Player:", playerPicker);
        HBox pickerRow = new HBox(10, pickerLabel, playerPicker);
        pickerRow.setAlignment(Pos.CENTER_LEFT);

        // The Status and Best score columns read from whichever player is on screen.
        Tables.addColumn(stages, "Stage", Stage::getName);
        Tables.addColumn(stages, "Status",
                stage -> shownProgress == null ? "" : StatsText.stageStatus(shownProgress, stage.getNumber()));
        Tables.addColumn(stages, "Best score",
                stage -> shownPlayer == null ? "" : StatsText.bestScore(shownPlayer.getLevelHighScore(stage.getNumber())));
        stages.setAccessibleText("Stage progress");

        Label stagesLabel = new Label("Stage progress");
        stagesLabel.getStyleClass().add("section-label");

        VBox page = new VBox(14, pickerRow, currentStage, tiles, stagesLabel, error, stages);
        page.getStyleClass().add("wide-page");
        VBox outer = new VBox(page);
        outer.setAlignment(Pos.TOP_CENTER);

        // On a small window the page scrolls instead of being cut off.
        ScrollPane scroller = new ScrollPane(outer);
        scroller.setFitToWidth(true);
        scroller.getStyleClass().add("page-scroller");
        return scroller;
    }

    /**
     * Refills the dropdown each time the screen opens and shows the picked
     * player.
     */
    @Override
    public void onShow() {
        // Keep whoever was being looked at; the first time, start with firstPlayer.
        PlayerAccount picked = playerPicker.getValue() != null ? playerPicker.getValue() : firstPlayer;
        playerPicker.getItems().setAll(context.getAccountManager().getAccounts());
        playerPicker.setValue(picked);
        if (picked != null) {
            showPlayer(picked);
        }
        playerPicker.requestFocus();
    }

    /**
     * Esc closes the open dropdown first; otherwise it goes back.
     *
     * @param screens the screen manager
     */
    @Override
    public void onEscape(ScreenManager screens) {
        if (playerPicker.isShowing()) {
            playerPicker.hide();
        } else {
            screens.back();
        }
    }

    /**
     * Fills in the screen for one player: their current stage, the stat
     * tiles and the stage table. If the player can't be loaded, it shows
     * the error instead.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me with
     * loading the player's information and updating the progress display.</p>
     *
     * @param account the player
     */
    private void showPlayer(PlayerAccount account) {
        tiles.showFor(account);
        UiKit.showFieldError(error, null);
        try {
            shownProgress = context.getParentalControls().viewWpmProgress(account);
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Locked controls or a bad account: clear the screen and say why.
            shownProgress = null;
            shownPlayer = null;
            stages.getItems().clear();
            currentStage.setText("");
            UiKit.showFieldError(error, e.getMessage());
            return;
        }
        shownPlayer = account;
        currentStage.setText("Current stage: " + StatsText.stageName(shownProgress.getCurrentLevel()));
        stages.getItems().setAll(StageCatalog.getStages());
        stages.refresh(); // redraw so Status and Best score match the new player
    }
}
