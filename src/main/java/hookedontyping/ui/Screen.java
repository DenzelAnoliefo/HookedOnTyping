package hookedontyping.ui;

import javafx.scene.Parent;

/**
 * One screen of the game (Main Menu, Login, Gameplay and so on). The
 * ScreenManager shows one Screen at a time.
 *
 * <p>Most screens should extend BaseScreen instead of using this directly,
 * since BaseScreen already adds the title bar, Back button and shortcut
 * footer.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public interface Screen {

    /**
     * Gets what this screen looks like. Called once, the first time the
     * screen is shown, and the same view is reused after that.
     *
     * @return the screen's top JavaFX node
     */
    Parent getView();

    /**
     * Gets the text shown in the window's title bar, for example
     * "Main Menu". The ScreenManager adds "HookedOnTyping - " in front.
     *
     * @return the screen's title
     */
    String getTitle();

    /**
     * Called every time the screen appears, including when the player comes
     * back to it with Back. Use it to refresh data (like stats that changed)
     * and to start animations.
     */
    default void onShow() {
    }

    /**
     * Called every time the screen is covered or left. Stop animations and
     * timers here so they don't keep using the computer (spec 3.2.17).
     */
    default void onHide() {
    }

    /**
     * Called when the player presses Esc. The default goes back one screen.
     * Gameplay overrides this to ask "Quit this stage?" instead (W10).
     *
     * @param screens the screen manager
     */
    default void onEscape(ScreenManager screens) {
        screens.back();
    }

    /**
     * Called when the player clicks the window's X. Return false to use the
     * normal "Are you sure you want to exit?" question (W1a). Gameplay
     * returns true and asks its own question instead (W10f).
     *
     * @return true if this screen handled the close itself
     */
    default boolean onWindowClose() {
        return false;
    }
}
