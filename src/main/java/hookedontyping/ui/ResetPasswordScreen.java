package hookedontyping.ui;

import hookedontyping.model.ParentalControls;
import hookedontyping.model.PlayerAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * The Reset Password screen (spec 3.1.7; wireframes W6, W6a, W7, W7a, W7b).
 * It is behind the Parental PIN, so it shows the Parent/Teacher tag.
 *
 * <p>It has two steps:</p>
 * <ol>
 *   <li>pick the player whose password should be reset (W6, W6a)</li>
 *   <li>type the new password twice and save it (W7, W7a, W7b)</li>
 * </ol>
 *
 * <p>From Forgot Password it starts at step 1, locks the parental controls
 * when the parent leaves, and ends on the Login screen. From Parent/Teacher
 * Controls the player is already picked, so it starts at step 2 and goes
 * back to Parent/Teacher Controls.</p>
 *
 * @author Juvan Sulevani
 */
public class ResetPasswordScreen extends BaseScreen {

    private static final String FILL_IN = "Please fill in this field.";
    private static final String NO_MATCH = "The passwords do not match.";

    /** Changes the password, and gets locked again when Forgot Password ends. */
    private final ParentalControls controls;
    /** True if we came from Forgot Password, false if from Parent/Teacher Controls. */
    private final boolean fromForgotPassword;
    /** Where to go once the password is changed. */
    private final Runnable whenDone;
    /** Holds whichever step is showing. */
    private final StackPane stepHolder = new StackPane();

    // step 1
    private final TableView<PlayerAccount> players = Tables.table("No player accounts yet.", 8);
    /** Shown if Continue is pressed with nobody picked. */
    private final Label pickError = UiKit.fieldError();
    private final Button continueButton = UiKit.primaryButton("Continue >", 'C');
    private VBox stepOne;

    // step 2
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField confirmField = new PasswordField();
    private final Label passwordError = UiKit.fieldError();
    private final Label confirmError = UiKit.fieldError();
    private final Button saveButton = UiKit.primaryButton("Save Password", 'S');
    private final TextFlow stepTwoIntro = new TextFlow();
    private VBox stepTwo;

    /** The player whose password is being reset. */
    private PlayerAccount player;

    /**
     * Makes the screen for Forgot Password, starting at step 1.
     *
     * @param screens  the screen manager
     * @param whenDone what to do after the password is changed: go to the Login screen
     */
    public ResetPasswordScreen(ScreenManager screens, Runnable whenDone) {
        super(screens, "Reset Password", true);
        this.controls = context.getParentalControls();
        this.fromForgotPassword = true;
        this.whenDone = whenDone;
    }

    /**
     * Makes the screen for Parent/Teacher Controls, starting at step 2 with
     * the player already picked.
     *
     * @param screens the screen manager
     * @param player  the player whose password is being reset
     */
    public ResetPasswordScreen(ScreenManager screens, PlayerAccount player) {
        super(screens, "Reset Password", true);
        this.controls = context.getParentalControls();
        this.fromForgotPassword = false;
        this.whenDone = screens::back;
        this.player = player;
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
     * Builds both steps. Only one is shown at a time.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        stepOne = buildStepOne();
        stepTwo = buildStepTwo();
        stepHolder.setAlignment(Pos.TOP_CENTER);
        if (player == null) {
            showStepOne();
        } else {
            showStepTwo(player);
        }
        return stepHolder;
    }

    /**
     * Puts the cursor where the parent needs to start: the player list on
     * step 1, or the password box on step 2.
     */
    @Override
    public void onShow() {
        if (stepOne.isVisible()) {
            players.requestFocus();
        } else {
            passwordField.requestFocus();
        }
    }

    /**
     * Back or Esc on step 2 goes back to step 1 if there is one. Otherwise
     * it leaves the screen, and leaving Forgot Password locks the parental
     * controls again.
     *
     * @param screens the screen manager
     */
    @Override
    public void onEscape(ScreenManager screens) {
        if (fromForgotPassword && stepTwo.isVisible()) {
            showStepOne();
            return;
        }
        if (fromForgotPassword) {
            controls.lock();
        }
        screens.back();
    }

    // ---------- Step 1: pick a player (W6, W6a) ----------

