package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizAndMakeupTest {

    @Test
    void moodIsHappyAngryThenSad() {
        QuizGame quiz = new QuizGame();
        assertEquals(QuizGame.Mood.HAPPY, quiz.answer(quiz.current().correct()));
        assertEquals(QuizGame.Mood.ANGRY, quiz.answer("не то"));
        assertEquals(QuizGame.Mood.SAD, quiz.answer("снова не то"));
        quiz.calm();
        assertEquals(QuizGame.Mood.NONE, quiz.getMood());
    }

    @Test
    void quizScoreAndVerdict() {
        QuizGame quiz = new QuizGame();
        while (!quiz.isOver()) {
            quiz.answer(quiz.getCorrect() < 5 ? quiz.current().correct() : "нет");
        }
        assertEquals(71, quiz.getScore());                 // 5 of 7
        assertEquals("Почти сестра", QuizGame.verdict(5));
        assertEquals("Абла, это вы?", QuizGame.verdict(0));
        assertEquals("Настоящая лучшая подруга", QuizGame.verdict(7));
    }

    @Test
    void makeupScoreCountsOnlyFacePixels() {
        boolean[][] mask = new boolean[MakeupGame.SIZE][MakeupGame.SIZE];
        for (int y = 10; y < 20; y++) {
            for (int x = 10; x < 20; x++) {
                mask[y][x] = true;                           // a 10 x 10 "face"
            }
        }
        MakeupGame game = new MakeupGame(mask, new Random(3));
        assertEquals(0, game.getScore());
        game.line(15, 12, 15, 17, 1, 0xFFFF69B4);           // a thin line: 3 x 8 pixels of the face
        assertEquals(24, game.getScore());
        game.dab(15, 15, 7, 0xFFFF69B4);
        assertEquals(100, game.getScore());
        game.dab(50, 50, 3, 0xFFFF69B4);                     // paint outside the face does not count more
        assertEquals(100, game.getScore());
        game.dab(15, 15, 7, 0);                              // the sponge wipes it off
        assertEquals(0, game.getScore());
        game.tintFace(0x66FF8FC0);                           // at the end Donya is all pink
        assertEquals(100, game.getScore());
        game.sticker(40, 40, MakeupGame.Sticker.HEART, 0xFFFF4FA3);
        assertTrue(game.paintAt(40, 40) != 0);
    }
}
