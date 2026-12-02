package hookedontyping.model;

/**
 * Where a stage is: the countdown, playing, or over (complete, failed or quit).
 * Pausing is a separate flag in Game, not a state.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public enum GameState {
    COUNTDOWN, PLAYING, COMPLETE, FAILED, QUIT
}
