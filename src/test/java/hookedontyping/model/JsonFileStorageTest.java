package hookedontyping.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests saving, loading and recovering JSON files.
 *
 * @author Arnav Gandhi, chatGPT was consulted for this file, the line of code that was written is marked down below
 */
class JsonFileStorageTest {

    /** A different temporary directory is used for every test. */
    @TempDir
    Path directory;

    /** A new directory starts with no accounts and default scores. */
    @Test
    void testNewStorage() throws Exception {
        JsonFileStorage storage = new JsonFileStorage(directory);
        assertTrue(storage.loadAccounts().isEmpty());
        assertEquals(5, storage.loadLeaderboard().getTopEntries(10).size());
        assertNull(storage.loadPINHash());
        assertFalse(storage.wasRecovered());
    }

    /** Saves a player and reads the data back from disk. */
    @Test
    void testSaveAndLoad() throws Exception {
        JsonFileStorage storage = new JsonFileStorage(directory);
        PlayerAccount player = new PlayerAccount("Sam", PasswordHasher.hash("fish123"));
        player.addCoins(100);
        player.updateLevelHighScore(1, 150);
        player.getSavedProgress().recordLevelCompletion(1);
        player.getSavedProgress().unlockLevel(2);
        player.getSavedProgress().setCurrentLevel(2);
        player.getSettings().updateSound(false);
        player.getEquipment().increaseRodLevel();
        player.getTypingStatistics().recordKey(true);
        Fish fish = new Fish(FishSpecies.MINNOW, List.of("cat"), 10, 0.5, 1);
        fish.setSize(5);
        player.getCollectionBook().recordCatch(fish);
        GlobalLeaderboard board = new GlobalLeaderboard();
        board.updateEntry("Sam", 1, 150);
        String pin = PasswordHasher.hash("1234");
        assertTrue(storage.saveAll(List.of(player), board, pin, AccountManager.DEFAULT_PASSWORD_RULE));
        JsonFileStorage loaded = new JsonFileStorage(directory);
        PlayerAccount saved = loaded.loadAccounts().get(0);
        assertEquals("Sam", saved.getUsername());
        assertTrue(saved.verifyPassword("fish123"));
        assertEquals(100, saved.getCoins());
        assertEquals(150, saved.getLevelHighScore(1));
        assertEquals(2, saved.getSavedProgress().resumeFromLastLevel());
        assertTrue(saved.getSavedProgress().isCompleted(1));
        assertFalse(saved.getSettings().isSoundEnabled());
        assertEquals(2, saved.getEquipment().getRodLevel());
        assertEquals(1, saved.getTypingStatistics().getCorrectChars());
        assertEquals(5.0, saved.getCollectionBook().getEntries().get(0).getLargestSize());
        assertEquals(pin, loaded.loadPINHash());
        assertEquals(AccountManager.DEFAULT_PASSWORD_RULE, loaded.loadPasswordComplexity());
        assertTrue(loaded.loadLeaderboard().getTopEntries(10).stream().anyMatch(e -> e.getUsername().equals("Sam")));
    }

    /** Invalid data cannot replace a valid save. */
    @Test
    void testInvalidSave() throws Exception {
        JsonFileStorage storage = new JsonFileStorage(directory);
        GlobalLeaderboard board = new GlobalLeaderboard();
        assertTrue(storage.saveAll(List.of(), board, null, AccountManager.DEFAULT_PASSWORD_RULE));
        Path file = directory.resolve("game-data.json");
        String original = Files.readString(file);
        PlayerAccount invalid = new PlayerAccount("bad name", "hash");
        assertFalse(storage.saveAll(List.of(invalid), board, null, AccountManager.DEFAULT_PASSWORD_RULE));
        assertEquals(original, Files.readString(file));
    }

    /** A failed temporary file write leaves the main file alone. */
    @Test
    void testFailedWrite() throws Exception {
        JsonFileStorage storage = new JsonFileStorage(directory);
        GlobalLeaderboard board = new GlobalLeaderboard();
        assertTrue(storage.saveAll(List.of(), board, null, AccountManager.DEFAULT_PASSWORD_RULE)); // I used ChatGPT for these 5 lines
        Path file = directory.resolve("game-data.json"); // 2
        String original = Files.readString(file); // 3
        Files.createDirectory(directory.resolve("game-data.tmp")); // 4
        assertFalse(storage.saveAll(List.of(), board, null, AccountManager.DEFAULT_PASSWORD_RULE)); // 5
        assertEquals(original, Files.readString(file));
    }

    /** A corrupt main file is recovered from the previous backup. */
    @Test
    void testRecovery() throws Exception {
        JsonFileStorage storage = new JsonFileStorage(directory);
        GlobalLeaderboard board = new GlobalLeaderboard();
        PlayerAccount player = new PlayerAccount("Sam", PasswordHasher.hash("fish123"));
        player.addCoins(100);
        assertTrue(storage.saveAll(List.of(player), board, null, AccountManager.DEFAULT_PASSWORD_RULE));
        player.addCoins(50);
        assertTrue(storage.saveAll(List.of(player), board, null, AccountManager.DEFAULT_PASSWORD_RULE));
        Files.writeString(directory.resolve("game-data.json"), "broken");
        JsonFileStorage loaded = new JsonFileStorage(directory);
        assertTrue(loaded.wasRecovered());
        assertEquals(100, loaded.loadAccounts().get(0).getCoins());
        assertTrue(Files.isDirectory(directory.resolve("recovery")));
    }

    /** A corrupt file without a backup is preserved and rejected. */
    @Test
    void testNoValidSave() throws Exception {
        Path file = directory.resolve("game-data.json");
        Files.writeString(file, "broken"); // I also consulted it for which specific phrase was to be written
        assertThrows(IllegalStateException.class, () -> new JsonFileStorage(directory));
        assertEquals("broken", Files.readString(file));
        assertTrue(Files.isDirectory(directory.resolve("recovery")));
    }
}
