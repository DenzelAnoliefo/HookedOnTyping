package hookedontyping.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests the configured ponds and stages.
 *
 * @author Arnav Gandhi
 */
class StageCatalogTest {

    /** Checks the three ponds and their target scores. */
    @Test
    void testPonds() {
        List<Pond> ponds = StageCatalog.getPonds();
        assertEquals(3, ponds.size());
        assertEquals("Sunny Shore", ponds.get(0).getName());
        assertEquals("Lily Marsh", ponds.get(1).getName());
        assertEquals("Moonlit Depths", ponds.get(2).getName());
        assertEquals(600, ponds.get(0).getTargetScore());
        assertEquals(1200, ponds.get(1).getTargetScore());
        assertEquals(1800, ponds.get(2).getTargetScore());
    }

    /** Checks the order and targets of all nine stages. */
    @Test
    void testStages() {
        int[] targets = {150, 200, 250, 300, 400, 500, 450, 600, 750};
        assertEquals(9, StageCatalog.getStages().size());
        for (int i = 1; i <= 9; i++) {
            Stage stage = StageCatalog.getStage(i);
            assertEquals(i, stage.getNumber());
            assertEquals(targets[i - 1], stage.getTargetScore());
            assertEquals((i - 1) % 3 + 1, stage.getNumberInPond());
            assertSame(StageCatalog.getPonds().get((i - 1) / 3), stage.getPond());
        }
    }

    /** Stage numbers outside 1 to 9 are rejected. */
    @Test
    void testInvalidStage() {
        assertThrows(IndexOutOfBoundsException.class, () -> StageCatalog.getStage(0));
        assertThrows(IndexOutOfBoundsException.class, () -> StageCatalog.getStage(10));
    }

    /** Rarer fish become more common and escape faster. */
    @Test
    void testDifficulty() {
        for (int i = 2; i <= 9; i++) {
            Stage previous = StageCatalog.getStage(i - 1);
            Stage current = StageCatalog.getStage(i);
            assertTrue(current.getChance(FishRarity.RARE) > previous.getChance(FishRarity.RARE));
            assertTrue(current.getEscapeTime(FishRarity.COMMON) < previous.getEscapeTime(FishRarity.COMMON));
        }
    }
}
