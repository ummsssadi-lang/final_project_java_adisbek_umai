package kg.ecla.album.game;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Map;

/**
 * Draws pixel art that is written as text.
 * Every String is one row of pixels, every char is one pixel,
 * and the palette says which color each char means ('.' = transparent).
 * Example row: "..HHSS.." = 2 empty, 2 hair, 2 skin, 2 empty pixels.
 */
public final class PixelArt {

    private PixelArt() {
    }

    /**
     * @param gc      where to draw (from a Canvas)
     * @param rows    the picture, one String per row
     * @param palette char -> color
     * @param x       left side on the canvas
     * @param y       top side on the canvas
     * @param scale   size of one "pixel" on the screen, e.g. 6
     */
    public static void draw(GraphicsContext gc, String[] rows, Map<Character, Color> palette,
                            double x, double y, double scale) {
        for (int row = 0; row < rows.length; row++) {
            String line = rows[row];
            for (int col = 0; col < line.length(); col++) {
                Color color = palette.get(line.charAt(col));
                if (color == null) {
                    continue;   // '.' or unknown char = transparent
                }
                gc.setFill(color);
                gc.fillRect(x + col * scale, y + row * scale, scale, scale);
            }
        }
    }
}
