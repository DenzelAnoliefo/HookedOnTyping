package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

// AI use: Wenxi Yu used ChatGPT to draft this Shop screen.
// Prompt summary: display equipment prices and handle purchase, errors, and saving.

/**
  * Display balance of coins, the levels and upgrade prices of fishing rods
  * and fishing bait, and then allow players to purchase upgrades.
  *
  * @author Wenxi Yu
  */
public class ShopScreen extends BaseScreen {

    private final Label coins = new Label();
    private final Label rodInfo = new Label();
    private final Label baitInfo = new Label();
    private Button rodButton;
    private Button baitButton;

/**
  * Construct ShopScreen
  * @param screens Used for switching between game pages.
  */
    public ShopScreen(ScreenManager screens) {
        super(screens, "Fishing Equipment Shop", true);
    }

/**
   * Create the layout for the coins, equipment information and upgrade
   * buttons in the store
   * @return The content of the shop layout
   */
    @Override
    protected Node buildContent() {
        rodButton = UiKit.button("Upgrade Rod", 'R');
        baitButton = UiKit.button("Upgrade Bait", 'B');

        rodButton.setMaxWidth(320);
        baitButton.setMaxWidth(320);
        rodButton.setOnAction(e -> buy(true));
        baitButton.setOnAction(e -> buy(false));

        addShortcut(KeyCode.R, rodButton);
        addShortcut(KeyCode.B, baitButton);

        VBox content = new VBox(20,
                coins, rodInfo, rodButton, baitInfo, baitButton);
        content.setAlignment(Pos.CENTER);
        return content;
    }

/**
   * Refresh the coins, level of equipment, price of upgrade when
   * displaying the shop page and update the buttons.
   */
    @Override
    public void onShow() {
        PlayerAccount player = context.getCurrentPlayer();
        if (player == null) {
            return;
        }

        int rodLevel = player.getEquipment().getRodLevel();
        int baitLevel = player.getEquipment().getBaitLevel();

        coins.setText("Coins: " + player.getCoins());
        rodInfo.setText("Fishing Rod: Level " + rodLevel
                + (rodLevel == 3 ? " (Max level)"
                : " — Cost: " + context.getShop().getRodCost(player) + " coins"));
        baitInfo.setText("Bait: Level " + baitLevel
                + (baitLevel == 3 ? " (Max level)"
                : " — Cost: " + context.getShop().getBaitCost(player) + " coins"));

        rodButton.setDisable(rodLevel == 3);
        baitButton.setDisable(baitLevel == 3);
    }

/**
   * Confirm and attempt to purchase the upgrades for the selected
   * equipment, and then display the purchase result.
   * @param rod true: rod; false: bait
   */
    private void buy(boolean rod) {
        PlayerAccount player = context.getCurrentPlayer();
        if (player == null) {
            return;
        }

        int cost = rod ? context.getShop().getRodCost(player)
                       : context.getShop().getBaitCost(player);
        String item = rod ? "Fishing Rod" : "Bait";

        if (player.getCoins() < cost) {
            Dialogs.error(screens.getWindow(), "Not Enough Coins",
                    "You need " + (cost - player.getCoins())
                    + " more coins to upgrade your " + item + ".");
            return;
        }

        if (!Dialogs.confirm(screens.getWindow(), "Confirm Purchase",
                "Upgrade " + item + " for " + cost + " coins?",
                "Your purchase will be saved.", "Buy", "Cancel")) {
            return;
        }

        boolean success = rod
                ? context.getShop().upgradeRod(player)
                : context.getShop().upgradeBait(player);

        if (!success) {
            Dialogs.error(screens.getWindow(), "Purchase Failed",
                    "The purchase could not be saved. Please try again.");
            return;
        }

        onShow();
        screens.showSavedMessage();
        Dialogs.info(screens.getWindow(), "Purchase Complete",
                "Your " + item + " has been upgraded!");
    }
}