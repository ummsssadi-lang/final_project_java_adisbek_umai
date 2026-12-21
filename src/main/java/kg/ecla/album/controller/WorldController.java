package kg.ecla.album.controller;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import kg.ecla.album.App;
import kg.ecla.album.db.MemoryDao;
import kg.ecla.album.game.Place;
import kg.ecla.album.game.Street;
import kg.ecla.album.model.Memory;
import kg.ecla.album.security.Session;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The night walk: Umi walks left and right (arrows or A/D), Donya follows her.
 * At a door, E or Space opens the place. The "⋮" button at the top has a
 * "Воспоминания" panel with every place; choosing one moves the heroes there,
 * even to the other street. A street picture is 480x180 pixels and is drawn
 * 3 times bigger; the camera follows Umi.
 */
public class WorldController {

    private static final int SCALE = 3;
    private static final int STREET_W = 480;
    private static final int STREET_H = 180;
    private static final int GROUND = 150;           // y of the sidewalk on the street picture
    private static final int HERO_SCALE = 2;         // heroes are drawn finer than the street
    private static final int FRAME_W = 56;           // one frame of a sprite sheet
    private static final int FRAME_H = 100;
    private static final int FEET = 97;              // y of the feet inside a frame
    private static final int FOLLOW_GAP = 26;        // how far behind Umi Donya walks
    private static final double SPEED = 60;          // street pixels per second
    private static final double DOOR_RANGE = 14;     // how close Umi must be to a door

    @FXML
    private Canvas canvas;
    @FXML
    private Label hintLabel;
    @FXML
    private Menu memoriesMenu;
    @FXML
    private VBox placePanel;
    @FXML
    private Label placeTitle;
    @FXML
    private VBox placeList;

    private Street currentStreet = Street.LYCEUM;
    private Image streetPicture;
    private Image umiSheet;
    private Image donyaSheet;

    // positions are the CENTER x of each hero on the street picture
    private double umiX = 60;
    private double donyaX = 36;
    private boolean umiFacesRight = true;
    private boolean donyaFacesRight = true;
    private boolean goLeft;
    private boolean goRight;
    private double walkClock;                        // seconds spent walking, for the animation
    private String message;                          // text in the dialog box, or null
    private double messageTime;

    private final List<double[]> snow = new ArrayList<>();   // each flake: {x, y, speed}
    private final Random random = new Random();
    private AnimationTimer timer;

    @FXML
    private void initialize() {
        streetPicture = load("sprites/" + currentStreet.getPicture());
        umiSheet = load("sprites/umi_walk.png");
        donyaSheet = load("sprites/donya_walk.png");
        for (int i = 0; i < 80; i++) {
            snow.add(new double[]{random.nextDouble() * canvas.getWidth(),
                    random.nextDouble() * canvas.getHeight(), 20 + random.nextDouble() * 40});
        }
        // one item per place in the "Воспоминания" panel
        for (Place p : Place.values()) {
            MenuItem item = new MenuItem(p.getTitle());
            item.setOnAction(e -> goTo(p));
            memoriesMenu.getItems().add(item);
        }
        canvas.setFocusTraversable(true);
        canvas.setOnKeyPressed(e -> onKey(e.getCode(), true));
        canvas.setOnKeyReleased(e -> onKey(e.getCode(), false));
        Platform.runLater(canvas::requestFocus);
        startLoop();
    }

    private Image load(String path) {
        return new Image(App.class.getResourceAsStream(path));
    }

    private void onKey(KeyCode code, boolean pressed) {
        if (placePanel.isVisible()) {
            if (pressed && code == KeyCode.ESCAPE) {
                onClosePlace();
            }
            return;                                      // the heroes wait while the panel is open
        }
        switch (code) {
            case LEFT, A -> goLeft = pressed;
            case RIGHT, D -> goRight = pressed;
            case E, SPACE -> { if (pressed) enterPlace(); }
            case ESCAPE -> { if (pressed) leave(); }
            default -> { }
        }
    }

