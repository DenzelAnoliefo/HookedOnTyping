package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One of the 9 stages: its target score, spawn chances, escape speed and
 * two-word chance (FR 7, FR 8). Makes the fish for that stage.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class Stage {
    private final int number;
    private final int numberInPond;
    private final Pond pond;
    private final int targetScore;
    private final int[] chances;
    private final double escapeMultiplier;
    private final double twoWordChance;
    private final String background;

    /**
     * Makes a stage.
     *
     * @param number           1 to 9, the stage's ID everywhere
     * @param numberInPond     1 to 3, only for the name shown on screen
     * @param pond             the pond the stage is in
     * @param targetScore      score that clears the stage
     * @param chances          spawn chances in % for Common, Uncommon, Rare, Legendary
     * @param escapeMultiplier multiplies each rarity's base escape time
     * @param twoWordChance    chance (0 to 1) a Common or Uncommon fish has two words
     * @param background       background image file name
     */
    public Stage(int number, int numberInPond, Pond pond, int targetScore,
                 int[] chances, double escapeMultiplier, double twoWordChance, String background) {
        this.number = number;
        this.numberInPond = numberInPond;
        this.pond = pond;
        this.targetScore = targetScore;
        this.chances = chances.clone();
        this.escapeMultiplier = escapeMultiplier;
        this.twoWordChance = twoWordChance;
        this.background = background;
    }

    /**
     * @param score the current score
     * @return true if the score reached this stage's target
     */
    public boolean hasTarget(int score) {
        return score >= targetScore;
    }

    /**
     * Makes a new fish that swims in from off screen.
     *
     * @param wordBank where the fish's words come from
     * @param random   where the randomness comes from
     * @return the new fish
     */
    public Fish nextFish(WordBank wordBank, Random random) {
        return nextFish(wordBank, random, 1);
    }

    public Fish nextFish(WordBank wordBank, Random random, int baitLevel) {
        FishRarity rarity = pickRarity(random, baitLevel);
        List<FishSpecies> options = FishSpecies.ofRarity(rarity);
        FishSpecies species = options.get(random.nextInt(options.size()));

        List<String> words = new ArrayList<>();
        words.add(wordBank.nextWord(rarity.getMinLength(), rarity.getMaxLength()));
        boolean canHaveTwo = rarity == FishRarity.COMMON || rarity == FishRarity.UNCOMMON;
        if (canHaveTwo && random.nextDouble() < twoWordChance) {
            words.add(wordBank.nextWord(rarity.getMinLength(), rarity.getMaxLength()));
        }

        int direction = random.nextBoolean() ? 1 : -1;
        double x = direction == 1 ? -0.05 : 1.05;
        return new Fish(species, words, getEscapeTime(rarity), x, direction);
    }

    /** Rolls a rarity using this stage's spawn chances. */
    private FishRarity pickRarity(Random random, int baitLevel) {
        int roll = random.nextInt(100);
        // Each bait upgrade shifts five percentage points from Common to Rare.
        int boost = (baitLevel - 1) * 5;
        for (FishRarity rarity : FishRarity.values()) {
            int chance = getChance(rarity);
            if (rarity == FishRarity.COMMON) chance -= boost;
            if (rarity == FishRarity.RARE) chance += boost;
            roll -= chance;
            if (roll < 0) {
                return rarity;
            }
        }
        return FishRarity.COMMON;
    }

    /**
     * @param rarity a rarity
     * @return that rarity's escape time on this stage, in seconds
     */
    public double getEscapeTime(FishRarity rarity) {
        return rarity.getEscapeTime() * escapeMultiplier;
    }

    /**
     * @param rarity a rarity
     * @return that rarity's spawn chance on this stage, in %
     */
    public int getChance(FishRarity rarity) {
        return chances[rarity.ordinal()];
    }

    /** @return the name shown on screen, for example "Lily Marsh - Stage 2" (FR 41) */
    public String getName() {
        return pond.getName() + " - Stage " + numberInPond;
    }

    /** @return the stage's number, 1 to 9 */
    public int getNumber() {
        return number;
    }

    /** @return the stage's number in its pond, 1 to 3 */
    public int getNumberInPond() {
        return numberInPond;
    }

    /** @return the pond the stage is in */
    public Pond getPond() {
        return pond;
    }

    /** @return the score that clears the stage */
    public int getTargetScore() {
        return targetScore;
    }

    /** @return the escape time multiplier */
    public double getEscapeMultiplier() {
        return escapeMultiplier;
    }

    /** @return the chance (0 to 1) a Common or Uncommon fish has two words */
    public double getTwoWordChance() {
        return twoWordChance;
    }

    /** @return the background image file name */
    public String getBackground() {
        return background;
    }
}
