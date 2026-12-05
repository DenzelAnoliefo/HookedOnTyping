package hookedontyping.ui;

import hookedontyping.model.AccountManager;
import hookedontyping.model.Fish;
import hookedontyping.model.Game;
import hookedontyping.model.GameState;
import hookedontyping.model.PlayerAccount;
import hookedontyping.model.PowerUpType;
import hookedontyping.model.SaveTrigger;
import hookedontyping.model.Stage;
import hookedontyping.model.StageProgress;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.IOException;
import java.net.URL;

/**
 * The Gameplay screen (wireframes W10 to W10g). Every frame it moves the
 * Game forward and redraws the pond, then updates the top bar and the
 * power-up bar.
 *
 * <p>Keys: letters type the hooked fish's word, Up/Down move the line,
 * 1 = Double Points, 2 = Freeze Water, Esc = quit (W10e).</p>
 *
 * <p>The background loads from src/main/resources/backgrounds/ using the
 * file name in StageCatalog. Until the art exists, plain water is drawn
 * instead, and the fish are simple shapes.</p>
 *
 * <p>Written with help from Claude Code.</p>
 *
 * @author Denzel
 */
public class GameplayScreen extends BaseScreen {

    private static final double POND_HEIGHT = 540;
    private static final double WATER_TOP = 90;
    private static final double CHAR_WIDTH = 20;
    private static final double FLASH_TIME = 0.3;
    private static final Font WORD_FONT = Font.font("Monospaced", FontWeight.BOLD, 28);
    private static final Font BIG_FONT = Font.font("System", FontWeight.BOLD, 34);
    private static final Font SMALL_FONT = Font.font("System", FontWeight.BOLD, 14);

    private final Stage stage;
    private final Image background;
    private final Canvas pond = new Canvas(HookedOnTypingApp.WIDTH, POND_HEIGHT);
    private final Label score = new Label();
    private final Label highScore = new Label();
    private final Label lives = new Label();
    private final Label time = new Label();
    private final Label wpm = new Label();
    private final Label doublePoints = new Label();
    private final Label freezeWater = new Label();
    private Game game;
    private double flashLeft;
    private long lastFrame;

    /** Runs once per frame while the screen is showing. */
    private final AnimationTimer timer = new AnimationTimer() {
        /**
         * Moves the game forward, redraws, and opens Stage Results once the stage ends.
         *
         * <p>Claude Code helped us work out the time between frames and why
         * the results have to open in Platform.runLater.</p>
         *
         * @param now the time of this frame in nanoseconds
         */
        @Override
        public void handle(long now) {
            double seconds = lastFrame == 0 ? 0 : (now - lastFrame) / 1e9;
            lastFrame = now;
            game.update(seconds);
            flashLeft -= seconds;
            draw();
            if (game.isOver()) {
                stop();
                // Pop-ups can't open inside an animation frame, so finish just after it.
                Platform.runLater(GameplayScreen.this::finishStage);
            }
        }
    };

    /**
     * Makes the Gameplay screen for one stage.
     *
     * @param screens the screen manager
     * @param stage   the stage to play
     */
    public GameplayScreen(ScreenManager screens, Stage stage) {
        super(screens, stage.getName(), false);
        this.stage = stage;
        URL picture = getClass().getResource("/backgrounds/" + stage.getBackground());
        background = picture == null ? null : new Image(picture.toExternalForm());
        setFooterText("Type the word   |   Up/Down = move line   |   1 = Double Points   |   "
                + "2 = Freeze Water   |   Esc = quit");
    }

