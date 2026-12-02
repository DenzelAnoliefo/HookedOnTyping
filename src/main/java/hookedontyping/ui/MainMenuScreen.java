package hookedontyping.ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * The Main Menu (wireframes W1 to W1d): the title, a moving fishing scene,
 * the seven options and the credits.
 *
 * <p>Shortcut letters (from the screen flow diagram): L = Login,
 * C = Create Account, F = Forgot Password, H = High Scores,
 * I = Instructions, P = Parent/Teacher Controls, X = Exit.</p>
 *
 * <p>Create Account, Forgot Password and Parent/Teacher Controls all go
 * through the Enter Parental PIN screen first (W4). Screens that aren't
 * built yet open a placeholder.</p>
 *
 * <p>The fishing scene is drawn with JavaFX shapes for now and can be
 * swapped for sprites later. Its animation stops when the Main Menu is
 * covered so it doesn't use the computer in the background (3.2.17).</p>
 *
 * <p>AI use: this whole file was first drafted with Claude (Anthropic) from
 * our design documents and wireframes.</p>
 *
 * @author Jawad Chams
 */
public class MainMenuScreen extends BaseScreen {

    /** The names on the Main Menu, as in wireframe W1. */
    public static final String DEVELOPERS =
            "Developed by: Arnav Gandhi, Denzel Anoliefo, Jawad Chams, Juvan Sulevani, Wenxi Yu";

    /** Team number, term and course line (spec 3.1.3). */
    public static final String COURSE_LINE =
            "Group 6   |   Fall 2026   |   Created as part of CS2212 at Western University";

    private final FishingScene scene = new FishingScene();
    private Button loginButton;

    /**
     * Makes the Main Menu.
     *
     * @param screens the screen manager
     */
    public MainMenuScreen(ScreenManager screens) {
        super(screens, "Main Menu", false);
        setFooterText("Tab or arrow keys = move   |   Enter = select   |   underlined letter = shortcut");
    }

