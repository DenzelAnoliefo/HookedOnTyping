package hookedontyping.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link AccountManager}.
 *
 * <p>Parts of this file were drafted with Claude (Anthropic) and then
 * reviewed and edited by us.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
class AccountManagerTest {

    /** Storage double. */
    private FakeStorage storage;

    /** Manager under test. */
    private AccountManager manager;

    /** Creates an empty manager before each test. */
    @BeforeEach
    void setUp() {
        storage = new FakeStorage();
        manager = new AccountManager(storage);
    }

    /** A null storage is rejected. */
    @Test
    void constructorRejectsNullStorage() {
        assertThrows(IllegalArgumentException.class, () -> new AccountManager(null));
    }

    /** First launch: no accounts and the default leaderboard. */
    @Test
    void firstLaunchStartsEmptyWithDefaultLeaderboard() {
        assertTrue(manager.getAccounts().isEmpty());
        assertEquals(5, manager.getLeaderboard().getTopEntries(10).size());
        assertEquals("OldSalt", manager.getLeaderboard().getTopEntries(1).get(0).getUsername());
    }

    /** Saved accounts and leaderboard are loaded; null entries are skipped. */
    @Test
    void constructorLoadsSavedData() {
        List<PlayerAccount> saved = new ArrayList<>();
        saved.add(new PlayerAccount("ava", PasswordHasher.hash("pass1")));
        saved.add(null);
        storage.savedAccounts = saved;
        GlobalLeaderboard board = new GlobalLeaderboard();
        storage.savedLeaderboard = board;

        AccountManager loaded = new AccountManager(storage);

        assertEquals(1, loaded.getAccounts().size());
        assertSame(board, loaded.getLeaderboard());
    }

    /** A null account list from storage is treated as empty. */
    @Test
    void constructorHandlesNullAccountList() {
        storage.savedAccounts = null;
        assertTrue(new AccountManager(storage).getAccounts().isEmpty());
    }

    /** Creating an account adds it, saves it and lets the player log in. */
    @Test
    void createAccountAddsAndSaves() {
        PlayerAccount created = manager.createAccount("sam", "fish123");

        assertEquals("sam", created.getUsername());
        assertEquals(1, manager.getAccounts().size());
        assertEquals(1, storage.accountSaveCount);
        assertSame(created, manager.login("sam", "fish123"));
    }

    /** Typing the same password twice creates the account. */
    @Test
    void createAccountWithMatchingConfirmation() {
        PlayerAccount created = manager.createAccount("sam", "fish123", "fish123");
        assertSame(created, manager.login("sam", "fish123"));
    }

