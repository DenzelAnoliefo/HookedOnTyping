package hookedontyping.ui;

import hookedontyping.model.SavedProgress;
import hookedontyping.model.StageCatalog;

/**
 * Turns typing statistics and stage numbers into the short text the screens
 * show, for example "93%" or "1h 05m". It has no JavaFX code, so it can be
 * unit tested.
 *
 * <p>Used by the stat tiles (W8, W14), High Scores (W12), Reset Password
 * (W6) and Parent/Teacher Controls (W13).</p>
 *
 * @author Juvan Sulevani
 */
public final class StatsText {

    /** Shown in a stat tile before the player has typed anything (FR 53). */
    public static final String NOT_AVAILABLE = "N/A";

    /** Shown when there is no stage to name, for example a built-in high score. */
    public static final String NO_STAGE = "–";

    /** Only static helpers here. */
    private StatsText() {
    }

    /**
     * Rounds a words-per-minute number for display.
     *
     * @param wpm the words per minute
     * @return the rounded number, for example "34"
     */
    public static String wpm(double wpm) {
        return String.valueOf(Math.round(wpm));
    }

    /**
     * Rounds an accuracy percentage for display.
     *
     * @param accuracy the accuracy from 0 to 100
     * @return the rounded percentage, for example "93%"
     */
    public static String accuracy(double accuracy) {
        return Math.round(accuracy) + "%";
    }

    /**
     * Turns seconds played into short, readable text.
     *
     * @param seconds the time played in seconds
     * @return text such as "45s", "12m 05s" or "2h 03m"
     */
    public static String timePlayed(double seconds) {
        long total = Math.max(0, Math.round(seconds)); // never show a negative time
        long hours = total / 3600;
        long minutes = (total % 3600) / 60;
        long secs = total % 60;
        // Only show the two biggest units, so it fits on a tile.
        if (hours > 0) {
            return String.format("%dh %02dm", hours, minutes);
        }
        if (minutes > 0) {
            return String.format("%dm %02ds", minutes, secs);
        }
        return secs + "s";
    }

    /**
     * Gives a stage's name, for example "Lily Marsh - Stage 2".
     *
     * @param stageNumber the stage number, 1 to 9
     * @return the name, or a dash if the number is not a real stage
     *         (built-in high scores use stage 0)
     */
    public static String stageName(int stageNumber) {
        if (stageNumber < 1 || stageNumber > StageCatalog.getStages().size()) {
            return NO_STAGE;
        }
        return StageCatalog.getStage(stageNumber).getName();
    }

    /**
     * Describes how far a player has got on one stage, in words, so the
     * Player Progress table never relies on colour alone (spec 3.2.18).
     *
     * @param progress    the player's saved progress
     * @param stageNumber the stage number, 1 to 9
     * @return "Completed", "Unlocked" or "Locked"
     */
    public static String stageStatus(SavedProgress progress, int stageNumber) {
        if (progress.isCompleted(stageNumber)) {
            return "Completed";
        }
        return progress.isUnlocked(stageNumber) ? "Unlocked" : "Locked";
    }

    /**
     * Gives a best score for a table, with a dash for a stage never scored.
     *
     * @param score the best score
     * @return the score, or a dash if it is 0
     */
    public static String bestScore(int score) {
        return score > 0 ? String.valueOf(score) : NO_STAGE;
    }
}
