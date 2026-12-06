package hookedontyping.model;

import java.util.List;

/**
 * Defines how accounts, leaderboard entries, and parental settings are loaded and saved.
 *
 * @author Jawad Chams
 */
public interface StorageService {
    List<PlayerAccount> loadAccounts();
    GlobalLeaderboard loadLeaderboard();
    String loadPINHash();
    String loadPasswordComplexity();
    boolean saveAll(List<PlayerAccount> accounts, GlobalLeaderboard leaderboard, String pinHash, String passwordComplexity);
}
