package hookedontyping.model;

/**
 * Handles rod and bait purchases and restores coins and equipment if saving fails.
 *
 * @author Jawad Chams
 * @author Wenxi Yu
 */
public class Shop {
    private final AccountManager manager;
    public Shop(AccountManager manager) { this.manager = manager; }
    public int getRodCost(PlayerAccount player) {
    int level = player.getEquipment().getRodLevel();
    return level >= 3 ? 0 : (level == 1 ? 500 : 1000);
}

public int getBaitCost(PlayerAccount player) {
    int level = player.getEquipment().getBaitLevel();
    return level >= 3 ? 0 : (level == 1 ? 800 : 1500);
}
    public boolean upgradeRod(PlayerAccount player) { return purchase(player, true); }
    public boolean upgradeBait(PlayerAccount player) { return purchase(player, false); }
    private boolean purchase(PlayerAccount player, boolean rod) {
        Equipment equipment = player.getEquipment();
        int oldRod = equipment.getRodLevel();
        int oldBait = equipment.getBaitLevel();
        int level = rod ? oldRod : oldBait;
        if (level == 3) return false;
        int cost = rod ? (level == 1 ? 500 : 1000) : (level == 1 ? 800 : 1500);
        if (!player.spendCoins(cost)) return false;
        if (rod) equipment.increaseRodLevel();
        else equipment.increaseBaitLevel();
        if (!manager.saveProgress(player, SaveTrigger.PURCHASE)) {
            player.addCoins(cost);
            equipment.restoreLevels(oldRod, oldBait);
            return false;
        }
        return true;
    }
}
