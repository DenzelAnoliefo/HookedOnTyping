package hookedontyping.model;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * The Parent/Teacher controls, which are locked behind a PIN saved on the
 * computer.
 *
 * <p>Entering the right PIN with verifyPIN() unlocks the controls, and they
 * stay unlocked until lock() is called. The GUI should call lock() when the
 * parent goes back to the Main Menu so the PIN is needed every time
 * (wireframe W13). If anything protected is called while the controls are
 * locked, it throws an IllegalStateException. This is how we make sure a
 * player can't reset someone else's password or stats (spec 3.1.7).</p>
 *
 * <p>On a new install there's no PIN yet (it's null). The parent sets one
 * the first time with setPIN(). The PIN and the password rule are saved
 * through AccountManager along with everything else.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
public class ParentalControls {

    /** The PIN has to be 4 to 8 digits. */
    public static final Pattern PIN_PATTERN = Pattern.compile("^\\d{4,8}$");

    /** Message the GUI shows when the PIN breaks the rule. */
    public static final String PIN_RULE_MESSAGE = "The PIN must be 4 to 8 numbers.";

    /** Hash of the parent PIN, or null if no PIN has been set yet. */
    private String parentPINHash;

    /** The regex a new password has to match when a parent resets it. */
    private String passwordComplexity;

    /** Used to get to the players' accounts and to save changes. */
    private final AccountManager accountManager;

    /** True after the right PIN is entered, until lock() is called. */
    private boolean unlocked;

    /**
     * Sets up the parental controls using the PIN already saved in the
     * AccountManager. This is the one the screens should use. The controls
     * start out locked.
     *
     * @param accountManager the account manager to use
     */
    public ParentalControls(AccountManager accountManager) {
        this(accountManager, accountManager.getPINHash());
    }

    /**
     * Sets up the parental controls with a specific PIN hash. They start out
     * locked, and the password rule comes from the AccountManager.
     *
     * @param accountManager the account manager to use (can't be null)
     * @param parentPINHash  the saved PIN hash, or null if no PIN is set yet
     * @throws IllegalArgumentException if accountManager is null
     */
    public ParentalControls(AccountManager accountManager, String parentPINHash) {
        if (accountManager == null) {
            throw new IllegalArgumentException("Account manager must not be null.");
        }
        this.accountManager = accountManager;
        this.parentPINHash = parentPINHash;
        this.passwordComplexity = accountManager.getPasswordComplexity();
        this.unlocked = false;
    }

    /**
     * Checks the PIN the parent typed. The right PIN unlocks the controls
     * and a wrong one locks them. There's no limit on tries since the PIN is
     * just there to keep kids out (wireframe W4a).
     *
     * <p>Claude / ChatGPT helped us check when the right PIN unlocks the controls and when a wrong PIN locks them.</p>
     *
     * @param pin the PIN that was typed
     * @return true if it's the right PIN
     */
    public boolean verifyPIN(String pin) {
        unlocked = hasPIN() && PasswordHasher.matches(pin, parentPINHash);
        return unlocked;
    }

    /**
     * Sets a new PIN. This works if there's no PIN yet (first time setup),
     * or if the controls are already unlocked (changing the PIN). The new
     * PIN is saved right away, and setting it also unlocks the controls.
     *
     * <p>Claude / ChatGPT helped us work out when a PIN can be set or changed and what happens if it fails to save.</p>
     *
     * @param newPin the new PIN (4 to 8 digits)
     * @throws IllegalStateException    if there's already a PIN and the controls
     *                                  are locked, or if the PIN couldn't be saved
     *                                  (the old PIN is kept then)
     * @throws IllegalArgumentException if the new PIN isn't 4 to 8 digits
     */
    public void setPIN(String newPin) {
        if (hasPIN()) {
            requireUnlocked();
        }
        if (newPin == null || !PIN_PATTERN.matcher(newPin).matches()) {
            throw new IllegalArgumentException(PIN_RULE_MESSAGE);
        }
        String newHash = PasswordHasher.hash(newPin);
        if (!accountManager.saveSupervisorSettings(newHash, passwordComplexity)) {
            throw new IllegalStateException("The PIN could not be saved.");
        }
        parentPINHash = newHash;
        unlocked = true;
    }

    /**
     * Resets a player's password from the Reset Password screen, where the new
     * password is typed twice. Checks the two match first, then does
     * everything the two-argument version does.
     *
     * @param account         the player whose password is being reset
     * @param newPassword     the new password
     * @param confirmPassword the new password typed a second time
     * @return true if it changed and saved, false if the save failed
     * @throws IllegalStateException    if the controls are locked
     * @throws IllegalArgumentException if the passwords don't match, or for any
     *                                  reason the two-argument version would throw it
     */
    public boolean resetPassword(PlayerAccount account, String newPassword, String confirmPassword) {
        requireUnlocked();
        if (!AccountManager.passwordsMatch(newPassword, confirmPassword)) {
            throw new IllegalArgumentException(AccountManager.PASSWORD_MISMATCH_MESSAGE);
        }
        return resetPassword(account, newPassword);
    }

