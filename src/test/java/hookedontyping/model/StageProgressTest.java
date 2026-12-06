package hookedontyping.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the stage unlock rules in StageProgress.
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic).</p>
 *
 * @author Jawad Chams
 */
class StageProgressTest {

    private PlayerAccount player;
    private Pond sunnyShore;

    /** Makes a brand-new player before each test. */
    @BeforeEach
    void setUp() {
        player = new PlayerAccount("sam", PasswordHasher.hash("fish123"));
        sunnyShore = StageCatalog.getPonds().get(0);
    }

    /** Plays a stage: records the score, then updates what's unlocked. */
    private Stage play(int stage, int score, boolean cleared) {
        player.updateLevelHighScore(stage, score);
        return StageProgress.recordResult(player, StageCatalog.getStage(stage), cleared);
    }

    /** A new player can only play the first stage. */
    @Test
    void newPlayerHasOnlyStageOneUnlocked() {
        assertTrue(player.getSavedProgress().isUnlocked(1));
        assertFalse(player.getSavedProgress().isUnlocked(2));
        assertEquals(1, StageProgress.furthestUnlocked(player).getNumber());
    }

    /** Clearing a stage unlocks the next one in the same pond. */
    @Test
    void clearingStageUnlocksNextStage() {
        Stage unlocked = play(1, 180, true);
        assertEquals(2, unlocked.getNumber());
        assertTrue(player.getSavedProgress().isCompleted(1));
        assertTrue(player.getSavedProgress().isUnlocked(2));
    }

    /** Failing a stage doesn't unlock anything. */
    @Test
    void failingStageUnlocksNothing() {
        assertNull(play(1, 50, false));
        assertFalse(player.getSavedProgress().isUnlocked(2));
    }

    /** The pond score adds up the best score on each stage. */
    @Test
    void pondScoreAddsBestScores() {
        play(1, 180, true);
        play(2, 240, true);
        assertEquals(420, StageProgress.pondScore(player, sunnyShore));
    }

    /** Clearing every stage isn't enough if the pond score is under the target. */
    @Test
    void nextPondNeedsPondTarget() {
        play(1, 150, true);
        play(2, 200, true);
        play(3, 200, true);
        assertFalse(player.getSavedProgress().isUnlocked(4));
        assertTrue(StageProgress.lockedReason(player, StageCatalog.getStage(4)).contains("600"));
    }

    /** All stages cleared and the target reached unlocks the next pond. */
    @Test
    void nextPondUnlocksWhenTargetReached() {
        play(1, 180, true);
        play(2, 240, true);
        Stage unlocked = play(3, 200, true);
        assertEquals(4, unlocked.getNumber());
        assertTrue(StageProgress.isPondComplete(player, sunnyShore));
    }

    /** A better score on a replay can reach the target and unlock the next pond. */
    @Test
    void replayCanReachPondTarget() {
        play(1, 150, true);
        play(2, 200, true);
        play(3, 200, true);
        Stage unlocked = play(1, 210, false);
        assertEquals(4, unlocked.getNumber());
    }
}
