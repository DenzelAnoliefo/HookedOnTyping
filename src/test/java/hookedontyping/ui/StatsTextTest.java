package hookedontyping.ui;

import hookedontyping.model.SavedProgress;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for StatsText, the text shown on the stat tiles, High Scores,
 * Parent/Teacher Controls and Player Progress screens.
 *
 * @author Juvan Sulevani
 */
class StatsTextTest {

    /** WPM is shown as a whole number, rounded to the nearest one. */
    @Test
    void wpmIsRounded() {
        assertEquals("34", StatsText.wpm(33.6));
        assertEquals("33", StatsText.wpm(33.4));
    }

    /** Accuracy is a rounded percentage with a % sign. */
    @Test
    void accuracyIsRoundedPercent() {
        assertEquals("67%", StatsText.accuracy(66.67));
        assertEquals("100%", StatsText.accuracy(100));
    }

    /** Under a minute shows seconds only. */
    @Test
    void shortTimeShowsSeconds() {
        assertEquals("45s", StatsText.timePlayed(45));
        assertEquals("0s", StatsText.timePlayed(0));
    }

    /** Under an hour shows minutes and two-digit seconds. */
    @Test
    void mediumTimeShowsMinutesAndSeconds() {
        assertEquals("12m 05s", StatsText.timePlayed(725));
    }

    /** An hour or more shows hours and two-digit minutes. */
    @Test
    void longTimeShowsHoursAndMinutes() {
        assertEquals("2h 03m", StatsText.timePlayed(7380));
    }

    /** Fractions of a second are rounded, and negative time shows as 0. */
    @Test
    void oddTimesAreHandled() {
        assertEquals("1m 00s", StatsText.timePlayed(59.6));
        assertEquals("0s", StatsText.timePlayed(-5));
    }

    /** Real stage numbers give the stage's on-screen name. */
    @Test
    void stageNumbersGiveNames() {
        assertEquals("Sunny Shore - Stage 1", StatsText.stageName(1));
        assertEquals("Lily Marsh - Stage 2", StatsText.stageName(5));
        assertEquals("Moonlit Depths - Stage 3", StatsText.stageName(9));
    }

    /** Built-in high scores use stage 0, which shows a dash instead of crashing. */
    @Test
    void notARealStageGivesDash() {
        assertEquals(StatsText.NO_STAGE, StatsText.stageName(0));
        assertEquals(StatsText.NO_STAGE, StatsText.stageName(10));
    }

    /** A new player has stage 1 unlocked and nothing else. */
    @Test
    void newPlayerStageStatus() {
        SavedProgress progress = new SavedProgress(1);
        assertEquals("Unlocked", StatsText.stageStatus(progress, 1));
        assertEquals("Locked", StatsText.stageStatus(progress, 2));
    }

    /** A cleared stage says Completed. */
    @Test
    void clearedStageIsCompleted() {
        SavedProgress progress = new SavedProgress(1);
        progress.recordLevelCompletion(1);
        progress.unlockLevel(2);
        assertEquals("Completed", StatsText.stageStatus(progress, 1));
        assertEquals("Unlocked", StatsText.stageStatus(progress, 2));
    }

    /** A stage never scored shows a dash; a scored one shows the score. */
    @Test
    void bestScoreText() {
        assertEquals(StatsText.NO_STAGE, StatsText.bestScore(0));
        assertEquals("1250", StatsText.bestScore(1250));
    }
}
