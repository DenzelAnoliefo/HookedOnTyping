package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests PIN checks and actions available to a parent.
 *
 * @author Arnav Gandhi
 */
class ParentalControlsTest {

    private TestStorage storage;
    private AccountManager manager;
    private PlayerAccount player;
    private ParentalControls controls;

    /** Makes a player and locked parental controls. */
    @BeforeEach
    void setUp() {
        storage = new TestStorage();
        manager = new AccountManager(storage);
        player = manager.createAccount("Sam", "fish123");
        controls = new ParentalControls(manager);
    }

    /** Sets a PIN and checks locking and unlocking. */
    @Test
    void testPIN() {
        assertFalse(controls.hasPIN());
        assertFalse(controls.verifyPIN("1234"));
        controls.setPIN("1234");
        assertTrue(controls.hasPIN());
        assertTrue(controls.isUnlocked());
        controls.lock();
        assertFalse(controls.verifyPIN("0000"));
        assertTrue(controls.verifyPIN("1234"));
        controls.setPIN("12345678");
        assertFalse(controls.verifyPIN("1234"));
        assertTrue(controls.verifyPIN("12345678"));
    }

    /** Rejects PINs outside the allowed format. */
    @Test
    void testInvalidPIN() {
        for (String pin : new String[]{"123", "123456789", "abcd", null}) {
            assertThrows(IllegalArgumentException.class, () -> controls.setPIN(pin));
        }
        assertFalse(controls.hasPIN());
    }

    /** Parental actions require the controls to be unlocked. */
    @Test
    void testLocked() {
        controls.setPIN("1234");
        controls.lock();
        assertThrows(IllegalStateException.class, () -> controls.setPIN("5678"));
        assertThrows(IllegalStateException.class, () -> controls.resetPassword(player, "newpass"));
        assertThrows(IllegalStateException.class, () -> controls.resetTypingStatistics(player));
        assertThrows(IllegalStateException.class, () -> controls.restrictGlobalHighScores());
        assertThrows(IllegalStateException.class, () -> controls.viewWpmProgress(player));
    }

    /** A valid reset replaces the old password. */
    @Test
    void testResetPassword() {
        controls.setPIN("1234");
        assertTrue(controls.resetPassword(player, "newpass", "newpass"));
        assertTrue(player.verifyPassword("newpass"));
        assertFalse(player.verifyPassword("fish123"));
    }

    /** Rejects invalid passwords and unmanaged accounts. */
    @Test
    void testInvalidReset() {
        controls.setPIN("1234");
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(player, "newpass", "different"));
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(player, "abc"));
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(null, "newpass"));
        assertTrue(player.verifyPassword("fish123"));
    }

    /** Keeps the old password if saving fails. */
    @Test
    void testPasswordSaveFailure() {
        controls.setPIN("1234");
        storage.failSave = true;
        assertFalse(controls.resetPassword(player, "newpass"));
        assertTrue(player.verifyPassword("fish123"));
    }

    /** Resets only the selected player statistics. */
    @Test
    void testResetStats() {
        controls.setPIN("1234");
        player.getTypingStatistics().recordKey(true);
        PlayerAccount other = manager.createAccount("Other", "fish123");
        other.getTypingStatistics().recordKey(true);
        controls.resetTypingStatistics(player);
        assertFalse(player.getTypingStatistics().hasData());
        assertTrue(other.getTypingStatistics().hasData());
        assertSame(player.getSavedProgress(), controls.viewWpmProgress(player));
    }

    /** Keeps the previous statistics if saving fails. */
    @Test
    void testStatsSaveFailure() {
        controls.setPIN("1234");
        player.getTypingStatistics().recordKey(true);
        storage.failSave = true;
        assertThrows(IllegalStateException.class, () -> controls.resetTypingStatistics(player));
        assertEquals(1, player.getTypingStatistics().getCorrectChars());
    }

    /** Restores the default leaderboard. */
    @Test
    void testResetScores() {
        controls.setPIN("1234");
        manager.recordStageScore(player, 1, 400);
        controls.restrictGlobalHighScores();
        assertEquals(5, manager.getLeaderboard().getTopEntries(10).size());
        assertEquals(180, manager.getLeaderboard().getTopEntries(1).get(0).getScore());
    }

    /** Changes the rule and rejects invalid regexes. */
    @Test
    void testPasswordRule() {
        controls.setPIN("1234");
        controls.setPasswordComplexity("^.{6,}$");
        assertEquals("^.{6,}$", controls.getPasswordComplexity());
        assertThrows(IllegalArgumentException.class, () -> controls.setPasswordComplexity("["));
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(player, "abcd"));
    }

    /** A PIN is not changed when storage fails. */
    @Test
    void testPINSaveFailure() {
        controls.setPIN("1234");
        storage.failSave = true;
        assertThrows(IllegalStateException.class, () -> controls.setPIN("5678"));
        assertTrue(controls.verifyPIN("1234"));
    }
}
