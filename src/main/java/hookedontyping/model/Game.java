package hookedontyping.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One run of one stage: the countdown, stage timer, fish, line, hooking, typing,
 * catching, lives, power-ups, score, coins and pausing. It doesn't save or unlock
 * anything. When the stage is over, the screen and account side read the results
 * from the getters. Time only passes when the screen calls update(seconds).
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class Game {
    public static final int STARTING_LIVES = 3;
    public static final double STAGE_TIME = 90.0;
    public static final double COUNTDOWN_TIME = 3.0;
    public static final int MAX_MISTAKES = 3;
    public static final double LINE_X = 0.5;
    public static final double HOOK_RANGE = 0.04;
    public static final double SPAWN_INTERVAL = 1.5;
    public static final int MAX_FISH = 6;
    public static final double MESSAGE_TIME = 1.5;

    private final Stage stage;
    private final Equipment equipment;
    private final WordBank wordBank;
    private final Random random;
    private GameState state = GameState.COUNTDOWN;
    private boolean paused;
    private double countdownLeft = COUNTDOWN_TIME;
    private double timeLeft = STAGE_TIME;
    private int score;
    private int highScore;
    private final int startingHighScore;
    private int lives = STARTING_LIVES;
    private int gameCoins;
    private final List<Fish> fishInPond = new ArrayList<>();
    private Fish hookedFish;
    private int lineDepth;
    private int lettersTyped;
    private int fishMistakes;
    private double doublePointsTimeLeft;
    private double freezeWaterTimeLeft;
    private int doublePointsCount;
    private int freezeWaterCount;
    private final TypingStatistics stats = new TypingStatistics();
    private final List<Fish> caughtFish = new ArrayList<>();
    private double spawnTimer;
    private String message;
    private double messageTimeLeft;

    /**
     * Starts a stage. The countdown starts right away.
     *
     * @param stage     the stage to play
     * @param wordBank  where fish get their words
     * @param highScore the player's high score, shown from the start
     * @param random    where all randomness comes from
     */
    public Game(Stage stage, WordBank wordBank, int highScore, Random random) {
        this(stage, wordBank, highScore, random, new Equipment());
    }

    public Game(Stage stage, WordBank wordBank, int highScore, Random random, Equipment equipment) {
        this.equipment = equipment;
        this.stage = stage;
        this.wordBank = wordBank;
        this.highScore = highScore;
        this.startingHighScore = highScore;
        this.random = random;
        wordBank.resetForNewStage();
    }

    /**
     * The game loop. Runs the countdown, timers, fish and power-ups.
     *
     * @param seconds seconds since the last call
     */
    public void update(double seconds) {
        if (paused || isOver() || seconds <= 0) {
            return;
        }

        if (state == GameState.COUNTDOWN) {
            double elapsed = Math.min(seconds, countdownLeft);
            countdownLeft -= elapsed;
            seconds -= elapsed;
            if (countdownLeft <= 0.000000001) {
                countdownLeft = 0;
                state = GameState.PLAYING;
                showMessage("Cast!");
            }
        }

        // Small steps let fish cross the line and timers expire correctly,
        // even when a screen update arrives late.
        while (seconds > 0 && state == GameState.PLAYING) {
            double step = Math.min(seconds, Math.min(0.05, timeLeft));
            if (freezeWaterTimeLeft > 0) {
                step = Math.min(step, freezeWaterTimeLeft);
            }
            updatePlaying(step);
            seconds -= step;
        }
    }

    /** Advances a short interval of active play. */
    private void updatePlaying(double seconds) {
        messageTimeLeft -= seconds;
        stats.addTime(seconds, seconds);
        timeLeft -= seconds;

        boolean frozen = freezeWaterTimeLeft > 0;
        doublePointsTimeLeft = Math.max(0, doublePointsTimeLeft - seconds);
        freezeWaterTimeLeft = Math.max(0, freezeWaterTimeLeft - seconds);
        if (doublePointsTimeLeft < 0.000000001) {
            doublePointsTimeLeft = 0;
        }
        if (freezeWaterTimeLeft < 0.000000001) {
            freezeWaterTimeLeft = 0;
        }

        if (timeLeft < 0.000000001) {
            timeLeft = 0;
        }

        if (!frozen) {
            if (hookedFish != null) {
                hookedFish.decEscapeTime(seconds);
                if (hookedFish.hasEscaped() || hookedFish.getEscapeFraction() < 0.000000001) {
                    loseFish();
                    if (isOver()) {
                        return;
                    }
                }
            }
            for (Fish fish : fishInPond) {
                fish.move(seconds);
            }
            fishInPond.removeIf(Fish::isOffScreen);
            spawnTimer -= seconds;
            if (spawnTimer <= 0 && fishInPond.size() < MAX_FISH) {
                addFish(stage.nextFish(wordBank, random, equipment.getBaitLevel()));
                spawnTimer = SPAWN_INTERVAL;
            }
        }

        if (timeLeft == 0) {
            endStage(GameState.FAILED);
        } else if (hookedFish == null) {
            tryHook();
        }
    }

    /** Moves the line up one depth, unless a fish is hooked. */
    public void moveLineUp() {
        if (canPlay() && hookedFish == null) {
            lineDepth = Math.max(0, lineDepth - 1);
        }
    }

    /** Moves the line down one depth, unless a fish is hooked. */
    public void moveLineDown() {
        if (canPlay() && hookedFish == null) {
            lineDepth = Math.min(2, lineDepth + 1);
        }
    }

    /**
     * Hooks a fish. The screen calls this when the player clicks a fish.
     *
     * @param fish the fish to hook
     */
    public void hookFish(Fish fish) {
        if (!canPlay() || hookedFish != null || !fishInPond.contains(fish)) {
            return;
        }
        hookedFish = fish;
        fish.setHooked(true);
        fish.setX(LINE_X);
        lineDepth = fish.getDepth();
        lettersTyped = 0;
        fishMistakes = 0;
    }

    /**
     * Types one key on the hooked fish's word. Capitals count the same as lowercase.
     * Keys that aren't letters or spaces are ignored.
     *
     * @param key the key typed
     * @return true if the key was a mistake, so the screen flashes the needed letter red
     */
    public boolean typeKey(char key) {
        if (!canPlay() || hookedFish == null) {
            return false;
        }
        if (!Character.isLetter(key) && key != ' ') {
            return false;
        }
        String word = hookedFish.getCurrentWord();
        if (Character.toLowerCase(key) == word.charAt(lettersTyped)) {
            lettersTyped++;
            stats.recordKey(true);
            if (lettersTyped == word.length()) {
                stats.recordWord();
                if (hookedFish.hasNextWord()) {
                    hookedFish.nextWord();
                    lettersTyped = 0;
                } else {
                    catchFish();
                }
            }
            return false;
        }
        fishMistakes++;
        stats.recordKey(false);
        if (fishMistakes >= MAX_MISTAKES) {
            loseFish();
        }
        return true;
    }

    /**
     * Uses a power-up, if the player has one and the same one isn't already on.
     *
     * @param type the power-up to use
     */
    public void usePowerUp(PowerUpType type) {
        if (!canPlay() || getPowerUpCount(type) == 0) {
            return;
        }
        if (getPowerUpTimeLeft(type) > 0) {
            showMessage(type.getName() + " is already on!");
            return;
        }
        if (type == PowerUpType.DOUBLE_POINTS) {
            doublePointsCount--;
            doublePointsTimeLeft = type.getDuration();
        } else {
            freezeWaterCount--;
            freezeWaterTimeLeft = type.getDuration();
        }
        showMessage(type.getName() + "!");
    }

    /**
     * @param fish a fish
     * @return the fish's points, doubled while Double Points is on
     */
    public int fishPoints(Fish fish) {
        if (doublePointsTimeLeft > 0) {
            return fish.getBasePoints() * 2;
        }
        return fish.getBasePoints();
    }

    /** Freezes everything while the quit question is open. */
    public void pause() {
        if (!isOver()) {
            paused = true;
        }
    }

    /** Carries on after the quit question. */
    public void resume() {
        paused = false;
    }

    /** Ends the stage without clearing it. The score doesn't count. */
    public void quit() {
        if (!isOver()) {
            endStage(GameState.QUIT);
        }
    }

    /**
     * Puts a fish in the pond. Used by update() and by tests.
     *
     * @param fish the fish to add
     */
    void addFish(Fish fish) {
        fishInPond.add(fish);
    }

    /** @return true while the stage timer is running and the game isn't paused */
    private boolean canPlay() {
        return state == GameState.PLAYING && !paused;
    }

    /** Hooks the first fish at the line's depth that's close enough to the line. */
    private void tryHook() {
        for (Fish fish : fishInPond) {
            if (fish.getDepth() == lineDepth && Math.abs(fish.getX() - LINE_X) <= HOOK_RANGE) {
                hookFish(fish);
                return;
            }
        }
    }

    /** Pulls the hooked fish into the boat and gives its points, coins and maybe a power-up. */
    private void catchFish() {
        Fish fish = hookedFish;
        fish.setHooked(false);
        fishInPond.remove(fish);
        hookedFish = null;
        lettersTyped = 0;
        fishMistakes = 0;

        addScore(fishPoints(fish));

        if (fish.getRarity() == FishRarity.RARE || fish.getRarity() == FishRarity.LEGENDARY) {
            PowerUpType type = random.nextBoolean() ? PowerUpType.DOUBLE_POINTS : PowerUpType.FREEZE_WATER;
            if (type == PowerUpType.DOUBLE_POINTS) {
                doublePointsCount++;
            } else {
                freezeWaterCount++;
            }
            showMessage("New power-up: " + type.getName() + "!");
        }

        fish.setSize(fish.getSpecies().randomSize(random, equipment.getRodLevel()));
        caughtFish.add(fish);

        if (stage.hasTarget(score)) {
            endStage(GameState.COMPLETE);
        }
    }

    /** The hooked fish gets away and the player loses a life. */
    private void loseFish() {
        hookedFish.setHooked(false);
        fishInPond.remove(hookedFish);
        hookedFish = null;
        lettersTyped = 0;
        fishMistakes = 0;
        showMessage("It got away!");
        decLives();
    }

    /** Adds points to the score and the same number of coins, and raises the high score. */
    private void addScore(int points) {
        score += points;
        gameCoins += points;
        if (score > highScore) {
            highScore = score;
        }
    }

    /** Takes away a life, and fails the stage at 0 lives. */
    private void decLives() {
        lives--;
        if (lives <= 0) {
            endStage(GameState.FAILED);
        }
    }

    /** Ends the stage and removes any power-ups, used or not (FR 14). */
    private void endStage(GameState outcome) {
        state = outcome;
        paused = false;
        if (hookedFish != null) {
            hookedFish.setHooked(false);
        }
        hookedFish = null;
        lettersTyped = 0;
        fishMistakes = 0;
        doublePointsTimeLeft = 0;
        freezeWaterTimeLeft = 0;
        doublePointsCount = 0;
        freezeWaterCount = 0;
    }

    /** Shows a message on screen for MESSAGE_TIME seconds. */
    private void showMessage(String text) {
        message = text;
        messageTimeLeft = MESSAGE_TIME;
    }

    /** @return true once the stage is complete, failed or quit */
    public boolean isOver() {
        return state == GameState.COMPLETE || state == GameState.FAILED || state == GameState.QUIT;
    }

    /** @return true for a finished attempt that qualifies for a score (FR 36, FR 42) */
    public boolean scoreCounts() {
        return state == GameState.COMPLETE || state == GameState.FAILED;
    }

    /** @return true if the score counts and beat the high score from the start */
    public boolean isNewHighScore() {
        return scoreCounts() && score > startingHighScore;
    }

    /** @return the stage's state */
    public GameState getState() {
        return state;
    }

    /** @return true while the quit question is open */
    public boolean isPaused() {
        return paused;
    }

    /** @return the countdown number to show: 3, 2 or 1 */
    public int getCountdownNumber() {
        return (int) Math.ceil(countdownLeft);
    }

    /** @return seconds left on the stage timer */
    public double getTimeLeft() {
        return timeLeft;
    }

    /** @return the score */
    public int getScore() {
        return score;
    }

    /** @return the high score shown on screen */
    public int getHighScore() {
        return highScore;
    }

    /** @return lives left */
    public int getLives() {
        return lives;
    }

    /** @return the stage being played */
    public Stage getStage() {
        return stage;
    }

    /** @return this stage's typing stats */
    public TypingStatistics getStats() {
        return stats;
    }

    /** @return every fish in the pond, including the hooked one */
    public List<Fish> getFishInPond() {
        return List.copyOf(fishInPond);
    }

    /** @return the hooked fish, or null */
    public Fish getHookedFish() {
        return hookedFish;
    }

    /** @return the line's depth, 0 to 2 */
    public int getLineDepth() {
        return lineDepth;
    }

    /** @return correct letters typed so far in the current word */
    public int getLettersTyped() {
        return lettersTyped;
    }

    /** @return mistakes on the hooked fish */
    public int getFishMistakes() {
        return fishMistakes;
    }

    /**
     * @param type a power-up
     * @return how many of it the player has
     */
    public int getPowerUpCount(PowerUpType type) {
        return type == PowerUpType.DOUBLE_POINTS ? doublePointsCount : freezeWaterCount;
    }

    /**
     * @param type a power-up
     * @return seconds left on it, or 0 if it's off
     */
    public double getPowerUpTimeLeft(PowerUpType type) {
        return type == PowerUpType.DOUBLE_POINTS ? doublePointsTimeLeft : freezeWaterTimeLeft;
    }

    /** @return coins earned this stage */
    public int getCoinsEarned() {
        return gameCoins;
    }

    /** @return every fish caught this stage, with its size */
    public List<Fish> getCaughtFish() {
        return List.copyOf(caughtFish);
    }

    /** @return the message to show, or null when there's nothing to show */
    public String getMessage() {
        return messageTimeLeft > 0 ? message : null;
    }
}
