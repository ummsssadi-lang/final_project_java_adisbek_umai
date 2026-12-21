package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.App;
import kg.ecla.album.model.Location;

import java.util.HashMap;
import java.util.Map;

/**
 * Drawing helpers shared by all scenes: location backgrounds, the heroes,
 * Abla's silhouette and pixel text. Pictures are loaded once and kept.
 */
public final class Art {

    public static final int SCALE = 3;           // location pictures are 300 x 150
    public static final int HERO_SCALE = 2;
    public static final int FRAME_W = 56;        // one frame of a hero sprite sheet
    public static final int FRAME_H = 100;
    public static final int FEET = 97;           // y of the feet inside a frame
    public static final int CROP_TOP = 20;       // the ceiling rows do not fit on the canvas
    public static final double FLOOR_Y = (135 - CROP_TOP) * SCALE;   // feet line on the canvas

    public static final Color INK = Color.rgb(27, 29, 58);
    public static final Color CREAM = Color.rgb(244, 241, 222);
    public static final Color YELLOW = Color.rgb(255, 209, 102);
    public static final Color PINK = Color.rgb(239, 71, 111);
    public static final Color GREEN = Color.rgb(6, 214, 160);

    private static final Map<String, Image> IMAGES = new HashMap<>();

    private Art() {
    }

    public static Image image(String file) {
        return IMAGES.computeIfAbsent(file,
                f -> new Image(App.class.getResourceAsStream("sprites/" + f)));
    }

    public static void background(GraphicsContext g, Location location) {
        Image bg = image(location.getPicture());
        g.drawImage(bg, 0, -CROP_TOP * SCALE, bg.getWidth() * SCALE, bg.getHeight() * SCALE);
    }

    /**
     * Draws a hero ("umi" or "donya") with the feet at (centerX, feetY).
     * frame 0 = standing, 1..4 = walking; school = lyceum uniform.
     */
    public static void hero(GraphicsContext g, String name, boolean school, double centerX, double feetY,
                            int frame, boolean facesRight) {
        Image sheet = image(name + (school ? "_school.png" : "_walk.png"));
        double w = FRAME_W * HERO_SCALE;
        double h = FRAME_H * HERO_SCALE;
        double left = centerX - w / 2;
        double top = feetY - FEET * HERO_SCALE;
        if (facesRight) {
            g.drawImage(sheet, frame * FRAME_W, 0, FRAME_W, FRAME_H, left, top, w, h);
        } else {
            g.drawImage(sheet, frame * FRAME_W, 0, FRAME_W, FRAME_H, left + w, top, -w, h);
        }
    }

    /** Abla: a dark silhouette without a face; with a torch her light falls to the floor. */
    public static void abla(GraphicsContext g, double centerX, double feetY, boolean torch) {
        double s = HERO_SCALE * 2;
        if (torch) {
            g.setFill(Color.rgb(255, 240, 170, 0.28));
            g.fillPolygon(new double[]{centerX + 6 * s, centerX + 60 * s, centerX + 10 * s},
                    new double[]{feetY - 34 * s, feetY, feetY}, 3);
        }
        g.setFill(Color.rgb(12, 12, 30));
        g.fillRect(centerX - 4 * s, feetY - 50 * s, 8 * s, 8 * s);        // head
        g.fillRect(centerX - 3 * s, feetY - 54 * s, 9 * s, 5 * s);        // hair bun
        g.fillRect(centerX - 7 * s, feetY - 42 * s, 14 * s, 22 * s);      // body
        g.fillRect(centerX - 9 * s, feetY - 20 * s, 18 * s, 14 * s);      // long skirt
        g.fillRect(centerX - 6 * s, feetY - 6 * s, 4 * s, 6 * s);         // legs
        g.fillRect(centerX + 2 * s, feetY - 6 * s, 4 * s, 6 * s);
        if (torch) {
            g.fillRect(centerX + 6 * s, feetY - 36 * s, 6 * s, 3 * s);    // arm with torch
            g.setFill(YELLOW);
            g.fillRect(centerX + 11 * s, feetY - 36 * s, 2 * s, 3 * s);
        }
    }

    /** Pixel text with a dark outline so it reads on any background. */
    public static void text(GraphicsContext g, String text, double x, double y, double size, Color color,
                            TextAlignment align) {
        g.setFont(Font.font("Press Start 2P", size));
        g.setTextAlign(align);
        g.setFill(INK);
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dy = -2; dy <= 2; dy += 2) {
                g.fillText(text, x + dx, y + dy);
            }
        }
        g.setFill(color);
        g.fillText(text, x, y);
        g.setTextAlign(TextAlignment.LEFT);
    }

    /** A framed panel like the dialog box. */
    public static void panel(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.rgb(27, 29, 58, 0.92));
        g.fillRect(x, y, w, h);
        g.setStroke(CREAM);
        g.setLineWidth(4);
        g.strokeRect(x, y, w, h);
    }

    /** A bar from 0 to 1, e.g. the itch of Umi's eyes. */
    public static void bar(GraphicsContext g, double x, double y, double w, double h, double value, Color color) {
        g.setFill(INK);
        g.fillRect(x, y, w, h);
        g.setFill(color);
        g.fillRect(x + 3, y + 3, (w - 6) * Math.clamp(value, 0, 1), h - 6);
        g.setStroke(CREAM);
        g.setLineWidth(3);
        g.strokeRect(x, y, w, h);
    }
}
