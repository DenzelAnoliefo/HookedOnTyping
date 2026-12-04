package hookedontyping.ui;

import hookedontyping.model.ParentalControls;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.function.Supplier;

/**
 * The Enter Parental PIN screen (wireframes W4, W4a). It's the one locked
 * door in front of everything players aren't allowed to do: Create Account,
 * Forgot Password and Parent/Teacher Controls all come through here.
 *
 * <p>Whoever opens it says what the PIN is for (shown in the message) and
 * which screen comes next. A correct PIN replaces this screen with the next
 * one, so Back from there doesn't come back to the PIN box. A wrong PIN
 * outlines the box in red, shows a message and clears it (W4a). There's no
 * limit on tries.</p>
 *
 * <p>The game comes with a preset PIN (see AppContext.PARENTAL_PIN). If there
 * ever was no PIN, this screen would ask the parent to choose one and type
 * it twice instead.</p>
 *
 * <p>Example, from a button on another screen:</p>
 * <pre>
 * screens.show(new ParentalPinScreen(screens, "to open Parent/Teacher Controls",
 *         () -&gt; new ParentControlsScreen(screens)));
 * </pre>
 *
 * <p>The screen that comes next is responsible for calling
 * parentalControls.lock() when the parent leaves the protected area.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class ParentalPinScreen extends BaseScreen {

    private final String purpose;
    private final Supplier<Screen> next;
    private final ParentalControls controls;
    private final boolean firstTime;

    private final PasswordField pinField = new PasswordField();
    private final PasswordField confirmField = new PasswordField();
    private final Label pinError = UiKit.fieldError();
    private final Label confirmError = UiKit.fieldError();

    /**
     * Makes the PIN screen.
     *
     * @param screens the screen manager
     * @param purpose what the PIN unlocks, finishing the sentence "A parent or
     *                teacher needs to enter the PIN ...", for example
     *                "to create a new player account"
     * @param next    makes the screen to open after a correct PIN
     */
    public ParentalPinScreen(ScreenManager screens, String purpose, Supplier<Screen> next) {
        super(screens, "Enter Parental PIN", true);
        this.purpose = purpose;
        this.next = next;
        this.controls = screens.getContext().getParentalControls();
        this.firstTime = !controls.hasPIN();
        setFooterText(FORM_FOOTER);
    }

    /**
     * Builds the lock picture, the message and the PIN box.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Text start = new Text(firstTime
                ? "No parental PIN has been set yet. A parent or teacher should choose a PIN (4 to 8 numbers) "
                : "A parent or teacher needs to enter the PIN ");
        Text bold = new Text(purpose);
        bold.setStyle("-fx-font-weight: bold;");
        Text end = new Text(".");
        for (Text t : new Text[] {start, bold, end}) {
            t.getStyleClass().add("pin-message");
        }
        TextFlow message = new TextFlow(start, bold, end);
        message.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        message.setMaxWidth(420);

        pinField.setAccessibleText(firstTime ? "New PIN" : "PIN");
        pinField.textProperty().addListener((obs, old, now) -> {
            if (!now.isEmpty()) {
                UiKit.showFieldError(pinField, pinError, null);
            }
        });
        confirmField.setAccessibleText("Re-enter PIN");
        confirmField.textProperty().addListener((obs, old, now) -> {
            if (!now.isEmpty()) {
                UiKit.showFieldError(confirmField, confirmError, null);
            }
        });

        Button enter = UiKit.primaryButton(firstTime ? "Set PIN" : "Enter", firstTime ? 'S' : 'E');
        enter.setDefaultButton(true);
        enter.setOnAction(e -> submit());
        addShortcut(firstTime ? KeyCode.S : KeyCode.E, enter);

        VBox form = new VBox(6, UiKit.fieldLabel(firstTime ? "New PIN" : "PIN", pinField), pinField, pinError);
        if (firstTime) {
            form.getChildren().addAll(UiKit.fieldLabel("Re-enter PIN", confirmField), confirmField, confirmError);
        }
        form.getStyleClass().add("form");

        enter.setMaxWidth(420);
        VBox page = new VBox(18, lockIcon(), message, form, enter);
        page.setAlignment(Pos.TOP_CENTER);
        page.setMaxWidth(420);
        VBox outer = new VBox(page);
        outer.setAlignment(Pos.TOP_CENTER);
        outer.setStyle("-fx-padding: 24 0 0 0;");
        return outer;
    }

    /** Puts the cursor in the PIN box. */
    @Override
    public void onShow() {
        pinField.requestFocus();
    }

    /** Checks the PIN, or sets it the first time, then opens the next screen. */
    private void submit() {
        String pin = pinField.getText().trim();
        if (pin.isEmpty()) {
            UiKit.showFieldError(pinField, pinError, "Please enter the PIN.");
            return;
        }
        if (firstTime) {
            setFirstPin(pin);
            return;
        }
        if (!controls.verifyPIN(pin)) {
            pinField.clear();
            UiKit.showFieldError(pinField, pinError, "Incorrect PIN. Please try again.");
            pinField.requestFocus();
            return;
        }
        screens.replace(next.get());
    }

    /**
     * Saves the first PIN after checking it's 4 to 8 numbers and typed the
     * same twice. setPIN() also unlocks the controls.
     *
     * @param pin the PIN typed in the first box
     */
    private void setFirstPin(String pin) {
        if (!ParentalControls.PIN_PATTERN.matcher(pin).matches()) {
            UiKit.showFieldError(pinField, pinError, ParentalControls.PIN_RULE_MESSAGE);
            return;
        }
        if (!pin.equals(confirmField.getText().trim())) {
            confirmField.clear();
            UiKit.showFieldError(confirmField, confirmError, "The PINs don't match. Please type the same PIN twice.");
            confirmField.requestFocus();
            return;
        }
        try {
            controls.setPIN(pin);
        } catch (IllegalStateException | IllegalArgumentException e) {
            Dialogs.error(screens.getWindow(), "PIN Not Saved", e.getMessage());
            return;
        }
        Dialogs.info(screens.getWindow(), "PIN Saved",
                "The parental PIN is set. You'll need it to create accounts, reset passwords "
                        + "and open Parent/Teacher Controls.");
        screens.replace(next.get());
    }

    /**
     * Draws the padlock picture above the message.
     *
     * @return the padlock
     */
    private static Node lockIcon() {
        SVGPath shackle = new SVGPath();
        shackle.setContent("M 8 22 L 8 14 A 14 14 0 0 1 36 14 L 36 22 L 30 22 L 30 14 A 8 8 0 0 0 14 14 L 14 22 Z");
        shackle.getStyleClass().add("lock-icon");
        Rectangle body = new Rectangle(2, 22, 40, 30);
        body.setArcWidth(8);
        body.setArcHeight(8);
        body.getStyleClass().add("lock-icon");
        Rectangle keyhole = new Rectangle(19, 31, 6, 12);
        keyhole.setArcWidth(4);
        keyhole.setArcHeight(4);
        keyhole.setStyle("-fx-fill: white;");
        javafx.scene.layout.Pane icon = new javafx.scene.layout.Pane(shackle, body, keyhole);
        icon.setMinSize(44, 54);
        icon.setMaxSize(44, 54);
        icon.setAccessibleText("Locked: for parents and teachers");
        return icon;
    }
}
