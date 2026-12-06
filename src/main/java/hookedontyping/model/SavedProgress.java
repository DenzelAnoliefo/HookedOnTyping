package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks current and last-played stages, completed stages, and unlocked stages.
 *
 * @author Jawad Chams
 */
public class SavedProgress {
    private int currentLevel;
    private int lastPlayedLevel;
    private final List<Integer> completedLevels = new ArrayList<>();
    private final List<Integer> unlockedLevels = new ArrayList<>();

    public SavedProgress(int firstLevel) {
        currentLevel = firstLevel;
        lastPlayedLevel = firstLevel;
        unlockedLevels.add(firstLevel);
    }
    public int getCurrentLevel() { return currentLevel; }
    public int getLastPlayedLevel() { return lastPlayedLevel; }
    public int resumeFromLastLevel() { return lastPlayedLevel; }
    public List<Integer> getCompletedLevels() { return List.copyOf(completedLevels); }
    public List<Integer> getUnlockedLevels() { return List.copyOf(unlockedLevels); }
    public boolean isUnlocked(int level) { return unlockedLevels.contains(level); }
    public boolean isCompleted(int level) { return completedLevels.contains(level); }
    public void setCurrentLevel(int level) { currentLevel = level; lastPlayedLevel = level; }
    public void recordLevelCompletion(int level) {
        if (!completedLevels.contains(level)) completedLevels.add(level);
    }
    public void unlockLevel(int level) {
        if (level >= 1 && level <= 9 && !isUnlocked(level)) unlockedLevels.add(level);
    }
    public int getHighestUnlockedLevel() {
        return unlockedLevels.stream().mapToInt(Integer::intValue).max().orElse(1);
    }
}
