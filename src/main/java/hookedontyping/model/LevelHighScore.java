package hookedontyping.model;

/**
 * Stores a player's best score for one stage and updates it when a higher score is earned.
 *
 * @author Jawad Chams
 */
public class LevelHighScore {
    private final int levelNumber;
    private int score;
    public LevelHighScore(int levelNumber, int score) {
        this.levelNumber = levelNumber;
        this.score = score;
    }
    public int getLevelNumber() { return levelNumber; }
    public int getScore() { return score; }
    public void updateScore(int score) { this.score = Math.max(this.score, score); }
}
