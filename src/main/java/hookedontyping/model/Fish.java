package hookedontyping.model;

import java.util.List;

/**
 * One fish swimming in the pond. Stage.nextFish() makes it, and Game moves it,
 * hooks it, and either catches it or lets it get away.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class Fish {
    private final FishSpecies species;
    private final List<String> words;
    private int wordIndex;
    private final double escapeTime;
    private double escapeLeft;
    private double size;
    private double x;
    private final int direction;
    private boolean hooked;

    /**
     * Makes a fish.
     *
     * @param species    which fish it is
     * @param words      one word, or two for a two-word fish (FR 8)
     * @param escapeTime seconds before it gets away once hooked
     * @param x          starting position, 0.0 (left) to 1.0 (right)
     * @param direction  +1 swims right, -1 swims left
     */
    public Fish(FishSpecies species, List<String> words, double escapeTime, double x, int direction) {
        this.species = species;
        this.words = List.copyOf(words);
        this.escapeTime = escapeTime;
        this.escapeLeft = escapeTime;
        this.x = x;
        this.direction = direction;
    }

    /** @return which fish it is */
    public FishSpecies getSpecies() {
        return species;
    }

    /** @return the fish's rarity */
    public FishRarity getRarity() {
        return species.getRarity();
    }

    /** @return the points before any power-up */
    public int getBasePoints() {
        return getRarity().getPoints();
    }

    /** @return the depth lane, 0 to 2 */
    public int getDepth() {
        return getRarity().getDepth();
    }

    /** @return the word being typed now */
    public String getCurrentWord() {
        return words.get(wordIndex);
    }

    /** @return true if there's another word after this one */
    public boolean hasNextWord() {
        return wordIndex < words.size() - 1;
    }

    /** Moves on to the next word and refills the escape timer (D2). */
    public void nextWord() {
        wordIndex++;
        escapeLeft = escapeTime;
    }

    /**
     * Lowers the escape timer.
     *
     * @param seconds seconds that went by
     */
    public void decEscapeTime(double seconds) {
        escapeLeft = Math.max(0, escapeLeft - seconds);
    }

    /** @return true once the escape timer reaches 0 */
    public boolean hasEscaped() {
        return escapeLeft <= 0;
    }

    /** @return the escape time left as a fraction from 0 to 1, for the bar (FR 4) */
    public double getEscapeFraction() {
        return escapeLeft / escapeTime;
    }

    /**
     * Swims the fish, unless it's hooked.
     *
     * @param seconds seconds that went by
     */
    public void move(double seconds) {
        if (!hooked) {
            x += direction * getRarity().getSpeed() * seconds;
        }
    }

    /** @return true once the fish has swum out of the pond */
    public boolean isOffScreen() {
        return x < -0.1 || x > 1.1;
    }

    /** @return position across the pond, 0.0 to 1.0 */
    public double getX() {
        return x;
    }

    /** @return +1 if the fish swims right, -1 if it swims left */
    public int getDirection() {
        return direction;
    }

    /** @param x new position across the pond */
    public void setX(double x) {
        this.x = x;
    }

    /** @return true if the fish is on the hook */
    public boolean isHooked() {
        return hooked;
    }

    /** @param hooked whether the fish is on the hook */
    public void setHooked(boolean hooked) {
        this.hooked = hooked;
    }

    /** @return size in cm, set when caught (0 before that) */
    public double getSize() {
        return size;
    }

    /** @param size size in cm */
    public void setSize(double size) {
        this.size = size;
    }
}
