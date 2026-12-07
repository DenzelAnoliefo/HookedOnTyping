package hookedontyping.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Tests the stages stored within a pond.
 *
 * @author Arnav Gandhi
 */
class PondTest {

    /** Stages are added in order. */
    @Test
    void testAddStage() {
        Pond pond = new Pond(1, "Sunny Shore", 600);
        Stage first = new Stage(1, 1, pond, 150, new int[]{55,25,15,5}, 1, 0, "one.png");
        Stage second = new Stage(2, 2, pond, 200, new int[]{50,27,17,6}, 0.95, 0, "two.png");
        assertTrue(pond.getStages().isEmpty());
        pond.addStage(first);
        pond.addStage(second);
        assertEquals(List.of(first, second), pond.getStages());
    }

    /** The returned list cannot be used to change the pond. */
    @Test
    void testStageList() {
        Pond pond = new Pond(1, "Sunny Shore", 600);
        assertThrows(UnsupportedOperationException.class, () -> pond.getStages().add(null));
    }
}