    /** Passwords that don't match are refused and nothing is saved. */
    @Test
    void createAccountRejectsMismatchedConfirmation() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> manager.createAccount("sam", "fish123", "fish124"));
        assertEquals(AccountManager.PASSWORD_MISMATCH_MESSAGE, e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", "fish123", null));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", null, null));
        assertTrue(manager.getAccounts().isEmpty());
        assertEquals(0, storage.accountSaveCount);
    }

    /** Matching passwords still have to follow the username and password rules. */
    @Test
    void createAccountWithConfirmationStillValidates() {
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam!", "fish123", "fish123"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", "abc", "abc"));
        assertTrue(manager.getAccounts().isEmpty());
    }

    /** Spaces around a username are trimmed. */
    @Test
    void createAccountTrimsUsername() {
        assertEquals("sam", manager.createAccount("  sam ", "fish123").getUsername());
    }

    /** Duplicate usernames are rejected, ignoring case. */
    @Test
    void createAccountRejectsDuplicateIgnoringCase() {
        manager.createAccount("sam", "fish123");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> manager.createAccount("SAM", "other12"));
        assertTrue(e.getMessage().contains("already taken"));
        assertEquals(1, manager.getAccounts().size());
    }

    /** Usernames with symbols, blanks or too many characters are rejected. */
    @Test
    void createAccountRejectsBadUsernames() {
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("", "fish123"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount(null, "fish123"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam!", "fish123"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("two words", "fish123"));
        assertThrows(IllegalArgumentException.class,
                () -> manager.createAccount("a".repeat(21), "fish123"));
        assertTrue(manager.getAccounts().isEmpty());
    }

    /** Passwords shorter than 4 characters or with spaces are rejected. */
    @Test
    void createAccountRejectsWeakPasswords() {
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", "abc"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", "ab cd"));
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", null));
        assertTrue(manager.getAccounts().isEmpty());
    }

    /** If saving fails the new account is not kept. */
    @Test
    void createAccountRollsBackWhenSaveFails() {
        storage.failSaves = true;
        assertThrows(IllegalStateException.class, () -> manager.createAccount("sam", "fish123"));
        assertTrue(manager.getAccounts().isEmpty());
        assertNull(manager.findAccount("sam"));
    }

    /** Wrong password, unknown user and blanks all fail login. */
    @Test
    void loginFailsForBadDetails() {
        manager.createAccount("sam", "fish123");
        assertNull(manager.login("sam", "wrong"));
        assertNull(manager.login("nobody", "fish123"));
        assertNull(manager.login("", ""));
        assertNull(manager.login(null, null));
    }

    /** Login username ignores case; password does not. */
    @Test
    void loginUsernameIgnoresCase() {
        manager.createAccount("Sam", "fish123");
        assertNotNull(manager.login("sam", "fish123"));
        assertNull(manager.login("sam", "FISH123"));
    }

    /** findAccount returns null for unknown or blank names. */
    @Test
    void findAccountHandlesMissing() {
        manager.createAccount("sam", "fish123");
        assertNotNull(manager.findAccount(" SAM "));
        assertNull(manager.findAccount("ava"));
        assertNull(manager.findAccount(" "));
        assertNull(manager.findAccount(null));
    }

    /** LEVEL_COMPLETE sends the best score to the leaderboard and saves both. */
    @Test
    void saveProgressOnLevelCompleteUpdatesLeaderboard() {
        PlayerAccount sam = manager.createAccount("sam", "fish123");
        sam.updateLevelHighScore(2, 500);

        assertTrue(manager.saveProgress(sam, SaveTrigger.LEVEL_COMPLETE));

        LeaderboardEntry top = manager.getLeaderboard().getTopEntries(1).get(0);
        assertEquals("sam", top.getUsername());
        assertEquals(500, top.getScore());
        assertEquals(2, top.getLevelNumber());
        assertEquals(1, storage.leaderboardSaveCount);
    }

    /** LOGOUT saves without changing the leaderboard. */
    @Test
    void saveProgressOnLogoutDoesNotTouchLeaderboard() {
        PlayerAccount sam = manager.createAccount("sam", "fish123");
        sam.updateLevelHighScore(1, 999);

        assertTrue(manager.saveProgress(sam, SaveTrigger.LOGOUT));

        assertEquals("OldSalt", manager.getLeaderboard().getTopEntries(1).get(0).getUsername());
        assertEquals(2, storage.accountSaveCount);
    }

    /** A level complete with no scores yet does not add a leaderboard row. */
    @Test
    void saveProgressWithoutScoresAddsNoEntry() {
        PlayerAccount sam = manager.createAccount("sam", "fish123");
        assertTrue(manager.saveProgress(sam, SaveTrigger.LEVEL_COMPLETE));
        assertEquals(5, manager.getLeaderboard().getTopEntries(10).size());
    }

    /** Unknown accounts and null values are not saved. */
    @Test
    void saveProgressRejectsBadInput() {
        PlayerAccount stranger = new PlayerAccount("x", PasswordHasher.hash("pass"));
        PlayerAccount sam = manager.createAccount("sam", "fish123");
        assertFalse(manager.saveProgress(stranger, SaveTrigger.LOGOUT));
        assertFalse(manager.saveProgress(null, SaveTrigger.LOGOUT));
        assertFalse(manager.saveProgress(sam, null));
    }

    /** A storage failure is reported as false so no confirmation is shown. */
    @Test
    void saveProgressReportsStorageFailure() {
        PlayerAccount sam = manager.createAccount("sam", "fish123");
        storage.failSaves = true;
        assertFalse(manager.saveProgress(sam, SaveTrigger.EXIT_GAME));
    }

    /** The account list cannot be changed from outside. */
    @Test
    void accountListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
                () -> manager.getAccounts().add(new PlayerAccount("x", "y")));
    }
}
