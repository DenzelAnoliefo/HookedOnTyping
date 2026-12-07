package hookedontyping.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests upgrade prices, purchases and failed purchases.
 *
 * @author Arnav Gandhi
 */
class ShopTest {

    private TestStorage storage;
    private PlayerAccount player;
    private Shop shop;

    /** Makes a shop and a player with no upgrades. */
    @BeforeEach
    void setUp() {
        storage = new TestStorage();
        AccountManager manager = new AccountManager(storage);
        player = manager.createAccount("Sam", "fish123");
        shop = new Shop(manager);
    }

    /** Checks both rod prices and purchases. */
    @Test
    void testRod() {
        player.addCoins(1500);
        assertEquals(500, shop.getRodCost(player));
        assertTrue(shop.upgradeRod(player));
        assertEquals(1000, player.getCoins());
        assertEquals(1000, shop.getRodCost(player));
        assertTrue(shop.upgradeRod(player));
        assertEquals(3, player.getEquipment().getRodLevel());
        assertEquals(0, player.getCoins());
        assertEquals(0, shop.getRodCost(player));
        assertFalse(shop.upgradeRod(player));
    }

    /** Checks both bait prices and purchases. */
    @Test
    void testBait() {
        player.addCoins(2300);
        assertEquals(800, shop.getBaitCost(player));
        assertTrue(shop.upgradeBait(player));
        assertEquals(1500, player.getCoins());
        assertEquals(1500, shop.getBaitCost(player));
        assertTrue(shop.upgradeBait(player));
        assertEquals(3, player.getEquipment().getBaitLevel());
        assertEquals(0, player.getCoins());
        assertEquals(0, shop.getBaitCost(player));
        assertFalse(shop.upgradeBait(player));
    }

    /** Not enough coins leaves the equipment unchanged. */
    @Test
    void testInsufficientCoins() {
        player.addCoins(499);
        assertFalse(shop.upgradeRod(player));
        assertFalse(shop.upgradeBait(player));
        assertEquals(499, player.getCoins());
        assertEquals(1, player.getEquipment().getRodLevel());
        assertEquals(1, player.getEquipment().getBaitLevel());
    }

    /** Both coins and equipment are restored after a failed save. */
    @Test
    void testFailedSave() {
        player.addCoins(1500);
        storage.failSave = true;
        assertFalse(shop.upgradeRod(player));
        assertFalse(shop.upgradeBait(player));
        assertEquals(1500, player.getCoins());
        assertEquals(1, player.getEquipment().getRodLevel());
        assertEquals(1, player.getEquipment().getBaitLevel());
    }
}
