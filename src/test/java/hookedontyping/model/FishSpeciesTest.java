package hookedontyping.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Random;

/**
 * Tests the size rolls and species grouped by rarity.
 *
 * @author Arnav Gandhi
 */
class FishSpeciesTest {

    /** Checks both ends of the Minnow size range. */
    @Test
    void testSizeBounds() {
        assertEquals(3.0, FishSpecies.MINNOW.randomSize(rolls(0.0)));
        assertEquals(8.0, FishSpecies.MINNOW.randomSize(rolls(0.999)));
    }

    /** Sizes are rounded to one decimal place. */
    @Test
    void testSizeRounding() {
        assertEquals(4.2, FishSpecies.MINNOW.randomSize(rolls(0.234)));
    }

    /** Higher rods keep the biggest of their rolls. */
    @Test
    void testRodLevel() {
        assertEquals(4.0, FishSpecies.MINNOW.randomSize(rolls(0.2), 1));
        assertEquals(7.0, FishSpecies.MINNOW.randomSize(rolls(0.2, 0.8), 2));
        assertEquals(7.0, FishSpecies.MINNOW.randomSize(rolls(0.2, 0.8, 0.4), 3));
    }

    /** Checks the species returned for each rarity. */
    @Test
    void testRarityGroups() {
        assertEquals(List.of(FishSpecies.MINNOW, FishSpecies.BLUEGILL), FishSpecies.ofRarity(FishRarity.COMMON));
        assertEquals(List.of(FishSpecies.PERCH, FishSpecies.BASS), FishSpecies.ofRarity(FishRarity.UNCOMMON));
        assertEquals(List.of(FishSpecies.KOI, FishSpecies.PIKE), FishSpecies.ofRarity(FishRarity.RARE));
        assertEquals(List.of(FishSpecies.GOLDEN_CARP, FishSpecies.PHANTOM_EEL), FishSpecies.ofRarity(FishRarity.LEGENDARY));
    }

    /** Supplies known size rolls instead of random ones.
     * @param values the rolls in order
     * @return a random object for the size test
     */
    private Random rolls(double... values) {
        return new Random() {
            private int index;
            @Override
            public double nextDouble() { return values[index++]; }
        };
    }
}
