package hookedontyping.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import java.util.Optional;

/**
 * The game's pop-ups (the dashed boxes on our screen flow diagram). Every
 * screen should use these so pop-ups look and behave the same: clear
 * button names instead of OK/Cancel where that helps, and a safe default
 * button so pressing Enter by accident doesn't do anything harmful.
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public final class Dialogs {

    /** Only static helpers here. */
    private Dialogs() {
    }

    /**
     * Asks a yes/no question. The "no" button is the default, so Enter is
     * the safe choice (like W1a).
     *
     * @param owner    the window to show it over
     * @param title    the pop-up's title, for example "Exit Game"
     * @param question the question, for example "Are you sure you want to exit?"
     * @param details  an extra line under the question, or null
     * @param yesText  the text on the "yes" button, for example "Yes, exit"
     * @param noText   the text on the "no" button, for example "No"
     * @return true if the player picked the "yes" button
     */
    public static boolean confirm(Window owner, String title, String question, String details,
                                  String yesText, String noText) {
        return choose(owner, Alert.AlertType.CONFIRMATION, title, question, details,
                noText, yesText, noText) == 0;
    }

    /**
     * Shows a pop-up with any buttons, for example the two choices when a
     * save fails (W1b). The button given as defaultChoice is pressed by
     * Enter. Closing the pop-up with its X or Esc counts as the default.
     *
     * @param owner         the window to show it over
     * @param type          the icon to show (ERROR, WARNING, CONFIRMATION...)
     * @param title         the pop-up's title
     * @param message       the main message
     * @param details       an extra line under it, or null
     * @param defaultChoice the text of the default (safe) button
     * @param choices       the button texts, left to right
     * @return the position of the button picked in choices
     */
    public static int choose(Window owner, Alert.AlertType type, String title, String message,
                             String details, String defaultChoice, String... choices) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.setContentText(details);

        ButtonType[] buttons = new ButtonType[choices.length];
        for (int i = 0; i < choices.length; i++) {
            ButtonData data = choices[i].equals(defaultChoice) ? ButtonData.CANCEL_CLOSE : ButtonData.OTHER;
            buttons[i] = new ButtonType(choices[i], data);
        }
        alert.getButtonTypes().setAll(buttons);
        style(alert.getDialogPane());

        for (ButtonType buttonType : buttons) {
            Button button = (Button) alert.getDialogPane().lookupButton(buttonType);
            boolean isDefault = buttonType.getText().equals(defaultChoice);
            button.setDefaultButton(isDefault);
            if (isDefault) {
                button.getStyleClass().add("primary");
            }
        }

        Optional<ButtonType> picked = alert.showAndWait();
        String pickedText = picked.map(ButtonType::getText).orElse(defaultChoice);
        for (int i = 0; i < choices.length; i++) {
            if (choices[i].equals(pickedText)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Shows an error message in simple words (spec 3.1.13, 3.2.15).
     *
     * @param owner   the window to show it over
     * @param title   the pop-up's title
     * @param message what went wrong and what the player can do about it
     */
    public static void error(Window owner, String title, String message) {
        choose(owner, Alert.AlertType.ERROR, title, message, null, "OK", "OK");
    }

    /**
     * Shows a message with just an OK button.
     *
     * @param owner   the window to show it over
     * @param title   the pop-up's title
     * @param message the message
     */
    public static void info(Window owner, String title, String message) {
        choose(owner, Alert.AlertType.INFORMATION, title, message, null, "OK", "OK");
    }

    /**
     * Gives a pop-up the game's stylesheet so it matches the screens.
     *
     * @param pane the pop-up's content
     */
    private static void style(DialogPane pane) {
        pane.getStylesheets().add(HookedOnTypingApp.stylesheet());
        pane.getStyleClass().add("game-dialog");
        pane.setMinWidth(460);
    }
}
