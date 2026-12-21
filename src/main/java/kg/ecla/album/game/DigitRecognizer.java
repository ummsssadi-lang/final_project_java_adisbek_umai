package kg.ecla.album.game;

/**
 * Recognizes a digit 1..5 that Donya draws on Umi's back (a 5 x 7 grid).
 * The drawing is compared with a template of every digit; the similarity is
 * the share of cells they have in common (cells in both / cells in either).
 * Umi "understands" the most similar digit, so a crooked digit can be misread.
 */
public final class DigitRecognizer {

    public static final int WIDTH = 5;
    public static final int HEIGHT = 7;

    private static final String[][] TEMPLATES = {
        {"..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."},
        {".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"},
        {"####.", "....#", "....#", ".###.", "....#", "....#", "####."},
        {"...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."},
        {"#####", "#....", "####.", "....#", "....#", "#...#", ".###."},
    };

    private DigitRecognizer() {
    }

    /** The template of a digit 1..5 as a grid [row][column]. */
    public static boolean[][] template(int digit) {
        String[] rows = TEMPLATES[digit - 1];
        boolean[][] grid = new boolean[HEIGHT][WIDTH];
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                grid[r][c] = rows[r].charAt(c) == '#';
            }
        }
        return grid;
    }

    /** Similarity of a drawing with a digit, from 0.0 (nothing in common) to 1.0 (the same). */
    public static double similarity(boolean[][] drawn, int digit) {
        boolean[][] t = template(digit);
        int both = 0;
        int either = 0;
        for (int r = 0; r < HEIGHT; r++) {
            for (int c = 0; c < WIDTH; c++) {
                if (drawn[r][c] && t[r][c]) {
                    both++;
                }
                if (drawn[r][c] || t[r][c]) {
                    either++;
                }
            }
        }
        return either == 0 ? 0 : (double) both / either;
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
}
