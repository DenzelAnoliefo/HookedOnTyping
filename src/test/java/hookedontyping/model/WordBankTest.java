package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.io.IOException;

/**
 * Tests word selection, repetition and loading.
 *
 * @author Arnav Gandhi
 */
class WordBankTest {

    private WordBank bank;

    /** Uses a small word list with known lengths. */
    @BeforeEach
    void setUp() { bank = new WordBank(List.of("cat", "fish", "apple", "planet", "keyboard"), new Random(1)); }

    /** Only words inside the requested range are returned. */
    @Test
    void testLength() throws Exception {
        assertEquals("cat", bank.nextWord(3, 3));
        assertEquals("planet", bank.nextWord(6, 6));
        assertEquals("keyboard", bank.nextWord(7, 10));
    }

    /** All eligible words are used before repeating. */
    @Test
    void testNoRepeat() throws Exception {
        String first = bank.nextWord(3, 5);
        String second = bank.nextWord(3, 5);
        String third = bank.nextWord(3, 5);
        assertEquals(Set.of("cat", "fish", "apple"), new HashSet<>(List.of(first, second, third)));
        assertTrue(List.of(first, second, third).contains(bank.nextWord(3, 5)));
    }

    /** Starting another stage clears the used words. */
    @Test
    void testReset() throws Exception {
        WordBank words = new WordBank(List.of("cat", "dog"), new Random() {
            @Override public int nextInt(int bound) { return 0; }
        });
        assertEquals("cat", words.nextWord(3, 3));
        words.resetForNewStage();
        assertEquals("cat", words.nextWord(3, 3));
    }

    /** A range with no eligible words is rejected. */
    @Test
    void testMissingLength() throws Exception {
        assertThrows(IllegalStateException.class, () -> bank.nextWord(20, 25));
    }

    /** Loads the actual word list from the project resources. */
    @Test
    void testLoad() throws Exception {
        WordBank loaded = WordBank.load("words.txt", new Random(1));
        String word = loaded.nextWord(3, 5);
        assertTrue(word.length() >= 3 && word.length() <= 5);
    }

    /** A missing resource throws an IOException. */
    @Test
    void testMissingFile() throws Exception {
        assertThrows(IOException.class, () -> WordBank.load("missing-words.txt", new Random(1)));
    }
}
