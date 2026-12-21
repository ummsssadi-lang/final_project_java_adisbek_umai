package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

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
}
