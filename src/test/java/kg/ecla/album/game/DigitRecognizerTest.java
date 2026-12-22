package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DigitRecognizerTest {

    @Test
    void recognizesEveryCleanDigit() {
        for (int digit = 1; digit <= 5; digit++) {
            assertEquals(digit, DigitRecognizer.recognize(DigitRecognizer.template(digit)));
            assertEquals(1.0, DigitRecognizer.similarity(DigitRecognizer.template(digit), digit), 1e-9);
        }
    }

    @Test
    void simpleVerticalLineIsOne() {
        boolean[][] drawn = new boolean[7][5];
        for (int row = 0; row < 7; row++) {
            drawn[row][2] = true;
        }
        assertEquals(1, DigitRecognizer.recognize(drawn));
    }

    @Test
    void emptyDrawingIsNotUnderstood() {
        assertEquals(0, DigitRecognizer.recognize(new boolean[7][5]));
    }

    @Test
    void examScoreIsTwentyPerRightAnswer() {
        ExamGame game = new ExamGame(new Random(1));
        for (int i = 0; i < ExamGame.ROUNDS; i++) {
            int number = game.currentNumber();
            game.finishRound(DigitRecognizer.template(number), number, i < 3);
        }
        assertEquals(60, game.getScore());
        assertEquals(5, game.getUnderstood());
        assertEquals(100, game.getAccuracyPercent());
    }

    /** A stroke through the given points, as a hand would draw it (x, y pairs). */
    private static List<double[]> stroke(double... xy) {
        List<double[]> points = new ArrayList<>();
        for (int i = 0; i < xy.length; i += 2) {
            points.add(new double[]{xy[i], xy[i + 1]});
        }
        return points;
    }

    @Test
    void freeHandDigitsOfAnySizeAreRecognized() {
        List<List<List<double[]>>> digits = List.of(
                List.of(stroke(120, 130, 150, 100, 150, 300)),                                  // 1 with a flag
                List.of(stroke(100, 140, 130, 100, 180, 100, 200, 140, 180, 200, 100, 300, 210, 300)), // 2
                List.of(stroke(100, 100, 190, 100, 200, 150, 140, 200, 200, 250, 190, 300, 100, 300)), // 3
                List.of(stroke(170, 100, 100, 230, 210, 230), stroke(180, 160, 180, 300)),     // 4
                List.of(stroke(200, 100, 100, 100, 100, 190, 180, 190, 200, 250, 180, 300, 100, 300))); // 5
        for (int digit = 1; digit <= 5; digit++) {
            assertEquals(digit, DigitRecognizer.recognize(DigitRecognizer.rasterize(digits.get(digit - 1))),
                    "digit " + digit);
            // the same digit drawn three times smaller somewhere else
            List<List<double[]>> small = new ArrayList<>();
            for (List<double[]> s : digits.get(digit - 1)) {
                List<double[]> moved = new ArrayList<>();
                for (double[] p : s) {
                    moved.add(new double[]{p[0] / 3 + 400, p[1] / 3 + 50});
                }
                small.add(moved);
            }
            assertEquals(digit, DigitRecognizer.recognize(DigitRecognizer.rasterize(small)), "small " + digit);
        }
    }

    @Test
    void plainVerticalStrokeIsOne() {
        assertEquals(1, DigitRecognizer.recognize(DigitRecognizer.rasterize(List.of(stroke(300, 50, 302, 250)))));
    }
}
