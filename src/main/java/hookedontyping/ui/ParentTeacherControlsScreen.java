package hookedontyping.ui;

import hookedontyping.model.ParentalControls;
import hookedontyping.model.PlayerAccount;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The Parent/Teacher Controls screen (spec 3.1.7, 3.1.11; wireframes W13 to
 * W13d). It is only opened through the Parental PIN screen.
 *
 * <p>Pick a player in the list, then:</p>
 * <ul>
 *   <li>V: view their progress and statistics (W14)</li>
 *   <li>P: reset their password (W7)</li>
 *   <li>S: reset their typing statistics, after asking (W13a, W13b)</li>
 * </ul>
 * <p>For everyone:</p>
 * <ul>
 *   <li>C: create a new account (Jawad's W5)</li>
 *   <li>H: reset the High Scores table to the starting scores, after asking (W13c, W13d)</li>
 * </ul>
 * <p>Back or Esc locks the parental controls again, so the PIN is needed
 * next time.</p>
 *
 * @author Juvan Sulevani
 */
public class ParentTeacherControlsScreen extends BaseScreen {

    /** Does the actual resets, and gets locked again when we leave. */
    private final ParentalControls controls;
    private final TableView<PlayerAccount> players =
            Tables.table("No players yet. Press Create Account to add one.", 10);
    /** Shown under the list if a button is pressed with nobody picked. */
    private final Label pickError = UiKit.fieldError();

    /**
     * Makes the Parent/Teacher Controls screen.
     *
     * @param screens the screen manager
     */
    public ParentTeacherControlsScreen(ScreenManager screens) {
        super(screens, "Parent/Teacher Controls", true);
        this.controls = context.getParentalControls();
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
     * Builds the player list on the left and the buttons on the right.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me connect
     * the buttons and keyboard shortcuts to their actions.</p>
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Tables.addColumn(players, "Username", PlayerAccount::getUsername);
        Tables.addColumn(players, "Highest stage",
                account -> StatsText.stageName(account.getSavedProgress().getHighestUnlockedLevel()));
        Tables.addColumn(players, "High score", account -> String.valueOf(account.getHighestScore()));
        players.setAccessibleText("Players");
        // Picking someone clears the "choose a player" message.
        players.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, now) -> UiKit.showFieldError(pickError, null));

        // Double-click or Enter on a player opens their progress.
        players.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                viewProgress();
            }
        });
        players.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                viewProgress();
                e.consume();
            }
        });

        Button view = UiKit.primaryButton("View Progress/Statistics", 'V');
        Button password = UiKit.button("Reset Password", 'P');
        Button statistics = UiKit.button("Reset Typing Statistics", 'S');
        Button create = UiKit.button("Create Account", 'C');
        Button highScores = UiKit.button("Reset High Scores", 'H');

        view.setOnAction(e -> viewProgress());
        password.setOnAction(e -> resetPassword());
        statistics.setOnAction(e -> resetStatistics());
        create.setOnAction(e -> screens.show(new CreateAccountScreen(screens, false)));
        highScores.setOnAction(e -> resetHighScores());

        addShortcut(KeyCode.V, view);
        addShortcut(KeyCode.P, password);
        addShortcut(KeyCode.S, statistics);
        addShortcut(KeyCode.C, create);
        addShortcut(KeyCode.H, highScores);

        // Player list on the left, buttons on the right (W13).
        Label playersLabel = new Label("Players");
        playersLabel.getStyleClass().add("section-label");
        VBox left = new VBox(8, playersLabel, players, pickError);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label selectedLabel = new Label("Selected player");
        selectedLabel.getStyleClass().add("section-label");
        Label everyoneLabel = new Label("All players");
        everyoneLabel.getStyleClass().add("section-label");
        VBox right = new VBox(10, selectedLabel, view, password, statistics,
                new Separator(), everyoneLabel, create, highScores);
        right.getStyleClass().add("side-buttons");

        HBox page = new HBox(28, left, right);
        page.getStyleClass().add("controls-page");
        return page;
    }

    /**
     * Refreshes the player list whenever the screen opens, so new accounts
     * and reset stats show up right away.
     */
    @Override
    public void onShow() {
        PlayerAccount selected = players.getSelectionModel().getSelectedItem();
        players.getItems().setAll(context.getAccountManager().getAccounts());
        // Keep the same player picked as before, or pick the first one.
        if (selected != null && players.getItems().contains(selected)) {
            players.getSelectionModel().select(selected);
        } else {
            players.getSelectionModel().selectFirst();
        }
        players.refresh();
        players.requestFocus();
    }

    /**
     * Back or Esc locks the parental controls and leaves.
     *
     * @param screens the screen manager
     */
    @Override
    public void onEscape(ScreenManager screens) {
        controls.lock();
        screens.back();
    }

    /**
     * Returns whoever is picked in the list. If nobody is, it shows a message.
     *
     * @return the picked player, or null
     */
    private PlayerAccount pickedPlayer() {
        PlayerAccount account = players.getSelectionModel().getSelectedItem();
        if (account == null) {
            UiKit.showFieldError(pickError, "Please choose a player from the list.");
            players.requestFocus();
        }
        return account;
    }

    /** Opens the picked player's progress and statistics (W14). */
    private void viewProgress() {
        PlayerAccount account = pickedPlayer();
        if (account != null) {
            screens.show(new PlayerProgressScreen(screens, account));
        }
    }

    /** Opens Reset Password for the picked player, starting at the password step (W7). */
    private void resetPassword() {
        PlayerAccount account = pickedPlayer();
        if (account != null) {
            screens.show(new ResetPasswordScreen(screens, account));
        }
    }

    /**
     * Asks the parent to confirm, then wipes the picked player's typing
     * stats. Their stages and high scores stay the same (W13a, W13b).
     */
    private void resetStatistics() {
        PlayerAccount account = pickedPlayer();
        if (account == null) {
            return;
        }
        boolean sure = Dialogs.confirm(screens.getWindow(), "Reset Typing Statistics",
                "Reset " + account.getUsername() + "'s typing statistics?",
                "Their WPM, accuracy, errors, time played and words typed go back to zero. "
                        + "Their stages, high scores and fish stay the same. This can't be undone.",
                "Yes, reset", "No");
        if (!sure) {
            return;
        }
        try {
            controls.resetTypingStatistics(account);
        } catch (IllegalStateException | IllegalArgumentException e) {
            Dialogs.error(screens.getWindow(), "Statistics Not Reset", e.getMessage());
            return;
        }
        players.refresh();
        Dialogs.choose(screens.getWindow(), Alert.AlertType.INFORMATION, "Statistics Reset",
                "✓ Statistics reset", account.getUsername() + "'s typing statistics are back to zero.",
                "OK", "OK");
    }

    /** Asks, then puts the High Scores table back to the starting scores (W13c, W13d). */
    private void resetHighScores() {
        boolean sure = Dialogs.confirm(screens.getWindow(), "Reset High Scores",
                "Reset the High Scores table?",
                "Every player's score comes off the table and the starting scores go back on. "
                        + "Each player's own best scores stay the same. This can't be undone.",
                "Yes, reset", "No");
        if (!sure) {
            return;
        }
        try {
            controls.restrictGlobalHighScores();
        } catch (IllegalStateException e) {
            Dialogs.error(screens.getWindow(), "High Scores Not Reset", e.getMessage());
            return;
        }
        Dialogs.choose(screens.getWindow(), Alert.AlertType.INFORMATION, "High Scores Reset",
                "✓ High Scores reset", "The High Scores table now shows the starting scores.",
                "OK", "OK");
    }
}
