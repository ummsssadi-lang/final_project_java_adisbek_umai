package kg.ecla.album.game;

import java.util.Random;

/**
 * Rules of "Накрась Доню": a 64 x 64 paint layer over Donya's face.
 * The brush shakes on purpose and paints wider than the cursor, so the makeup
 * comes out bold and messy. The score is the share of face pixels painted.
 */
public class MakeupGame {

    public static final int SIZE = 64;
    /** Brush radius in face pixels for the sizes 1, 2 and 3. */
    private static final int[] RADIUS = {2, 3, 5};
    private static final int NO_PAINT = 0;

    private final boolean[][] face;            // true = skin pixel of the face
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

    /**
     * One dab of the brush near (x, y). colour 0 erases.
     * The centre jumps up to one radius away: that is the "shaky hand".
     */
    public void brush(int x, int y, int size, int argb) {
        int r = RADIUS[Math.clamp(size, 1, 3) - 1];
        int cx = x + random.nextInt(2 * r + 1) - r;
        int cy = y + random.nextInt(2 * r + 1) - r;
        int wide = argb == NO_PAINT ? r : r + 1;       // paint smears wider, the eraser does not
        for (int py = cy - wide; py <= cy + wide; py++) {
            for (int px = cx - wide; px <= cx + wide; px++) {
                boolean inside = (px - cx) * (px - cx) + (py - cy) * (py - cy) <= wide * wide;
                if (inside && px >= 0 && py >= 0 && px < SIZE && py < SIZE) {
                    paint[py][px] = argb;
                }
            }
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