    /**
     * Resets a player's password. "Forgot Password" uses this too.
     *
     * <p>Claude / ChatGPT helped us debug how to put the old password hash back if the new one fails to save.</p>
     *
     * @param account     the player whose password is being reset
     * @param newPassword the new password (has to match the password rule)
     * @return true if it changed and saved, false if the save failed (the
     *         old password is kept if that happens)
     * @throws IllegalStateException    if the controls are locked
     * @throws IllegalArgumentException if the account isn't one of ours or
     *                                  the password breaks the rule
     */
    public boolean resetPassword(PlayerAccount account, String newPassword) {
        requireUnlocked();
        requireManaged(account);
        if (!AccountManager.isValidPassword(newPassword, passwordComplexity)) {
            throw new IllegalArgumentException(AccountManager.PASSWORD_RULE_MESSAGE);
        }
        String oldHash = account.getPasswordHash();
        account.updatePassword(newPassword);
        if (!accountManager.saveAll()) {
            account.restorePasswordHash(oldHash);
            return false;
        }
        return true;
    }

    /**
     * Clears a player's typing stats. Their progress, high scores, settings
     * and fish collection don't get touched (wireframe W13a).
     *
     * <p>Claude / ChatGPT helped us work out how to put the old typing stats back if the reset fails to save.</p>
     *
     * @param account the player whose stats are being cleared
     * @throws IllegalStateException    if the controls are locked, or if the
     *                                  save fails (the old stats get put back)
     * @throws IllegalArgumentException if the account isn't one of ours
     */
    public void resetTypingStatistics(PlayerAccount account) {
        requireUnlocked();
        requireManaged(account);
        TypingStatistics previous = account.getTypingStatistics();
        account.resetTypingStatistics();
        if (!accountManager.saveAll()) {
            account.restoreTypingStatistics(previous);
            throw new IllegalStateException("The typing statistics could not be saved. Nothing was changed.");
        }
    }

    /**
     * Gets a player's saved progress so the parent can look at it along with
     * their typing stats (wireframe W14).
     *
     * @param account the player to look at
     * @return that player's saved progress
     * @throws IllegalStateException    if the controls are locked
     * @throws IllegalArgumentException if the account isn't one of ours
     */
    public SavedProgress viewWpmProgress(PlayerAccount account) {
        requireUnlocked();
        requireManaged(account);
        return account.getSavedProgress();
    }

    /**
     * Resets the shared high score table back to the default scores. Each
     * player's own high scores stay the same (wireframe W13c).
     *
     * <p>Claude / ChatGPT helped us understand why we keep a copy of the scores before resetting the leaderboard.</p>
     *
     * @throws IllegalStateException if the controls are locked, or if the
     *                               reset couldn't be saved (the old table is
     *                               put back then)
     */
    public void restrictGlobalHighScores() {
        requireUnlocked();
        GlobalLeaderboard board = accountManager.getLeaderboard();
        var previous = board.snapshot();
        board.resetToDefaults();
        if (!accountManager.saveAll()) {
            board.restore(previous);
            throw new IllegalStateException("The high score table could not be saved.");
        }
    }

    /**
     * Locks the controls again so the PIN has to be entered next time.
     */
    public void lock() {
        unlocked = false;
    }

    /**
     * Checks if the controls are unlocked right now.
     *
     * @return true if the right PIN was entered and lock() hasn't been called since
     */
    public boolean isUnlocked() {
        return unlocked;
    }

    /**
     * Checks if a PIN has been set up yet.
     *
     * @return true if there's a PIN
     */
    public boolean hasPIN() {
        return parentPINHash != null && !parentPINHash.isBlank();
    }

    /**
     * Gets the PIN hash. The storage class needs this to save it.
     *
     * @return the PIN hash, or null if there's no PIN yet
     */
    public String getParentPINHash() {
        return parentPINHash;
    }

    /**
     * Gets the password rule that resetPassword() uses.
     *
     * @return the rule as a regex
     */
    public String getPasswordComplexity() {
        return passwordComplexity;
    }

    /**
     * Changes the password rule that resetPassword() uses, and saves it.
     *
     * <p>Claude / ChatGPT helped us figure out how to check that the new password rule is a valid regex before saving it.</p>
     *
     * @param passwordComplexity the new rule as a regex
     * @throws IllegalStateException    if the controls are locked, or if the
     *                                  rule couldn't be saved
     * @throws IllegalArgumentException if the regex is empty or isn't valid
     */
    public void setPasswordComplexity(String passwordComplexity) {
        requireUnlocked();
        if (passwordComplexity == null || passwordComplexity.isBlank()) {
            throw new IllegalArgumentException("The password rule must not be empty.");
        }
        try {
            Pattern.compile(passwordComplexity);
        } catch (PatternSyntaxException e) {
            throw new IllegalArgumentException("The password rule is not valid.", e);
        }
        if (!accountManager.saveSupervisorSettings(parentPINHash, passwordComplexity)) {
            throw new IllegalStateException("The password rule could not be saved.");
        }
        this.passwordComplexity = passwordComplexity;
    }

    /**
     * Stops the method from going any further if the controls are locked.
     *
     * @throws IllegalStateException if the controls are locked
     */
    private void requireUnlocked() {
        if (!unlocked) {
            throw new IllegalStateException("Please enter the parent/teacher PIN first.");
        }
    }

    /**
     * Stops the method from going any further if the account is null or
     * isn't one of the accounts in the AccountManager.
     *
     * @param account the account to check
     * @throws IllegalArgumentException if it's not one of our accounts
     */
    private void requireManaged(PlayerAccount account) {
        if (account == null || !accountManager.getAccounts().contains(account)) {
            throw new IllegalArgumentException("Please choose a player from the list.");
        }
    }
}
