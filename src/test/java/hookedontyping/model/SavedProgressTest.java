package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests the saved stage and unlocked levels.
 *
 * @author Arnav Gandhi
 */
class SavedProgressTest {

    private SavedProgress progress;

    /** Starts at stage 1. */
    @BeforeEach
    void setUp() { progress = new SavedProgress(1); }

    /** Only the first stage is unlocked initially. */
    @Test
    void testInitialProgress() {
        assertEquals(1, progress.resumeFromLastLevel());
        assertEquals(List.of(1), progress.getUnlockedLevels());
        assertTrue(progress.getCompletedLevels().isEmpty());
    }

    /** Changing stages also changes the resume stage. */
    @Test
    void testCurrentLevel() {
        progress.unlockLevel(2);
        progress.setCurrentLevel(2);
        assertEquals(2, progress.getCurrentLevel());
        assertEquals(2, progress.getLastPlayedLevel());
        assertEquals(2, progress.resumeFromLastLevel());
    }

    /** Completing a stage twice does not duplicate it. */
    @Test
    void testCompletion() {
        progress.recordLevelCompletion(1);
        progress.recordLevelCompletion(1);
        assertTrue(progress.isCompleted(1));
        assertFalse(progress.isCompleted(2));
        assertEquals(List.of(1), progress.getCompletedLevels());
    }

    /** Checks valid and invalid stage numbers. */
    @Test
    void testUnlock() {
        progress.unlockLevel(0);
        progress.unlockLevel(10);
        progress.unlockLevel(9);
        progress.unlockLevel(2);
        progress.unlockLevel(9);
        assertEquals(List.of(1, 9, 2), progress.getUnlockedLevels());
        assertEquals(9, progress.getHighestUnlockedLevel());
        assertFalse(progress.isUnlocked(0));
        assertFalse(progress.isUnlocked(10));
    }

    /** Returned lists cannot change saved progress. */
    @Test
    void testLists() {
        assertThrows(UnsupportedOperationException.class, () -> progress.getUnlockedLevels().add(3));
        assertThrows(UnsupportedOperationException.class, () -> progress.getCompletedLevels().add(1));
    }
}
