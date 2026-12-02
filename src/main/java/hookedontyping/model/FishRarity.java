package hookedontyping.model;

/**
 * The four fish rarities (FR 5). Each rarity sets a fish's points, word length,
 * base escape time, depth in the pond and swim speed.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public enum FishRarity {
    COMMON(20, 3, 5, 10.0, 0, 0.10),
    UNCOMMON(40, 5, 7, 8.0, 1, 0.12),
    RARE(80, 7, 10, 6.0, 2, 0.15),
    LEGENDARY(160, 10, 14, 5.0, 2, 0.18);

    private final int points;
    private final int minLength;
    private final int maxLength;
    private final double escapeTime;
    private final int depth;
    private final double speed;

    /**
     * Stores the settings for one rarity.
     *
     * @param points     points for catching the fish
     * @param minLength  shortest word length
     * @param maxLength  longest word length
     * @param escapeTime base escape time in seconds (stage 1)
     * @param depth      0 (surface), 1 (middle) or 2 (deep)
     * @param speed      swim speed in pond widths per second
     */
    FishRarity(int points, int minLength, int maxLength, double escapeTime, int depth, double speed) {
        this.points = points;
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.escapeTime = escapeTime;
        this.depth = depth;
        this.speed = speed;
    }

    /** @return points for catching a fish of this rarity */
    public int getPoints() {
        return points;
    }

    /** @return the shortest word length */
    public int getMinLength() {
        return minLength;
    }

    /** @return the longest word length */
    public int getMaxLength() {
        return maxLength;
    }

    /** @return the base escape time in seconds, before the stage multiplier */
    public double getEscapeTime() {
        return escapeTime;
    }

    /** @return the depth lane, 0 to 2 */
    public int getDepth() {
        return depth;
    }

    /** @return the swim speed in pond widths per second */
    public double getSpeed() {
        return speed;
    }
}
