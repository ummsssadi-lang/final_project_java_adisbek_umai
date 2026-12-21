package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.QuizGame;
import kg.ecla.album.model.Location;

import java.util.List;
import java.util.Random;

/**
 * Scene 5 "Тайный телефон Аблы". Phones are forbidden, so the girls film a
 * challenge on Abla's phone: Donya answers 7 questions about Umi. Umi is happy,
 * angry or sad depending on the answers.
 */
public class QuizScene extends SceneGame {

    private static final int BIG = 3;                     // Umi is drawn 3 times bigger here
    private static final double UMI_X = 520;
    private static final String[] HAPPY_LINES = {"Да! Ты меня знаешь!", "Правильно! Обнимашки!", "Вот это подруга!"};

    private final QuizGame rules = new QuizGame();
    private final Random random = new Random();
    private double moodTime;

    @Override
    public String getHint() {
        return "Клик или клавиши 1-4: ответить · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Телефоны в лицее запрещены. Но у Аблы телефон есть... и она его оставила в комнате отдыха."),
                Line.of("Доня", "Снимаем челлендж: «Насколько хорошо я знаю Уми»! Камера, мотор!"),
                Line.of("Уми", "Ты играешь за Доню. 7 вопросов. Посмотрим, какая ты подруга.")),
                this::ask);
    }

    private void ask() {
        QuizGame.Question q = rules.current();
        List<String> options = q.shuffledOptions(random);
        host.choose("Доня", "Вопрос " + rules.getNumber() + " из 7: " + q.text(), options,
                i -> onAnswer(q, options.get(i)));
    }

    private void onAnswer(QuizGame.Question q, String chosen) {
        QuizGame.Mood mood = rules.answer(chosen);
        moodTime = 0;
        host.setScore(rules.getScore());
        host.playSound(mood == QuizGame.Mood.HAPPY ? "ok" : "error");
        String line = switch (mood) {
            case HAPPY -> HAPPY_LINES[random.nextInt(HAPPY_LINES.length)];
            case ANGRY -> "Что?! Нет! Правильно: " + q.correct() + ".";
            default -> "Опять мимо... Правильно: " + q.correct() + ". Ты вообще меня знаешь?";
        };
        host.say(List.of(Line.of("Уми", line)), this::nextOrEnd);
    }

    private void nextOrEnd() {
        if (!rules.isOver()) {
            ask();
            return;
        }
        int right = rules.getCorrect();
        host.finish(rules.getScore(), "Вердикт: «" + QuizGame.verdict(right) + "». Верных ответов: "
                + right + " из 7. Видео удалили, пока Абла не вернулась.");
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        moodTime += dt;
    }

    @Override
    public void draw(GraphicsContext g) {
        Art.background(g, Location.LOUNGE);
        Art.hero(g, "donya", true, 150, Art.FLOOR_Y, 0, true);
        drawUmi(g);
        drawRecording(g);
    }

    private void drawUmi(GraphicsContext g) {
        QuizGame.Mood mood = rules.getMood();
        double x = UMI_X;
        double feet = Art.FLOOR_Y + 30;
        if (mood == QuizGame.Mood.HAPPY) {
            feet -= Math.abs(Math.sin(moodTime * 8)) * 18;           // jumps for joy
        } else if (mood == QuizGame.Mood.ANGRY) {
            x += Math.sin(moodTime * 50) * 5;                        // shakes with anger
        }
        double w = Art.FRAME_W * BIG;
        double h = Art.FRAME_H * BIG;
        double top = feet - Art.FEET * BIG;
        g.drawImage(Art.image("umi_school.png"), 0, 0, Art.FRAME_W, Art.FRAME_H, x - w / 2, top, w, h);
        switch (mood) {
            case HAPPY -> drawHappy(g, x, top);
            case ANGRY -> drawAngry(g, x, top);
            case SAD -> drawSad(g, x, top);
            default -> { }
        }
    }

    private void drawHappy(GraphicsContext g, double x, double top) {
        for (int i = 0; i < 5; i++) {
            double a = moodTime * 2 + i * 1.26;
            Art.text(g, "♥", x + Math.cos(a) * 110, top + 60 + Math.sin(a) * 40, 20, Art.PINK, TextAlignment.CENTER);
        }
        Art.text(g, "УРА!", x, top - 6, 18, Art.YELLOW, TextAlignment.CENTER);
    }

    private void drawAngry(GraphicsContext g, double x, double top) {
        g.setFill(Color.rgb(255, 40, 40, 0.18 + 0.12 * Math.sin(moodTime * 12)));
        g.fillRect(x - 100, top, 200, 300);
        g.setFill(Color.rgb(220, 30, 40));
        double mx = x + 48;
        double my = top + 24;
        g.fillRect(mx - 12, my - 3, 24, 6);                            // the anger mark
        g.fillRect(mx - 3, my - 12, 6, 24);
        Art.text(g, "ГРР!", x, top - 6, 18, Art.PINK, TextAlignment.CENTER);
    }

    private void drawSad(GraphicsContext g, double x, double top) {
        g.setFill(Color.rgb(150, 160, 180));
        g.fillRect(x - 50, top - 40, 100, 26);                         // a little grey cloud
        g.fillRect(x - 34, top - 54, 60, 20);
        g.setFill(Color.rgb(100, 170, 255));
        for (int i = 0; i < 4; i++) {
            double drop = (moodTime * 90 + i * 40) % 160;
            g.fillRect(x - 40 + i * 26, top - 12 + drop, 4, 10);       // rain from the cloud
        }
        double tear = (moodTime * 60) % 50;
        g.fillRect(x - 14, top + 80 + tear, 5, 8);                    // tears
        g.fillRect(x + 12, top + 80 + (tear + 25) % 50, 5, 8);
    }

    /** It is filmed on Abla's phone: REC, the time and the camera corners. */
    private void drawRecording(GraphicsContext g) {
        boolean blink = (int) (time * 2) % 2 == 0;
        if (blink) {
            g.setFill(Color.rgb(230, 30, 40));
            g.fillOval(24, 20, 18, 18);
        }
        int seconds = (int) time;
        Art.text(g, String.format("REC %02d:%02d", seconds / 60, seconds % 60), 52, 36, 13, Art.CREAM,
                TextAlignment.LEFT);
        Art.text(g, "Вопрос " + rules.getNumber() + "/7", WIDTH - 24, 36, 13, Art.YELLOW, TextAlignment.RIGHT);
        g.setStroke(Art.CREAM);
        g.setLineWidth(4);
        double m = 12;
        double l = 40;
        g.strokeLine(m, HEIGHT - m, m + l, HEIGHT - m);
        g.strokeLine(m, HEIGHT - m, m, HEIGHT - m - l);
        g.strokeLine(WIDTH - m, HEIGHT - m, WIDTH - m - l, HEIGHT - m);
        g.strokeLine(WIDTH - m, HEIGHT - m, WIDTH - m, HEIGHT - m - l);
    }
}
