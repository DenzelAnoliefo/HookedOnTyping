package hookedontyping.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

/**
 * Switches between screens. It keeps a history so Back (or Esc) returns to
 * the screen before, like the arrows on our screen flow diagram.
 *
 * <p>How screens use it:</p>
 * <ul>
 *   <li>show(screen): open a new screen on top. Back returns here.</li>
 *   <li>replace(screen): swap the current screen, for example Login to
 *       Player Screen, so Back doesn't go back to Login.</li>
 *   <li>back(): go to the previous screen.</li>
 *   <li>resetTo(screen): clear the history, for example after logging out
 *       to the Main Menu.</li>
 *   <li>showSavedMessage(): the "Progress saved" note in the bottom right
 *       corner (W1c).</li>
 * </ul>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class ScreenManager {

    private final Stage window;
    private final AppContext context;
    private final Deque<Screen> history = new ArrayDeque<>();
    private final StackPane screenLayer = new StackPane();
    private final Label savedMessage = new Label();
    private final SequentialTransition savedAnimation;

    /**
     * Sets up the screen manager inside the game window.
     *
     * @param window  the game window
     * @param scene   the window's scene (its root must be a StackPane)
     * @param context the shared game objects
     */
    public ScreenManager(Stage window, Scene scene, AppContext context) {
        this.window = window;
        this.context = context;

        StackPane root = (StackPane) scene.getRoot();
        savedMessage.getStyleClass().add("saved-message");
        savedMessage.setVisible(false);
        savedMessage.setMouseTransparent(true);
        StackPane.setAlignment(savedMessage, Pos.BOTTOM_RIGHT);
        root.getChildren().setAll(screenLayer, savedMessage);

        FadeTransition in = new FadeTransition(Duration.millis(200), savedMessage);
        in.setFromValue(0);
        in.setToValue(1);
        FadeTransition out = new FadeTransition(Duration.millis(400), savedMessage);
        out.setFromValue(1);
        out.setToValue(0);
        savedAnimation = new SequentialTransition(in, new PauseTransition(Duration.seconds(2)), out);
        savedAnimation.setOnFinished(e -> savedMessage.setVisible(false));

        // Esc works the same on every screen.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE && current() != null) {
                event.consume();
                current().onEscape(this);
            }
        });
    }

    /**
     * Opens a screen on top of the current one.
     *
     * @param screen the screen to open
     */
    public void show(Screen screen) {
        hideCurrent();
        history.push(screen);
        display(screen);
    }

    /**
     * Swaps the current screen for another one, so Back skips the old one.
     *
     * @param screen the screen to show instead
     */
    public void replace(Screen screen) {
        hideCurrent();
        if (!history.isEmpty()) {
            history.pop();
        }
        history.push(screen);
        display(screen);
    }

    /**
     * Goes back to the previous screen. Does nothing on the first screen
     * (the Main Menu), so the player can never end up on a blank window.
     */
    public void back() {
        if (history.size() <= 1) {
            return;
        }
        hideCurrent();
        history.pop();
        display(history.peek());
    }

    /**
     * Clears the history and shows one screen, for example the Main Menu
     * after logging out.
     *
     * @param screen the screen to show
     */
    public void resetTo(Screen screen) {
        hideCurrent();
        history.clear();
        history.push(screen);
        display(screen);
    }

    /**
     * Opens a screen that isn't built yet, so the button still does
     * something visible (spec 3.2.15). Delete these calls as real screens
     * get finished.
     *
     * @param title     the screen's name
     * @param wireframe which wireframe it comes from, for example "W3"
     * @param owner     who is building it
     */
    public void showPlaceholder(String title, String wireframe, String owner) {
        show(new PlaceholderScreen(this, title, wireframe, owner));
    }

    /**
     * Shows "Progress saved" in the bottom right corner for a couple of
     * seconds. Only call this after a save actually returned true.
     */
    public void showSavedMessage() {
        showCornerMessage("Progress saved");
    }

    /**
     * Shows a short note in the bottom right corner for a couple of seconds.
     *
     * @param text what to show
     */
    public void showCornerMessage(String text) {
        savedMessage.setText("✓ " + text);
        savedMessage.setVisible(true);
        savedAnimation.playFromStart();
    }

    /**
     * Gets the screen being shown.
     *
     * @return the current screen, or null before the first one is shown
     */
    public Screen current() {
        return history.peek();
    }

    /**
     * Checks if there's a screen to go back to.
     *
     * @return true if back() would do something
     */
    public boolean canGoBack() {
        return history.size() > 1;
    }

    /**
     * Gets the shared game objects.
     *
     * @return the app context
     */
    public AppContext getContext() {
        return context;
    }

    /**
     * Gets the game window, for dialogs that need an owner.
     *
     * @return the window
     */
    public Stage getWindow() {
        return window;
    }

    /**
     * Makes a screen only when it's needed. Handy for buttons:
     * button.setOnAction(e -> screens.show(() -> new LoginScreen(screens)));
     *
     * @param maker makes the screen
     */
    public void show(Supplier<Screen> maker) {
        show(maker.get());
    }

    /** Tells the current screen it's being covered. */
    private void hideCurrent() {
        Screen current = current();
        if (current != null) {
            current.onHide();
        }
    }

    /**
     * Puts a screen in the window and tells it it's showing.
     *
     * @param screen the screen to display
     */
    private void display(Screen screen) {
        screenLayer.getChildren().setAll(screen.getView());
        window.setTitle("HookedOnTyping - " + screen.getTitle());
        screen.onShow();
    }
}
