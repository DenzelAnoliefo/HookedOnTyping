package hookedontyping.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PlayerAccount}.
 *
 * <p>Parts of this file were drafted with Claude (Anthropic) and then
 * reviewed and edited by us.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
class PlayerAccountTest {

    /** Account under test, password "fish123". */
    private PlayerAccount account;

    /** Creates a fresh account before each test. */
    @BeforeEach
    void setUp() {
        account = new PlayerAccount("sam", PasswordHasher.hash("fish123"));
    }

    /** A new account has every owned part created and no high scores. */
    @Test
    void newAccountHasDefaults() {
        assertEquals("sam", account.getUsername());
        assertNotNull(account.getSettings());
        assertNotNull(account.getSavedProgress());
        assertNotNull(account.getTypingStatistics());
        assertNotNull(account.getCollectionBook());
        assertTrue(account.getLevelHighScores().isEmpty());
        assertEquals(0, account.getHighestScore());
        assertNull(account.getBestLevelHighScore());
    }

    /** Blank or null constructor values are rejected. */
    @Test
    void constructorRejectsBlankValues() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount(" ", "hash"));
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount(null, "hash"));
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount("sam", ""));
        assertThrows(IllegalArgumentException.class, () -> new PlayerAccount("sam", null));
    }

    /** The plain password is never stored. */
    @Test
    void passwordIsStoredAsHash() {
        assertNotEquals("fish123", account.getPasswordHash());
        assertEquals(64, account.getPasswordHash().length());
    }

    /** Only the correct password verifies. */
    @Test
    void verifyPasswordChecksCorrectly() {
        assertTrue(account.verifyPassword("fish123"));
        assertFalse(account.verifyPassword("Fish123"));
        assertFalse(account.verifyPassword(""));
        assertFalse(account.verifyPassword(null));
    }

    /** After an update only the new password works. */
    @Test
    void updatePasswordReplacesOldPassword() {
        account.updatePassword("newpass");
        assertTrue(account.verifyPassword("newpass"));
        assertFalse(account.verifyPassword("fish123"));
    }

    /** Blank new passwords are rejected and the old one still works. */
    @Test
    void updatePasswordRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> account.updatePassword("  "));
        assertThrows(IllegalArgumentException.class, () -> account.updatePassword(null));
        assertTrue(account.verifyPassword("fish123"));
    }

    /** A higher score replaces a level's record; a lower one does not. */
    @Test
    void levelHighScoreKeepsBest() {
        account.updateLevelHighScore(1, 100);
        account.updateLevelHighScore(1, 80);
        assertEquals(100, account.getLevelHighScore(1));
        account.updateLevelHighScore(1, 150);
        assertEquals(150, account.getLevelHighScore(1));
        assertEquals(1, account.getLevelHighScores().size());
    }

    /** Highest score is the best across all levels. */
    @Test
    void highestScoreAcrossLevels() {
        account.updateLevelHighScore(1, 120);
        account.updateLevelHighScore(2, 300);
        account.updateLevelHighScore(3, 90);
        assertEquals(300, account.getHighestScore());
        assertEquals(2, account.getBestLevelHighScore().getLevelNumber());
        assertEquals(0, account.getLevelHighScore(4));
    }

    /** Out-of-range level numbers and scores are rejected. */
    @Test
    void levelHighScoreRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> account.updateLevelHighScore(0, 10));
        assertThrows(IllegalArgumentException.class, () -> account.updateLevelHighScore(1, -1));
        assertTrue(account.getLevelHighScores().isEmpty());
    }

    /** Resetting statistics keeps high scores and progress. */
    @Test
    void resetTypingStatisticsKeepsProgress() {
        account.updateLevelHighScore(1, 200);
        SavedProgress progress = account.getSavedProgress();
        TypingStatistics before = account.getTypingStatistics();
        before.recordKey(true);

        account.resetTypingStatistics();

        assertNotSame(before, account.getTypingStatistics());
        assertEquals(0, account.getTypingStatistics().getErrors());
        assertEquals(200, account.getHighestScore());
        assertSame(progress, account.getSavedProgress());
    }

    /** The high score list cannot be changed from outside. */
    @Test
    void levelHighScoreListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> account.getLevelHighScores().add(new LevelHighScore(1, 1)));
    }
}
