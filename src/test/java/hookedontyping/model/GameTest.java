package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Random;

/**
 * Tests the rules and state changes during gameplay.
 *
 * @author Arnav Gandhi
 */
class GameTest {

    private Game game;
    private WordBank bank;

    /** Starts with a fresh game and a small word bank. */
    @BeforeEach
    void setUp() {
        bank = new WordBank(List.of("cat", "dog", "planet", "keyboard", "extraordinary"), new Random(1));
        game = new Game(StageCatalog.getStage(1), bank, 0, new Random(1) {
            @Override public boolean nextBoolean() { return true; }
        });
    }

    /** The stage timer starts after the countdown. */
    @Test
    void testCountdown() {
        assertEquals(GameState.COUNTDOWN, game.getState());
        game.update(2);
        assertEquals(90.0, game.getTimeLeft());
        game.update(1);
        assertEquals(GameState.PLAYING, game.getState());
        game.update(1);
        assertEquals(89.0, game.getTimeLeft(), 0.001);
    }

    /** The line stays within the three depths and locks on a fish. */
    @Test
    void testLine() {
        game.update(3);
        game.moveLineUp();
        assertEquals(0, game.getLineDepth());
        game.moveLineDown();
        game.moveLineDown();
        game.moveLineDown();
        assertEquals(2, game.getLineDepth());
        Fish fish = hook(FishSpecies.MINNOW, "cat");
        game.moveLineDown();
        assertEquals(0, game.getLineDepth());
        assertSame(fish, game.getHookedFish());
    }

    /** Correct typing catches a fish and awards points and coins. */
    @Test
    void testCatch() {
        game.update(3);
        Fish fish = hook(FishSpecies.MINNOW, "cat");
        assertFalse(game.typeKey('C'));
        assertFalse(game.typeKey('a'));
        assertFalse(game.typeKey('t'));
        assertNull(game.getHookedFish());
        assertEquals(20, game.getScore());
        assertEquals(20, game.getCoinsEarned());
        assertEquals(3, game.getStats().getCorrectChars());
        assertEquals(1, game.getStats().getWordsTyped());
        assertSame(fish, game.getCaughtFish().get(0));
    }

    /** Spaces count and letter case does not matter. */
    @Test
    void testPhrase() {
        game.update(3);
        hook(FishSpecies.MINNOW, "a cat");
        for (char key : "A CAT".toCharArray()) game.typeKey(key);
        assertEquals(5, game.getStats().getCorrectChars());
        assertEquals(20, game.getScore());
    }

    /** A fish is caught only after both words are typed. */
    @Test
    void testTwoWords() {
        game.update(3);
        Fish fish = new Fish(FishSpecies.MINNOW, List.of("cat", "dog"), 10, 0.5, 1);
        game.addFish(fish);
        game.hookFish(fish);
        for (char key : "cat".toCharArray()) game.typeKey(key);
        assertSame(fish, game.getHookedFish());
        assertEquals(0, game.getScore());
        assertEquals("dog", fish.getCurrentWord());
        for (char key : "dog".toCharArray()) game.typeKey(key);
        assertEquals(20, game.getScore());
        assertEquals(2, game.getStats().getWordsTyped());
    }

    /** Keys outside letters and spaces are not counted. */
    @Test
    void testIgnoredKeys() {
        game.update(3);
        hook(FishSpecies.MINNOW, "cat");
        assertFalse(game.typeKey('1'));
        assertFalse(game.typeKey('\b'));
        assertEquals(0, game.getStats().getErrors());
        assertEquals(0, game.getLettersTyped());
    }

    /** Three mistakes lose a fish and one life. */
    @Test
    void testMistakes() {
        game.update(3);
        hook(FishSpecies.MINNOW, "cat");
        assertTrue(game.typeKey('x'));
        assertTrue(game.typeKey('x'));
        assertEquals(3, game.getLives());
        assertTrue(game.typeKey('x'));
        assertEquals(2, game.getLives());
        assertEquals(3, game.getStats().getErrors());
        assertNull(game.getHookedFish());
        assertTrue(game.getCaughtFish().isEmpty());
    }

