package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The fish species, two per rarity, each with a size range in cm (FR 58).
 * The screen can pick each species' sprite from its enum name (for example koi.png).
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public enum FishSpecies {
    MINNOW("Minnow", FishRarity.COMMON, 3, 8),
    BLUEGILL("Bluegill", FishRarity.COMMON, 10, 25),
    PERCH("Perch", FishRarity.UNCOMMON, 15, 35),
    BASS("Bass", FishRarity.UNCOMMON, 25, 60),
    KOI("Koi", FishRarity.RARE, 30, 75),
    PIKE("Pike", FishRarity.RARE, 40, 110),
    GOLDEN_CARP("Golden Carp", FishRarity.LEGENDARY, 50, 100),
    PHANTOM_EEL("Phantom Eel", FishRarity.LEGENDARY, 60, 150);

    private final String name;
    private final FishRarity rarity;
    private final double minSize;
    private final double maxSize;

    /**
     * Stores the settings for one species.
     *
     * @param name    the name shown on screen
     * @param rarity  the species' rarity
     * @param minSize smallest size in cm
     * @param maxSize largest size in cm
     */
    FishSpecies(String name, FishRarity rarity, double minSize, double maxSize) {
        this.name = name;
        this.rarity = rarity;
        this.minSize = minSize;
        this.maxSize = maxSize;
    }

    /** @return the name shown on screen */
    public String getName() {
        return name;
    }

    /** @return the species' rarity */
    public FishRarity getRarity() {
        return rarity;
    }

    /**
     * Picks a random size for a caught fish.
     *
     * @param random where the randomness comes from
     * @return a size in cm between the min and max, rounded to 1 decimal
     */
    public double randomSize(Random random) {
        return randomSize(random, 1);
    }

    public double randomSize(Random random, int rodLevel) {
        // Higher rods take the best of two or three size rolls.
        double roll = random.nextDouble();
        for (int i = 1; i < rodLevel; i++) roll = Math.max(roll, random.nextDouble());
        double size = minSize + roll * (maxSize - minSize);
        return Math.round(size * 10) / 10.0;
    }

    /**
     * Lists the species of one rarity.
     *
     * @param rarity the rarity to look for
     * @return every species with that rarity
     */
    public static List<FishSpecies> ofRarity(FishRarity rarity) {
        List<FishSpecies> result = new ArrayList<>();
        for (FishSpecies species : values()) {
            if (species.rarity == rarity) {
                result.add(species);
            }
        }
        return result;
    }
}
