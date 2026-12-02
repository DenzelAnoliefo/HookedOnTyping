package hookedontyping.model;

public class Equipment {
    private int rodLevel = 1;
    private int baitLevel = 1;
    public int getRodLevel() { return rodLevel; }
    public int getBaitLevel() { return baitLevel; }
    public void increaseRodLevel() { if (rodLevel < 3) rodLevel++; }
    public void increaseBaitLevel() { if (baitLevel < 3) baitLevel++; }
    void restoreLevels(int rod, int bait) { rodLevel = rod; baitLevel = bait; }
}
