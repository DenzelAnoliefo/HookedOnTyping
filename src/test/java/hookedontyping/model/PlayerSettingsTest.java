package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the sound and music settings.
 *
 * @author Arnav Gandhi
 */
class PlayerSettingsTest {

    private PlayerSettings settings;

    /** Starts with the default settings. */
    @BeforeEach
    void setUp() { settings = new PlayerSettings(); }

    /** Both settings start on. */
    @Test
    void testDefaultSettings() {
        assertTrue(settings.isSoundEnabled());
        assertTrue(settings.isMusicEnabled());
    }

    /** Sound can be changed without changing music. */
    @Test
    void testUpdateSound() {
        settings.updateSound(false);
        assertFalse(settings.isSoundEnabled());
        assertTrue(settings.isMusicEnabled());
        settings.updateSound(true);
        assertTrue(settings.isSoundEnabled());
    }

    /** Music can be changed without changing sound. */
    @Test
    void testUpdateMusic() {
        settings.updateMusic(false);
        assertFalse(settings.isMusicEnabled());
        assertTrue(settings.isSoundEnabled());
        settings.updateMusic(true);
        assertTrue(settings.isMusicEnabled());
    }
}
