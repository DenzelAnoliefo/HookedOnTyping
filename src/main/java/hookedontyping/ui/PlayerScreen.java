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

// AI use: Wenxi Yu used ChatGPT to draft this Player Screen.
// Prompt summary: build player stats, navigation, and logout using the team's JavaFX code.

public class PlayerScreen extends BaseScreen {

    private final Label welcome = new Label();
    private final Label coins = new Label();
    private final Label stats = new Label();

    public PlayerScreen(ScreenManager screens) {
        super(screens, "Player Screen", false);
    }

    @Override
    protected Node buildContent() {
    Button startGame = UiKit.primaryButton("Start New Game", 'S');
    startGame.setOnAction(e -> {
    	int level = context.getCurrentPlayer(). getSavedProgress().resumeFromLastLevel();
    String stageName = StageCatalog.getStage(level).getName();
    screens.show(new PlaceholderScreen(screens, "Gameplay: " + stageName, "W10", "Denzel"));
});
startGame.setMaxWidth(320);
addShortcut(KeyCode.S, startGame);
    Button selectStage = UiKit.button("Select Stage", 'G');
    selectStage.setOnAction(e -> screens.show(new SelectStageScreen(screens)));

    Button fishBook = UiKit.button("Fish Collection Book", 'F');
    fishBook.setOnAction(e ->
            screens.show(new FishCollectionBookScreen(screens)));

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

    VBox content = new VBox(25, welcome, coins, stats,
        startGame, selectStage, fishBook, shop, instructions, logOut);
    content.setAlignment(Pos.CENTER);
    return content;
    }
    @Override
    public void onShow() {
        PlayerAccount player = context.getCurrentPlayer();
        if (player != null) {
            welcome.setText("Welcome, " + player.getUsername() + "!");
            coins.setText("Coins: " + player.getCoins());
	    var typing = player.getTypingStatistics();
	    stats.setText(typing.hasData() ? String.format("Typing: %.1f WPM  |       Accuracy: %.1f%%  |  Best score: %d", typing.getWPM(), typing.getAccuracy(), player.getHighestScore())
        : "No typing stats yet. Play a stage to get started!");
        }
    }

    @Override
    public void onEscape(ScreenManager screens) {
        logOut();
    }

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