    /**
     * Builds step 1: the player list and the Continue button.
     *
     * @return step 1
     */
    private VBox buildStepOne() {
        Tables.addColumn(players, "Username", PlayerAccount::getUsername);
        Tables.addColumn(players, "Highest stage",
                account -> StatsText.stageName(account.getSavedProgress().getHighestUnlockedLevel()));
        players.setAccessibleText("Players");
        players.getItems().setAll(context.getAccountManager().getAccounts());
        players.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, now) -> UiKit.showFieldError(pickError, null));

        // Double-click or Enter on a player goes on to step 2.
        players.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                continueToStepTwo();
            }
        });
        players.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                continueToStepTwo();
                e.consume();
            }
        });

        continueButton.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        continueButton.setOnAction(e -> continueToStepTwo());
        addShortcut(KeyCode.C, continueButton);
        HBox buttonRow = new HBox(continueButton);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        VBox step = new VBox(12,
                stepText("Step 1 of 2:", " pick the player whose password you want to reset."),
                players, pickError, buttonRow);
        step.getStyleClass().add("wide-page");
        return step;
    }

    /** Shows step 1 and hides step 2. */
    private void showStepOne() {
        stepHolder.getChildren().setAll(stepOne);
        stepOne.setVisible(true);
        stepTwo.setVisible(false);
        continueButton.setVisible(true);
        saveButton.setVisible(false); // so the S shortcut does nothing on this step
        setFooterText(HighScoresScreen.FOOTER);
        players.requestFocus();
    }

    /** Goes to step 2 for the player picked in the list. */
    private void continueToStepTwo() {
        PlayerAccount picked = players.getSelectionModel().getSelectedItem();
        if (picked == null) {
            UiKit.showFieldError(pickError, "Please choose a player from the list.");
            players.requestFocus();
            return;
        }
        showStepTwo(picked);
    }

    // ---------- Step 2: new password (W7, W7a, W7b) ----------

    /**
     * Builds step 2: the two password boxes and the Save button.
     *
     * @return step 2
     */
    private VBox buildStepTwo() {
        passwordField.setAccessibleText("New Password");
        confirmField.setAccessibleText("Re-enter Password");
        clearErrorWhenTyping(passwordField, passwordError);
        clearErrorWhenTyping(confirmField, confirmError);
        passwordField.setOnAction(e -> confirmField.requestFocus());
        confirmField.setOnAction(e -> save());

        saveButton.setOnAction(e -> save());
        addShortcut(KeyCode.S, saveButton);

        VBox form = new VBox(6,
                UiKit.fieldLabel("New Password", passwordField), passwordField, passwordError,
                UiKit.hint("at least 4 characters, no spaces"),
                UiKit.fieldLabel("Re-enter Password", confirmField), confirmField, confirmError);
        form.getStyleClass().add("form");

        saveButton.setMaxWidth(Double.MAX_VALUE);
        VBox step = new VBox(stepTwoIntro, form, saveButton);
        step.getStyleClass().add("reset-step-two");
        return step;
    }

    /**
     * Shows step 2 for one player, with empty boxes.
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me with the
     * two-step workflow, moving between picking a player and typing the new
     * password.</p>
     *
     * @param account the player whose password is being reset
     */
    private void showStepTwo(PlayerAccount account) {
        player = account;
        String start = fromForgotPassword ? "Step 2 of 2:" : "New password:";
        stepTwoIntro.getChildren().setAll(stepPieces(start,
                " choose a new password for " + account.getUsername() + "."));
        passwordField.clear();
        confirmField.clear();
        UiKit.showFieldError(passwordField, passwordError, null);
        UiKit.showFieldError(confirmField, confirmError, null);

        stepHolder.getChildren().setAll(stepTwo);
        stepTwo.setVisible(true);
        stepOne.setVisible(false);
        saveButton.setVisible(true);
        continueButton.setVisible(false); // so the C shortcut does nothing on this step
        setFooterText(FORM_FOOTER);
        passwordField.requestFocus();
    }

    /**
     * Checks both boxes, then saves the new password. If something's wrong,
     * the message shows up under the box it's about (W7a). If it works, a
     * pop-up says so (W7b).
     *
     * <p>AID Statement: Artificial Intelligence Tool: Claude Opus 5.5
     * (Anthropic), used December 2026; Execution: Claude helped me with the
     * password validation in this method.</p>
     */
    private void save() {
        String password = passwordField.getText();
        String confirm = confirmField.getText();

        String passwordProblem = password.isEmpty() ? FILL_IN : null;
        String confirmProblem = null;
        if (confirm.isEmpty()) {
            confirmProblem = FILL_IN;
        } else if (!confirm.equals(password)) {
            confirmProblem = NO_MATCH;
            confirmField.clear();
        }
        UiKit.showFieldError(passwordField, passwordError, passwordProblem);
        UiKit.showFieldError(confirmField, confirmError, confirmProblem);
        if (passwordProblem != null) {
            passwordField.requestFocus();
            return;
        }
        if (confirmProblem != null) {
            confirmField.requestFocus();
            return;
        }

        boolean saved;
        try {
            saved = controls.resetPassword(player, password, confirm);
        } catch (IllegalArgumentException e) {
            // The password breaks the password rule; the message says how to fix it.
            UiKit.showFieldError(passwordField, passwordError, e.getMessage());
            passwordField.requestFocus();
            return;
        } catch (IllegalStateException e) {
            Dialogs.error(screens.getWindow(), "Password Not Changed", e.getMessage());
            return;
        }
        if (!saved) {
            Dialogs.error(screens.getWindow(), "Password Not Changed",
                    "The new password could not be saved, so the old one still works. Please try again.");
            return;
        }

        Dialogs.choose(screens.getWindow(), Alert.AlertType.INFORMATION, "Password Changed",
                "✓ Password changed", player.getUsername() + " can now log in with the new password.",
                "OK", "OK");
        if (fromForgotPassword) {
            controls.lock();
        }
        whenDone.run();
    }

    // ---------- Helpers ----------

    /**
     * Makes a line like "Step 1 of 2: pick the player..." with the first part in bold.
     *
     * @param boldPart  the bold start
     * @param plainPart the rest of the sentence
     * @return the line
     */
    private static TextFlow stepText(String boldPart, String plainPart) {
        return new TextFlow(stepPieces(boldPart, plainPart));
    }

    /**
     * Makes the two pieces of a step line: a bold start and plain text.
     *
     * @param boldPart  the bold start
     * @param plainPart the rest of the sentence
     * @return the two pieces
     */
    private static Text[] stepPieces(String boldPart, String plainPart) {
        Text bold = new Text(boldPart);
        bold.getStyleClass().addAll("step-text", "step-text-bold");
        Text plain = new Text(plainPart);
        plain.getStyleClass().add("step-text");
        return new Text[] {bold, plain};
    }

    /**
     * Hides a box's error as soon as the parent types in it again.
     *
     * @param field the box
     * @param error its error label
     */
    private static void clearErrorWhenTyping(TextInputControl field, Label error) {
        field.textProperty().addListener((obs, old, now) -> {
            if (!now.isEmpty()) {
                UiKit.showFieldError(field, error, null);
            }
        });
    }
}
