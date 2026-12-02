package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The 3 ponds and 9 stages. This is the only place the stage settings are typed in.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class StageCatalog {
    private static final List<Stage> STAGES = new ArrayList<>();
    private static final List<Pond> PONDS = new ArrayList<>();

    static {
        Pond sunny = new Pond(1, "Sunny Shore", 600);
        Pond lily = new Pond(2, "Lily Marsh", 1200);
        Pond moon = new Pond(3, "Moonlit Depths", 1800);
        PONDS.add(sunny);
        PONDS.add(lily);
        PONDS.add(moon);

        add(sunny, 150, new int[]{55, 25, 15, 5}, 1.00, 0.00, "sunny_shore_1.png");
        add(sunny, 200, new int[]{50, 27, 17, 6}, 0.95, 0.00, "sunny_shore_2.png");
        add(sunny, 250, new int[]{45, 29, 19, 7}, 0.90, 0.00, "sunny_shore_3.png");
        add(lily, 300, new int[]{42, 28, 22, 8}, 0.85, 0.10, "lily_marsh_1.png");
        add(lily, 400, new int[]{38, 29, 24, 9}, 0.80, 0.15, "lily_marsh_2.png");
        add(lily, 500, new int[]{34, 30, 26, 10}, 0.75, 0.20, "lily_marsh_3.png");
        add(moon, 450, new int[]{30, 31, 28, 11}, 0.70, 0.25, "moonlit_depths_1.png");
        add(moon, 600, new int[]{27, 31, 30, 12}, 0.65, 0.30, "moonlit_depths_2.png");
        add(moon, 750, new int[]{24, 31, 32, 13}, 0.60, 0.35, "moonlit_depths_3.png");
    }

    /** Makes the next stage, adds it to its pond and to the list of stages. */
    private static void add(Pond pond, int target, int[] chances, double multiplier,
                            double twoWordChance, String background) {
        Stage stage = new Stage(STAGES.size() + 1, pond.getStages().size() + 1, pond,
                target, chances, multiplier, twoWordChance, background);
        pond.addStage(stage);
        STAGES.add(stage);
    }

    /**
     * @param number the stage number, 1 to 9
     * @return that stage
     */
    public static Stage getStage(int number) {
        return STAGES.get(number - 1);
    }

    /** @return all 9 stages, in order */
    public static List<Stage> getStages() {
        return List.copyOf(STAGES);
    }

    /** @return all 3 ponds, in order */
    public static List<Pond> getPonds() {
        return List.copyOf(PONDS);
    }
}
