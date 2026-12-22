package kg.ecla.album.game;

import java.util.Random;

/**
 * Rules of "Накрась Доню": a 64 x 64 paint layer over Donya's face, like in
 * children's makeup games. The player may paint anywhere, also outside the
 * lips; the score ("яркость") is the share of face pixels that got paint.
 */
public class MakeupGame {

    public static final int SIZE = 64;
    private static final int NO_PAINT = 0;
    /** Colours of the glitter: white, pink and gold. */
    private static final int[] GLITTER = {0xFFFFFFFF, 0xFFFF8FC8, 0xFFFFD166, 0xFFFFC8E6};

    /** Pixel stickers, 7 x 6 and 7 x 7. */
    public enum Sticker {
        HEART(".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."),
        STAR("...#...", "...#...", "#######", ".#####.", "..###..", ".##.##.", "##...##");

        private final String[] rows;

        Sticker(String... rows) {
            this.rows = rows;
        }
    }

    private final boolean[][] face;                      // true = skin pixel of the face
    private final int[][] paint = new int[SIZE][SIZE];   // ARGB colour, 0 = no paint
    private final int facePixels;
    private final Random random;

    public MakeupGame(boolean[][] faceMask, Random random) {
        this.face = faceMask;
        this.random = random;
        int count = 0;
        for (boolean[] row : faceMask) {
            for (boolean skin : row) {
                count += skin ? 1 : 0;
            }
        }
        this.facePixels = count;
    }

    /** A round dab of paint of the given radius at (x, y); colour 0 wipes the paint off. */
    public void dab(int x, int y, int radius, int argb) {
        for (int py = y - radius; py <= y + radius; py++) {
            for (int px = x - radius; px <= x + radius; px++) {
                if ((px - x) * (px - x) + (py - y) * (py - y) <= radius * radius + radius) {
                    set(px, py, argb);
                }
            }
        }
    }

    /** A smooth line of dabs from (x0, y0) to (x1, y1): the brush follows the mouse or the finger. */
    public void line(int x0, int y0, int x1, int y1, int radius, int argb) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            double t = steps == 0 ? 0 : (double) i / steps;
            dab((int) Math.round(x0 + (x1 - x0) * t), (int) Math.round(y0 + (y1 - y0) * t), radius, argb);
        }
    }

    /** Glitter: a few shiny pixels around (x, y). */
    public void glitter(int x, int y, int radius) {
        for (int i = 0; i < 3; i++) {
            int px = x + random.nextInt(2 * radius + 1) - radius;
            int py = y + random.nextInt(2 * radius + 1) - radius;
            set(px, py, GLITTER[random.nextInt(GLITTER.length)]);
        }
    }

    /** Sticks a pixel sticker with its centre at (x, y). */
    public void sticker(int x, int y, Sticker sticker, int argb) {
        String[] rows = sticker.rows;
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length(); c++) {
                if (rows[r].charAt(c) == '#') {
                    set(x - rows[r].length() / 2 + c, y - rows.length / 2 + r, argb);
                }
            }
        }
    }

    /** Covers every face pixel that has no paint yet with a colour (Donya "turns pink"). */
    public void tintFace(int argb) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (face[y][x] && paint[y][x] == NO_PAINT) {
                    paint[y][x] = argb;
                }
            }
        }
    }

    private void set(int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) {
            paint[y][x] = argb;
        }
    }

    public int paintAt(int x, int y) {
        return paint[y][x];
    }

    /** "Яркость образа": painted face pixels in percent, at most 100. */
    public int getScore() {
        if (facePixels == 0) {
            return 0;
        }
        int painted = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (face[y][x] && paint[y][x] != NO_PAINT) {
                    painted++;
                }
            }
        }
        return Math.min(100, Math.round(painted * 100f / facePixels));
    }
}
