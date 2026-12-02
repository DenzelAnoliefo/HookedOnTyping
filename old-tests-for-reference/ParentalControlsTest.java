package hookedontyping.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ParentalControls}.
 *
 * <p>Parts of this file were drafted with Claude (Anthropic) and then
 * reviewed and edited by us.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
class ParentalControlsTest {

    /** Test PIN. */
    private static final String PIN = "2212";

    /** Storage double. */
    private FakeStorage storage;

    /** Manager holding one player. */
    private AccountManager manager;

    /** The one player, password "fish123". */
    private PlayerAccount sam;

    /** Controls under test, with {@link #PIN} set and locked. */
    private ParentalControls controls;

    /** Builds a manager with one player and locked controls. */
    @BeforeEach
    void setUp() {
        storage = new FakeStorage();
        manager = new AccountManager(storage);
        sam = manager.createAccount("sam", "fish123");
        controls = new ParentalControls(manager, PasswordHasher.hash(PIN));
    }

    /** Null account manager is rejected. */
    @Test
    void constructorRejectsNullManager() {
        assertThrows(IllegalArgumentException.class, () -> new ParentalControls(null, null));
    }

    /** Controls start locked. */
    @Test
    void startsLocked() {
        assertFalse(controls.isUnlocked());
        assertTrue(controls.hasPIN());
    }

    /** Correct PIN unlocks; wrong PIN locks again. */
    @Test
    void verifyPinUnlocksAndLocks() {
        assertTrue(controls.verifyPIN(PIN));
        assertTrue(controls.isUnlocked());
        assertFalse(controls.verifyPIN("0000"));
        assertFalse(controls.isUnlocked());
        assertFalse(controls.verifyPIN(null));
    }

    /** lock() requires the PIN again. */
    @Test
    void lockRequiresPinAgain() {
        controls.verifyPIN(PIN);
        controls.lock();
        assertFalse(controls.isUnlocked());
        assertThrows(IllegalStateException.class, () -> controls.resetTypingStatistics(sam));
    }

    /** Every protected action is refused while locked. */
    @Test
    void protectedActionsRefusedWhenLocked() {
        assertThrows(IllegalStateException.class, () -> controls.resetPassword(sam, "newpass"));
        assertThrows(IllegalStateException.class, () -> controls.resetTypingStatistics(sam));
        assertThrows(IllegalStateException.class, () -> controls.viewWpmProgress(sam));
        assertThrows(IllegalStateException.class, controls::restrictGlobalHighScores);
        assertThrows(IllegalStateException.class, () -> controls.setPasswordComplexity(".*"));
        assertTrue(sam.verifyPassword("fish123"));
    }

    /** With no PIN set, nothing verifies until one is created. */
    @Test
    void firstTimePinSetup() {
        ParentalControls fresh = new ParentalControls(manager, null);
        assertFalse(fresh.hasPIN());
        assertFalse(fresh.verifyPIN(""));

        fresh.setPIN("4321");

        assertTrue(fresh.hasPIN());
        assertTrue(fresh.isUnlocked());
        fresh.lock();
        assertTrue(fresh.verifyPIN("4321"));
    }

    /** Changing an existing PIN needs the controls unlocked. */
    @Test
    void changingPinNeedsUnlock() {
        assertThrows(IllegalStateException.class, () -> controls.setPIN("9999"));
        controls.verifyPIN(PIN);
        controls.setPIN("9999");
        controls.lock();
        assertFalse(controls.verifyPIN(PIN));
        assertTrue(controls.verifyPIN("9999"));
    }

    /** PINs must be 4 to 8 digits. */
    @Test
    void setPinValidatesFormat() {
        ParentalControls fresh = new ParentalControls(manager, null);
        assertThrows(IllegalArgumentException.class, () -> fresh.setPIN("12"));
        assertThrows(IllegalArgumentException.class, () -> fresh.setPIN("123456789"));
        assertThrows(IllegalArgumentException.class, () -> fresh.setPIN("12ab"));
        assertThrows(IllegalArgumentException.class, () -> fresh.setPIN(null));
        assertFalse(fresh.hasPIN());
    }

    /** Resetting a password changes it and saves. */
    @Test
    void resetPasswordChangesAndSaves() {
        controls.verifyPIN(PIN);
        int savesBefore = storage.accountSaveCount;

        assertTrue(controls.resetPassword(sam, "newpass"));

        assertTrue(sam.verifyPassword("newpass"));
        assertFalse(sam.verifyPassword("fish123"));
        assertEquals(savesBefore + 1, storage.accountSaveCount);
    }

    /** Typing the new password twice resets it. */
    @Test
    void resetPasswordWithMatchingConfirmation() {
        controls.verifyPIN(PIN);
        assertTrue(controls.resetPassword(sam, "newpass", "newpass"));
        assertTrue(sam.verifyPassword("newpass"));
    }

