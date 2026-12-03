package hookedontyping.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * The JavaFX application. It loads the saved data, opens a fixed-size
 * window and shows the Main Menu.
 *
 * <p>The window is a fixed 1280 x 720 and can't be resized, which the spec
 * allows (3.1.13), so every screen can be laid out for one size.</p>
 *
 * <p>Closing the window with its X goes through the same "Are you sure?"
 * question and save as the Exit button (W1a, W1b), except on screens that
 * handle it themselves (Gameplay, W10f).</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class HookedOnTypingApp extends Application {

    /** Window width in pixels. */
    public static final double WIDTH = 1280;

    /** Window height in pixels. */
    public static final double HEIGHT = 720;

    private ScreenManager screens;
    private AppContext context;

    /**
     * Gets the stylesheet's location so pop-ups can use it too.
     *
     * @return the stylesheet URL as text
     */
    public static String stylesheet() {
        return Objects.requireNonNull(HookedOnTypingApp.class.getResource("app.css"),
                "app.css is missing from src/main/resources/hookedontyping/ui").toExternalForm();
    }

    /**
     * Opens the window and shows the Main Menu.
     *
     * @param window the window JavaFX made for us
     */
    @Override
    public void start(Stage window) {
        try {
            context = new AppContext();
        } catch (IllegalStateException e) {
            Dialogs.error(null, "Can't Start HookedOnTyping",
                    "The game could not open its save folder (the \"data\" folder next to the game). "
                            + "Make sure the game is in a folder you're allowed to change, then try again.");
            Platform.exit();
            return;
        }

        Scene scene = new Scene(new StackPane(), WIDTH, HEIGHT);
        scene.getStylesheets().add(stylesheet());
        screens = new ScreenManager(window, scene, context);

        window.setScene(scene);
        window.setResizable(false);
        window.setOnCloseRequest(event -> {
            event.consume();
            Screen current = screens.current();
            if (current == null || !current.onWindowClose()) {
                exitGame(screens);
            }
        });

        screens.resetTo(new MainMenuScreen(screens));
        window.show();

        String startupMessage = context.takeStartupMessage();
        if (startupMessage != null) {
            Platform.runLater(() -> Dialogs.choose(window, Alert.AlertType.WARNING,
                    "Saved Data Problem", startupMessage, null, "OK", "OK"));
        }
    }

    /**
     * Asks "Are you sure you want to exit?" (W1a), saves, and closes. If the
     * save fails, the player can stay or exit without saving (W1b). The Exit
     * button on the Main Menu and the window's X both use this.
     *
     * @param screens the screen manager
     */
    public static void exitGame(ScreenManager screens) {
        Stage window = screens.getWindow();
        boolean sure = Dialogs.confirm(window, "Exit Game",
                "Are you sure you want to exit?",
                "Everything will be saved before the game closes.",
                "Yes", "No");
        if (!sure) {
            return;
        }
        if (screens.getContext().saveOnExit()) {
            Platform.exit();
            return;
        }
        int choice = Dialogs.choose(window, Alert.AlertType.ERROR, "Save Failed",
                "Some data could not be saved.",
                "If you exit now, recent changes will be lost. You can stay and try again later.",
                "Cancel", "Exit Without Saving", "Cancel");
        if (choice == 0) {
            Platform.exit();
        }
    }
}
