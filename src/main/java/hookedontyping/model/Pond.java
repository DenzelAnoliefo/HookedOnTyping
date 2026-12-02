package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * One of the three ponds. Each pond has 3 stages and a target score that
 * unlocks the next pond (FR 7, FR 9).
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class Pond {
    private final int number;
    private final String name;
    private final int targetScore;
    private final List<Stage> stages = new ArrayList<>();

    /**
     * Makes a pond with no stages yet.
     *
     * @param number      1 to 3
     * @param name        the name shown on screen
     * @param targetScore total of the best stage scores needed to unlock the next pond
     */
    public Pond(int number, String name, int targetScore) {
        this.number = number;
        this.name = name;
        this.targetScore = targetScore;
    }

    /** @param stage a stage in this pond */
    public void addStage(Stage stage) {
        stages.add(stage);
    }

    /** @return the pond's number, 1 to 3 */
    public int getNumber() {
        return number;
    }

    /** @return the name shown on screen */
    public String getName() {
        return name;
    }

    /** @return the pond's target score */
    public int getTargetScore() {
        return targetScore;
    }

    /** @return the pond's stages, in order */
    public List<Stage> getStages() {
        return List.copyOf(stages);
    }
}
