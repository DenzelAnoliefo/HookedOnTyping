package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the rod and bait upgrades.
 *
 * @author Arnav Gandhi
 */
class EquipmentTest {

    private Equipment equipment;

    /** Makes new equipment for each test. */
    @BeforeEach
    void setUp() { equipment = new Equipment(); }

    /** Checks both rod upgrades. */
    @Test
    void testRodUpgrade() {
        equipment.increaseRodLevel();
        assertEquals(2, equipment.getRodLevel());
        equipment.increaseRodLevel();
        assertEquals(3, equipment.getRodLevel());
        assertEquals(1, equipment.getBaitLevel());
    }

    /** The rod cannot go past level 3. */
    @Test
    void testMaxRod() {
        for (int i = 0; i < 3; i++) equipment.increaseRodLevel();
        assertEquals(3, equipment.getRodLevel());
    }

    /** Checks both bait upgrades. */
    @Test
    void testBaitUpgrade() {
        equipment.increaseBaitLevel();
        assertEquals(2, equipment.getBaitLevel());
        equipment.increaseBaitLevel();
        assertEquals(3, equipment.getBaitLevel());
        assertEquals(1, equipment.getRodLevel());
    }

    /** The bait cannot go past level 3. */
    @Test
    void testMaxBait() {
        for (int i = 0; i < 3; i++) equipment.increaseBaitLevel();
        assertEquals(3, equipment.getBaitLevel());
    }

    /** Restores both equipment levels. */
    @Test
    void testRestore() {
        equipment.restoreLevels(3, 3);
        equipment.restoreLevels(1, 2);
        assertEquals(1, equipment.getRodLevel());
        assertEquals(2, equipment.getBaitLevel());
    }
}
