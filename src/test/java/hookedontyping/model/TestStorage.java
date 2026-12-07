package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores test data in memory so no real save files are touched.
 *
 * @author Arnav Gandhi
 */
class TestStorage implements StorageService {
    private List<PlayerAccount> accounts = new ArrayList<>();
    private GlobalLeaderboard board = new GlobalLeaderboard();
    private String pin;
    private String rule = AccountManager.DEFAULT_PASSWORD_RULE;
    boolean failSave;
    int saves;

    /** @return the accounts in this test */
    @Override public List<PlayerAccount> loadAccounts() { return new ArrayList<>(accounts); }
    /** @return the test leaderboard */
    @Override public GlobalLeaderboard loadLeaderboard() { return board; }
    /** @return the saved PIN hash */
    @Override public String loadPINHash() { return pin; }
    /** @return the saved password rule */
    @Override public String loadPasswordComplexity() { return rule; }

    /** Saves the inputs unless a failed save is being tested.
     * @param accounts the player accounts
     * @param board the leaderboard
     * @param pin the PIN hash
     * @param rule the password rule
     * @return whether the save succeeded
     */
    @Override
    public boolean saveAll(List<PlayerAccount> accounts, GlobalLeaderboard board, String pin, String rule) {
        saves++;
        if (failSave) return false;
        this.accounts = new ArrayList<>(accounts);
        this.board = board;
        this.pin = pin;
        this.rule = rule;
        return true;
    }
}
