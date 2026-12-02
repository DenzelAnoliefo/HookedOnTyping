package hookedontyping.model;

/**
 * Typing stats for one stage (inside Game) or a player's totals (inside PlayerAccount).
 * Only plain number fields and a no-argument constructor, so it can be saved as JSON.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class TypingStatistics {
    private int correctChars;
    private int errors;
    private int wordsTyped;
    private double typingTimeSec;
    private double totalPlayedSec;
    private double peakWpm;

    /** Makes empty stats (all zeros). */
    public TypingStatistics() {
    }

    /**
     * Counts one key press.
     *
     * @param correct true for a correct key, false for a mistake
     */
    public void recordKey(boolean correct) {
        if (correct) {
            correctChars++;
        } else {
            errors++;
        }
    }

    /** Counts one word typed correctly. */
    public void recordWord() {
        wordsTyped++;
    }

    /**
     * Adds time.
     *
     * @param typingSec seconds the stage timer was running (used for WPM)
     * @param playedSec seconds spent in the stage, excluding the countdown
     */
    public void addTime(double typingSec, double playedSec) {
        typingTimeSec += typingSec;
        totalPlayedSec += playedSec;
    }

    /** @return words per minute, where 5 correct characters is one word (FR 52). 0 if no time */
    public double getWPM() {
        if (typingTimeSec == 0) {
            return 0;
        }
        return (correctChars / 5.0) / (typingTimeSec / 60.0);
    }

    /** @return accuracy from 0 to 100, or 0 if no keys were counted */
    public double getAccuracy() {
        if (correctChars + errors == 0) {
            return 0;
        }
        return correctChars * 100.0 / (correctChars + errors);
    }

    /** @return the best WPM in a single stage */
    public double getPeakWPM() {
        return peakWpm;
    }

    /** @return true once any key was counted (otherwise the screens show N/A, FR 53) */
    public boolean hasData() {
        return correctChars + errors > 0;
    }

    /**
     * Adds a finished stage's stats into these totals.
     *
     * @param stage the stage's stats
     */
    public void merge(TypingStatistics stage) {
        correctChars += stage.correctChars;
        errors += stage.errors;
        wordsTyped += stage.wordsTyped;
        typingTimeSec += stage.typingTimeSec;
        totalPlayedSec += stage.totalPlayedSec;
        peakWpm = Math.max(peakWpm, stage.getWPM());
    }

    /** Sets everything back to 0 (FR 31). */
    public void reset() {
        correctChars = 0;
        errors = 0;
        wordsTyped = 0;
        typingTimeSec = 0;
        totalPlayedSec = 0;
        peakWpm = 0;
    }

    /** @return correct key presses */
    public int getCorrectChars() {
        return correctChars;
    }

    /** @return wrong key presses */
    public int getErrors() {
        return errors;
    }

    /** @return words typed correctly */
    public int getWordsTyped() {
        return wordsTyped;
    }

    /** @return seconds the stage timer was running */
    public double getTypingTimeSec() {
        return typingTimeSec;
    }

    /** @return seconds spent in stages, excluding countdowns */
    public double getTotalPlayedSec() {
        return totalPlayedSec;
    }
}