    /**
     * The Main Menu has its own big title instead of the usual header.
     *
     * @return the title
     */
    @Override
    protected Node buildHeader() {
        Label title = new Label("HookedOnTyping");
        title.getStyleClass().add("game-title");
        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(28, 0, 8, 0));
        return header;
    }

    /**
     * Builds the fishing scene, the seven buttons and the credits.
     *
     * @return the content
     */
    @Override
    protected Node buildContent() {
        loginButton = UiKit.primaryButton("Login", 'L');
        Button create = UiKit.button("Create Account", 'C');
        Button forgot = UiKit.button("Forgot Password", 'F');
        Button highScores = UiKit.button("High Scores", 'H');
        Button instructions = UiKit.button("Instructions", 'I');
        Button parent = UiKit.button("Parent/Teacher Controls", 'P');
        Button exit = UiKit.button("Exit", 'X');

        loginButton.setOnAction(e -> screens.show(new LoginScreen(screens)));
        create.setOnAction(e -> screens.show(new ParentalPinScreen(screens,
                "to create a new player account", () -> new CreateAccountScreen(screens, true))));
        // Juvan: swap the placeholders below for ResetPasswordScreen and ParentControlsScreen.
        forgot.setOnAction(e -> screens.show(new ParentalPinScreen(screens,
                "to reset a player's password",
                () -> new PlaceholderScreen(screens, "Reset Password", "W6, W7", "Juvan"))));
        highScores.setOnAction(e -> screens.showPlaceholder("High Scores", "W12", "Juvan"));
        instructions.setOnAction(e -> screens.showPlaceholder("Instructions", "W2", "Vincent"));
        parent.setOnAction(e -> screens.show(new ParentalPinScreen(screens,
                "to open Parent/Teacher Controls",
                () -> new PlaceholderScreen(screens, "Parent/Teacher Controls", "W13", "Juvan"))));
        exit.setOnAction(e -> HookedOnTypingApp.exitGame(screens));

        addShortcut(KeyCode.L, loginButton);
        addShortcut(KeyCode.C, create);
        addShortcut(KeyCode.F, forgot);
        addShortcut(KeyCode.H, highScores);
        addShortcut(KeyCode.I, instructions);
        addShortcut(KeyCode.P, parent);
        addShortcut(KeyCode.X, exit);

        VBox buttons = new VBox(14, loginButton, create, forgot, highScores, instructions, parent, exit);
        buttons.getStyleClass().add("menu-buttons");
        buttons.setAlignment(Pos.CENTER);
        buttons.setPrefWidth(400);
        buttons.setMinWidth(400);

        scene.getStyleClass().add("title-scene");
        HBox.setHgrow(scene, Priority.ALWAYS);
        HBox middle = new HBox(40, scene, buttons);
        middle.setPadding(new Insets(10, 60, 10, 60));
        middle.setAlignment(Pos.CENTER);

        Label developers = new Label(DEVELOPERS);
        Label course = new Label(COURSE_LINE);
        developers.getStyleClass().add("credits");
        course.getStyleClass().add("credits");
        VBox credits = new VBox(4, developers, course);
        credits.getStyleClass().add("credits-box");
        credits.setAlignment(Pos.CENTER);

        BorderPane content = new BorderPane();
        content.setCenter(middle);
        content.setBottom(credits);
        return content;
    }

    /** Starts the animation and puts the keyboard focus on Login. */
    @Override
    public void onShow() {
        scene.start();
        if (loginButton != null) {
            loginButton.requestFocus();
        }
    }

    /** Stops the animation while the Main Menu is covered. */
    @Override
    public void onHide() {
        scene.stop();
    }

    /** Esc does nothing on the Main Menu, since there's nowhere to go back to. */
    @Override
    public void onEscape(ScreenManager screens) {
        // Exit has its own button (X), so Esc can't close the game by accident.
    }

    /**
     * The moving fishing scene on the left of the Main Menu: a boat that
     * rocks, a bobber on the line, and a few fish swimming across.
     */
    private static final class FishingScene extends Pane {

        private static final double SCENE_HEIGHT = 380;
        private static final double WATER_TOP = 150;

        private final Pane boat = new Pane();
        private final Ellipse bobber = new Ellipse(7, 9);
        private final Line fishingLine = new Line();
        private final Pane[] fish = new Pane[3];
        private final double[] fishSpeed = {38, -26, 52};
        private final AnimationTimer timer;
        private long startTime = -1;
        private long lastTime = -1;

        /** Draws the scene. */
        FishingScene() {
            setPrefHeight(SCENE_HEIGHT);
            setMinHeight(SCENE_HEIGHT);
            setMaxHeight(SCENE_HEIGHT);

            Rectangle sky = new Rectangle();
            sky.getStyleClass().add("scene-sky");
            sky.widthProperty().bind(widthProperty());
            sky.setHeight(WATER_TOP);

            Rectangle water = new Rectangle();
            water.getStyleClass().add("scene-water");
            water.widthProperty().bind(widthProperty());
            water.setY(WATER_TOP);
            water.setHeight(SCENE_HEIGHT - WATER_TOP);

            Ellipse sun = new Ellipse(36, 36);
            sun.getStyleClass().add("scene-sun");
            sun.centerXProperty().bind(widthProperty().subtract(80));
            sun.setCenterY(60);

            Polygon hull = new Polygon(0, 0, 130, 0, 110, 30, 20, 30);
            hull.getStyleClass().add("scene-boat");
            hull.setLayoutY(18);
            Rectangle seat = new Rectangle(55, 6, 24, 18);
            seat.getStyleClass().add("scene-boat-seat");
            Line rod = new Line(80, 10, 180, -60);
            rod.getStyleClass().add("scene-rod");
            boat.getChildren().addAll(seat, hull, rod);
            boat.setLayoutX(60);
            boat.setLayoutY(WATER_TOP - 32);

            fishingLine.getStyleClass().add("scene-line");
            bobber.getStyleClass().add("scene-bobber");

            for (int i = 0; i < fish.length; i++) {
                fish[i] = makeFish(i);
            }

            getChildren().addAll(sky, sun, water);
            getChildren().addAll(fish);
            getChildren().addAll(fishingLine, boat, bobber);
            setFocusTraversable(false);
            setAccessibleText("A child fishing from a small boat while fish swim below");

            Rectangle clip = new Rectangle();
            clip.widthProperty().bind(widthProperty());
            clip.setHeight(SCENE_HEIGHT);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            setClip(clip);

            timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    if (startTime < 0) {
                        startTime = now;
                        lastTime = now;
                    }
                    double t = (now - startTime) / 1e9;
                    double dt = (now - lastTime) / 1e9;
                    lastTime = now;
                    animate(t, dt);
                }
            };
        }

        /**
         * Makes one fish out of shapes.
         *
         * @param index which fish (changes its size, depth and colour)
         * @return the fish
         */
        private Pane makeFish(int index) {
            double size = 1.0 - index * 0.18;
            Ellipse body = new Ellipse(22 * size, 11 * size);
            Polygon tail = new Polygon(-20 * size, 0, -34 * size, -10 * size, -34 * size, 10 * size);
            Ellipse eye = new Ellipse(12 * size, -3 * size, 2.2, 2.2);
            body.getStyleClass().addAll("scene-fish", "scene-fish-" + index);
            tail.getStyleClass().addAll("scene-fish", "scene-fish-" + index);
            eye.getStyleClass().add("scene-fish-eye");
            Pane f = new Pane(tail, body, eye);
            f.setLayoutX(80 + index * 170);
            f.setLayoutY(WATER_TOP + 70 + index * 55);
            if (fishSpeed[index] < 0) {
                f.setScaleX(-1);
            }
            return f;
        }

        /**
         * Moves everything for one frame.
         *
         * @param t  seconds since the animation started
         * @param dt seconds since the last frame
         */
        private void animate(double t, double dt) {
            double width = Math.max(getWidth(), 300);
            boat.setRotate(Math.sin(t * 1.6) * 3);
            boat.setTranslateY(Math.sin(t * 1.6 + 0.5) * 3);

            double tipX = boat.getLayoutX() + 180;
            double tipY = boat.getLayoutY() - 60 + boat.getTranslateY();
            double bobX = tipX + 40;
            double bobY = WATER_TOP + 2 + Math.sin(t * 2.4) * 4;
            fishingLine.setStartX(tipX);
            fishingLine.setStartY(tipY);
            fishingLine.setEndX(bobX);
            fishingLine.setEndY(bobY - 8);
            bobber.setCenterX(bobX);
            bobber.setCenterY(bobY);

            for (int i = 0; i < fish.length; i++) {
                Pane f = fish[i];
                double x = f.getLayoutX() + fishSpeed[i] * dt;
                if (x > width + 50) {
                    x = -50;
                } else if (x < -50) {
                    x = width + 50;
                }
                f.setLayoutX(x);
                f.setTranslateY(Math.sin(t * 1.3 + i * 2) * 6);
            }
        }

        /** Starts the animation. */
        void start() {
            lastTime = -1;
            startTime = -1;
            timer.start();
        }

        /** Stops the animation. */
        void stop() {
            timer.stop();
        }
    }
}
