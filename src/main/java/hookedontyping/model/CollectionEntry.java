package hookedontyping.model;

/**
 * Stores the catch count and largest recorded size for one fish species.
 *
 * @author Jawad Chams
 */
public class CollectionEntry {
    private final FishSpecies species;
    private int catchCount;
    private double largestSize;
    public CollectionEntry(FishSpecies species) { this.species = species; }
    public FishSpecies getSpecies() { return species; }
    public FishRarity getRarity() { return species.getRarity(); }
    public int getCatchCount() { return catchCount; }
    public double getLargestSize() { return largestSize; }
    public boolean isDiscovered() { return catchCount > 0; }
    public void incrementCount() { catchCount++; }
    public void updateLargestSize(double size) { largestSize = Math.max(largestSize, size); }
}
