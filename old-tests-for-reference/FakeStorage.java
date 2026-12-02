package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fake StorageService for our tests that keeps everything in memory. We can
 * make saves fail on purpose to test error handling without real files.
 *
 * <p>Parts of this file were drafted with Claude (Anthropic) and then
 * reviewed and edited by us.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
class FakeStorage implements StorageService {

    /** Accounts returned by {@link #loadAccounts()} and replaced on save. */
    List<PlayerAccount> savedAccounts = new ArrayList<>();

    /** Leaderboard returned by {@link #loadLeaderboard()}. */
    GlobalLeaderboard savedLeaderboard;

    /** When {@code true}, every save returns {@code false}. */
    boolean failSaves;

    /** Number of successful account saves. */
    int accountSaveCount;

    /** Number of successful leaderboard saves. */
    int leaderboardSaveCount;

    /** {@inheritDoc} */
    @Override
    public List<PlayerAccount> loadAccounts() {
        return savedAccounts;
    }

    /** {@inheritDoc} */
    @Override
    public boolean saveAccounts(List<PlayerAccount> accounts) {
        if (failSaves) {
            return false;
        }
        savedAccounts = new ArrayList<>(accounts);
        accountSaveCount++;
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public GlobalLeaderboard loadLeaderboard() {
        return savedLeaderboard;
    }

    /** {@inheritDoc} */
    @Override
    public boolean saveLeaderboard(GlobalLeaderboard leaderboard) {
        if (failSaves) {
            return false;
        }
        savedLeaderboard = leaderboard;
        leaderboardSaveCount++;
        return true;
    }
}
