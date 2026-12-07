package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests how the best score for a stage is kept.
 *
 * @author Arnav Gandhi
 */
class LevelHighScoreTest {

    private LevelHighScore highScore;

    /** Starts with a score of 100. */
    @BeforeEach
    void setUp() { highScore = new LevelHighScore(1, 100); }

    /** A lower score is ignored. */
    @Test
    void testLowerScore() {
        highScore.updateScore(99);
        assertEquals(100, highScore.getScore());
    }

    /** An equal score leaves the record alone. */
    @Test
    void testEqualScore() {
        highScore.updateScore(100);
        assertEquals(100, highScore.getScore());
    }

    /** A higher score replaces the old one. */
    @Test
    void testHigherScore() {
        highScore.updateScore(101);
        assertEquals(101, highScore.getScore());
    }

    /** Keeps the best score over multiple attempts. */
    @Test
    void testMultipleUpdates() {
        highScore.updateScore(200);
        assertEquals(200, highScore.getScore());
        highScore.updateScore(150);
        assertEquals(200, highScore.getScore());
        highScore.updateScore(250);
        assertEquals(250, highScore.getScore());
        assertEquals(1, highScore.getLevelNumber());
    }
}
