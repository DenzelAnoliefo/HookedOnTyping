package hookedontyping.ui;

import hookedontyping.model.PlayerAccount;
import hookedontyping.model.Pond;
import hookedontyping.model.Stage;
import hookedontyping.model.StageCatalog;
import hookedontyping.model.StageProgress;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Select Stage screen (wireframes W9, W9a): all 9 stages, one row per
 * pond, each card showing the stage's target, the player's best score and
 * whether it's cleared, unlocked or locked.
 *
 * <p>Locked stages are still shown (greyed out, with a lock and the word
 * "Locked", so it doesn't rely on colour). Clicking one explains exactly
 * what unlocks it (W9a). The furthest unlocked stage starts out picked, so
 * picking up where the player left off only takes Enter. Arrow keys move
 * between cards and the number keys 1 to 9 pick a stage.</p>
 *
 * <p>The unlock rules live in StageProgress in the model, so this screen and
 * Stage Results always agree.</p>
 *
 * <p>Thumbnails load from src/main/resources/backgrounds/ using the file
 * name in StageCatalog (for example sunny_shore_1.png). Until those images
 * exist, a coloured box with the stage name is shown instead.</p>
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic) from
 * our design documents and wireframes.</p>
 *
 * @author Jawad Chams
 */
public class SelectStageScreen extends BaseScreen {

    /** Folder inside src/main/resources that holds the stage backgrounds. */
    public static final String BACKGROUND_FOLDER = "/backgrounds/";

    private static final double THUMB_WIDTH = 230;
    private static final double THUMB_HEIGHT = 74;

    /** Placeholder colours for each pond until the real pictures exist. */
    private static final String[] POND_COLOURS = {"#3a8fb7", "#4f8a5b", "#3b3f75"};

    private final VBox grid = new VBox();
    private final Label coins = new Label();
    private final Map<Integer, Button> cards = new HashMap<>();

    /**
     * Makes the Select Stage screen for whoever is logged in.
     *
     * @param screens the screen manager
     */
    public SelectStageScreen(ScreenManager screens) {
        super(screens, "Select Stage", true);
        setFooterText("Esc = Back   |   arrow keys = pick a stage   |   Enter = play it   |   1 to 9 = stage   |   Tab = move");
    }

    /**
     * Shows the player's coins on the right of the header.
     *
     * @return the coin label
     */
    @Override
    protected Node buildHeaderRight() {
        coins.getStyleClass().add("header-coins");
        return coins;
    }

    /**
     * Builds the area the stage grid goes in. The grid itself is filled in
     * onShow(), because it changes after every stage played.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Label help = UiKit.hint("Click a stage to play it, or use the arrow keys and press Enter. "
                + "Your furthest unlocked stage is picked to start.");
        VBox page = new VBox(14, grid, help);
        page.setAlignment(Pos.TOP_CENTER);
        page.setStyle("-fx-padding: 8 40 0 40;");
        return page;
    }

    /** Rebuilds the cards with the latest progress and picks the furthest stage. */
    @Override
    public void onShow() {
        PlayerAccount player = context.getCurrentPlayer();
        if (player == null) {
            grid.getChildren().setAll(new Label("Please log in first."));
            return;
        }
        coins.setText("Coins: " + String.format("%,d", player.getCoins()));
        buildGrid(player);
        Button start = cards.get(StageProgress.furthestUnlocked(player).getNumber());
        if (start != null) {
            start.requestFocus();
        }
    }

    /**
     * Opens a stage. Denzel: replace the placeholder line with your
     * Gameplay screen, for example
     * screens.show(new GameplayScreen(screens, stage)).
     *
     * @param stage the stage to play
     */
    protected void openStage(Stage stage) {
        context.getCurrentPlayer().getSavedProgress().setCurrentLevel(stage.getNumber());
        screens.show(new PlaceholderScreen(screens, "Gameplay: " + stage.getName(), "W10", "Denzel"));
    }

    /**
     * Fills in one row per pond: the pond's name and score on the left, then
     * a card for each of its stages.
     *
     * @param player the logged-in player
     */
    private void buildGrid(PlayerAccount player) {
        cards.clear();
        GridPane table = new GridPane();
        table.setHgap(14);
        table.setVgap(14);
        table.setAlignment(Pos.TOP_CENTER);

        List<Pond> ponds = StageCatalog.getPonds();
        for (int row = 0; row < ponds.size(); row++) {
            Pond pond = ponds.get(row);
            table.add(pondLabel(player, pond), 0, row);
            List<Stage> stages = pond.getStages();
            for (int col = 0; col < stages.size(); col++) {
                Stage stage = stages.get(col);
                Button card = stageCard(player, stage, POND_COLOURS[row % POND_COLOURS.length]);
                cards.put(stage.getNumber(), card);
                table.add(card, col + 1, row);
            }
        }
        grid.getChildren().setAll(table);

        // Number keys 1 to 9 pick a stage.
        for (Map.Entry<Integer, Button> entry : cards.entrySet()) {
            addShortcut(KeyCode.valueOf("DIGIT" + entry.getKey()), entry.getValue());
        }
    }

