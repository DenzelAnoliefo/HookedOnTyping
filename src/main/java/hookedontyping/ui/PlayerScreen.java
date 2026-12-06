package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import hookedontyping.model.SaveTrigger;
import hookedontyping.model.StageCatalog;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;

// AI use: Wenxi Yu used ChatGPT to draft this Player Screen.
// Prompt summary: build player stats, navigation, and logout using the team's JavaFX code.

/**
  * Display player data interface: Player name, coins, stats, start and log out
  *
  * @author Wenxi Yu
  */
public class PlayerScreen extends BaseScreen {

    private final Label welcome = new Label();
    private final Label coins = new Label();
    private final StatTiles stats = new StatTiles();

/**
  * Construct Player Screen
  * @param screens Used for switching between game pages.
  */
   public PlayerScreen(ScreenManager screens) {
        super(screens, "Player Screen", false);
    }

/**
   * Arrange the content of the player screen and returns it
   * @return The content of the page
   */
    @Override
    protected Node buildContent() {
    Button startGame = UiKit.primaryButton("Start New Game", 'S');
    // Start New Game always opens Sunny Shore stage 1 (FR25); Select Stage is for continuing.
    // AI use: Claude Code (Anthropic) changed this line from resuming the last played stage.
    startGame.setOnAction(e -> screens.show(new GameplayScreen(screens, StageCatalog.getStage(1))));
startGame.setMaxWidth(320);
addShortcut(KeyCode.S, startGame);
    Button selectStage = UiKit.button("Select Stage", 'G');
    selectStage.setOnAction(e -> screens.show(new SelectStageScreen(screens)));

    Button fishBook = UiKit.button("Fish Collection Book", 'F');
    fishBook.setOnAction(e -> screens.show(new FishCollectionBookScreen(screens)));

    Button shop = UiKit.button("Shop", 'H');
    shop.setOnAction(e -> screens.show(new ShopScreen(screens)));
    Button instructions = UiKit.button("Instructions", 'I');
    instructions.setOnAction(e -> screens.show(new InstructionsScreen(screens)));

    Button logOut = UiKit.button("Log Out", 'O');
    logOut.setOnAction(e -> logOut());

    selectStage.setMaxWidth(320);
    fishBook.setMaxWidth(320);
    shop.setMaxWidth(320);
    instructions.setMaxWidth(320);
    logOut.setMaxWidth(320);

    addShortcut(KeyCode.G, selectStage);
    addShortcut(KeyCode.F, fishBook);
    addShortcut(KeyCode.H, shop);
    addShortcut(KeyCode.I, instructions);
    addShortcut(KeyCode.O, logOut);

    GridPane buttons = new GridPane();
    buttons.setHgap(20);
    buttons.setVgap(16);
    buttons.setAlignment(Pos.CENTER);
    buttons.addRow(0, startGame, selectStage);
    buttons.addRow(1, fishBook, shop);
    buttons.addRow(2, instructions, logOut);

    VBox content = new VBox(20, welcome, coins, stats, buttons);
    content.setAlignment(Pos.CENTER);
    return content;
    }

/**
   * Read the player's information when displaying the page and update it.
   */
    @Override
    public void onShow() {
	PlayerAccount player = context.getCurrentPlayer();
        if (player != null) {
            welcome.setText("Welcome, " + player.getUsername() + "!");
            coins.setText("Coins: " + player.getCoins());
	    stats.showFor(player);
        }
    }

/**
   * Esc key can be used to log out.
   */
    @Override
    public void onEscape(ScreenManager screens) {
        logOut();
    }

/**
   * Try to save the game progress and log out if player confirm to quit.
   */
    private void logOut() {
        if (!Dialogs.confirm(screens.getWindow(), "Log Out",
                "Do you want to log out?", "Your progress will be saved.",
                "Log Out", "Cancel")) {
            return;
        }

        PlayerAccount player = context.getCurrentPlayer();
        boolean saved = context.getAccountManager()
                .saveProgress(player, SaveTrigger.LOGOUT);

        if (!saved) {
            int choice = Dialogs.choose(screens.getWindow(), Alert.AlertType.WARNING,
            "Save Failed", "Your progress could not be saved.",
            "You can stay and try again.",
            "Cancel", "Log out without saving", "Cancel");
            if (choice != 0) {
                return;
            }
        }

        context.setCurrentPlayer(null);
        screens.resetTo(new MainMenuScreen(screens));
        if (saved) {
            screens.showSavedMessage();
        }
    }
}