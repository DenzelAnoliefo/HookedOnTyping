package hookedontyping.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.HashMap;
import java.util.Map;

/**
 * The starting point for every screen. It gives each screen the same
 * layout: a header with a Back button and the screen's name, the screen's
 * own content in the middle, and the shortcut hint at the bottom (like the
 * footer on every wireframe).
 *
 * <p>To make a screen, extend this and fill in buildContent(). Add keyboard
 * shortcuts with addShortcut(). Example:</p>
 * <pre>
 * public class HighScoresScreen extends BaseScreen {
 *     public HighScoresScreen(ScreenManager screens) {
 *         super(screens, "High Scores", true);
 *     }
 *     protected Node buildContent() {
 *         ... build and return the layout ...
 *     }
 * }
 * </pre>
 *
 * <p>Keys that work on every screen: Tab and the arrow keys move between
 * controls, Enter presses the selected button, Esc goes back, and the
 * underlined letter (or Alt + the letter while typing in a box) presses
 * that button.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public abstract class BaseScreen implements Screen {

    /** The usual footer text. Screens can change it with setFooterText(). */
    public static final String DEFAULT_FOOTER =
            "Tab or arrow keys = move   |   Enter = select   |   underlined letter = shortcut   |   Esc = back";

    /** Footer for screens with text boxes, where plain letters type instead. */
    public static final String FORM_FOOTER =
            "Esc = Back   |   Tab = move   |   Enter = select   |   Alt + underlined letter = shortcut";

    /** Width of each side of the header, so the title stays centred. */
    private static final double SIDE_WIDTH = 180;

    /** The screen manager, for moving to other screens. */
    protected final ScreenManager screens;

    /** The shared game objects. */
    protected final AppContext context;

    private final String title;
    private final boolean hasBackButton;
    private final Map<KeyCode, Button> shortcuts = new HashMap<>();
    private final Label footer = new Label(DEFAULT_FOOTER);
    private BorderPane root;

    /**
     * Sets up the screen. The layout itself is built the first time the
     * screen is shown.
     *
     * @param screens       the screen manager
     * @param title         the screen's name, shown in the header and title bar
     * @param hasBackButton true to show a Back button in the header
     */
    protected BaseScreen(ScreenManager screens, String title, boolean hasBackButton) {
        this.screens = screens;
        this.context = screens.getContext();
        this.title = title;
        this.hasBackButton = hasBackButton;
    }

    /**
     * Builds the middle part of the screen. Called once.
     *
     * @return the screen's content
     */
    protected abstract Node buildContent();

    /**
     * Builds the header. The default has a Back button on the left and the
     * title in the middle. Screens with their own header (like the Main
     * Menu) can override this and return null.
     *
     * @return the header, or null for none
     */
    protected Node buildHeader() {
        Label heading = new Label(title);
        heading.getStyleClass().add("screen-title");

        // Both sides get the same fixed width so the title stays centred.
        HBox leftSide = new HBox();
        HBox rightSide = new HBox();
        leftSide.setAlignment(Pos.CENTER_LEFT);
        rightSide.setAlignment(Pos.CENTER_RIGHT);
        for (HBox side : new HBox[] {leftSide, rightSide}) {
            side.setMinWidth(SIDE_WIDTH);
            side.setPrefWidth(SIDE_WIDTH);
        }
        if (hasBackButton) {
            Button back = UiKit.button("< Back", (char) 0);
            back.setMaxWidth(Region.USE_PREF_SIZE);
            back.getStyleClass().add("back-button");
            back.setOnAction(e -> onEscape(screens));
            leftSide.getChildren().add(back);
        }
        Node right = buildHeaderRight();
        if (right != null) {
            rightSide.getChildren().add(right);
        }

        Region spaceLeft = new Region();
        Region spaceRight = new Region();
        HBox.setHgrow(spaceLeft, Priority.ALWAYS);
        HBox.setHgrow(spaceRight, Priority.ALWAYS);
        HBox header = new HBox(leftSide, spaceLeft, heading, spaceRight, rightSide);
        header.getStyleClass().add("screen-header");
        header.setAlignment(Pos.CENTER);
        header.setFillHeight(false);
        return header;
    }

    /**
     * What goes on the right side of the header, for example the coin count
     * or the Parent/Teacher tag. Override it to add something there.
     *
     * @return the node to show, or null for nothing
     */
    protected Node buildHeaderRight() {
        return null;
    }

    /**
     * Makes the "Parent/Teacher" tag that every screen behind the PIN shows
     * in its header (wireframes W5, W6, W13). Return it from
     * buildHeaderRight().
     *
     * @return the tag
     */
    protected static Node parentTeacherTag() {
        Label tag = new Label("Parent/Teacher");
        tag.getStyleClass().add("header-tag");
        return tag;
    }

    /**
     * Makes a letter key press a button. Works when the player isn't typing
     * in a text box; inside a text box they hold Alt with the letter.
     *
     * @param key    the key, for example KeyCode.L
     * @param button the button to press
     */
    protected void addShortcut(KeyCode key, Button button) {
        shortcuts.put(key, button);
    }

    /**
     * Changes the hint at the bottom of the screen.
     *
     * @param text the new hint
     */
    protected void setFooterText(String text) {
        footer.setText(text);
    }

    /**
     * Builds the screen the first time and returns the same one after that.
     *
     * @return the screen's view
     */
    @Override
    public final Parent getView() {
        if (root == null) {
            root = new BorderPane();
            root.getStyleClass().add("screen");
            root.setTop(buildHeader());
            root.setCenter(buildContent());
            footer.getStyleClass().add("footer");
            footer.setMaxWidth(Double.MAX_VALUE);
            root.setBottom(footer);
            root.addEventHandler(KeyEvent.KEY_PRESSED, this::handleKey);
        }
        return root;
    }

    /**
     * Gets the screen's name.
     *
     * @return the title
     */
    @Override
    public String getTitle() {
        return title;
    }

    /**
     * Handles Enter on a focused button and the letter shortcuts.
     *
     * @param event the key press
     */
    private void handleKey(KeyEvent event) {
        Node focused = root.getScene() == null ? null : root.getScene().getFocusOwner();

        if (event.getCode() == KeyCode.ENTER && focused instanceof Button focusedButton) {
            focusedButton.fire();
            event.consume();
            return;
        }

        boolean typingInBox = focused instanceof TextInputControl;
        if (event.isControlDown() || event.isMetaDown() || (typingInBox && !event.isAltDown())) {
            return;
        }
        Button button = shortcuts.get(event.getCode());
        if (button != null && !button.isDisabled() && button.isVisible()) {
            button.requestFocus();
            button.fire();
            event.consume();
        }
    }
}
