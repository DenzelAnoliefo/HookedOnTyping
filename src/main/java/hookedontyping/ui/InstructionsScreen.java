package hookedontyping.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// AI use: Wenxi Yu used ChatGPT to draft this Instructions screen.
// Prompt summary: create ten pages of game instructions and page navigation.

public class InstructionsScreen extends BaseScreen {

    private final String[] pages = {
    "Welcome to HookedOnTyping! Learn how to play and catch fish.",
    "Choose a stage and visit a pond to start fishing.",
    "See a word by a fish? Type the word to try to catch it!",
    "Watch your lives while you play. Keep practising!",
    "Power-ups can help you during the game.",
    "Earn coins as you play and save them for equipment.",
    "Visit the Shop to upgrade your fishing rod and bait.",
    "Open the Fish Collection Book to see the fish you have discovered.",
    "Check your stats to see how your typing and fishing are improving.",
    "Parents and teachers can use the Parent/Teacher area. Ready to play?"
};

    private int page = 0;
    private Label pageText;
    private Button previous;
    private Button next;

    public InstructionsScreen(ScreenManager screens) {
        super(screens, "Instructions", true);
    }

    @Override
    protected Node buildContent() {
        pageText = new Label();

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

        VBox content = new VBox(30, pageText, buttons);
        content.setAlignment(Pos.CENTER);

        updatePage();
        return content;
    }

    private void updatePage() {
        pageText.setText(pages[page]);
        previous.setDisable(page == 0);
       String label = page == pages.length - 1 ? "Finish" : "Next";
	next.setText(label);
	next.setGraphic(UiKit.button(label, label.equals("Finish") ? 'F' : 	'N').getGraphic());
    }
}