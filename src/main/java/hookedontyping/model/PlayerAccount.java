package hookedontyping.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents one player's account in HookedOnTyping.
 *
 * <p>An account has a username and a hashed password, and it owns everything
 * that belongs to that player: their settings, saved progress, typing
 * statistics, fish collection book and their best score on each level.
 * Those all live in their own classes so this one just keeps them tied to
 * the right player. It also keeps the player's coins and fishing equipment,
 * which the Shop and the end of each stage change.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
public class PlayerAccount {

    /** The player's username, which is unique. */
    private final String username;

    /** Coins the player can spend in the Shop. Never goes below 0. */
    private int coins;

    /** The player's rod and bait levels, which start at 1. */
    private final Equipment equipment = new Equipment();

    /** Hash of the player's password (we never store the actual password). */
    private String passwordHash;

    /** The player's sound and music settings. */
    private final PlayerSettings settings;

    /** Which levels the player has unlocked, finished and is currently on. */
    private final SavedProgress savedProgress;

    /** The player's typing stats. Gets replaced if a parent resets them. */
    private TypingStatistics typingStatistics;

    /** The fish this player has caught so far. */
    private final FishingCollectionBook collectionBook;

    /** The player's best score on each level they've played. */
    private final List<LevelHighScore> levelHighScores;

