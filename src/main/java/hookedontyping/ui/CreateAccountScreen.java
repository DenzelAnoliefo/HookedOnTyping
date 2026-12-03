package hookedontyping.ui;

import hookedontyping.model.AccountManager;
import hookedontyping.model.PlayerAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The Create Account screen (wireframes W5, W5a, W5b, W5c). It's behind the
 * Parental PIN, so it shows the Parent/Teacher tag.
 *
 * <p>It asks for a username and a password typed twice. Every problem gets
 * its own message under its own box so the parent can fix everything at
 * once, and nothing is saved until every box is right (W5a, W5b). Success
 * shows an "Account created" pop-up (W5c) and returns to where the parent
 * started: the Main Menu or Parent/Teacher Controls.</p>
 *
 * <p>Opened from the Main Menu (through the PIN), it locks the parental
 * controls again when the parent leaves. Parent/Teacher Controls should
 * open it with lockWhenDone set to false, since the parent is still in the
 * protected area.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class CreateAccountScreen extends BaseScreen {

    private static final String FILL_IN = "Please fill in this field.";

    private final boolean lockWhenDone;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final PasswordField confirmField = new PasswordField();
    private final Label usernameError = UiKit.fieldError();
    private final Label passwordError = UiKit.fieldError();
    private final Label confirmError = UiKit.fieldError();

    /**
     * Makes the Create Account screen.
     *
     * @param screens      the screen manager
     * @param lockWhenDone true to lock the parental controls when leaving
     *                     (opened from the Main Menu), false if opened from
     *                     Parent/Teacher Controls
     */
    public CreateAccountScreen(ScreenManager screens, boolean lockWhenDone) {
        super(screens, "Create Account", true);
        this.lockWhenDone = lockWhenDone;
        setFooterText(FORM_FOOTER);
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
     * Builds the form and the "New players start with" box.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        usernameField.setAccessibleText("Username");
        passwordField.setAccessibleText("Password");
        confirmField.setAccessibleText("Re-enter Password");
        clearErrorWhenTyping(usernameField, usernameError);
        clearErrorWhenTyping(passwordField, passwordError);
        clearErrorWhenTyping(confirmField, confirmError);

        Button create = UiKit.primaryButton("Create Account", 'C');
        create.setDefaultButton(true);
        create.setMaxWidth(Double.MAX_VALUE);
        create.setOnAction(e -> tryCreate());
        addShortcut(KeyCode.C, create);

        VBox form = new VBox(6,
                UiKit.fieldLabel("Username", usernameField), usernameField, usernameError,
                UiKit.hint("letters and numbers only (up to 20)"),
                UiKit.fieldLabel("Password", passwordField), passwordField, passwordError,
                UiKit.hint("at least 4 characters, no spaces"),
                UiKit.fieldLabel("Re-enter Password", confirmField), confirmField, confirmError);
        VBox left = new VBox(18, form, create);
        left.getStyleClass().add("form");

        Label infoTitle = new Label("New players start with");
        infoTitle.getStyleClass().add("info-box-title");
        VBox info = new VBox(6, infoTitle,
                new Label("• stage 1 of Sunny Shore unlocked"),
                new Label("• 0 coins and basic equipment"),
                new Label("• an empty Fish Collection Book"),
                new Label("• no typing statistics yet"));
        info.getStyleClass().add("info-box");
        info.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        HBox page = new HBox(40, left, info);
        page.setAlignment(Pos.TOP_CENTER);
        page.setStyle("-fx-padding: 24 0 0 0;");
        return page;
    }

    /** Starts with an empty form and the cursor in the username box. */
    @Override
    public void onShow() {
        usernameField.requestFocus();
    }

    /**
     * Going back locks the parental controls if this was opened from the
     * Main Menu.
     *
     * @param screens the screen manager
     */
    @Override
    public void onEscape(ScreenManager screens) {
        leave();
    }

    /**
     * Checks every box, shows every problem at once, and only then creates
     * and saves the account.
     */
    private void tryCreate() {
        AccountManager manager = context.getAccountManager();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmField.getText();

        String userProblem = null;
        if (username.isEmpty()) {
            userProblem = FILL_IN;
        } else if (!AccountManager.USERNAME_PATTERN.matcher(username).matches()) {
            userProblem = AccountManager.USERNAME_RULE_MESSAGE;
        } else if (manager.findAccount(username) != null) {
            userProblem = "That username is already taken.";
        }
        String passwordProblem = password.isEmpty() ? FILL_IN : null;
        String confirmProblem = null;
        if (confirm.isEmpty()) {
            confirmProblem = FILL_IN;
        } else if (!confirm.equals(password)) {
            confirmProblem = "The passwords do not match.";
            confirmField.clear();
        }

        UiKit.showFieldError(usernameField, usernameError, userProblem);
        UiKit.showFieldError(passwordField, passwordError, passwordProblem);
        UiKit.showFieldError(confirmField, confirmError, confirmProblem);
        if (userProblem != null || passwordProblem != null || confirmProblem != null) {
            focusFirstProblem(userProblem, passwordProblem);
            return;
        }

        PlayerAccount account;
        try {
            account = manager.createAccount(username, password, confirm);
        } catch (IllegalArgumentException e) {
            // Left over: the password breaks the password rule.
            showModelProblem(e.getMessage());
            return;
        } catch (IllegalStateException e) {
            Dialogs.error(screens.getWindow(), "Account Not Saved", e.getMessage());
            return;
        }

        Dialogs.choose(screens.getWindow(), javafx.scene.control.Alert.AlertType.INFORMATION,
                "Account Created", "✓ Account created",
                account.getUsername() + " can now log in with their username and password.", "OK", "OK");
        leave();
    }

    /**
     * Puts a message from AccountManager under the box it's about.
     *
     * @param message the exception's message
     */
    private void showModelProblem(String message) {
        if (AccountManager.USERNAME_RULE_MESSAGE.equals(message) || message.contains("username")) {
            UiKit.showFieldError(usernameField, usernameError, message);
            usernameField.requestFocus();
        } else if (AccountManager.PASSWORD_MISMATCH_MESSAGE.equals(message)) {
            UiKit.showFieldError(confirmField, confirmError, message);
            confirmField.requestFocus();
        } else {
            UiKit.showFieldError(passwordField, passwordError, message);
            passwordField.requestFocus();
        }
    }

    /**
     * Moves the cursor to the first box with a problem.
     *
     * @param userProblem     the username problem, or null
     * @param passwordProblem the password problem, or null
     */
    private void focusFirstProblem(String userProblem, String passwordProblem) {
        if (userProblem != null) {
            usernameField.requestFocus();
        } else if (passwordProblem != null) {
            passwordField.requestFocus();
        } else {
            confirmField.requestFocus();
        }
    }

    /**
     * Hides a box's error as soon as the parent types in it again.
     *
     * @param field the box
     * @param error its error label
     */
    private static void clearErrorWhenTyping(javafx.scene.control.TextInputControl field, Label error) {
        field.textProperty().addListener((obs, old, now) -> {
            if (!now.isEmpty()) {
                UiKit.showFieldError(field, error, null);
            }
        });
    }

    /** Goes back, locking the parental controls first if needed. */
    private void leave() {
        if (lockWhenDone) {
            context.getParentalControls().lock();
        }
        screens.back();
    }
}
