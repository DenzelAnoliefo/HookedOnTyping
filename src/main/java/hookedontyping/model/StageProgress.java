package hookedontyping.model;

import java.util.List;

/**
 * The rules for which stages are unlocked, shared by the Select Stage screen
 * and the Stage Results screen so they always agree (wireframes W9, W9a).
 *
 * <p>The rules:</p>
 * <ul>
 *   <li>Stage 1 of Sunny Shore is unlocked from the start.</li>
 *   <li>Clearing a stage unlocks the next stage in the same pond.</li>
 *   <li>The next pond unlocks when all 3 stages of the current pond are
 *       cleared <em>and</em> the pond score reaches the pond's target.</li>
 *   <li>The pond score is the player's best score on each of its stages
 *       added together.</li>
 * </ul>
 *
 * <p>Stage Results should call AccountManager.recordStageScore() first (so
 * the best score is up to date) and then recordResult(), then save.</p>
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic) from
 * our design documents and wireframes.</p>
 *
 * @author Jawad Chams
 */
public final class StageProgress {

    /** Only static helpers here. */
    private StageProgress() {
    }

    /**
     * Adds up the player's best score on every stage of a pond.
     *
     * @param account the player
     * @param pond    the pond
     * @return the pond score
     */
    public static int pondScore(PlayerAccount account, Pond pond) {
        int total = 0;
        for (Stage stage : pond.getStages()) {
            total += account.getLevelHighScore(stage.getNumber());
        }
        return total;
    }

    /**
     * Checks if a pond is finished: every stage cleared and the pond score
     * at or above the pond's target.
     *
     * @param account the player
     * @param pond    the pond
     * @return true if the next pond should be unlocked
     */
    public static boolean isPondComplete(PlayerAccount account, Pond pond) {
        SavedProgress progress = account.getSavedProgress();
        for (Stage stage : pond.getStages()) {
            if (!progress.isCompleted(stage.getNumber())) {
                return false;
            }
        }
        return pondScore(account, pond) >= pond.getTargetScore();
    }

    /**
     * Checks if a pond's first stage is unlocked.
     *
     * @param account the player
     * @param pond    the pond
     * @return true if the player can play in this pond
     */
    public static boolean isPondUnlocked(PlayerAccount account, Pond pond) {
        return account.getSavedProgress().isUnlocked(pond.getStages().get(0).getNumber());
    }

    /**
     * Updates what's unlocked after a stage ends. Call it after
     * recordStageScore() and before saving. A failed attempt can still
     * unlock the next pond if it raised the pond score past the target.
     *
     * @param account the player
     * @param stage   the stage that was played
     * @param cleared true if the stage was cleared (GameState.COMPLETE)
     * @return the stage that was newly unlocked, or null if nothing new
     */
    public static Stage recordResult(PlayerAccount account, Stage stage, boolean cleared) {
        SavedProgress progress = account.getSavedProgress();
        Stage newlyUnlocked = null;
        if (cleared) {
            progress.recordLevelCompletion(stage.getNumber());
            List<Stage> pondStages = stage.getPond().getStages();
            int index = pondStages.indexOf(stage);
            if (index >= 0 && index + 1 < pondStages.size()) {
                newlyUnlocked = unlock(progress, pondStages.get(index + 1));
            }
        }
        Pond next = nextPond(stage.getPond());
        if (next != null && isPondComplete(account, stage.getPond())) {
            Stage first = unlock(progress, next.getStages().get(0));
            if (first != null) {
                newlyUnlocked = first;
            }
        }
        return newlyUnlocked;
    }

    /**
     * Explains what the player has to do to unlock a locked stage, for the
     * W9a pop-up.
     *
     * @param account the player
     * @param stage   the locked stage
     * @return a short message a kid can follow
     */
    public static String lockedReason(PlayerAccount account, Stage stage) {
        Pond pond = stage.getPond();
        if (!isPondUnlocked(account, pond)) {
            Pond previous = previousPond(pond);
            if (previous != null) {
                return "Clear all " + previous.getStages().size() + " stages of " + previous.getName()
                        + " and get a pond score of " + String.format("%,d", previous.getTargetScore())
                        + " to unlock " + pond.getName() + "!";
            }
        }
        return "Clear Stage " + (stage.getNumberInPond() - 1) + " of " + pond.getName()
                + " to unlock Stage " + stage.getNumberInPond() + "!";
    }

    /**
     * Finds the furthest stage the player has unlocked, so Select Stage can
     * start with it picked.
     *
     * @param account the player
     * @return the furthest unlocked stage
     */
    public static Stage furthestUnlocked(PlayerAccount account) {
        Stage furthest = StageCatalog.getStage(1);
        for (Stage stage : StageCatalog.getStages()) {
            if (account.getSavedProgress().isUnlocked(stage.getNumber())) {
                furthest = stage;
            }
        }
        return furthest;
    }

    /**
     * Unlocks a stage if it isn't already.
     *
     * @param progress the player's progress
     * @param stage    the stage to unlock
     * @return the stage if it was newly unlocked, or null
     */
    private static Stage unlock(SavedProgress progress, Stage stage) {
        if (progress.isUnlocked(stage.getNumber())) {
            return null;
        }
        progress.unlockLevel(stage.getNumber());
        return stage;
    }

    /**
     * Gets the pond after this one.
     *
     * @param pond the current pond
     * @return the next pond, or null if this is the last one
     */
    private static Pond nextPond(Pond pond) {
        List<Pond> ponds = StageCatalog.getPonds();
        int index = ponds.indexOf(pond);
        return index >= 0 && index + 1 < ponds.size() ? ponds.get(index + 1) : null;
    }

    /**
     * Gets the pond before this one.
     *
     * @param pond the current pond
     * @return the previous pond, or null if this is the first one
     */
    private static Pond previousPond(Pond pond) {
        List<Pond> ponds = StageCatalog.getPonds();
        int index = ponds.indexOf(pond);
        return index > 0 ? ponds.get(index - 1) : null;
    }
}