    /**
     * The top bar: stage name, score, high score, lives, time, WPM and Quit (W10).
     *
     * @return the top bar
     */
    @Override
    protected Node buildHeader() {
        Label name = new Label(stage.getName());
        Button quit = UiKit.button("Quit", (char) 0);
        quit.setMaxWidth(Region.USE_PREF_SIZE);
        quit.getStyleClass().add("back-button");
        quit.setFocusTraversable(false);
        quit.setOnAction(e -> onEscape(screens));
        for (Label label : new Label[] {name, score, highScore, lives, time, wpm}) {
            label.getStyleClass().add("game-stat");
        }
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox bar = new HBox(28, name, score, highScore, lives, time, wpm, space, quit);
        bar.getStyleClass().add("screen-header");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /**
     * The pond and the power-up bar under it.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        pond.setFocusTraversable(true);
        pond.setOnKeyPressed(this::keyPressed);
        pond.setOnKeyTyped(this::keyTyped);
        doublePoints.getStyleClass().add("game-stat");
        freezeWater.getStyleClass().add("game-stat");
        HBox powerUps = new HBox(60, doublePoints, freezeWater);
        powerUps.getStyleClass().add("power-up-bar");
        powerUps.setAlignment(Pos.CENTER);
        return new VBox(pond, powerUps);
    }

    /**
     * Starts the stage. If the word list can't load, goes back and shows
     * the "Stage could not be loaded" message (W8d).
     *
     * <p>Claude Code helped us understand how to go back safely when the
     * word list is missing.</p>
     */
    @Override
    public void onShow() {
        PlayerAccount player = context.getCurrentPlayer();
        try {
            game = new Game(stage, context.getWordBank(), player.getLevelHighScore(stage.getNumber()),
                    context.getRandom(), player.getEquipment());
        } catch (IOException e) {
            screens.back();
            Dialogs.error(screens.getWindow(), "Stage Could Not Be Loaded",
                    e.getMessage() + ". The stage can't start until this file is back.");
            return;
        }
        player.getSavedProgress().setCurrentLevel(stage.getNumber());
        lastFrame = 0;
        timer.start();
        pond.requestFocus();
    }

    /** Stops the animation so it doesn't run while the screen is covered. */
    @Override
    public void onHide() {
        timer.stop();
    }

    /**
     * Esc or Quit pauses and asks before quitting (W10e). Yes keeps the
     * stage's stats, coins and fish (not the score) and goes back.
     *
     * <p>Claude Code helped us work out how to pause the game while the
     * question is open.</p>
     *
     * @param screens the screen manager
     */
    @Override
    public void onEscape(ScreenManager screens) {
        game.pause();
        boolean quit = Dialogs.confirm(screens.getWindow(), "Quit Stage", "Quit this stage?",
                "Your score won't count. Your stats, coins and fish are kept.",
                "Yes, quit", "No");
        if (quit) {
            game.quit();
            screens.back();
            saveStage(SaveTrigger.QUIT_STAGE);
        } else {
            game.resume();
        }
    }

    /**
     * The window's X pauses and asks its own question (W10f). Yes saves the
     * stage's stats, coins and fish and closes the game.
     *
     * <p>Claude Code helped us understand how the window's X reaches this
     * screen instead of the normal exit question.</p>
     *
     * @return true, since this screen handles the close itself
     */
    @Override
    public boolean onWindowClose() {
        game.pause();
        boolean close = Dialogs.confirm(screens.getWindow(), "Exit Game",
                "Quit this stage and close the game?",
                "Your score won't count. Your stats, coins and fish are saved.",
                "Yes, exit", "No");
        if (close) {
            game.quit();
            saveStage(SaveTrigger.EXIT_GAME);
            Platform.exit();
        } else {
            game.resume();
        }
        return true;
    }

    /**
     * Up/Down move the line, 1 and 2 use the power-ups.
     *
     * @param event the key press
     */
    private void keyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case UP -> game.moveLineUp();
            case DOWN -> game.moveLineDown();
            case DIGIT1 -> game.usePowerUp(PowerUpType.DOUBLE_POINTS);
            case DIGIT2 -> game.usePowerUp(PowerUpType.FREEZE_WATER);
            default -> {
                return;
            }
        }
        event.consume();
    }

    /**
     * Types a letter on the hooked fish. A mistake flashes the needed letter.
     *
     * @param event the typed key
     */
    private void keyTyped(KeyEvent event) {
        String text = event.getCharacter();
        if (text.length() == 1 && game.typeKey(text.charAt(0))) {
            flashLeft = FLASH_TIME;
        }
    }

    /**
     * Saves the stage, then shows Stage Results (W11). Saving goes first so
     * Results knows if the next stage got unlocked.
     */
    private void finishStage() {
        boolean cleared = game.getState() == GameState.COMPLETE;
        saveStage(cleared ? SaveTrigger.LEVEL_COMPLETE : SaveTrigger.LEVEL_FAILED);
        screens.replace(new StageResultsScreen(screens, game));
    }

    /**
     * Saves what the stage earned, in this order: the score (only if it
     * counts), typing stats, coins, caught fish, then what got unlocked.
     * StageProgress only opens the next pond once the pond target is reached. Shows "Progress saved", or a pop-up if the save failed (W11d).
     *
     * <p>Claude Code helped us get the save steps in the right order and
     * skip the score when the stage was quit.</p>
     *
     * @param trigger why the stage is being saved
     */
    private void saveStage(SaveTrigger trigger) {
        PlayerAccount player = context.getCurrentPlayer();
        AccountManager accounts = context.getAccountManager();
        int number = stage.getNumber();
        if (game.scoreCounts()) {
            accounts.recordStageScore(player, number, game.getScore());
        }
        player.getTypingStatistics().merge(game.getStats());
        player.addCoins(game.getCoinsEarned());
        for (Fish fish : game.getCaughtFish()) {
            player.getCollectionBook().recordCatch(fish);
        }
        StageProgress.recordResult(player, stage, game.getState() == GameState.COMPLETE);
        if (accounts.saveProgress(player, trigger)) {
            screens.showSavedMessage();
        } else {
            Dialogs.error(screens.getWindow(), "Progress Not Saved",
                    "This stage could not be saved. Your last save is still safe.");
        }
    }

    /**
     * Redraws the pond and updates the labels for this frame.
     *
     * <p>Claude Code helped us learn how to draw shapes and text on a
     * JavaFX Canvas.</p>
     */
    private void draw() {
        GraphicsContext g = pond.getGraphicsContext2D();
        double width = pond.getWidth();
        double height = pond.getHeight();
        if (background != null) {
            g.drawImage(background, 0, 0, width, height);
        } else {
            g.setFill(Color.web("#bfe6f5"));
            g.fillRect(0, 0, width, WATER_TOP);
            g.setFill(Color.web("#2a7fb0"));
            g.fillRect(0, WATER_TOP, width, height - WATER_TOP);
        }
        if (game.getPowerUpTimeLeft(PowerUpType.FREEZE_WATER) > 0) {
            g.setFill(Color.rgb(220, 245, 255, 0.4));
            g.fillRect(0, WATER_TOP, width, height - WATER_TOP);
        }

        // The boat and the line down to the depth it's at.
        double lineX = Game.LINE_X * width;
        g.setFill(Color.web("#8c5a3c"));
        g.fillRect(lineX - 60, WATER_TOP - 25, 120, 25);
        g.setStroke(Color.WHITE);
        g.setLineWidth(2);
        g.strokeLine(lineX, WATER_TOP - 25, lineX, laneY(game.getLineDepth()));

        for (Fish fish : game.getFishInPond()) {
            drawFish(g, fish, fish.getX() * width, laneY(fish.getDepth()));
        }
        Fish hooked = game.getHookedFish();
        if (hooked != null) {
            drawWord(g, hooked, lineX, laneY(hooked.getDepth()));
        }

        // The countdown (W10a), or a message like "It got away!".
        String big = game.getState() == GameState.COUNTDOWN
                ? String.valueOf(game.getCountdownNumber()) : game.getMessage();
        if (big != null) {
            g.setFont(BIG_FONT);
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.setFill(Color.web("#1b2f4a"));
            g.fillText(big, width / 2, WATER_TOP / 2 - 5);
        }
        updateLabels();
    }

    /**
     * Draws one fish: a body, a tail and an eye, coloured by rarity.
     *
     * @param g    where to draw
     * @param fish the fish
     * @param x    the fish's centre across
     * @param y    the fish's centre down
     */
    private void drawFish(GraphicsContext g, Fish fish, double x, double y) {
        int dir = fish.getDirection();
        g.setFill(switch (fish.getRarity()) {
            case COMMON -> Color.web("#f4a261");
            case UNCOMMON -> Color.web("#90e0ef");
            case RARE -> Color.web("#ff70a6");
            case LEGENDARY -> Color.GOLD;
        });
        g.fillPolygon(new double[] {x - dir * 20, x - dir * 38, x - dir * 38},
                new double[] {y, y - 13, y + 13}, 3);
        g.fillOval(x - 28, y - 14, 56, 28);
        g.setFill(Color.BLACK);
        g.fillOval(x + dir * 15 - 3, y - 6, 6, 6);
    }

    /**
     * Draws the hooked fish's word above it. Typed letters are green and
     * underlined. After a mistake the needed letter flashes red inside
     * brackets, so it doesn't rely on colour alone (W10c). Under the fish
     * go the escape bar and the mistake count.
     *
     * <p>Claude Code helped us work out how to colour and underline each
     * letter and add the brackets after a mistake.</p>
     *
     * @param g    where to draw
     * @param fish the hooked fish
     * @param x    the fish's centre across
     * @param y    the fish's centre down
     */
    private void drawWord(GraphicsContext g, Fish fish, double x, double y) {
        String word = fish.getCurrentWord();
        int typed = game.getLettersTyped();
        boolean flash = flashLeft > 0;
        String next = flash ? "[" + word.charAt(typed) + "]" : String.valueOf(word.charAt(typed));
        String shown = word.substring(0, typed) + next + word.substring(typed + 1);

        double left = x - shown.length() * CHAR_WIDTH / 2;
        double wordY = y - 50;
        g.setFill(Color.WHITE);
        g.fillRoundRect(left - 10, wordY - 22, shown.length() * CHAR_WIDTH + 20, 44, 12, 12);
        g.setFont(WORD_FONT);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        for (int i = 0; i < shown.length(); i++) {
            double letterX = left + i * CHAR_WIDTH;
            if (i < typed) {
                g.setFill(Color.web("#1f6f43"));
                g.setStroke(Color.web("#1f6f43"));
                g.strokeLine(letterX + 2, wordY + 14, letterX + CHAR_WIDTH - 2, wordY + 14);
            } else if (flash && i < typed + next.length()) {
                g.setFill(Color.web("#b3261e"));
            } else {
                g.setFill(Color.web("#1b2f4a"));
            }
            g.fillText(String.valueOf(shown.charAt(i)), letterX + CHAR_WIDTH / 2, wordY);
        }

        // Escape bar and mistakes.
        g.setFill(Color.web("#1b2f4a"));
        g.fillRect(x - 40, y + 22, 80, 8);
        g.setFill(Color.web("#ffd166"));
        g.fillRect(x - 40, y + 22, 80 * fish.getEscapeFraction(), 8);
        g.setFont(SMALL_FONT);
        g.setFill(Color.WHITE);
        g.fillText("Mistakes " + game.getFishMistakes() + "/" + Game.MAX_MISTAKES, x, y + 44);
    }

    /** Updates the top bar and the power-up bar. */
    private void updateLabels() {
        int secondsLeft = (int) Math.ceil(game.getTimeLeft());
        score.setText("Score " + game.getScore() + " / " + stage.getTargetScore());
        highScore.setText("High Score " + game.getHighScore());
        lives.setText("Lives " + "♥".repeat(game.getLives())
                + "♡".repeat(Game.STARTING_LIVES - game.getLives()));
        time.setText(String.format("Time %d:%02d", secondsLeft / 60, secondsLeft % 60));
        wpm.setText("WPM " + Math.round(game.getStats().getWPM()));
        showPowerUp(doublePoints, "1", PowerUpType.DOUBLE_POINTS);
        showPowerUp(freezeWater, "2", PowerUpType.FREEZE_WATER);
    }

    /**
     * Shows one power-up's key, count and time left. It's greyed out when
     * there are none left and it isn't on.
     *
     * @param label where to show it
     * @param key   the key that uses it
     * @param type  the power-up
     */
    private void showPowerUp(Label label, String key, PowerUpType type) {
        int count = game.getPowerUpCount(type);
        double left = game.getPowerUpTimeLeft(type);
        String text = "[" + key + "] " + type.getName() + " x" + count;
        label.setText(left > 0 ? text + "   ON " + (int) Math.ceil(left) + "s" : text);
        label.setOpacity(count == 0 && left == 0 ? 0.45 : 1);
    }

    /**
     * Finds how far down a depth lane is.
     *
     * @param depth 0 (surface) to 2 (deep)
     * @return the lane's centre in pixels from the top of the pond
     */
    private static double laneY(int depth) {
        return WATER_TOP + 85 + depth * 150;
    }
}
