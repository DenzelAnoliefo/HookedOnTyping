package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests account creation, login and saving.
 *
 * @author Arnav Gandhi
 */
class AccountManagerTest {

    private TestStorage storage;
    private AccountManager manager;

    /** Starts with an empty account manager and test storage. */
    @BeforeEach
    void setUp() {
        storage = new TestStorage();
        manager = new AccountManager(storage);
    }

    /** Creates and saves a valid account. */
    @Test
    void testCreateAccount() {
        PlayerAccount player = manager.createAccount(" Sam ", "fish123", "fish123");
        assertEquals("Sam", player.getUsername());
        assertEquals(1, manager.getAccounts().size());
        assertEquals(1, storage.saves);
        assertSame(player, manager.findAccount("sam"));
    }

    /** Rejects empty, long and non-alphanumeric usernames. */
    @Test
    void testInvalidUsername() {
        for (String name : new String[]{"", "a b", "a!", "abcdefghijklmnopqrstu", null}) {
            assertThrows(IllegalArgumentException.class, () -> manager.createAccount(name, "fish123"));
        }
        assertTrue(manager.getAccounts().isEmpty());
    }

    /** Accepts usernames of length 1 and 20. */
    @Test
    void testUsernameBounds() {
        manager.createAccount("a", "1234");
        manager.createAccount("abcdefghijklmnopqrst", "1234");
        assertEquals(2, manager.getAccounts().size());
    }

    /** Usernames cannot be reused with different capitalization. */
    @Test
    void testDuplicate() {
        manager.createAccount("Sam", "fish123");
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("sam", "fish123"));
        assertEquals(1, manager.getAccounts().size());
    }

    /** Checks length, spaces and confirmation. */
    @Test
    void testInvalidPassword() {
        for (String password : new String[]{"abc", "ab cd", "", null}) {
            assertThrows(IllegalArgumentException.class, () -> manager.createAccount("Sam", password));
        }
        assertThrows(IllegalArgumentException.class, () -> manager.createAccount("Sam", "fish123", "fish124"));
    }

    /** Only the correct username and password log in. */
    @Test
    void testLogin() {
        PlayerAccount player = manager.createAccount("Sam", "fish123");
        assertSame(player, manager.login("sam", "fish123"));
        assertNull(manager.login("Sam", "wrong"));
        assertNull(manager.login("Unknown", "fish123"));
        assertNull(manager.login(null, "fish123"));
        assertNull(manager.login("Sam", null));
    }

    /** A failed registration is removed from the manager. */
    @Test
    void testSaveFailure() {
        storage.failSave = true;
        assertThrows(IllegalStateException.class, () -> manager.createAccount("Sam", "fish123"));
        assertTrue(manager.getAccounts().isEmpty());
        assertNull(manager.findAccount("Sam"));
    }

    /** Only managed accounts and valid triggers can be saved. */
    @Test
    void testSaveProgress() {
        PlayerAccount player = manager.createAccount("Sam", "fish123");
        assertTrue(manager.saveProgress(player, SaveTrigger.PURCHASE));
        assertFalse(manager.saveProgress(null, SaveTrigger.PURCHASE));
        assertFalse(manager.saveProgress(player, null));
        assertFalse(manager.saveProgress(new PlayerAccount("Other", "hash"), SaveTrigger.PURCHASE));
        storage.failSave = true;
        assertFalse(manager.saveProgress(player, SaveTrigger.PURCHASE));
    }

    /** Updates both the account score and the leaderboard. */
    @Test
    void testStageScore() {
        PlayerAccount player = manager.createAccount("Sam", "fish123");
        manager.recordStageScore(player, 1, 300);
        manager.recordStageScore(player, 1, 250);
        assertEquals(300, player.getHighestScore());
        assertEquals(300, manager.getLeaderboard().getTopEntries(1).get(0).getScore());
    }
}