    /**
     * Makes a new account with default settings, starting progress, empty
     * stats and an empty collection book.
     *
     * @param username     the player's username (can't be blank)
     * @param passwordHash the password, already hashed (can't be blank)
     * @throws IllegalArgumentException if either one is null or blank
     */
    public PlayerAccount(String username, String passwordHash) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username must not be empty.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be empty.");
        }
        this.username = username;
        this.passwordHash = passwordHash;
        this.settings = new PlayerSettings();
        this.savedProgress = new SavedProgress(1);
        this.typingStatistics = new TypingStatistics();
        this.collectionBook = new FishingCollectionBook();
        this.levelHighScores = new ArrayList<>();
    }

    /**
     * Checks if the password typed on the login screen is right.
     * (The class diagram calls this parameter "username" by mistake, it's
     * actually the password.)
     *
     * @param password the password the player typed
     * @return true if it's correct
     */
    public boolean verifyPassword(String password) {
        return PasswordHasher.matches(password, passwordHash);
    }

    /**
     * Changes the password. Checking the password rules happens before this
     * gets called, in AccountManager or ParentalControls.
     *
     * <p>Claude / ChatGPT helped us understand why we check the new password before we hash and store it.</p>
     *
     * @param newPassword the new password (can't be blank)
     * @throws IllegalArgumentException if newPassword is null or blank
     */
    public void updatePassword(String newPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("New password must not be empty.");
        }
        this.passwordHash = PasswordHasher.hash(newPassword);
    }

    /**
     * Saves a score for a level, but only keeps it if it beats the player's
     * old best on that level (or if it's their first time playing it).
     *
     * <p>Claude / ChatGPT helped us work out when to add a score for a level and when to update its existing best score.</p>
     *
     * @param levelNumber which level the score is for (1 to 9)
     * @param score       the score they got (0 or higher)
     * @throws IllegalArgumentException if the level or score is out of range
     */
    public void updateLevelHighScore(int levelNumber, int score) {
        if (levelNumber < 1 || levelNumber > 9) {
            throw new IllegalArgumentException("Level number must be 1 to 9.");
        }
        if (score < 0) {
            throw new IllegalArgumentException("Score must not be negative.");
        }
        LevelHighScore existing = findLevelHighScore(levelNumber);
        if (existing == null) {
            levelHighScores.add(new LevelHighScore(levelNumber, score));
        } else {
            existing.updateScore(score);
        }
    }

    /**
     * Gets the player's overall high score, which is their best score on
     * any single level.
     *
     * @return the highest score, or 0 if they haven't played yet
     */
    public int getHighestScore() {
        int best = 0;
        for (LevelHighScore record : levelHighScores) {
            best = Math.max(best, record.getScore());
        }
        return best;
    }

    /**
     * Gets the level record with the player's highest score. AccountManager
     * uses this to update the high score table.
     *
     * <p>Claude / ChatGPT helped us understand how to keep track of the highest score as we go through the list.</p>
     *
     * @return the best record, or null if they haven't played yet
     */
    public LevelHighScore getBestLevelHighScore() {
        LevelHighScore best = null;
        for (LevelHighScore record : levelHighScores) {
            if (best == null || record.getScore() > best.getScore()) {
                best = record;
            }
        }
        return best;
    }

    /**
     * Gets the player's best score on one level.
     *
     * @param levelNumber the level to check
     * @return the best score, or 0 if they haven't played that level
     */
    public int getLevelHighScore(int levelNumber) {
        LevelHighScore record = findLevelHighScore(levelNumber);
        return record == null ? 0 : record.getScore();
    }

    /**
     * Clears the player's typing stats by swapping in a new empty
     * TypingStatistics. Their progress, high scores, settings and fish
     * collection stay the same (see wireframe W13a). Only ParentalControls
     * should call this.
     */
    void resetTypingStatistics() {
        this.typingStatistics = new TypingStatistics();
    }

    /**
     * Puts the old typing stats back if a reset couldn't be saved, so
     * nothing changes when the save fails.
     *
     * @param statistics the old stats
     */
    void restoreTypingStatistics(TypingStatistics statistics) {
        this.typingStatistics = statistics;
    }

    /**
     * Puts the old password hash back if a password reset couldn't be saved.
     *
     * @param hash the old hash
     */
    void restorePasswordHash(String hash) {
        this.passwordHash = hash;
    }

    /**
     * Looks for the high score record for a level.
     *
     * @param levelNumber the level to look for
     * @return the record, or null if there isn't one
     */
    private LevelHighScore findLevelHighScore(int levelNumber) {
        for (LevelHighScore record : levelHighScores) {
            if (record.getLevelNumber() == levelNumber) {
                return record;
            }
        }
        return null;
    }

    /**
     * Gets how many coins the player has.
     *
     * @return the coin balance
     */
    public int getCoins() { return coins; }

    /**
     * Adds coins, for example the coins earned in a stage, or a refund when
     * a Shop purchase couldn't be saved.
     *
     * @param amount how many coins to add (0 or more)
     * @throws IllegalArgumentException if amount is negative
     */
    public void addCoins(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Coins cannot be negative.");
        coins += amount;
    }

    /**
     * Takes coins away for a Shop purchase, but only if the player has enough.
     *
     * @param amount how many coins to spend
     * @return true if the coins were taken, false if amount is negative or
     *         the player doesn't have enough (nothing changes then)
     */
    public boolean spendCoins(int amount) {
        if (amount < 0 || coins < amount) return false;
        coins -= amount;
        return true;
    }

    /**
     * Gets the player's rod and bait levels.
     *
     * @return the equipment
     */
    public Equipment getEquipment() { return equipment; }

    /**
     * Gets the username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the password hash. The storage class needs this to save accounts.
     *
     * @return the password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Gets the player's settings.
     *
     * @return the settings
     */
    public PlayerSettings getSettings() {
        return settings;
    }

    /**
     * Gets the player's saved progress.
     *
     * @return the saved progress
     */
    public SavedProgress getSavedProgress() {
        return savedProgress;
    }

    /**
     * Gets the player's typing stats.
     *
     * @return the typing statistics
     */
    public TypingStatistics getTypingStatistics() {
        return typingStatistics;
    }

    /**
     * Gets the player's fish collection book.
     *
     * @return the collection book
     */
    public FishingCollectionBook getCollectionBook() {
        return collectionBook;
    }

    /**
     * Gets the player's best score on each level. The list can't be edited
     * from outside, use updateLevelHighScore() instead.
     *
     * @return the level high scores
     */
    public List<LevelHighScore> getLevelHighScores() {
        return Collections.unmodifiableList(levelHighScores);
    }
}
