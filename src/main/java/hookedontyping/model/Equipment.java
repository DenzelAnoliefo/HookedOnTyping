package hookedontyping.model;

/**
 * Stores the player's rod and bait upgrade levels, from one to three.
 *
 * @author Jawad Chams
 */
public class Equipment {
    private int rodLevel = 1;
    private int baitLevel = 1;
    public int getRodLevel() { return rodLevel; }
    public int getBaitLevel() { return baitLevel; }
    public void increaseRodLevel() { if (rodLevel < 3) rodLevel++; }
    public void increaseBaitLevel() { if (baitLevel < 3) baitLevel++; }
    void restoreLevels(int rod, int bait) { rodLevel = rod; baitLevel = bait; }
}
