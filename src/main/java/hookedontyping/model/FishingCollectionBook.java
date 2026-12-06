package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks discovered fish species, catch counts, and the largest fish caught.
 *
 * @author Jawad Chams
 */
public class FishingCollectionBook {
    private final List<CollectionEntry> entries = new ArrayList<>();
    public void recordCatch(Fish fish) {
        CollectionEntry entry = null;
        for (CollectionEntry existing : entries) {
            if (existing.getSpecies() == fish.getSpecies()) { entry = existing; break; }
        }
        if (entry == null) {
            entry = new CollectionEntry(fish.getSpecies());
            entries.add(entry);
        }
        entry.incrementCount();
        entry.updateLargestSize(fish.getSize());
    }
    public List<CollectionEntry> getEntries() { return List.copyOf(entries); }
    public int getDiscoveredSpeciesCount() { return entries.size(); }
}