    /** Passwords that don't match are refused and the old one still works. */
    @Test
    void resetPasswordRejectsMismatchedConfirmation() {
        controls.verifyPIN(PIN);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controls.resetPassword(sam, "newpass", "newpas"));
        assertEquals(AccountManager.PASSWORD_MISMATCH_MESSAGE, e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(sam, null, null));
        assertTrue(sam.verifyPassword("fish123"));
    }

    /** The confirmation version is still locked behind the PIN. */
    @Test
    void resetPasswordWithConfirmationNeedsPin() {
        assertThrows(IllegalStateException.class, () -> controls.resetPassword(sam, "newpass", "newpass"));
        assertTrue(sam.verifyPassword("fish123"));
    }

    /** A password that breaks the rule is refused. */
    @Test
    void resetPasswordRejectsWeakPassword() {
        controls.verifyPIN(PIN);
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(sam, "ab"));
        assertTrue(sam.verifyPassword("fish123"));
    }

    /** If saving fails the old password still works. */
    @Test
    void resetPasswordRollsBackOnSaveFailure() {
        controls.verifyPIN(PIN);
        storage.failSaves = true;
        assertFalse(controls.resetPassword(sam, "newpass"));
        assertTrue(sam.verifyPassword("fish123"));
    }

    /** Accounts the manager does not know are refused. */
    @Test
    void unknownAccountRefused() {
        controls.verifyPIN(PIN);
        PlayerAccount stranger = new PlayerAccount("x", PasswordHasher.hash("pass"));
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(stranger, "newpass"));
        assertThrows(IllegalArgumentException.class, () -> controls.resetTypingStatistics(null));
        assertThrows(IllegalArgumentException.class, () -> controls.viewWpmProgress(stranger));
    }

    /** A stricter password rule is applied to resets. */
    @Test
    void customPasswordRuleIsUsed() {
        controls.verifyPIN(PIN);
        controls.setPasswordComplexity("^(?=.*\\d)\\S{6,}$");
        assertThrows(IllegalArgumentException.class, () -> controls.resetPassword(sam, "abcdef"));
        assertTrue(controls.resetPassword(sam, "abcde1"));
    }

    /** Invalid or blank rules are refused. */
    @Test
    void invalidPasswordRuleRefused() {
        controls.verifyPIN(PIN);
        assertThrows(IllegalArgumentException.class, () -> controls.setPasswordComplexity("[unclosed"));
        assertThrows(IllegalArgumentException.class, () -> controls.setPasswordComplexity(" "));
        assertEquals(AccountManager.DEFAULT_PASSWORD_RULE, controls.getPasswordComplexity());
    }

    /** Statistics reset clears statistics but keeps scores and progress. */
    @Test
    void resetTypingStatisticsKeepsScoresAndProgress() {
        sam.updateLevelHighScore(1, 250);
        sam.getTypingStatistics().recordKey(false);
        TypingStatistics before = sam.getTypingStatistics();
        SavedProgress progress = sam.getSavedProgress();
        controls.verifyPIN(PIN);

        controls.resetTypingStatistics(sam);

        assertNotSame(before, sam.getTypingStatistics());
        assertEquals(0, sam.getTypingStatistics().getErrors());
        assertEquals(250, sam.getHighestScore());
        assertSame(progress, sam.getSavedProgress());
    }

    /** A failed statistics save puts the old statistics back. */
    @Test
    void resetTypingStatisticsRollsBackOnSaveFailure() {
        TypingStatistics before = sam.getTypingStatistics();
        controls.verifyPIN(PIN);
        storage.failSaves = true;
        assertThrows(IllegalStateException.class, () -> controls.resetTypingStatistics(sam));
        assertSame(before, sam.getTypingStatistics());
    }

    /** Viewing progress returns the player's own saved progress. */
    @Test
    void viewProgressReturnsPlayersProgress() {
        controls.verifyPIN(PIN);
        assertSame(sam.getSavedProgress(), controls.viewWpmProgress(sam));
    }

    /** Resetting the table restores defaults but keeps the player's own best. */
    @Test
    void resetHighScoresRestoresDefaults() {
        sam.updateLevelHighScore(1, 900);
        manager.saveProgress(sam, SaveTrigger.LEVEL_COMPLETE);
        assertEquals("sam", manager.getLeaderboard().getTopEntries(1).get(0).getUsername());
        controls.verifyPIN(PIN);

        controls.restrictGlobalHighScores();

        assertEquals("OldSalt", manager.getLeaderboard().getTopEntries(1).get(0).getUsername());
        assertEquals(5, manager.getLeaderboard().getTopEntries(10).size());
        assertEquals(900, sam.getHighestScore());
    }

    /** A failed save after a table reset is reported. */
    @Test
    void resetHighScoresReportsSaveFailure() {
        controls.verifyPIN(PIN);
        storage.failSaves = true;
        assertThrows(IllegalStateException.class, controls::restrictGlobalHighScores);
    }
}
