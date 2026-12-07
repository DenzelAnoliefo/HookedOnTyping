package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests how high scores are added, sorted and reset.
 *
 * @author Arnav Gandhi
 */
class GlobalLeaderboardTest {

    private GlobalLeaderboard board;

    /** Starts with the default scores. */
    @BeforeEach
    void setUp() { board = new GlobalLeaderboard(); }

    /** Checks the five starting scores. */
    @Test
    void testDefaults() {
        assertEquals(5, board.getTopEntries(10).size());
        assertEquals("OldSalt", board.getTopEntries(1).get(0).getUsername());
        assertEquals(180, board.getTopEntries(1).get(0).getScore());
    }

    /** Only a higher score updates the same player. */
    @Test
    void testUpdate() {
        board.updateEntry("Sam", 1, 300);
        board.updateEntry("sam", 2, 250);
        assertEquals(300, board.getTopEntries(1).get(0).getScore());
        board.updateEntry("SAM", 3, 350);
        assertEquals(6, board.getTopEntries(10).size());
        assertEquals(350, board.getTopEntries(1).get(0).getScore());
        assertEquals(3, board.getTopEntries(1).get(0).getLevelNumber());
    }

    /** Sorts scores and breaks ties by username. */
    @Test
    void testSorting() {
        board.updateEntry("Zoe", 1, 300);
        board.updateEntry("Amy", 2, 300);
        board.updateEntry("Sam", 1, 400);
        List<LeaderboardEntry> top = board.getTopEntries(3);
        assertEquals("Sam", top.get(0).getUsername());
        assertEquals("Amy", top.get(1).getUsername());
        assertEquals("Zoe", top.get(2).getUsername());
        assertTrue(board.getTopEntries(0).isEmpty());
    }

    /** A player with a default name gets a separate entry. */
    @Test
    void testBuiltInName() {
        board.updateEntry("OldSalt", 1, 300);
        assertFalse(board.getTopEntries(1).get(0).isBuiltIn());
        assertEquals(6, board.getTopEntries(10).size());
    }

    /** Removes player entries and restores defaults. */
    @Test
    void testReset() {
        board.updateEntry("Sam", 1, 500);
        board.resetToDefaults();
        assertEquals(5, board.getTopEntries(10).size());
        assertEquals(180, board.getTopEntries(1).get(0).getScore());
    }
}
