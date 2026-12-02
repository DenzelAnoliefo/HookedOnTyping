package hookedontyping.ui;

import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

/**
 * Small helpers for building screens the same way everywhere, so the whole
 * game has one look (spec 3.2.4).
 *
 * <p>Use these instead of new Button(...) so buttons get the underlined
 * shortcut letter from the wireframes, and use fieldError() for the red
 * message under a text box.</p>
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic) from
 * our design documents and wireframes.</p>
 *
 * @author Jawad Chams
 */
public final class UiKit {

    /** Only static helpers here. */
    private UiKit() {
    }

    /**
     * Makes a normal button with one letter underlined. Register the same
     * letter with BaseScreen.addShortcut() so pressing it works.
     *
     * @param text     the button text, for example "Create Account"
     * @param shortcut the letter to underline, for example 'C' (use 0 for none)
     * @return the button
     */
    public static Button button(String text, char shortcut) {
        Button button = new Button();
        button.setMnemonicParsing(false);
        button.setText(text);
        button.setAccessibleText(text);
        button.setGraphic(underlined(text, shortcut));
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    /**
     * Makes the dark main button of a screen (like Login on the Main Menu).
     * There should only be one of these per screen.
     *
     * @param text     the button text
     * @param shortcut the letter to underline (use 0 for none)
     * @return the button
     */
    public static Button primaryButton(String text, char shortcut) {
        Button button = button(text, shortcut);
        button.getStyleClass().add("primary");
        return button;
    }

    /**
     * Makes the red message that goes under a text box when what was typed
     * isn't allowed. It starts hidden and takes no space until shown.
     * Messages start with "!" so they don't rely on colour alone (3.2.18).
     *
     * @return the error label
     */
    public static Label fieldError() {
        Label label = new Label();
        label.getStyleClass().add("field-error");
        label.setWrapText(true);
        label.managedProperty().bind(label.visibleProperty());
        label.setVisible(false);
        return label;
    }

    /**
     * Shows a message in an error label made with fieldError().
     *
     * @param label   the label
     * @param message the message, or null to hide it
     */
    public static void showFieldError(Label label, String message) {
        if (message == null || message.isBlank()) {
            label.setVisible(false);
            label.setText("");
        } else {
            label.setText("! " + message);
            label.setVisible(true);
        }
    }

    /**
     * Builds the button text with the shortcut letter underlined. Only the
     * first matching letter (ignoring capitals) is underlined.
     *
     * @param text     the text
     * @param shortcut the letter to underline
     * @return the text with the letter underlined
     */
    private static HBox underlined(String text, char shortcut) {
        int index = shortcut == 0 ? -1
                : text.toLowerCase().indexOf(Character.toLowerCase(shortcut));
        HBox flow = new HBox();
        flow.getStyleClass().add("button-label");
        flow.setAlignment(javafx.geometry.Pos.CENTER);
        if (index < 0) {
            flow.getChildren().add(styled(text, false));
        } else {
            flow.getChildren().addAll(
                    styled(text.substring(0, index), false),
                    styled(text.substring(index, index + 1), true),
                    styled(text.substring(index + 1), false));
        }
        flow.setMouseTransparent(true);
        return flow;
    }

    /**
     * Makes one piece of button text.
     *
     * @param text      the text
     * @param underline whether to underline it
     * @return the text node
     */
    private static Text styled(String text, boolean underline) {
        Text piece = new Text(text);
        piece.getStyleClass().add("button-text");
        piece.setUnderline(underline);
        return piece;
    }
}
