package kg.ecla.album.scene;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import kg.ecla.album.game.MakeupGame;
import kg.ecla.album.model.Location;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Scene 4 "Накрась Доню". In the dorm room Umi paints Donya's face with a
 * shaky brush; the more of the face is painted, the higher the score.
 * The picture can be saved as a PNG file.
 */
public class MakeupScene extends SceneGame {

    private static final int PX = 6;                       // one face pixel = 6 screen pixels
    private static final double FACE_X = 36;
    private static final double FACE_Y = 3;
    private static final Color SKIN = Color.rgb(242, 201, 168);
    private static final Color SKIN_SHADE = Color.rgb(227, 176, 143);
    private static final String[] TOOL_NAMES = {"Тени", "Румяна", "Помада", "Подводка", "Ластик"};
    private static final int[] TOOL_COLORS = {0xC8B44FD7, 0xC8FF6F9B, 0xD8E0115F, 0xE0141414, 0};

    private final Image face = Art.image("donya_face.png");
    private final MakeupGame rules = new MakeupGame(faceMask(), new Random());
    private int toolColor = TOOL_COLORS[0];
    private int brushSize = 2;
    private boolean painting;
    private double brushSoundClock;

    @Override
    public String getHint() {
        return "Мышь: красить лицо Дони · выбери цвет и размер кисти внизу · «Готово!» когда закончишь";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Выходной в общаге. Доня попросила меня её накрасить."),
                Line.of("Доня", "Только аккуратно, пожалуйста! Мне потом весь день так ходить."),
                Line.of("Уми", "Конечно аккуратно... Кисть, правда, немного дрожит."),
                Line.of("Уми", "Ты играешь за Уми: выбери цвет и крась лицо Дони мышкой.")),
                this::startPainting);
    }

    private void startPainting() {
        painting = true;
        List<javafx.scene.Node> controls = new ArrayList<>();
        ToggleGroup tools = new ToggleGroup();
        for (int i = 0; i < TOOL_NAMES.length; i++) {
            int color = TOOL_COLORS[i];
            controls.add(toggle(TOOL_NAMES[i], tools, i == 0, () -> toolColor = color));
        }
        ToggleGroup sizes = new ToggleGroup();
        String[] sizeNames = {"S", "M", "L"};
        for (int i = 0; i < 3; i++) {
            int size = i + 1;
            controls.add(toggle(sizeNames[i], sizes, size == brushSize, () -> brushSize = size));
        }
        Button done = new Button("Готово!");
        done.getStyleClass().add("small");
        done.setOnAction(e -> finishPainting());
        controls.add(done);
        host.setControls(controls.toArray(new javafx.scene.Node[0]));
    }

    private ToggleButton toggle(String text, ToggleGroup group, boolean selected, Runnable action) {
        ToggleButton b = new ToggleButton(text);
        b.setToggleGroup(group);
        b.setSelected(selected);
        b.getStyleClass().add("tool");
        b.setFocusTraversable(false);
        b.setOnAction(e -> {
            b.setSelected(true);                            // a tool can not be "unselected"
            action.run();
        });
        return b;
    }

    /** Which pixels of the picture are skin: exactly the two skin colours of donya_face.png. */
    private boolean[][] faceMask() {
        PixelReader reader = face.getPixelReader();
        boolean[][] mask = new boolean[MakeupGame.SIZE][MakeupGame.SIZE];
        for (int y = 0; y < MakeupGame.SIZE; y++) {
            for (int x = 0; x < MakeupGame.SIZE; x++) {
                Color c = reader.getColor(x, y);
                mask[y][x] = c.equals(SKIN) || c.equals(SKIN_SHADE);
            }
        }
        return mask;
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        brushSoundClock -= dt;
    }

    @Override
    public void mousePressed(double x, double y, MouseButton button) {
        paint(x, y);
    }

    @Override
    public void mouseDragged(double x, double y, MouseButton button) {
        paint(x, y);
    }

    private void paint(double x, double y) {
        if (!painting) {
            return;
        }
        int fx = (int) ((x - FACE_X) / PX);
        int fy = (int) ((y - FACE_Y) / PX);
        if (fx < 0 || fy < 0 || fx >= MakeupGame.SIZE || fy >= MakeupGame.SIZE) {
            return;
        }
        rules.brush(fx, fy, brushSize, toolColor);
        host.setScore(rules.getScore());
        if (brushSoundClock <= 0) {
            host.playSound("brush");
            brushSoundClock = 0.12;
        }
    }

    private void finishPainting() {
        painting = false;
        host.setControls();
        int score = rules.getScore();
        host.say(List.of(
                Line.of("Уми", "Готово! Ты прекрасна."),
                Line.of("Доня", "...Уми. Почему я РОЗОВАЯ?!"),
                Line.of("Уми", "Это стиль. Смывать уже некогда, нам на ужин."),
                Line.of("Уми", "Так Доня и ходила до конца дня. Всем, кто спрашивал, она отвечала одно:"),
                Line.of("Доня", "Это Уми меня так накрасила!"),
                Line.of("Уми", "Нет, это не я!")),
                () -> host.finish(score, "Яркость образа: " + score + "%. Шедевр сохранён в истории общаги."));
    }

    @Override
    public List<Button> getResultButtons() {
        Button save = new Button("Сохранить PNG");
        save.setOnAction(e -> savePng());
        return List.of(save);
    }

    /** Saves the painted face (384 x 384) to a PNG file chosen by the player. */
    private void savePng() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить макияж Дони");
        chooser.setInitialFileName("donya-makeup.png");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Картинка PNG", "*.png"));
        File file = chooser.showSaveDialog(host.getWindow());
        if (file == null) {
            return;
        }
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(renderPicture(), null), "png", file);
        } catch (IOException e) {
            host.showError("Не удалось сохранить картинку.", e);
        }
    }

    private WritableImage renderPicture() {
        int size = MakeupGame.SIZE * PX;
        WritableImage out = new WritableImage(size, size);
        PixelReader base = face.getPixelReader();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                out.getPixelWriter().setColor(x, y, mixed(base, x / PX, y / PX));
            }
        }
        return out;
    }

    /** The colour of one face pixel: the picture with the paint on top. */
    private Color mixed(PixelReader base, int x, int y) {
        Color under = base.getColor(x, y);
        int argb = rules.paintAt(x, y);
        if (argb == 0) {
            return under;
        }
        Color paint = argbColor(argb);
        return under.interpolate(Color.color(paint.getRed(), paint.getGreen(), paint.getBlue()), paint.getOpacity());
    }

    private static Color argbColor(int argb) {
        return Color.rgb((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, ((argb >>> 24) & 0xFF) / 255.0);
    }

    @Override
    public void draw(GraphicsContext g) {
        Art.background(g, Location.DORM_DAY);
        g.setFill(Art.CREAM);
        g.fillRect(FACE_X - 6, FACE_Y - 3, MakeupGame.SIZE * PX + 12, MakeupGame.SIZE * PX + 6);
        g.drawImage(face, FACE_X, FACE_Y, MakeupGame.SIZE * PX, MakeupGame.SIZE * PX);
        for (int y = 0; y < MakeupGame.SIZE; y++) {
            for (int x = 0; x < MakeupGame.SIZE; x++) {
                int argb = rules.paintAt(x, y);
                if (argb != 0) {
                    g.setFill(argbColor(argb));
                    g.fillRect(FACE_X + x * PX, FACE_Y + y * PX, PX, PX);
                }
            }
        }
        Art.hero(g, "umi", true, 640, Art.FLOOR_Y, 0, false);
        Art.text(g, "Яркость: " + rules.getScore() + "%", 660, 40, 13, Art.PINK, TextAlignment.CENTER);
    }
}
