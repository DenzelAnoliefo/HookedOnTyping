package hookedontyping.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Maintains shared high scores, sorts the top entries, and restores default scores.
 *
 * @author Jawad Chams
 */
public class GlobalLeaderboard {
    private final List<LeaderboardEntry> entries = new ArrayList<>();
    public GlobalLeaderboard() { resetToDefaults(); }
    public void resetToDefaults() {
        entries.clear();
        String[] names = {"OldSalt", "LuckyLure", "Bobber", "ReelRita", "TinyTuna"};
        for (int i = 0; i < names.length; i++) {
            entries.add(new LeaderboardEntry(names[i], 0, 180 - i * 20, true));
        }
    }
    public void updateEntry(String username, int level, int score) {
        for (int i = 0; i < entries.size(); i++) {
            LeaderboardEntry entry = entries.get(i);
            if (!entry.isBuiltIn() && entry.getUsername().equalsIgnoreCase(username)) {
                if (score > entry.getScore()) entries.set(i, new LeaderboardEntry(username, level, score));
                return;
            }
        }
        entries.add(new LeaderboardEntry(username, level, score));
    }
    public List<LeaderboardEntry> getTopEntries(int limit) {
        return entries.stream().sorted(Comparator.comparingInt(LeaderboardEntry::getScore).reversed()
                .thenComparing(LeaderboardEntry::getUsername, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(LeaderboardEntry::isBuiltIn)).limit(limit).toList();
    }
    
    List<LeaderboardEntry> snapshot() { return List.copyOf(entries); }
    void restore(List<LeaderboardEntry> old) { entries.clear(); entries.addAll(old); }
}
