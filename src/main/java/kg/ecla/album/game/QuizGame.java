package kg.ecla.album.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Rules of "Тайный телефон Аблы": 7 questions about Umi. Umi is happy after a
 * right answer, angry after a wrong one and sad after the second wrong one in a row.
 */
public class QuizGame {

    /** How Umi reacts to an answer. */
    public enum Mood { NONE, HAPPY, ANGRY, SAD }

    /** One question with Umi's real answer and three wrong ones. */
    public record Question(String text, String correct, List<String> wrong) {

        public List<String> shuffledOptions(Random random) {
            List<String> options = new ArrayList<>(wrong);
            options.add(correct);
            Collections.shuffle(options, random);
            return options;
        }
    }

    public static final List<Question> QUESTIONS = List.of(
            new Question("Любимые цвета Уми?", "Красный, жёлтый, розовый",
                    List.of("Синий и зелёный", "Чёрный и белый", "Фиолетовый и серый")),
            new Question("Любимая еда Уми?", "Суши, онигири, пицца", List.of("Плов", "Бургеры", "Манты")),
            new Question("Любимый фильм или сериал?", "«Игра престолов»",
                    List.of("«Сумерки»", "«Гарри Поттер»", "«Друзья»")),
            new Question("Любимые предметы?", "Математика, физика",
                    List.of("История и литература", "Химия и биология", "Физкультура")),
            new Question("Любимый десерт?", "Торт «Захер»", List.of("Чизкейк", "Медовик", "Тирамису")),
            new Question("Любимый напиток?", "Спрайт", List.of("Кола", "Фанта", "Чай с молоком")),
            new Question("Любимая песня?", "Eminem - Without Me",
                    List.of("Eminem - Lose Yourself", "Billie Eilish - bad guy", "Imagine Dragons - Believer")));

    private int index;
    private int correct;
    private boolean lastWrong;
    private Mood mood = Mood.NONE;

    public Question current() {
        return QUESTIONS.get(index);
    }

    /** Records an answer and returns Umi's mood after it. */
    public Mood answer(String chosen) {
        boolean right = chosen.equals(current().correct());
        if (right) {
            correct++;
            mood = Mood.HAPPY;
        } else {
            mood = lastWrong ? Mood.SAD : Mood.ANGRY;
        }
        lastWrong = !right;
        index++;
        return mood;
    }

    public boolean isOver() {
        return index >= QUESTIONS.size();
    }

    public int getNumber() {
        return Math.min(index + 1, QUESTIONS.size());
    }

    public int getCorrect() {
        return correct;
    }

    /** Umi calms down (e.g. while the director scolds them): no mood is shown. */
    public void calm() {
        mood = Mood.NONE;
    }

    public Mood getMood() {
        return mood;
    }

    /** Score = right answers / 7 * 100, rounded. */
    public int getScore() {
        return Math.round(correct * 100f / QUESTIONS.size());
    }

    public static String verdict(int correctAnswers) {
        if (correctAnswers == 7) {
            return "Настоящая лучшая подруга";
        }
        if (correctAnswers >= 5) {
            return "Почти сестра";
        }
        return correctAnswers >= 3 ? "Надо чаще гулять вместе" : "Абла, это вы?";
    }
}
