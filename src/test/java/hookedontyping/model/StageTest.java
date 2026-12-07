package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Random;

/**
 * Tests score targets and fish generation.
 *
 * @author Arnav Gandhi
 */
class StageTest {

    private Stage stage;
    private WordBank bank;

    /** Sets up stage 1 and words for each rarity. */
    @BeforeEach
    void setUp() {
        stage = StageCatalog.getStage(1);
        bank = new WordBank(List.of("cat", "dog", "planet", "keyboard", "extraordinary"), new Random(1));
    }

    /** Checks scores below, at and above the target. */
    @Test
    void testTarget() {
        assertFalse(stage.hasTarget(149));
        assertTrue(stage.hasTarget(150));
        assertTrue(stage.hasTarget(151));
    }

    /** Checks the spawn boundaries for all four rarities. */
    @Test
    void testRarity() {
        assertEquals(FishRarity.COMMON, stage.nextFish(bank, random(54, 0.5), 1).getRarity());
        assertEquals(FishRarity.UNCOMMON, stage.nextFish(bank, random(55, 0.5), 1).getRarity());
        assertEquals(FishRarity.RARE, stage.nextFish(bank, random(80, 0.5), 1).getRarity());
        assertEquals(FishRarity.LEGENDARY, stage.nextFish(bank, random(95, 0.5), 1).getRarity());
    }

    /** An upgraded bait shifts the rarity boundary. */
    @Test
    void testBait() {
        assertEquals(FishRarity.COMMON, stage.nextFish(bank, random(52, 0.5), 1).getRarity());
        assertEquals(FishRarity.UNCOMMON, stage.nextFish(bank, random(52, 0.5), 2).getRarity());
        assertEquals(FishRarity.RARE, stage.nextFish(bank, random(72, 0.5), 3).getRarity());
    }

    /** Later stages may give common fish two words. */
    @Test
    void testTwoWords() {
        Stage later = StageCatalog.getStage(4);
        assertTrue(later.nextFish(bank, random(0, 0.0)).hasNextWord());
        assertFalse(later.nextFish(bank, random(0, 0.9)).hasNextWord());
        assertFalse(later.nextFish(bank, random(99, 0.0)).hasNextWord());
        assertFalse(stage.nextFish(bank, random(0, 0.0)).hasNextWord());
    }

    /** Later stages reduce the escape time. */
    @Test
    void testEscapeTime() {
        assertEquals(10.0, stage.getEscapeTime(FishRarity.COMMON));
        assertEquals(6.0, StageCatalog.getStage(9).getEscapeTime(FishRarity.COMMON), 0.001);
    }

    /** Checks the starting side and direction. */
    @Test
    void testSpawnPosition() {
        Fish fish = stage.nextFish(bank, random(0, 0.5));
        assertEquals(-0.05, fish.getX());
        assertEquals(1, fish.getDirection());
    }

    /** Controls the first rarity roll and the two-word roll.
     * @param roll the rarity roll
     * @param chance the two-word roll
     * @return the random object used by the stage
     */
    private Random random(int roll, double chance) {
        return new Random() {
            private boolean first = true;
            @Override public int nextInt(int bound) {
                if (first) { first = false; return roll; }
                return 0;
            }
            @Override public double nextDouble() { return chance; }
            @Override public boolean nextBoolean() { return true; }
        };
    }
}
