package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests how catches are grouped by species.
 *
 * @author Arnav Gandhi
 */
class FishingCollectionBookTest {

    private FishingCollectionBook book;

    /** Starts with an empty collection. */
    @BeforeEach
    void setUp() { book = new FishingCollectionBook(); }

    /** Adds the first species to an empty book. */
    @Test
    void testFirstCatch() {
        assertEquals(0, book.getDiscoveredSpeciesCount());
        book.recordCatch(fish(FishSpecies.MINNOW, 5));
        CollectionEntry entry = book.getEntries().get(0);
        assertEquals(FishSpecies.MINNOW, entry.getSpecies());
        assertEquals(FishRarity.COMMON, entry.getRarity());
        assertEquals(1, entry.getCatchCount());
        assertEquals(5.0, entry.getLargestSize());
        assertTrue(entry.isDiscovered());
    }

    /** Updates the existing entry instead of adding another. */
    @Test
    void testSameSpecies() {
        book.recordCatch(fish(FishSpecies.MINNOW, 5));
        book.recordCatch(fish(FishSpecies.MINNOW, 4));
        assertEquals(5.0, book.getEntries().get(0).getLargestSize());
        book.recordCatch(fish(FishSpecies.MINNOW, 7));
        assertEquals(1, book.getDiscoveredSpeciesCount());
        assertEquals(3, book.getEntries().get(0).getCatchCount());
        assertEquals(7.0, book.getEntries().get(0).getLargestSize());
    }

    /** Fish of the same rarity still have separate entries. */
    @Test
    void testDifferentSpecies() {
        book.recordCatch(fish(FishSpecies.MINNOW, 5));
        book.recordCatch(fish(FishSpecies.BLUEGILL, 15));
        book.recordCatch(fish(FishSpecies.BLUEGILL, 20));
        assertEquals(2, book.getDiscoveredSpeciesCount());
        assertEquals(1, book.getEntries().get(0).getCatchCount());
        assertEquals(2, book.getEntries().get(1).getCatchCount());
        assertEquals(20.0, book.getEntries().get(1).getLargestSize());
    }

    /** Makes a caught fish of a known size.
     * @param species the fish species
     * @param size the size in centimetres
     * @return the fish to record
     */
    private Fish fish(FishSpecies species, double size) {
        Fish fish = new Fish(species, List.of("cat"), 10, 0.5, 1);
        fish.setSize(size);
        return fish;
    }
}
