package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests passwords, scores and coins for a player.
 *
 * @author Arnav Gandhi
 */
class PlayerAccountTest {

    private PlayerAccount player;

    /** Makes a fresh player. */
    @BeforeEach
    void setUp() { player = new PlayerAccount("Sam", PasswordHasher.hash("fish123")); }

    /** Rejects empty usernames and hashes. */
    @Test
    void testInvalidAccount() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount("", "hash"));
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount("Sam", ""));
    }

    /** Checks the password before and after changing it. */
    @Test
    void testPassword() {
        assertTrue(player.verifyPassword("fish123"));
        assertFalse(player.verifyPassword("wrong"));
        player.updatePassword("newpass");
        assertTrue(player.verifyPassword("newpass"));
        assertFalse(player.verifyPassword("fish123"));
        assertThrows(IllegalArgumentException.class, () -> player.updatePassword(""));
    }

    /** Keeps a separate best score for each stage. */
    @Test
    void testScores() {
        assertEquals(0, player.getHighestScore());
        assertNull(player.getBestLevelHighScore());
        player.updateLevelHighScore(1, 150);
        player.updateLevelHighScore(1, 100);
        assertEquals(150, player.getLevelHighScore(1));
        player.updateLevelHighScore(1, 180);
        player.updateLevelHighScore(9, 250);
        assertEquals(180, player.getLevelHighScore(1));
        assertEquals(250, player.getHighestScore());
        assertEquals(9, player.getBestLevelHighScore().getLevelNumber());
        assertEquals(2, player.getLevelHighScores().size());
        assertEquals(0, player.getLevelHighScore(2));
    }

    /** Rejects invalid stages and negative scores. */
    @Test
    void testInvalidScore() {
        assertThrows(IllegalArgumentException.class, () -> player.updateLevelHighScore(0, 100));
        assertThrows(IllegalArgumentException.class, () -> player.updateLevelHighScore(10, 100));
        assertThrows(IllegalArgumentException.class, () -> player.updateLevelHighScore(1, -1));
    }

    /** Checks adding and spending the exact balance. */
    @Test
    void testCoins() {
        player.addCoins(100);
        player.addCoins(50);
        assertEquals(150, player.getCoins());
        assertTrue(player.spendCoins(150));
        assertEquals(0, player.getCoins());
    }

    /** An invalid purchase leaves the balance alone. */
    @Test
    void testInvalidCoins() {
        player.addCoins(100);
        assertFalse(player.spendCoins(101));
        assertFalse(player.spendCoins(-1));
        assertThrows(IllegalArgumentException.class, () -> player.addCoins(-1));
        assertEquals(100, player.getCoins());
    }

    /** Resets statistics without resetting other progress. */
    @Test
    void testResetStats() {
        player.getTypingStatistics().recordKey(true);
        player.addCoins(100);
        player.resetTypingStatistics();
        assertFalse(player.getTypingStatistics().hasData());
        assertEquals(100, player.getCoins());
    }
}
