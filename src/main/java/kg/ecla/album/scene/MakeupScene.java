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
 * Scene 4 "Накрась Доню", made like children's makeup games: a tool tray
 * (shadows, blush, lipstick, liner, glitter, stickers, sponge), a palette box
 * of pink colours, and the face to paint freely, also outside the lines.
 * At the end Donya turns all pink. The picture can be saved as a PNG file.
 */
public class MakeupScene extends SceneGame {

    private static final int PX = 6;                       // one face pixel = 6 screen pixels
    private static final double FACE_X = 36;
    private static final double FACE_Y = 3;
    private static final Color SKIN = Color.rgb(242, 201, 168);
    private static final Color SKIN_SHADE = Color.rgb(227, 176, 143);
    /** Palette box: mostly pinks, plus lilac, blue, gold and black for the liner. */
    private static final int[] PALETTE = {0xFFFFB6D9, 0xFFFF4FA3, 0xFFE0115F, 0xFFFF7F9E,
        0xFFC08BFF, 0xFF6EC6FF, 0xFFFFD166, 0xFF141414};
    private static final double PALETTE_X = 492;
    private static final double PALETTE_Y = 236;
    private static final double SWATCH = 46;
    private static final int PINK_FACE = 0x80FF7FB8;

    /** The tools of the tray: brush radius (face pixels) and how strong the paint is. */
    private enum Tool {
        SHADOW("Тени", 3, 0xB0), BLUSH("Румяна", 5, 0x80), LIPSTICK("Помада", 2, 0xF0),
        LINER("Стрелки", 1, 0xFF), GLITTER("Блёстки", 3, 0xFF), STICKER("Наклейки", 0, 0xFF),
        SPONGE("Губка", 4, 0);

        final String title;
        final int radius;
        final int alpha;

        Tool(String title, int radius, int alpha) {
            this.title = title;
            this.radius = radius;
            this.alpha = alpha;
        }
    }

    private final Image face = Art.image("donya_face.png");
    private final MakeupGame rules = new MakeupGame(faceMask(), new Random());
    private Tool tool = Tool.LIPSTICK;
    private int color = PALETTE[1];
    private MakeupGame.Sticker sticker = MakeupGame.Sticker.HEART;
    private boolean painting;
    private int lastX = -1;
    private int lastY = -1;
    private double cursorX = -1;
    private double cursorY = -1;
    private double brushSoundClock;

    @Override
    public Briefing getBriefing() {
        return new Briefing("Накрасить Доню как можно ярче, как в детских играх про макияж.",
                List.of(
                        "Внизу выбери инструмент: тени, румяна, помада, стрелки, блёстки, наклейки или губка.",
                        "Справа в шкатулке выбери цвет.",
                        "Крась мышкой или пальцем прямо по лицу Дони. Выходить за контур можно!",
                        "Нажми «Наклейки» ещё раз, чтобы поменять сердечко на звёздочку. Губка стирает.",
                        "Когда закончишь, нажми «Готово!». Картинку потом можно сохранить в PNG."),
                "«Яркость»: сколько процентов лица накрашено, от 0 до 100.");
    }

