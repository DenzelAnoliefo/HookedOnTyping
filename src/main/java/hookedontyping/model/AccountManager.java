package hookedontyping.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Keeps track of all the player accounts on this computer. It handles
 * creating accounts, logging in, finding accounts and saving.
 *
 * <p>It doesn't touch any files itself. Everything is loaded and saved
 * through the StorageService interface, so it doesn't matter how the data
 * actually gets written. It also holds the shared high score table.</p>
 *
 * <p>Usernames aren't case sensitive, so "Sam" and "sam" count as the same
 * account. That way two kids can't make accounts that look almost the same.</p>
 *
 * <p>It also holds the parent PIN hash and the password rule, so all of the
 * game's saved data goes to storage together in one save.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
public class AccountManager {

    /** Usernames have to be 1 to 20 letters or numbers. */
    public static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9]{1,20}$");

    /** Passwords have to be at least 4 characters with no spaces. */
    public static final String DEFAULT_PASSWORD_RULE = "^\\S{4,}$";

    /** Message the GUI shows when a username breaks the rule. */
    public static final String USERNAME_RULE_MESSAGE =
            "Usernames can only use letters and numbers (1 to 20 characters).";

    /** Message the GUI shows when a password breaks the rule. */
    public static final String PASSWORD_RULE_MESSAGE =
            "Passwords need at least 4 characters and no spaces.";

    /** Message the GUI shows when the two typed passwords aren't the same. */
    public static final String PASSWORD_MISMATCH_MESSAGE =
            "The passwords don't match. Please type the same password twice.";

    /** All the player accounts. */
    private final List<PlayerAccount> accounts;

    /** The high score table that all players share. */
    private final GlobalLeaderboard leaderboard;

    /** What we use to load and save the accounts and high score table. */
    private final StorageService storage;

    /** Hash of the parent PIN, or null if no PIN has been set yet. */
    private String pinHash;

    /** The regex new passwords have to match. */
    private String passwordComplexity;

    /**
     * Sets up the manager and loads the saved accounts, high score table,
     * PIN and password rule. If nothing has been saved yet (like the first
     * time the game runs), it starts with no accounts, the default high
     * scores, no PIN and the default password rule.
     *
     * <p>Claude / ChatGPT helped us work out what to load from storage and when to use the default settings and scores.</p>
     *
     * @param storage where to load and save data (can't be null)
     * @throws IllegalArgumentException if storage is null
     */
    public AccountManager(StorageService storage) {
        if (storage == null) {
            throw new IllegalArgumentException("Storage must not be null.");
        }
        this.storage = storage;
        pinHash = storage.loadPINHash();
        passwordComplexity = storage.loadPasswordComplexity();
        if (passwordComplexity == null) passwordComplexity = DEFAULT_PASSWORD_RULE;

        List<PlayerAccount> loaded = storage.loadAccounts();
        this.accounts = new ArrayList<>();
        if (loaded != null) {
            for (PlayerAccount account : loaded) {
                if (account != null) {
                    accounts.add(account);
                }
            }
        }

        GlobalLeaderboard loadedBoard = storage.loadLeaderboard();
        this.leaderboard = loadedBoard != null ? loadedBoard : new GlobalLeaderboard();
    }

    /**
     * Tries to log a player in.
     *
     * @param username the username they typed
     * @param password the password they typed
     * @return their account, or null if the username or password is wrong.
     *         We don't say which one was wrong so nobody can figure out which
     *         usernames exist (wireframe W3a).
     */
    public PlayerAccount login(String username, String password) {
        PlayerAccount account = findAccount(username);
        if (account == null || !account.verifyPassword(password)) {
            return null;
        }
        return account;
    }

    /**
     * Makes a new account from the Create Account screen, where the password
     * is typed twice. Checks the two passwords match first, then does
     * everything the two-argument version does.
     *
     * @param username        the new username (letters and numbers only, not taken)
     * @param password        the new password
     * @param confirmPassword the password typed a second time
     * @return the new account
     * @throws IllegalArgumentException if the passwords don't match, or for any
     *         reason the two-argument version would throw it
     * @throws IllegalStateException if saving fails
     */
    public PlayerAccount createAccount(String username, String password, String confirmPassword) {
        if (!passwordsMatch(password, confirmPassword)) {
            throw new IllegalArgumentException(PASSWORD_MISMATCH_MESSAGE);
        }
        return createAccount(username, password);
    }

    /**
     * Makes a new account and saves it right away.
     *
     * <p>Claude / ChatGPT helped us walk through the username and password checks and why we remove the new account if saving fails.</p>
     *
     * @param username the new username (letters and numbers only, not taken)
     * @param password the new password (has to follow the current password rule)
     * @return the new account
     * @throws IllegalArgumentException if the username or password isn't
     *         allowed, or the username is taken. The message can be shown
     *         straight to the user.
     * @throws IllegalStateException if saving fails. The account doesn't get
     *         added in that case.
     */
    public PlayerAccount createAccount(String username, String password) {
        String trimmed = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(USERNAME_RULE_MESSAGE);
        }
        if (findAccount(trimmed) != null) {
            throw new IllegalArgumentException("That username is already taken. Please choose another one.");
        }
        if (!isValidPassword(password, passwordComplexity)) {
            throw new IllegalArgumentException(PASSWORD_RULE_MESSAGE);
        }

        PlayerAccount account = new PlayerAccount(trimmed, PasswordHasher.hash(password));
        accounts.add(account);
        if (!saveAll()) {
            accounts.remove(account);
            throw new IllegalStateException("The new account could not be saved. Please try again.");
        }
        return account;
    }

    /**
     * Finds an account by its username. Capitals and extra spaces at the
     * start or end don't matter.
     *
     * @param username the username to look for
     * @return the account, or null if there isn't one with that name
     */
    public PlayerAccount findAccount(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        String wanted = username.trim();
        for (PlayerAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(wanted)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Saves a player's progress. If the stage score counts, the screen calls
     * recordStageScore() first, then this. The GUI should only show
     * "Progress saved" if this returns true.
     *
     * @param account the player whose progress is being saved
     * @param trigger why the save was requested
     * @return true if the complete save succeeded
     */
    public boolean saveProgress(PlayerAccount account, SaveTrigger trigger) {
        if (account == null || trigger == null || !accounts.contains(account)) {
            return false;
        }
        // The controller submits the actual attempt score separately.
        return saveAll();
    }

    /**
     * Saves everything in one go: all the accounts, the high score table,
     * the PIN hash and the password rule. saveProgress() uses this, and so
     * does ParentalControls after a parent changes something.
     *
     * @return true if the save worked
     */
    public boolean saveAll() {
        return storage.saveAll(Collections.unmodifiableList(accounts), leaderboard,
                pinHash, passwordComplexity);
    }

    /**
     * Gets the saved PIN hash. ParentalControls uses this when it starts up.
     *
     * @return the PIN hash, or null if no PIN has been set yet
     */
    String getPINHash() { return pinHash; }

    /**
     * Gets the current password rule.
     *
     * @return the rule as a regex
     */
    String getPasswordComplexity() { return passwordComplexity; }

    /**
     * Changes the PIN hash and password rule, then saves. If the save fails,
     * the old values are put back so nothing changes.
     *
     * <p>Claude / ChatGPT helped us debug how to put back the old PIN hash and password rule if saving fails.</p>
     *
     * @param pin  the new PIN hash
     * @param rule the new password rule
     * @return true if it saved
     */
    boolean saveSupervisorSettings(String pin, String rule) {
        String oldPin = pinHash;
        String oldRule = passwordComplexity;
        pinHash = pin;
        passwordComplexity = rule;
        if (saveAll()) return true;
        pinHash = oldPin;
        passwordComplexity = oldRule;
        return false;
    }

    /**
     * Records a stage score that counts (the stage was cleared or failed, not
     * quit). It updates the player's best for that stage and their spot on
     * the high score table. It doesn't save, so call saveProgress() after.
     *
     * <p>Claude / ChatGPT helped us understand how to get stage score to update both the player's best score and the shared leaderboard.</p>
     *
     * @param account the player
     * @param stage   the stage number, 1 to 9
     * @param score   the score from that attempt
     */
    public void recordStageScore(PlayerAccount account, int stage, int score) {
        account.updateLevelHighScore(stage, score);
        leaderboard.updateEntry(account.getUsername(), stage, score);
    }

    /**
     * Checks if a password follows a rule (written as a regex).
     *
     * @param password the password to check
     * @param rule     the regex the whole password has to match
     * @return true if the password isn't null and matches the rule
     */
    static boolean isValidPassword(String password, String rule) {
        return password != null && Pattern.matches(rule, password);
    }

    /**
     * Checks if the password and the confirmation typed are exactly the same.
     *
     * @param password        the first password typed
     * @param confirmPassword the second password typed
     * @return true if neither is null and they're the same
     */
    static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    /**
     * Gets all the accounts in the order they were made. The Parent/Teacher
     * screen uses this for its list of players (wireframe W13). The list
     * can't be edited from outside.
     *
     * @return the accounts
     */
    public List<PlayerAccount> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    /**
     * Gets the shared high score table.
     *
     * @return the global leaderboard
     */
    public GlobalLeaderboard getLeaderboard() {
        return leaderboard;
    }
}
