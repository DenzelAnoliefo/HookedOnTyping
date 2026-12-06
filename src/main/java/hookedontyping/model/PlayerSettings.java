package hookedontyping.model;

/**
 * Stores the player's sound and music preferences.
 *
 * @author Jawad Chams
 */
public class PlayerSettings {
    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    public boolean isSoundEnabled() { return soundEnabled; }
    public boolean isMusicEnabled() { return musicEnabled; }
    public void updateSound(boolean enabled) { soundEnabled = enabled; }
    public void updateMusic(boolean enabled) { musicEnabled = enabled; }
}
