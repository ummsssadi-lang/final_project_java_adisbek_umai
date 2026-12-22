package kg.ecla.album.game;

import java.util.List;

/**
 * Recognizes a digit 1..5 that Donya draws on Umi's back. The free-hand strokes
 * are first laid on a 5 x 7 grid ({@link #rasterize}), whatever their size.
 * The drawing is compared with a template of every digit by the distance
 * between their cells.
 * Umi "understands" the most similar digit, so a crooked digit can be misread.
 */
public final class DigitRecognizer {

    public static final int WIDTH = 5;
    public static final int HEIGHT = 7;

    /** The main template of every digit 1..5, as in a printed font. */
    private static final String[][] TEMPLATES = {
        {"..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."},
        {".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"},
        {"####.", "....#", "....#", ".###.", "....#", "....#", "####."},
        {"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."},
        {"#####", "#....", "####.", "....#", "....#", "#...#", ".###."},
    };

    /** Other ways people write the same digits by hand. */
    private static final String[][] HANDWRITTEN = {
        {"..#..", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."},
        {"####.", "....#", "....#", ".###.", "#....", "#....", "#####"},
        {".###.", "#...#", "....#", "..##.", "....#", "#...#", ".###."},
        {"#..#.", "#..#.", "#..#.", "#####", "...#.", "...#.", "...#."},
        {"#####", "#....", "#....", "####.", "....#", "....#", "####."},
    };

    private DigitRecognizer() {
    }

    /** The template of a digit 1..5 as a grid [row][column]. */
    public static boolean[][] template(int digit) {
        return grid(TEMPLATES[digit - 1]);
    }

    private static boolean[][] grid(String[] rows) {
        boolean[][] grid = new boolean[HEIGHT][WIDTH];
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                grid[r][c] = rows[r].charAt(c) == '#';
            }
        }
        return grid;
    }

    /**
     * Similarity of a drawing with a digit, from 0.0 to 1.0 (the same cells).
     * For every drawn cell we take the distance to the nearest cell of the digit,
     * and the other way round; a hand-drawn line one cell off costs only a little.
     */
    public static double similarity(boolean[][] drawn, int digit) {
        if (count(drawn) == 0) {
            return 0;
        }
        double best = 0;
        for (String[] rows : new String[][]{TEMPLATES[digit - 1], HANDWRITTEN[digit - 1]}) {
            boolean[][] t = grid(rows);
            double distance = (meanDistance(drawn, t) + meanDistance(t, drawn)) / 2;
            best = Math.max(best, 1 / (1 + distance));
        }
        return best;
    }

    private static int count(boolean[][] grid) {
        int n = 0;
        for (boolean[] row : grid) {
            for (boolean cell : row) {
                n += cell ? 1 : 0;
            }
        }
        return n;
    }

    /** Mean distance (in cells) from each cell of a to the nearest cell of b. */
    private static double meanDistance(boolean[][] a, boolean[][] b) {
        double sum = 0;
        int n = 0;
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                if (!a[r][c]) {
                    continue;
                }
                double best = Double.MAX_VALUE;
                for (int r2 = 0; r2 < HEIGHT; r2++) {
                    for (int c2 = 0; c2 < WIDTH; c2++) {
                        if (b[r2][c2]) {
                            best = Math.min(best, Math.hypot(r - r2, c - c2));
                        }
                    }
                }
                sum += best;
                n++;
            }
        }
        return n == 0 ? 0 : sum / n;
    }

    /** The digit 1..5 Umi understands, or 0 if nothing is drawn. */
    public static int recognize(boolean[][] drawn) {
        int best = 0;
        double bestSimilarity = 0;
        for (int digit = 1; digit <= 5; digit++) {
            double s = similarity(drawn, digit);
            if (s > bestSimilarity) {
                bestSimilarity = s;
                best = digit;
            }
        }
        return best;
    }

    /**
     * Lays free-hand strokes on the 5 x 7 grid. The drawing is scaled so that its
     * bounding box fills the grid (a narrow "1" stays narrow and is centred), so a
     * small or big digit is read the same way.
     *
     * @param strokes each stroke is a list of points {x, y}
     */
    public static boolean[][] rasterize(List<List<double[]>> strokes) {
        boolean[][] grid = new boolean[HEIGHT][WIDTH];
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (List<double[]> stroke : strokes) {
            for (double[] p : stroke) {
                minX = Math.min(minX, p[0]);
                maxX = Math.max(maxX, p[0]);
                minY = Math.min(minY, p[1]);
                maxY = Math.max(maxY, p[1]);
            }
        }
        if (minX > maxX) {
            return grid;                                   // nothing drawn
        }
        double spanX = maxX - minX;
        double spanY = maxY - minY;
        // a narrow drawing (a "1") keeps its shape; others fill the whole grid
        double cellX = Math.max(spanX < spanY * 0.3 ? spanY / HEIGHT : spanX / WIDTH, 1e-9);
        double cellY = Math.max(spanY < spanX * 0.3 ? spanX / WIDTH : spanY / HEIGHT, 1e-9);
        double midX = (minX + maxX) / 2;
        double midY = (minY + maxY) / 2;
        for (List<double[]> stroke : strokes) {
            for (int i = 0; i < stroke.size(); i++) {
                double[] a = stroke.get(i);
                double[] b = i + 1 < stroke.size() ? stroke.get(i + 1) : a;
                int steps = (int) Math.ceil(Math.hypot((b[0] - a[0]) / cellX, (b[1] - a[1]) / cellY) * 4) + 1;
                for (int k = 0; k <= steps; k++) {
                    double t = (double) k / steps;
                    // the edges of the drawing land on the centres of the edge cells
                    double x = (WIDTH - 1) / 2.0 + (a[0] + (b[0] - a[0]) * t - midX) / cellX * (WIDTH - 1) / WIDTH;
                    double y = (HEIGHT - 1) / 2.0 + (a[1] + (b[1] - a[1]) * t - midY) / cellY * (HEIGHT - 1) / HEIGHT;
                    int col = Math.clamp(Math.round(x), 0, WIDTH - 1);
                    int row = Math.clamp(Math.round(y), 0, HEIGHT - 1);
                    grid[row][col] = true;
                }
            }
        }
        return grid;
    }
}
