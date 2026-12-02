package hookedontyping.model;

import java.util.List;

public interface StorageService {
    List<PlayerAccount> loadAccounts();
    GlobalLeaderboard loadLeaderboard();
    String loadPINHash();
    String loadPasswordComplexity();
    boolean saveAll(List<PlayerAccount> accounts, GlobalLeaderboard leaderboard, String pinHash, String passwordComplexity);
}
