package hookedontyping.ui;

/**
 * Starts HookedOnTyping. This is the main class Maven runs (mvn javafx:run).
 *
 * <p>It's kept separate from HookedOnTypingApp on purpose: when the main
 * class extends javafx.application.Application, Java refuses to start it
 * from a plain classpath with "JavaFX runtime components are missing".
 * Starting from a class that doesn't extend Application avoids that on
 * Windows and macOS.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public final class Launcher {

    /** Nobody needs to make a Launcher object. */
    private Launcher() {
    }

    /**
     * Opens the game window.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        HookedOnTypingApp.launch(HookedOnTypingApp.class, args);
    }
}
