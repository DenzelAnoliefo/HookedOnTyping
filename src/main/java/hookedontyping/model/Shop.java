package hookedontyping.model;

public class Shop {
    private final AccountManager manager;
    public Shop(AccountManager manager) { this.manager = manager; }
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
