package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the catch count and size of a collection entry.
 *
 * @author Arnav Gandhi
 */
class CollectionEntryTest {

    private CollectionEntry entry;

    /** Starts with an undiscovered Minnow. */
    @BeforeEach
    void setUp() { entry = new CollectionEntry(FishSpecies.MINNOW); }

    /** The first catch discovers the species. */
    @Test
    void testDiscovery() {
        assertFalse(entry.isDiscovered());
        entry.incrementCount();
        assertTrue(entry.isDiscovered());
    }

    /** Checks the count after each catch. */
    @Test
    void testCatchCount() {
        assertEquals(0, entry.getCatchCount());
        entry.incrementCount();
        assertEquals(1, entry.getCatchCount());
        entry.incrementCount();
        assertEquals(2, entry.getCatchCount());
    }

    /** A smaller fish does not replace the record. */
    @Test
    void testSmallerSize() {
        entry.updateLargestSize(5.0);
        entry.updateLargestSize(4.9);
        assertEquals(5.0, entry.getLargestSize());
    }

    /** An equal size leaves the record alone. */
    @Test
    void testEqualSize() {
        entry.updateLargestSize(5.0);
        entry.updateLargestSize(5.0);
        assertEquals(5.0, entry.getLargestSize());
    }

    /** A larger fish replaces the record. */
    @Test
    void testLargerSize() {
        entry.updateLargestSize(5.0);
        entry.updateLargestSize(5.1);
        assertEquals(5.1, entry.getLargestSize());
    }
}
