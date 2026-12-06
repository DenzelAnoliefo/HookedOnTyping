package hookedontyping.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/**
 * Saves and loads validated JSON data, keeps a backup, and preserves damaged files.
 *
 * <p>One JSON document should be committed at a time ONLY! No GUI atm gg so if you're testing no more than 1 atm. I'll send the unit test file later I never want to see this stuff again</p>
 *
 * @author Jawad Chams
 */
public class JsonFileStorage implements StorageService {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
    private final Path main, temp, backup;
    private Data data;
    private boolean recovered;

    private static class Data {
        int schemaVersion = 1;
        List<PlayerAccount> accounts = new ArrayList<>();
        Supervisor parentalControls = new Supervisor();
        List<LeaderboardEntry> leaderboard = new GlobalLeaderboard().snapshot();
    }
    private static class Supervisor {
        String pinHash;
        String passwordComplexity = AccountManager.DEFAULT_PASSWORD_RULE;
    }
    public JsonFileStorage() { this(Path.of("data")); }
    public JsonFileStorage(Path directory) {
        main = directory.resolve("game-data.json");
        temp = directory.resolve("game-data.tmp");
        backup = directory.resolve("game-data.bak");
        try {
            Files.createDirectories(directory);
            if (!Files.exists(main) && !Files.exists(backup)) data = new Data();
            else {
                try { data = read(main); }
                catch (IOException | RuntimeException e) {
                    preserve(main);
                    try { data = read(backup); recovered = true; }
                    catch (IOException | RuntimeException failure) {
                        preserve(backup);
                        throw new IllegalStateException("No valid save could be loaded. Existing files were preserved.", failure);
                    }
                }
            }
        } catch (IOException e) { throw new IllegalStateException("Could not open save directory.", e); }
    }
    public boolean wasRecovered() { return recovered; }
    private void preserve(Path file) throws IOException {
        if (Files.exists(file)) {
            Path dir = main.getParent().resolve("recovery");
            Files.createDirectories(dir);
            Files.copy(file, dir.resolve(UUID.randomUUID() + "-" + file.getFileName()));
        }
    }
    private Data read(Path path) throws IOException {
        var tree = com.google.gson.JsonParser.parseString(Files.readString(path)).getAsJsonObject();
        if (!tree.has("schemaVersion") || tree.get("schemaVersion").getAsInt() != 1
                || !tree.has("accounts") || !tree.has("parentalControls") || !tree.has("leaderboard"))
            throw new IllegalStateException("Invalid save schema.");
        Data loaded = gson.fromJson(tree, Data.class);
        validate(loaded);
        return loaded;
    }
    private void validate(Data d) {
        if (d == null || d.schemaVersion != 1 || d.accounts == null || d.leaderboard == null
                || d.parentalControls == null || d.parentalControls.passwordComplexity == null)
            throw new IllegalStateException("Invalid save data.");
        java.util.regex.Pattern.compile(d.parentalControls.passwordComplexity);
        if (d.parentalControls.pinHash != null && !d.parentalControls.pinHash.matches("[0-9a-f]{64}"))
            throw new IllegalStateException("Invalid saved PIN.");
        Set<String> names = new HashSet<>();
        for (PlayerAccount a : d.accounts) {
            if (!AccountManager.USERNAME_PATTERN.matcher(a.getUsername()).matches()
                    || !names.add(a.getUsername().toLowerCase(Locale.ROOT))
                    || !a.getPasswordHash().matches("[0-9a-f]{64}") || a.getCoins() < 0
                    || a.getSettings() == null || a.getEquipment().getRodLevel() < 1 || a.getEquipment().getRodLevel() > 3
                    || a.getEquipment().getBaitLevel() < 1 || a.getEquipment().getBaitLevel() > 3)
                throw new IllegalStateException("Invalid account data.");
            SavedProgress p = a.getSavedProgress();
            if (!p.isUnlocked(1) || !p.isUnlocked(p.getCurrentLevel()) || !p.isUnlocked(p.getLastPlayedLevel()))
                throw new IllegalStateException("Invalid progress.");
            for (int level : p.getUnlockedLevels()) if (level < 1 || level > 9) throw new IllegalStateException("Invalid stage.");
            for (int level : p.getCompletedLevels()) if (!p.isUnlocked(level)) throw new IllegalStateException("Invalid completed stage.");
            for (LevelHighScore s : a.getLevelHighScores()) if (s.getLevelNumber() < 1 || s.getLevelNumber() > 9 || s.getScore() < 0)
                throw new IllegalStateException("Invalid score.");
            TypingStatistics t = a.getTypingStatistics();
            if (t.getCorrectChars() < 0 || t.getErrors() < 0 || t.getWordsTyped() < 0 || t.getTypingTimeSec() < 0
                    || t.getTotalPlayedSec() < 0 || t.getPeakWPM() < 0) throw new IllegalStateException("Invalid statistics.");
            Set<FishSpecies> species = new HashSet<>();
            for (CollectionEntry e : a.getCollectionBook().getEntries()) if (e.getSpecies() == null || !species.add(e.getSpecies())
                    || e.getCatchCount() < 1 || e.getLargestSize() <= 0) throw new IllegalStateException("Invalid catch record.");
        }
        for (LeaderboardEntry e : d.leaderboard) if (e.getScore() < 0 || e.getUsername() == null || (!e.isBuiltIn() && (e.getLevelNumber() < 1 || e.getLevelNumber() > 9)))
            throw new IllegalStateException("Invalid leaderboard.");
    }
    public List<PlayerAccount> loadAccounts() { return new ArrayList<>(data.accounts); }
    public GlobalLeaderboard loadLeaderboard() {
        GlobalLeaderboard board = new GlobalLeaderboard(); board.restore(data.leaderboard); return board;
    }
    public String loadPINHash() { return data.parentalControls.pinHash; }
    public String loadPasswordComplexity() { return data.parentalControls.passwordComplexity; }
    public boolean saveAll(List<PlayerAccount> accounts, GlobalLeaderboard board, String pin, String rule) {
        Data candidate = new Data();
        candidate.accounts = accounts;
        candidate.leaderboard = board.snapshot();
        candidate.parentalControls.pinHash = pin;
        candidate.parentalControls.passwordComplexity = rule;
        try {
            validate(candidate);
            String json = gson.toJson(candidate);
            Files.writeString(temp, json);
            Data checked = read(temp);
            if (Files.exists(main) && !recovered) {
                read(main);
                Path backupTemp = backup.resolveSibling("game-data.bak.tmp");
                Files.copy(main, backupTemp, StandardCopyOption.REPLACE_EXISTING);
                Files.move(backupTemp, backup, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temp, main, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            data = checked;
            recovered = false;
            return true;
        } catch (IOException | RuntimeException e) { return false; }
    }
}
