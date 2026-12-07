package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the counters, WPM and accuracy calculations.
 *
 * @author Arnav Gandhi
 */
class TypingStatisticsTest {

    private TypingStatistics stats;

    /** Starts with empty statistics. */
    @BeforeEach
    void setUp() { stats = new TypingStatistics(); }

    /** Only correct characters increase. */
    @Test
    void testCorrectKey() {
        stats.recordKey(true);
        stats.recordKey(true);
        assertEquals(2, stats.getCorrectChars());
        assertEquals(0, stats.getErrors());
    }

    /** Only errors increase. */
    @Test
    void testIncorrectKey() {
        stats.recordKey(false);
        stats.recordKey(false);
        assertEquals(2, stats.getErrors());
        assertEquals(0, stats.getCorrectChars());
    }

    /** Counts each completed word. */
    @Test
    void testRecordWord() {
        stats.recordWord();
        assertEquals(1, stats.getWordsTyped());
        stats.recordWord();
        assertEquals(2, stats.getWordsTyped());
    }

    /** Both time values accumulate separately. */
    @Test
    void testAddTime() {
        stats.addTime(10, 15);
        assertEquals(10.0, stats.getTypingTimeSec());
        assertEquals(15.0, stats.getTotalPlayedSec());
        stats.addTime(20, 25);
        assertEquals(30.0, stats.getTypingTimeSec());
        assertEquals(40.0, stats.getTotalPlayedSec());
    }

    /** Checks WPM with 25 characters in half a minute. */
    @Test
    void testWPM() {
        for (int i = 0; i < 25; i++) stats.recordKey(true);
        stats.addTime(30, 30);
        assertEquals(10.0, stats.getWPM());
    }

    /** Checks that partial words are counted. */
    @Test
    void testDecimalWPM() {
        for (int i = 0; i < 7; i++) stats.recordKey(true);
        stats.addTime(30, 30);
        assertEquals(2.8, stats.getWPM(), 0.001);
    }

    /** Avoids dividing by zero. */
    @Test
    void testZeroTime() {
        stats.recordKey(true);
        assertEquals(0.0, stats.getWPM());
    }

    /** No correct characters gives zero WPM. */
    @Test
    void testZeroCharacters() {
        stats.addTime(30, 30);
        assertEquals(0.0, stats.getWPM());
    }

    /** Three correct keys out of four gives 75 percent. */
    @Test
    void testAccuracy() {
        for (int i = 0; i < 3; i++) stats.recordKey(true);
        stats.recordKey(false);
        assertEquals(75.0, stats.getAccuracy());
    }

    /** No input gives zero accuracy. */
    @Test
    void testEmptyAccuracy() {
        assertEquals(0.0, stats.getAccuracy());
    }

    /** All incorrect keys gives zero accuracy. */
    @Test
    void testZeroAccuracy() {
        stats.recordKey(false);
        assertEquals(0.0, stats.getAccuracy());
    }

    /** All correct keys gives full accuracy. */
    @Test
    void testFullAccuracy() {
        stats.recordKey(true);
        assertEquals(100.0, stats.getAccuracy());
    }

    /** Either kind of key press counts as data. */
    @Test
    void testHasData() {
        assertFalse(stats.hasData());
        stats.recordKey(true);
        assertTrue(stats.hasData());
        TypingStatistics other = new TypingStatistics();
        other.recordKey(false);
        assertTrue(other.hasData());
    }

    /** Adds stage totals and keeps the higher peak WPM. */
    @Test
    void testMerge() {
        TypingStatistics first = new TypingStatistics();
        TypingStatistics second = new TypingStatistics();
        for (int i = 0; i < 15; i++) first.recordKey(true);
        for (int i = 0; i < 5; i++) first.recordKey(false);
        first.recordWord();
        first.recordWord();
        first.addTime(15, 20);
        for (int i = 0; i < 10; i++) second.recordKey(true);
        second.recordKey(false);
        second.recordKey(false);
        second.recordWord();
        second.addTime(30, 35);
        stats.merge(first);
        assertEquals(12.0, stats.getPeakWPM());
        stats.merge(second);
        assertEquals(25, stats.getCorrectChars());
        assertEquals(7, stats.getErrors());
        assertEquals(3, stats.getWordsTyped());
        assertEquals(45.0, stats.getTypingTimeSec());
        assertEquals(55.0, stats.getTotalPlayedSec());
        assertEquals(6.667, stats.getWPM(), 0.001);
        assertEquals(12.0, stats.getPeakWPM());
    }

    /** Resets all six values after they have been populated. */
    @Test
    void testReset() {
        TypingStatistics stage = new TypingStatistics();
        stage.recordKey(true);
        stage.recordKey(false);
        stage.recordWord();
        stage.addTime(10, 15);
        stats.merge(stage);
        assertTrue(stats.getPeakWPM() > 0);
        stats.reset();
        assertEquals(0, stats.getCorrectChars());
        assertEquals(0, stats.getErrors());
        assertEquals(0, stats.getWordsTyped());
        assertEquals(0.0, stats.getTypingTimeSec());
        assertEquals(0.0, stats.getTotalPlayedSec());
        assertEquals(0.0, stats.getPeakWPM());
    }
}