    @Override
    public String getHint() {
        return "Мышь или палец: крась Доню · инструмент внизу, цвет в шкатулке · потом «Готово!»";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Выходной в общаге. Доня попросила меня её накрасить."),
                Line.of("Доня", "Только аккуратно, пожалуйста! Мне потом весь день так ходить."),
                Line.of("Уми", "Конечно аккуратно... У меня тут тени, румяна, помада, стрелки и даже блёстки!"),
                Line.of("Уми", "Ты играешь за Уми: выбери инструмент внизу, цвет в шкатулке и крась Доню как хочешь.")),
                this::startPainting);
    }

    private void startPainting() {
        painting = true;
        List<javafx.scene.Node> controls = new ArrayList<>();
        ToggleGroup tools = new ToggleGroup();
        for (Tool t : Tool.values()) {
            controls.add(toggle(t.title, tools, t == tool, () -> {
                tool = t;
                if (t == Tool.STICKER) {                    // every press on "Наклейки" changes heart / star
                    sticker = sticker == MakeupGame.Sticker.HEART ? MakeupGame.Sticker.STAR : MakeupGame.Sticker.HEART;
                }
            }));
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
        if (!painting) {
            return;
        }
        int swatch = swatchAt(x, y);
        if (swatch >= 0) {
            color = PALETTE[swatch];
            host.playSound("ok");
            return;
        }
        int fx = faceX(x);
        int fy = faceY(y);
        if (!onFace(fx, fy)) {
            return;
        }
        if (tool == Tool.STICKER) {
            rules.sticker(fx, fy, sticker, color);
            host.playSound("ok");
        } else {
            apply(fx, fy, fx, fy);
        }
        lastX = fx;
        lastY = fy;
        host.setScore(rules.getScore());
    }

    @Override
    public void mouseDragged(double x, double y, MouseButton button) {
        cursorX = x;
        cursorY = y;
        int fx = faceX(x);
        int fy = faceY(y);
        if (!painting || tool == Tool.STICKER || !onFace(fx, fy)) {
            lastX = -1;
            return;
        }
        apply(lastX < 0 ? fx : lastX, lastX < 0 ? fy : lastY, fx, fy);
        lastX = fx;
        lastY = fy;
        host.setScore(rules.getScore());
    }

    @Override
    public void mouseReleased(double x, double y, MouseButton button) {
        lastX = -1;
    }

    @Override
    public void mouseMoved(double x, double y) {
        cursorX = x;
        cursorY = y;
    }

    /** Paints with the current tool along the way of the mouse. */
    private void apply(int x0, int y0, int x1, int y1) {
        switch (tool) {
            case GLITTER -> rules.glitter(x1, y1, tool.radius);
            case SPONGE -> rules.line(x0, y0, x1, y1, tool.radius, 0);
            default -> rules.line(x0, y0, x1, y1, tool.radius, (tool.alpha << 24) | (color & 0xFFFFFF));
        }
        if (brushSoundClock <= 0) {
            host.playSound("brush");
            brushSoundClock = 0.12;
        }
    }

    private static int faceX(double x) {
        return (int) Math.floor((x - FACE_X) / PX);
    }

    private static int faceY(double y) {
        return (int) Math.floor((y - FACE_Y) / PX);
    }

    private static boolean onFace(int fx, int fy) {
        return fx >= 0 && fy >= 0 && fx < MakeupGame.SIZE && fy < MakeupGame.SIZE;
    }

    /** The palette colour under the mouse, or -1. */
    private static int swatchAt(double x, double y) {
        for (int i = 0; i < PALETTE.length; i++) {
            double cx = PALETTE_X + 30 + (i % 4) * 58;
            double cy = PALETTE_Y + 34 + (i / 4) * 54;
            if (Math.hypot(x - cx, y - cy) <= SWATCH / 2) {
                return i;
            }
        }
        return -1;
    }

    private void finishPainting() {
        painting = false;
        host.setControls();
        int score = rules.getScore();
        rules.tintFace(PINK_FACE);                         // the story: in the end Donya is all pink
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
        Art.hero(g, "umi", false, 820, Art.FLOOR_Y, 0, false);
        drawPalette(g);
        Art.text(g, "Яркость: " + rules.getScore() + "%", 640, 40, 13, Art.PINK, TextAlignment.CENTER);
        if (painting) {
            Art.text(g, "Сейчас: " + tool.title, 640, 70, 11, Art.CREAM, TextAlignment.CENTER);
            drawCursor(g);
        }
    }

    /** The makeup box with round colour pots, like in kids' makeup games. */
    private void drawPalette(GraphicsContext g) {
        g.setFill(Color.rgb(255, 143, 192));
        g.fillRoundRect(PALETTE_X, PALETTE_Y, 240, 124, 24, 24);
        g.setFill(Color.rgb(255, 214, 232));
        g.fillRoundRect(PALETTE_X + 6, PALETTE_Y + 6, 228, 112, 18, 18);
        for (int i = 0; i < PALETTE.length; i++) {
            double cx = PALETTE_X + 30 + (i % 4) * 58;
            double cy = PALETTE_Y + 34 + (i / 4) * 54;
            g.setFill(Color.rgb(120, 70, 100));
            g.fillOval(cx - SWATCH / 2, cy - SWATCH / 2 + 3, SWATCH, SWATCH);
            g.setFill(argbColor(PALETTE[i]));
            g.fillOval(cx - SWATCH / 2 + 3, cy - SWATCH / 2 + 3, SWATCH - 6, SWATCH - 6);
            g.setFill(Color.rgb(255, 255, 255, 0.55));
            g.fillOval(cx - 12, cy - 14, 10, 7);                    // shine
            if (PALETTE[i] == color) {
                g.setStroke(Art.INK);
                g.setLineWidth(4);
                g.strokeOval(cx - SWATCH / 2 - 2, cy - SWATCH / 2 - 2, SWATCH + 4, SWATCH + 4);
            }
        }
    }

    /** The tool in Umi's hand follows the mouse over the face. */
    private void drawCursor(GraphicsContext g) {
        if (!onFace(faceX(cursorX), faceY(cursorY))) {
            return;
        }
        double x = cursorX;
        double y = cursorY;
        Color paint = argbColor(color | 0xFF000000);
        switch (tool) {
            case LIPSTICK -> {
                g.setFill(paint);
                g.fillRect(x - 5, y - 4, 10, 12);
                g.setFill(Color.rgb(230, 200, 90));
                g.fillRect(x - 7, y + 8, 14, 10);
                g.setFill(Color.rgb(40, 40, 50));
                g.fillRect(x - 7, y + 18, 14, 18);
            }
            case STICKER -> {
                g.setFill(paint);
                if (sticker == MakeupGame.Sticker.HEART) {
                    g.fillOval(x - 12, y - 10, 14, 14);
                    g.fillOval(x - 2, y - 10, 14, 14);
                    g.fillPolygon(new double[]{x - 12, x + 12, x}, new double[]{y - 1, y - 1, y + 14}, 3);
                } else {
                    g.fillPolygon(new double[]{x, x + 4, x + 13, x + 6, x + 8, x, x - 8, x - 6, x - 13, x - 4},
                            new double[]{y - 13, y - 4, y - 4, y + 2, y + 12, y + 6, y + 12, y + 2, y - 4, y - 4}, 10);
                }
            }
            case SPONGE -> {
                g.setFill(Color.rgb(255, 226, 120));
                g.fillRoundRect(x - 14, y - 10, 28, 20, 8, 8);
                g.setFill(Color.rgb(230, 190, 80));
                g.fillOval(x - 6, y - 4, 4, 4);
                g.fillOval(x + 3, y + 1, 4, 4);
            }
            default -> {                                            // a brush with paint on the tip
                g.setFill(Color.rgb(120, 80, 60));
                g.fillRect(x + 3, y + 3, 6, 34);
                g.setFill(Color.rgb(200, 200, 210));
                g.fillRect(x + 2, y - 2, 8, 8);
                g.setFill(tool == Tool.GLITTER ? Color.rgb(255, 235, 150) : paint);
                g.fillOval(x - 3, y - 9, 10, 10);
            }
        }
    }
}
