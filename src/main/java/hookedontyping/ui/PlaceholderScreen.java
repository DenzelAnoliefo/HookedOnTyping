package hookedontyping.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * A stand-in for a screen nobody has built yet, so every Main Menu button
 * already opens something and has a working Back button. Each one says
 * which wireframe it is and who is building it.
 *
 * <p>This class should be deleted once every real screen exists.</p>
 *
 * AI assistance: Claude Code (Anthropic) assisted with debugging, review, and checks to maintain the supplied requirements and rubric.
 *
 * @author Jawad Chams
 */
public class PlaceholderScreen extends BaseScreen {

    private final String wireframe;
    private final String owner;

    /**
     * Makes the stand-in screen.
     *
     * @param screens   the screen manager
     * @param title     the real screen's name
     * @param wireframe which wireframe it comes from
     * @param owner     who is building it
     */
    public PlaceholderScreen(ScreenManager screens, String title, String wireframe, String owner) {
        super(screens, title, true);
        this.wireframe = wireframe;
        this.owner = owner;
    }

    /**
     * Shows a short "not built yet" message.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        Label heading = new Label("This screen isn't built yet.");
        heading.getStyleClass().add("placeholder-heading");
        Label details = new Label("Wireframe " + wireframe + "  •  being built by " + owner);
        details.getStyleClass().add("muted");
        Label hint = new Label("Press Esc or Back to return.");
        hint.getStyleClass().add("muted");
        VBox box = new VBox(12, heading, details, hint);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
