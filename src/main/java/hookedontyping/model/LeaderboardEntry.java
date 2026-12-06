package hookedontyping.model;

/**
 * Stores a leaderboard name, stage, score, and whether the entry is a built-in default.
 *
 * @author Jawad Chams
 */
public class LeaderboardEntry {
    private final String username;
    private final int levelNumber;
    private final int score;
    private final boolean builtIn;
    public LeaderboardEntry(String username, int levelNumber, int score) {
        this(username, levelNumber, score, false);
    }
    LeaderboardEntry(String username, int levelNumber, int score, boolean builtIn) {
        this.username = username; this.levelNumber = levelNumber;
        this.score = score; this.builtIn = builtIn;
    }
    public String getUsername() { return username; }
    public int getLevelNumber() { return levelNumber; }
    public int getScore() { return score; }
    public boolean isBuiltIn() { return builtIn; }
}