    /** Losing all three lives fails the stage. */
    @Test
    void testNoLives() {
        game.update(3);
        for (int i = 0; i < 3; i++) {
            hook(FishSpecies.MINNOW, "cat");
            for (int j = 0; j < 3; j++) game.typeKey('x');
        }
        assertEquals(0, game.getLives());
        assertEquals(GameState.FAILED, game.getState());
        assertTrue(game.scoreCounts());
    }

    /** An expired fish timer costs one life. */
    @Test
    void testEscape() {
        game.update(3);
        Fish fish = new Fish(FishSpecies.MINNOW, List.of("cat"), 1, 0.5, 1);
        game.addFish(fish);
        game.hookFish(fish);
        game.update(1.01);
        assertEquals(2, game.getLives());
        assertNull(game.getHookedFish());
    }

    /** Running out of stage time fails the stage. */
    @Test
    void testTimeOut() {
        game.update(3);
        game.update(90);
        assertEquals(GameState.FAILED, game.getState());
        assertTrue(game.isOver());
    }

    /** Catching a rare fish grants a power-up which doubles points. */
    @Test
    void testDoublePoints() {
        game.update(3);
        hook(FishSpecies.KOI, "cat");
        for (char key : "cat".toCharArray()) game.typeKey(key);
        assertEquals(1, game.getPowerUpCount(PowerUpType.DOUBLE_POINTS));
        game.usePowerUp(PowerUpType.DOUBLE_POINTS);
        assertEquals(15.0, game.getPowerUpTimeLeft(PowerUpType.DOUBLE_POINTS));
        Fish fish = hook(FishSpecies.MINNOW, "cat");
        assertEquals(40, game.fishPoints(fish));
        for (char key : "cat".toCharArray()) game.typeKey(key);
        assertEquals(120, game.getScore());
        game.update(15);
        assertEquals(0.0, game.getPowerUpTimeLeft(PowerUpType.DOUBLE_POINTS), 0.001);
        assertEquals(20, game.fishPoints(fish));
    }

    /** Freeze pauses fish movement and escape, but not the stage timer. */
    @Test
    void testFreeze() {
        game = new Game(StageCatalog.getStage(1), bank, 0, new Random(1) {
            @Override public boolean nextBoolean() { return false; }
        });
        game.update(3);
        hook(FishSpecies.KOI, "cat");
        for (char key : "cat".toCharArray()) game.typeKey(key);
        assertEquals(1, game.getPowerUpCount(PowerUpType.FREEZE_WATER));
        game.usePowerUp(PowerUpType.FREEZE_WATER);
        Fish fish = hook(FishSpecies.MINNOW, "cat");
        game.update(5);
        assertEquals(1.0, fish.getEscapeFraction(), 0.001);
        assertEquals(85.0, game.getTimeLeft(), 0.001);
        assertEquals(0.0, game.getPowerUpTimeLeft(PowerUpType.FREEZE_WATER), 0.001);
        game.update(1);
        assertEquals(0.9, fish.getEscapeFraction(), 0.001);
    }

    /** Reaching the target ends the stage and clears power-ups. */
    @Test
    void testComplete() {
        game.update(3);
        hook(FishSpecies.GOLDEN_CARP, "cat");
        for (char key : "cat".toCharArray()) game.typeKey(key);
        assertEquals(GameState.COMPLETE, game.getState());
        assertEquals(160, game.getScore());
        assertTrue(game.scoreCounts());
        assertTrue(game.isNewHighScore());
        assertEquals(0, game.getPowerUpCount(PowerUpType.DOUBLE_POINTS));
    }

    /** Pausing stops time and quitting does not count the score. */
    @Test
    void testPauseAndQuit() {
        game.update(3);
        game.pause();
        game.update(10);
        assertEquals(90.0, game.getTimeLeft());
        assertTrue(game.isPaused());
        game.resume();
        game.update(1);
        assertEquals(89.0, game.getTimeLeft(), 0.001);
        game.quit();
        assertEquals(GameState.QUIT, game.getState());
        assertFalse(game.scoreCounts());
        assertFalse(game.isNewHighScore());
    }

    /** Adds a known fish and hooks it without waiting for a spawn.
     * @param species the species to use
     * @param word the word to type
     * @return the hooked fish
     */
    private Fish hook(FishSpecies species, String word) {
        Fish fish = new Fish(species, List.of(word), 10, 0.5, 1);
        game.addFish(fish);
        game.hookFish(fish);
        return fish;
    }
}