    /**
     * Makes the pond name and pond score shown at the start of each row.
     *
     * @param player the player
     * @param pond   the pond
     * @return the label block
     */
    private Node pondLabel(PlayerAccount player, Pond pond) {
        boolean unlocked = StageProgress.isPondUnlocked(player, pond);
        Label name = new Label(pond.getName());
        name.getStyleClass().add("pond-name");
        if (!unlocked) {
            name.getStyleClass().add("locked");
            name.setGraphic(smallLock());
        }
        Label scoreTitle = UiKit.hint("pond score");
        Label score = new Label(String.format("%,d / %,d",
                StageProgress.pondScore(player, pond), pond.getTargetScore()));
        score.setStyle("-fx-font-weight: bold;");
        VBox box = new VBox(2, name, scoreTitle, score);
        box.setMinWidth(150);
        box.setPrefWidth(150);
        return box;
    }

    /**
     * Makes one stage card: the picture, "Stage n", the target and best
     * score, and the status.
     *
     * @param player the player
     * @param stage  the stage
     * @param colour the placeholder colour for this pond
     * @return the card, which is a button
     */
    private Button stageCard(PlayerAccount player, Stage stage, String colour) {
        boolean unlocked = player.getSavedProgress().isUnlocked(stage.getNumber());
        boolean cleared = player.getSavedProgress().isCompleted(stage.getNumber());
        int best = player.getLevelHighScore(stage.getNumber());

        Label title = new Label("Stage " + stage.getNumberInPond());
        title.getStyleClass().add("stage-title");
        Label detail = new Label("Target " + stage.getTargetScore() + "     Best "
                + (best > 0 ? String.valueOf(best) : "none yet"));
        detail.getStyleClass().add("stage-detail");

        Label status = new Label();
        status.getStyleClass().add("stage-status");
        String statusText;
        if (cleared) {
            statusText = "Cleared";
            status.setText("✓ Cleared");
            status.getStyleClass().add("cleared");
        } else if (unlocked) {
            statusText = "Unlocked";
            status.setText("○ Unlocked");
        } else {
            statusText = "Locked";
            status.setText("Locked");
            status.setGraphic(smallLock());
        }

        VBox content = new VBox(4, thumbnail(stage, colour, unlocked), title, detail, status);
        Button card = new Button();
        card.setGraphic(content);
        card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        card.getStyleClass().add("stage-card");
        if (!unlocked) {
            card.getStyleClass().add("locked");
        }
        card.setAccessibleText(stage.getPond().getName() + " stage " + stage.getNumberInPond()
                + ", target " + stage.getTargetScore() + ", " + statusText);
        card.setOnAction(e -> {
            if (player.getSavedProgress().isUnlocked(stage.getNumber())) {
                openStage(stage);
            } else {
                showLocked(player, stage);
            }
        });
        return card;
    }

    /**
     * Explains what unlocks a locked stage (W9a).
     *
     * @param player the player
     * @param stage  the locked stage
     */
    private void showLocked(PlayerAccount player, Stage stage) {
        boolean pondLocked = !StageProgress.isPondUnlocked(player, stage.getPond());
        String heading = pondLocked
                ? "! " + stage.getPond().getName() + " is locked"
                : "! Stage " + stage.getNumberInPond() + " is locked";
        Dialogs.choose(screens.getWindow(), Alert.AlertType.INFORMATION, "Locked", heading,
                StageProgress.lockedReason(player, stage), "OK", "OK");
    }

    /**
     * Loads the stage's background as a small picture, or makes a coloured
     * box with the stage name if the picture isn't there yet.
     *
     * @param stage    the stage
     * @param colour   the box colour to use instead of a picture
     * @param unlocked false to fade it out
     * @return the picture
     */
    private Node thumbnail(Stage stage, String colour, boolean unlocked) {
        Node picture = null;
        try (InputStream in = getClass().getResourceAsStream(BACKGROUND_FOLDER + stage.getBackground())) {
            if (in != null) {
                ImageView view = new ImageView(new Image(in, THUMB_WIDTH * 2, THUMB_HEIGHT * 2, false, true));
                view.setFitWidth(THUMB_WIDTH);
                view.setFitHeight(THUMB_HEIGHT);
                picture = view;
            }
        } catch (java.io.IOException e) {
            picture = null;
        }
        if (picture == null) {
            Rectangle box = new Rectangle(THUMB_WIDTH, THUMB_HEIGHT);
            box.setArcWidth(10);
            box.setArcHeight(10);
            box.setStyle("-fx-fill: " + colour + ";");
            Text name = new Text(stage.getName());
            name.getStyleClass().add("stage-thumb-text");
            picture = new StackPane(box, name);
        }
        picture.setOpacity(unlocked ? 1.0 : 0.4);
        return picture;
    }

    /**
     * Draws a small padlock for locked ponds and stages.
     *
     * @return the padlock
     */
    private static Node smallLock() {
        Rectangle body = new Rectangle(0, 6, 12, 9);
        body.setArcWidth(3);
        body.setArcHeight(3);
        body.getStyleClass().add("lock-icon");
        javafx.scene.shape.Arc shackle = new javafx.scene.shape.Arc(6, 6, 4, 4.5, 0, 180);
        shackle.setStyle("-fx-fill: transparent; -fx-stroke: #55657a; -fx-stroke-width: 2;");
        javafx.scene.layout.Pane lock = new javafx.scene.layout.Pane(shackle, body);
        lock.setMinSize(12, 15);
        lock.setMaxSize(12, 15);
        HBox wrap = new HBox(lock);
        wrap.setAlignment(Pos.CENTER);
        return wrap;
    }
}