    /** Game loop: about 60 times per second we move everything and draw a new picture. */
    private void startLoop() {
        timer = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                double dt = last == 0 ? 0 : (now - last) / 1_000_000_000.0;
                last = now;
                update(Math.min(dt, 0.05));
                draw();
            }
        };
        timer.start();
    }

    private void update(double dt) {
        int dir = (goRight ? 1 : 0) - (goLeft ? 1 : 0);
        if (dir != 0) {
            umiFacesRight = dir > 0;
            umiX = Math.clamp(umiX + dir * SPEED * dt, 16, STREET_W - 16);
            walkClock += dt;
        }
        // Donya walks to a spot a little behind Umi
        double target = umiX + (umiFacesRight ? -FOLLOW_GAP : FOLLOW_GAP);
        double gap = target - donyaX;
        if (Math.abs(gap) > 2) {
            donyaFacesRight = gap > 0;
            donyaX += Math.signum(gap) * Math.min(Math.abs(gap), SPEED * dt);
        }
        for (double[] f : snow) {
            f[1] += f[2] * dt;
            f[0] += Math.sin(f[1] / 30) * 0.3;
            if (f[1] > canvas.getHeight()) {
                f[1] = -2;
                f[0] = random.nextDouble() * canvas.getWidth();
            }
        }
        if (message != null && (messageTime -= dt) <= 0) {
            message = null;
        }
        Place near = nearPlace();
        if (near != null) {
            hintLabel.setText("E или Space: войти в «" + near.getTitle() + "»");
        } else {
            hintLabel.setText("Стрелки или A/D: идти · E: войти · меню справа вверху: воспоминания");
        }
    }

    private Place nearPlace() {
        for (Place p : Place.values()) {
            if (p.getStreet() == currentStreet && Math.abs(p.getDoorX() - umiX) < DOOR_RANGE) {
                return p;
            }
        }
        return null;
    }

    /** At a door: opens a panel with the memories of this building; a story memory starts its scene. */
    private void enterPlace() {
        Place place = nearPlace();
        if (place == null) {
            return;
        }
        goLeft = false;
        goRight = false;
        placeTitle.setText(place.getTitle());
        placeList.getChildren().clear();
        try {
            List<Memory> memories = new MemoryDao(Session.getCrypto()).findAll(Session.getUser().getId());
            for (Memory m : memories) {
                if (m.getPlace().getBuilding() == place) {
                    placeList.getChildren().add(memoryButton(m));
                }
            }
        } catch (Exception e) {
            Dialogs.error("Не удалось загрузить воспоминания.", e);
            return;
        }
        if (placeList.getChildren().isEmpty()) {
            placeList.getChildren().add(new Label("Здесь пока нет воспоминаний."));
        }
        placePanel.setVisible(true);
    }

    private Button memoryButton(Memory m) {
        String text = m.hasScene() ? "Сцена " + m.getSceneCode().getNumber() + ": " + m.getSceneCode().getTitle()
                : m.getTitle();
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> {
            timer.stop();
            if (m.hasScene()) {
                SceneController.play(m.getSceneCode(), false);
            } else {
                openMemory(m);
            }
        });
        return button;
    }

    private void openMemory(Memory m) {
        try {
            MemorySceneController view = App.showScreen("memory-scene.fxml");
            view.show(m);
        } catch (IOException e) {
            Dialogs.error("Не удалось открыть воспоминание.", e);
        }
    }

    @FXML
    private void onClosePlace() {
        placePanel.setVisible(false);
        canvas.requestFocus();
    }

    /** Moves both heroes to the door of a place (on its street) and shows its name. */
    private void goTo(Place place) {
        if (place.getStreet() != currentStreet) {
            currentStreet = place.getStreet();
            streetPicture = load("sprites/" + currentStreet.getPicture());
        }
        umiX = place.getDoorX();
        umiFacesRight = true;
        donyaX = umiX - FOLLOW_GAP;
        message = place.getTitle();
        messageTime = 2;
        canvas.requestFocus();       // so the arrow keys work again after the menu
    }

    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);                     // keep pixels sharp
        double camera = Math.clamp(umiX * SCALE - canvas.getWidth() / 2,
                0, STREET_W * SCALE - canvas.getWidth());
        gc.drawImage(streetPicture, -camera, 0, STREET_W * SCALE, STREET_H * SCALE);

        boolean umiWalks = goLeft != goRight;
        boolean donyaWalks = Math.abs(umiX + (umiFacesRight ? -FOLLOW_GAP : FOLLOW_GAP) - donyaX) > 2;
        int frame = 1 + (int) (walkClock * 8) % 4;      // frames 1..4 = walk, 0 = stand
        drawHero(gc, donyaSheet, donyaX, donyaFacesRight, donyaWalks ? frame : 0, camera);
        drawHero(gc, umiSheet, umiX, umiFacesRight, umiWalks ? frame : 0, camera);

        gc.setFill(Color.rgb(240, 244, 255, 0.85));
        for (double[] f : snow) {
            gc.fillRect(Math.floor(f[0] / SCALE) * SCALE, Math.floor(f[1] / SCALE) * SCALE, SCALE, SCALE);
        }
        if (message != null) {
            drawDialog(gc, message);
        }
    }

    /** Draws one frame of a sprite sheet; a negative width mirrors it to face left. */
    private void drawHero(GraphicsContext gc, Image sheet, double x, boolean right, int frame, double camera) {
        double w = FRAME_W * HERO_SCALE;
        double h = FRAME_H * HERO_SCALE;
        double left = x * SCALE - w / 2 - camera;
        double top = GROUND * SCALE - FEET * HERO_SCALE;
        if (right) {
            gc.drawImage(sheet, frame * FRAME_W, 0, FRAME_W, FRAME_H, left, top, w, h);
        } else {
            gc.drawImage(sheet, frame * FRAME_W, 0, FRAME_W, FRAME_H, left + w, top, -w, h);
        }
    }

    private void drawDialog(GraphicsContext gc, String text) {
        double x = 24, y = 24, w = canvas.getWidth() - 110, h = 70;   // leaves room for the ⋮ button
        gc.setFill(Color.rgb(27, 29, 58, 0.92));
        gc.fillRect(x, y, w, h);
        gc.setStroke(Color.rgb(244, 241, 222));
        gc.setLineWidth(4);
        gc.strokeRect(x, y, w, h);
        gc.setFill(Color.rgb(255, 209, 102));
        gc.setFont(Font.font("Press Start 2P", 13));
        gc.fillText(text, x + 20, y + 42);
    }

    @FXML
    private void onMainMenu() {
        leave();
    }

    private void leave() {
        timer.stop();                                    // stop the game loop before leaving
        try {
            App.showScreen("menu.fxml");
        } catch (IOException e) {
            hintLabel.setText("Не удалось открыть экран");
        }
    }
}
