package kg.ecla.album.controller;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import kg.ecla.album.App;
import kg.ecla.album.model.Memory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows one memory like a scene in a game: the picture of its location,
 * Umi and Donya standing there, and the story told page by page.
 */
public class MemorySceneController {

    private static final int SCALE = 3;          // location pictures are 300 x 150
    private static final int HERO_SCALE = 2;
    private static final int FLOOR = 135;        // floor line on the location picture
    private static final int FRAME_W = 56;
    private static final int FRAME_H = 100;
    private static final int FEET = 97;
    private static final int PAGE_LENGTH = 140;  // about this many characters per page
    private static final int CROP_TOP = 20;      // the top 20 rows (ceiling) do not fit on the screen

    @FXML private Canvas canvas;
    @FXML private Label speakerLabel;
    @FXML private Label textLabel;
    @FXML private Label titleLabel;
    @FXML private Button nextButton;
    @FXML private Button secretButton;
    @FXML private Button playButton;

    private final List<String> pages = new ArrayList<>();
    private int page;
    private Memory memory;

    /** Called by the album right after this screen is opened. */
    public void show(Memory memory) {
        this.memory = memory;
        titleLabel.setText(memory.getTitle() + " · " + memory.getHappenedOn());
        drawScene(memory);
        pages.addAll(splitIntoPages(memory.getStory()));
        // the secret note stays hidden until "Показать секрет" is pressed
        secretButton.setVisible(!memory.getSecretNote().isBlank());
        playButton.setVisible(memory.hasScene());
        page = 0;
        showPage();
    }

    private void drawScene(Memory memory) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setImageSmoothing(false);
        Image background = load(memory.getPlace().getPicture());
        gc.drawImage(background, 0, -CROP_TOP * SCALE, background.getWidth() * SCALE,
                background.getHeight() * SCALE);
        double feetY = (FLOOR - CROP_TOP) * SCALE;
        // in the lyceum years we wore the school uniform
        String outfit = memory.getPlace().isSchool() ? "_school.png" : "_walk.png";
        drawStanding(gc, load("donya" + outfit), 300, feetY);
        drawStanding(gc, load("umi" + outfit), 520, feetY);
    }

    /** Draws the first (standing) frame of a sprite sheet with its feet at feetY. */
    private void drawStanding(GraphicsContext gc, Image sheet, double centerX, double feetY) {
        double w = FRAME_W * HERO_SCALE;
        double h = FRAME_H * HERO_SCALE;
        gc.drawImage(sheet, 0, 0, FRAME_W, FRAME_H,
                centerX - w / 2, feetY - FEET * HERO_SCALE, w, h);
    }

    private Image load(String file) {
        return new Image(App.class.getResourceAsStream("sprites/" + file));
    }

    /** Cuts a long story into pages at spaces, so no word is broken. */
    static List<String> splitIntoPages(String text) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            if (current.length() + word.length() + 1 > PAGE_LENGTH && !current.isEmpty()) {
                result.add(current.toString());
                current.setLength(0);
            }
            if (!current.isEmpty()) {
                current.append(' ');
            }
            current.append(word);
        }
        if (!current.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }

    private void showPage() {
        speakerLabel.setText("Уми");
        textLabel.setText(pages.get(page));
        nextButton.setText(page == pages.size() - 1 ? "В альбом" : "Дальше");
    }

    @FXML
    private void onSecret() {
        speakerLabel.setText("Уми (шёпотом)");
        textLabel.setText("Секрет: " + memory.getSecretNote());
        secretButton.setVisible(false);
    }

    @FXML
    private void onPlay() {
        SceneController.play(memory.getSceneCode(), false);
    }

    @FXML
    private void onNext() throws IOException {
        if (page < pages.size() - 1) {
            page++;
            showPage();
        } else {
            onBack();
        }
    }

    @FXML
    private void onBack() throws IOException {
        App.showScreen("album.fxml");
    }
}
