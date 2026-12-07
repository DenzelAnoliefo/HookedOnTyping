package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests the movement, words and escape timer of a fish.
 *
 * @author Arnav Gandhi
 */
class FishTest {

    private Fish fish;

    /** Starts with a two-word fish in the middle of the pond. */
    @BeforeEach
    void setUp() { fish = new Fish(FishSpecies.MINNOW, List.of("cat", "dog"), 10, 0.5, 1); }

    /** Moves to the second word and resets the escape timer. */
    @Test
    void testWords() {
        assertEquals("cat", fish.getCurrentWord());
        assertTrue(fish.hasNextWord());
        fish.decEscapeTime(4);
        fish.nextWord();
        assertEquals("dog", fish.getCurrentWord());
        assertFalse(fish.hasNextWord());
        assertEquals(1.0, fish.getEscapeFraction());
    }

    /** Checks the timer before, at and past zero. */
    @Test
    void testEscape() {
        fish.decEscapeTime(5);
        assertEquals(0.5, fish.getEscapeFraction());
        assertFalse(fish.hasEscaped());
        fish.decEscapeTime(5);
        assertTrue(fish.hasEscaped());
        fish.decEscapeTime(1);
        assertEquals(0.0, fish.getEscapeFraction());
    }

    /** An unhooked fish swims in its own direction. */
    @Test
    void testMovement() {
        fish.move(2);
        assertEquals(0.7, fish.getX(), 0.001);
        Fish other = new Fish(FishSpecies.MINNOW, List.of("cat"), 10, 0.5, -1);
        other.move(2);
        assertEquals(0.3, other.getX(), 0.001);
    }

    /** A hooked fish does not move. */
    @Test
    void testHookedMovement() {
        fish.setHooked(true);
        fish.move(2);
        assertEquals(0.5, fish.getX());
        fish.setHooked(false);
        fish.move(2);
        assertEquals(0.7, fish.getX(), 0.001);
    }

    /** Checks the boundaries on both sides of the pond. */
    @Test
    void testOffScreen() {
        fish.setX(-0.1);
        assertFalse(fish.isOffScreen());
        fish.setX(-0.11);
        assertTrue(fish.isOffScreen());
        fish.setX(1.1);
        assertFalse(fish.isOffScreen());
        fish.setX(1.11);
        assertTrue(fish.isOffScreen());
    }

    /** Checks the points and depth of a rare fish. */
    @Test
    void testRarity() {
        Fish rare = new Fish(FishSpecies.KOI, List.of("keyboard"), 6, 0.5, 1);
        assertEquals(FishRarity.RARE, rare.getRarity());
        assertEquals(80, rare.getBasePoints());
        assertEquals(2, rare.getDepth());
    }
}
