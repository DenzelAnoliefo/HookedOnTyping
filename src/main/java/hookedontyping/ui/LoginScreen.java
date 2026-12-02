package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

/**
 * The Login screen (wireframes W3, W3a, W3b): a username, a password, a big
 * Login button and a Forgot Password link.
 *
 * <p>A correct login opens the Player Screen. A wrong username or password
 * shows one message under the password and never says which one was wrong,
 * so nobody can find out which usernames exist (W3a). An empty box gets a
 * red outline and its own message (W3b).</p>
 *
 * <p>Forgot Password goes through the Parental PIN screen first and then to
 * Reset Password, which ends back here.</p>
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic) from
 * our design documents and wireframes.</p>
 *
 * @author Jawad Chams
 */
public class LoginScreen extends BaseScreen {

    /** Shown under the password when the login is wrong (W3a). */
    public static final String WRONG_LOGIN_MESSAGE = "Username or password is incorrect. Please try again.";

    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label usernameError = UiKit.fieldError();
    private final Label passwordError = UiKit.fieldError();

    /**
     * Makes the Login screen.
     *
     * @param screens the screen manager
     */
    public LoginScreen(ScreenManager screens) {
        super(screens, "Login", true);
        setFooterText(FORM_FOOTER);
    }

    /**
     * Builds the form.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Label logo = new Label("HookedOnTyping");
        logo.getStyleClass().add("login-logo");

        usernameField.setPromptText("Your username");
        usernameField.setAccessibleText("Username");
        passwordField.setPromptText("Your password");
        passwordField.setAccessibleText("Password");

        Button login = UiKit.primaryButton("Login", 'L');
        login.setDefaultButton(true);
        login.setOnAction(e -> tryLogin());

        Button forgot = UiKit.button("Forgot Password?", 'F');
        forgot.getStyleClass().add("link-button");
        forgot.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        forgot.setOnAction(e -> openForgotPassword());
        Label forgotNote = UiKit.hint("(a parent or teacher will need the parental PIN)");

        addShortcut(KeyCode.L, login);
        addShortcut(KeyCode.F, forgot);

        // Typing again hides the old message.
        usernameField.textProperty().addListener((obs, old, now) ->
                UiKit.showFieldError(usernameField, usernameError, null));
        passwordField.textProperty().addListener((obs, old, now) -> {
            if (!now.isEmpty()) {
                UiKit.showFieldError(passwordField, passwordError, null);
            }
        });

        VBox form = new VBox(6,
                UiKit.fieldLabel("Username", usernameField), usernameField, usernameError,
                UiKit.fieldLabel("Password", passwordField), passwordField, passwordError);
        form.getStyleClass().add("form");

        VBox links = new VBox(2, forgot, forgotNote);
        links.setAlignment(Pos.CENTER);

        VBox page = new VBox(18, logo, form, login, links);
        page.setAlignment(Pos.TOP_CENTER);
        page.setMaxWidth(420);
        login.setMaxWidth(420);
        VBox outer = new VBox(page);
        outer.setAlignment(Pos.TOP_CENTER);
        outer.setStyle("-fx-padding: 24 0 0 0;");
        return outer;
    }

    /** Clears the form and puts the cursor in the username box. */
    @Override
    public void onShow() {
        passwordField.clear();
        UiKit.showFieldError(usernameField, usernameError, null);
        UiKit.showFieldError(passwordField, passwordError, null);
        usernameField.requestFocus();
    }

    /**
     * Checks the boxes and tries to log in. Empty boxes get their own
     * message (W3b); a wrong login gets one shared message (W3a).
     */
    private void tryLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        boolean missing = false;
        if (username.isEmpty()) {
            UiKit.showFieldError(usernameField, usernameError, "Please enter your username.");
            missing = true;
        }
        if (password.isEmpty()) {
            UiKit.showFieldError(passwordField, passwordError, "Please enter your password.");
            missing = true;
        }
        if (missing) {
            (username.isEmpty() ? usernameField : passwordField).requestFocus();
            return;
        }

        PlayerAccount account = context.getAccountManager().login(username, password);
        if (account == null) {
            // No red outline here, so it doesn't hint which box was wrong.
            passwordField.clear();
            UiKit.showFieldError(passwordError, WRONG_LOGIN_MESSAGE);
            passwordField.requestFocus();
            return;
        }

        context.setCurrentPlayer(account);
        usernameField.clear();
        // Replace, so Back from the Player Screen doesn't return to Login.
        screens.replace(new PlaceholderScreen(screens, "Player Screen", "W8", "Vincent"));
        screens.showCornerMessage("Welcome, " + account.getUsername() + "!");
    }

    /**
     * Opens Forgot Password: the Parental PIN first, then Reset Password
     * (Juvan's W6), which should return to this Login screen when done.
     */
    private void openForgotPassword() {
        screens.show(new ParentalPinScreen(screens, "to reset a player's password",
                () -> new PlaceholderScreen(screens, "Reset Password", "W6, W7", "Juvan")));
    }
}
