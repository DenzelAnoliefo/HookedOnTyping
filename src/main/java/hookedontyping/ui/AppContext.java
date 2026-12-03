package hookedontyping.ui;

import hookedontyping.model.AccountManager;
import hookedontyping.model.JsonFileStorage;
import hookedontyping.model.ParentalControls;
import hookedontyping.model.PasswordHasher;
import hookedontyping.model.PlayerAccount;
import hookedontyping.model.SaveTrigger;
import hookedontyping.model.Shop;
import hookedontyping.model.WordBank;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Holds the game's shared objects so every screen uses the same ones: the
 * one AccountManager, ParentalControls, Shop and word list, plus whoever is
 * logged in right now.
 *
 * <p>Screens get it from ScreenManager.getContext(). Screens should never
 * make their own AccountManager or JsonFileStorage, or the data would get
 * out of sync.</p>
 *
 * <p>All saved data lives in the "data" folder next to the game, so the game
 * never touches files anywhere else (spec 3.2.14).</p>
 * 
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class AppContext {

    /** Folder the save file goes in, relative to where the game is run. */
    public static final Path DATA_FOLDER = Path.of("data");

    /**
     * The parental PIN, the same on every computer. The spec allows a
     * hardcoded PIN (3.1.11). It's also written in README.md.
     */
    public static final String PARENTAL_PIN = "2212";

    /** The word list file inside src/main/resources. */
    public static final String WORD_LIST_FILE = "words.txt";

    private final AccountManager accountManager;
    private final ParentalControls parentalControls;
    private final Shop shop;
    private final Random random = new Random();

    /** Loaded the first time gameplay asks for it. */
    private WordBank wordBank;

    /** The player who is logged in, or null on the Main Menu. */
    private PlayerAccount currentPlayer;

    /** Message to show once the Main Menu opens (W1d), or null. */
    private String startupMessage;

    /**
     * Loads the save file and sets up the shared objects. If the save file
     * is damaged and the backup is too, the damaged files are moved into
     * data/recovery and the game starts with fresh data (W1d) instead of
     * crashing.
     *
     * @throws IllegalStateException if even a fresh save folder can't be made
     *                               (for example the folder is read-only)
     */
    public AppContext() {
        JsonFileStorage storage;
        try {
            storage = new JsonFileStorage(DATA_FOLDER);
            if (storage.wasRecovered()) {
                startupMessage = "Your latest save was damaged, so the game loaded the backup "
                        + "copy instead. The most recent changes may be missing.";
            }
        } catch (IllegalStateException damaged) {
            moveDamagedSaveAside();
            storage = new JsonFileStorage(DATA_FOLDER);
            startupMessage = "Your saved data could not be loaded, so the game started fresh. "
                    + "A copy of the damaged file was kept in the data/recovery folder.";
        }
        accountManager = new AccountManager(storage);
        parentalControls = new ParentalControls(accountManager, PasswordHasher.hash(PARENTAL_PIN));
        shop = new Shop(accountManager);
    }

    /**
     * Moves the damaged save and backup into data/recovery so a fresh save
     * can be started. Nothing is deleted.
     */
    private static void moveDamagedSaveAside() {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path recovery = DATA_FOLDER.resolve("recovery");
        try {
            Files.createDirectories(recovery);
            for (String name : new String[] {"game-data.json", "game-data.bak"}) {
                Path file = DATA_FOLDER.resolve(name);
                if (Files.exists(file)) {
                    Files.move(file, recovery.resolve("damaged-" + stamp + "-" + name),
                            StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("The save folder could not be fixed.", e);
        }
    }

    /**
     * Saves everything before the game closes. If someone is logged in,
     * their progress is saved with the EXIT_GAME reason.
     *
     * @return true if the save worked
     */
    public boolean saveOnExit() {
        if (currentPlayer != null) {
            return accountManager.saveProgress(currentPlayer, SaveTrigger.EXIT_GAME);
        }
        return accountManager.saveAll();
    }

    /**
     * Gets the word list, loading it the first time.
     *
     * @return the word bank
     * @throws IOException if words.txt is missing from the resources
     */
    public WordBank getWordBank() throws IOException {
        if (wordBank == null) {
            wordBank = WordBank.load(WORD_LIST_FILE, random);
        }
        return wordBank;
    }

    /**
     * Gets the account manager.
     *
     * @return the account manager
     */
    public AccountManager getAccountManager() {
        return accountManager;
    }

    /**
     * Gets the parental controls. Remember to call lock() on it when the
     * parent leaves the Parent/Teacher screens.
     *
     * @return the parental controls
     */
    public ParentalControls getParentalControls() {
        return parentalControls;
    }

    /**
     * Gets the shop.
     *
     * @return the shop
     */
    public Shop getShop() {
        return shop;
    }

    /**
     * Gets the shared random number generator.
     *
     * @return the random generator
     */
    public Random getRandom() {
        return random;
    }

    /**
     * Gets the player who is logged in.
     *
     * @return the player, or null if nobody is logged in
     */
    public PlayerAccount getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Sets who is logged in. The Login screen calls this after a correct
     * login, and Log Out sets it back to null.
     *
     * @param player the player, or null to log out
     */
    public void setCurrentPlayer(PlayerAccount player) {
        this.currentPlayer = player;
    }

    /**
     * Gets the message about a damaged save to show on the Main Menu, and
     * clears it so it's only shown once.
     *
     * @return the message, or null if there's nothing to show
     */
    public String takeStartupMessage() {
        String message = startupMessage;
        startupMessage = null;
        return message;
    }
}
