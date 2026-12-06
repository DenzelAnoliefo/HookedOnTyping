package hookedontyping.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// AI use: Wenxi Yu used ChatGPT to draft this Instructions screen.
// Prompt summary: create ten pages of game instructions and page navigation.

/**
   * This is the game instructions page, which provides a step-by-step
   * introduction to the game content. Players can turn pages using the
   * "Previous" / "Next" buttons.
   *
   * @author Wenxi Yu
   */
public class InstructionsScreen extends BaseScreen {

    private final String[] pages = {
    "Welcome to HookedOnTyping! Learn how to play and catch fish.",
    "Choose a stage and visit a pond to start fishing.",
    "Use the Up/Down arrow keys to move the fishing line. Type the word above a hooked fish to catch it!",
    "Watch your lives while you play. Keep practising!",
    "Power-ups can help you during the game.",
    "Earn coins as you play and save them for equipment.",
    "Visit the Shop to upgrade your fishing rod and bait.",
    "Open the Fish Collection Book to see the fish you have discovered.",
    "Check your stats to see how your typing and fishing are improving.",
    "Parents and teachers can use the Parent/Teacher area. Ready to play?"
};

    private final String[] imageFiles = {
    null,
    "stages.png",
    "typing.png",
    "lives.png",
    "power-up.png",
    "coins.png",
    "shop.png",
    "fish-book.png",
    "stats.png",
    "parent-controls.png"
};

    private ImageView pageImage;

    private int page = 0;
    private Label pageText;
    private Label welcomeText;
    private Button previous;
    private Button next;

/**
   * Consturct the Instructions Screen
   * @param screens Used for switching between game pages.
   */
    public InstructionsScreen(ScreenManager screens) {
        super(screens, "Instructions", true);
    }

/**
   * Build the text, images, previous/next buttons and layout in the
   * instructions
   * @return The content of the layout
   */
    @Override
    protected Node buildContent() {
        pageText = new Label();
	pageText.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
	pageText.setWrapText(true);
	pageText.setMaxWidth(900);
	pageText.setMinHeight(80);
	pageText.setPrefHeight(80);
	pageText.setAlignment(Pos.CENTER);
	pageImage = new ImageView();
	pageImage.setFitWidth(880);
	pageImage.setFitHeight(420);
	pageImage.setPreserveRatio(true);
	pageImage.setSmooth(true);

        previous = UiKit.button("Previous", 'P');
        next = UiKit.button("Next", 'N');

        previous.setOnAction(e -> {
            page--;
            updatePage();
        });

        next.setOnAction(e -> {
            if (page == pages.length - 1) {
                screens.back();
            } else {
                page++;
                updatePage();
            }
        });

        addShortcut(KeyCode.LEFT, previous);
        addShortcut(KeyCode.RIGHT, next);

        HBox buttons = new HBox(20, previous, next);
        buttons.setAlignment(Pos.CENTER);
	welcomeText = new Label(pages[0]);
	welcomeText.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
	welcomeText.setWrapText(true);
	welcomeText.setMaxWidth(900);
	welcomeText.setAlignment(Pos.CENTER);
        StackPane imageArea = new StackPane(pageImage, welcomeText);
	imageArea.setMinSize(880, 420);
	imageArea.setPrefSize(880, 420);
	imageArea.setMaxSize(880, 420);

	VBox content = new VBox(24, pageText, imageArea, buttons);
        content.setAlignment(Pos.CENTER);

        updatePage();
        return content;
    }

/**
   * Update the text and images on the current page and previous/next
   * buttons
   */
    private void updatePage() {

	String filename = imageFiles[page];
	pageText.setText(filename == null ? "" : pages[page]);
	welcomeText.setVisible(filename == null);
	pageImage.setVisible(filename != null);
	pageImage.setManaged(filename != null);

	if (filename == null) {
        pageImage.setImage(null);
	} else {
        String path = "/hookedontyping/ui/instructions/" + filename;
        pageImage.setImage(new 	Image(getClass().getResource(path).toExternalForm()));
	}
        previous.setDisable(page == 0);
       String label = page == pages.length - 1 ? "Finish" : "Next";
	next.setText(label);
	next.setGraphic(UiKit.button(label, label.equals("Finish") ? 'F' : 	'N').getGraphic());
    }
}