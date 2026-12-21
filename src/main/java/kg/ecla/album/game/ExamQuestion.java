package kg.ecla.album.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** One test question of the quarterly exam (БЧТ): the right answer and three wrong ones. */
public record ExamQuestion(String subject, String text, String correct, List<String> wrong) {

    /** The 10 questions (grade 8 biology and math); a ticket takes 5 of them. */
    public static final List<ExamQuestion> ALL = List.of(
            new ExamQuestion("Биология", "Сколько камер в сердце человека?", "4", List.of("2", "3", "5")),
            new ExamQuestion("Математика", "Решите уравнение 3x - 7 = 11", "x = 6", List.of("x = 4", "x = 5", "x = 7")),
            new ExamQuestion("Биология", "Какой органоид клетки отвечает за фотосинтез?", "Хлоропласт",
                    List.of("Митохондрия", "Рибосома", "Ядро")),
            new ExamQuestion("Математика", "Чему равен корень из 144?", "12", List.of("11", "13", "14")),
            new ExamQuestion("Биология", "Какой газ растения поглощают при фотосинтезе?", "Углекислый газ",
                    List.of("Кислород", "Азот", "Водород")),
            new ExamQuestion("Математика", "Чему равна сумма углов треугольника?", "180°", List.of("90°", "270°", "360°")),
            new ExamQuestion("Биология", "Какой орган вырабатывает инсулин?", "Поджелудочная железа",
                    List.of("Печень", "Почки", "Желудок")),
            new ExamQuestion("Математика", "(a + b)² = ?", "a² + 2ab + b²",
                    List.of("a² + b²", "a² - 2ab + b²", "2a + 2b")),
            new ExamQuestion("Биология", "Сколько хромосом в клетке тела человека?", "46", List.of("23", "44", "48")),
            new ExamQuestion("Математика", "Площадь круга радиуса r", "πr²", List.of("2πr", "πd", "r²")));

    /** The four answers in random order. */
    public List<String> shuffledOptions(Random random) {
        List<String> options = new ArrayList<>(wrong);
        options.add(correct);
        Collections.shuffle(options, random);
        return options;
    }

    /** A ticket: 5 different random questions. */
    public static List<ExamQuestion> ticket(Random random) {
        List<ExamQuestion> all = new ArrayList<>(ALL);
        Collections.shuffle(all, random);
        return List.copyOf(all.subList(0, 5));
    }
}
