package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.QuizGame;
import kg.ecla.album.model.Location;

import java.util.List;
import java.util.Random;

/**
 * Scene 5 "Тайный телефон Аблы". Phones are forbidden, so the girls film a
 * challenge on Abla's phone in the dorm corridor: Donya answers 7 questions
 * about Umi, who is happy, angry or sad depending on the answers. After the
 * third question the dorm director catches them and scolds them about the
 * phone; they explain, and the filming goes on in a classroom.
 */
public class QuizScene extends SceneGame {

    private static final int BIG = 3;                     // Umi is drawn 3 times bigger here
    private static final double UMI_X = 520;
    private static final String[] HAPPY_LINES = {"Да! Ты меня знаешь!", "Правильно! Обнимашки!", "Вот это подруга!"};

    private static final int QUESTIONS_IN_CORRIDOR = 3;
    private static final double DIRECTOR_STOP_X = 760;

    private final QuizGame rules = new QuizGame();
    private final Random random = new Random();
    private double moodTime;
    private int answered;
    private boolean inClass;            // after the director the filming goes on in a classroom
    private boolean directorHere;
    private double directorX = WIDTH + 80;
    private boolean recording = true;
    private double recTime;

    @Override
    public Briefing getBriefing() {
        return new Briefing("Ответить на 7 вопросов «Насколько хорошо Доня знает Уми».",
                List.of(
                        "Читай вопрос и выбери ответ: клик по кнопке или клавиши 1–4.",
                        "Если ответ верный, Уми радуется. Если неверный, она злится, а после двух ошибок подряд грустит.",
                        "В середине вас застукает директриса. Просто читай диалог, потом съёмка продолжится в классе."),
                "Процент правильных ответов: от 0 до 100.");
    }

    @Override
    public String getHint() {
        return "Клик или клавиши 1-4: ответить · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Телефоны у нас запрещены. Но у Аблы телефон есть... и она его оставила в комнате отдыха."),
                Line.of("Доня", "Пока никого нет, снимаем прямо в коридоре! Челлендж «Насколько хорошо я знаю Уми». Камера, мотор!"),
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
        answered++;
        if (!inClass && answered == QUESTIONS_IN_CORRIDOR) {
            caughtByDirector();
            return;
        }
        if (!rules.isOver()) {
            ask();
            return;
        }
        int right = rules.getCorrect();
        host.finish(rules.getScore(), "Вердикт: «" + QuizGame.verdict(right) + "». Верных ответов: "
                + right + " из 7. Видео удалили, пока Абла не вернулась.");
    }

    /** The dorm director walks in, the phone disappears, the girls explain and go to a classroom. */
    private void caughtByDirector() {
        directorHere = true;
        recording = false;
        rules.calm();
        host.playSound("alarm");
        host.say(List.of(
                Line.of("Директриса", "Это ещё что такое?! Что вы тут снимаете в коридоре?"),
                Line.of("Директриса", "Откуда у вас телефон? В общежитии телефоны запрещены!"),
                Line.of("Доня", "Это... телефон Аблы. Мы его только на пять минут взяли, видео снять."),
                Line.of("Уми", "Мы сразу всё вернём, честно! Это просто игра: насколько Доня меня знает."),
                Line.of("Директриса", "...Хм. Ладно. Но не посреди коридора! Идите в класс, и чтобы тихо."),
                Line.of("Директриса", "А телефон потом сразу отдадите Абле. Я проверю!")),
                this::goToClass);
    }

    private void goToClass() {
        directorHere = false;
        directorX = WIDTH + 80;
        inClass = true;
        recording = true;
        host.say(List.of(
                Line.of("Уми", "Фух... Пронесло. Продолжаем уже в классе!"),
                Line.of("Доня", "Камера, мотор! Вопрос четвёртый.")),
                this::ask);
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        moodTime += dt;
        if (recording) {
            recTime += dt;
        }
        if (directorHere && directorX > DIRECTOR_STOP_X) {
            directorX = Math.max(DIRECTOR_STOP_X, directorX - 260 * dt);    // she walks in from the right
        }
    }

    @Override
    public void draw(GraphicsContext g) {
        if (inClass) {
            Art.background(g, Location.CLASSROOM);
        } else {
            drawCorridor(g);
        }
        Art.hero(g, "donya", false, 150, Art.FLOOR_Y, 0, true);
        drawUmi(g);
        if (directorHere) {
            drawDirector(g, directorX, Art.FLOOR_Y + 30);
        }
        if (recording) {
            drawRecording(g);
        }
    }

    /** The dorm corridor: two-tone walls, doors of the rooms, lamps and a long floor. */
    private void drawCorridor(GraphicsContext g) {
        double floor = Art.FLOOR_Y;
        g.setFill(Color.rgb(236, 226, 196));
        g.fillRect(0, 0, WIDTH, floor);
        g.setFill(Color.rgb(140, 176, 150));
        g.fillRect(0, floor - 120, WIDTH, 120);                               // lower painted part of the wall
        g.setFill(Color.rgb(110, 146, 120));
        g.fillRect(0, floor - 124, WIDTH, 6);
        for (int i = 0; i < 4; i++) {
            double dx = 40 + i * 230;
            g.setFill(Color.rgb(150, 100, 66));                               // a room door
            g.fillRect(dx, floor - 230, 96, 230);
            g.setFill(Color.rgb(176, 122, 82));
            g.fillRect(dx + 8, floor - 222, 80, 100);
            g.fillRect(dx + 8, floor - 112, 80, 104);
            g.setFill(Art.YELLOW);
            g.fillRect(dx + 78, floor - 118, 8, 8);                           // handle
            g.setFill(Art.CREAM);
            g.fillRect(dx + 30, floor - 260, 36, 20);
            g.setFill(Art.INK);
            g.setFont(Font.font("Press Start 2P", 10));
            g.setTextAlign(TextAlignment.CENTER);
            g.fillText(String.valueOf(201 + i), dx + 48, floor - 245);
            g.setTextAlign(TextAlignment.LEFT);
            g.setFill(Color.rgb(255, 246, 200));                              // ceiling lamp
            g.fillRect(dx + 150, 6, 50, 10);
            g.setFill(Color.rgb(255, 246, 200, 0.18));
            g.fillPolygon(new double[]{dx + 150, dx + 200, dx + 240, dx + 110},
                    new double[]{16, 16, floor, floor}, 4);
        }
        g.setFill(Color.rgb(166, 120, 86));
        g.fillRect(0, floor, WIDTH, HEIGHT - floor);
        g.setFill(Color.rgb(146, 102, 72));
        for (double x = 0; x < WIDTH; x += 60) {
            g.fillRect(x, floor, 3, HEIGHT - floor);                          // floor planks
        }
    }

    /** The dorm director: hair in a bun, glasses, a dark red suit; she frowns and points. */
    private void drawDirector(GraphicsContext g, double centerX, double feetY) {
        double s = 5;
        double x = centerX + (directorX == DIRECTOR_STOP_X ? Math.sin(time * 30) * 1.5 : 0);
        Color skin = Color.rgb(236, 196, 164);
        Color hair = Color.rgb(86, 64, 58);
        g.setFill(hair);
        g.fillOval(x - 4 * s, feetY - 62 * s, 8 * s, 6 * s);                // bun
        g.fillRoundRect(x - 7 * s, feetY - 58 * s, 14 * s, 13 * s, 4 * s, 4 * s);   // hair round the face
        g.setFill(skin);
        g.fillRoundRect(x - 5 * s, feetY - 55 * s, 10 * s, 12 * s, 3 * s, 3 * s);   // face
        g.setFill(hair);
        g.fillRect(x - 5 * s, feetY - 56 * s, 10 * s, 2 * s);               // fringe
        g.setStroke(Color.rgb(40, 34, 40));
        g.setLineWidth(s * 0.6);
        g.strokeRect(x - 4.5 * s, feetY - 51 * s, 4 * s, 3 * s);             // glasses
        g.strokeRect(x + 0.5 * s, feetY - 51 * s, 4 * s, 3 * s);
        g.setFill(Color.rgb(40, 34, 40));
        g.fillRect(x - 3 * s, feetY - 50 * s, 1.2 * s, 1.2 * s);              // eyes
        g.fillRect(x + 2 * s, feetY - 50 * s, 1.2 * s, 1.2 * s);
        g.fillRect(x - 4.5 * s, feetY - 53 * s, 4 * s, 0.8 * s);              // frowning brows, lower inside
        g.fillRect(x + 0.5 * s, feetY - 53 * s, 4 * s, 0.8 * s);
        g.setFill(Color.rgb(150, 50, 60));
        g.fillRect(x - 1.5 * s, feetY - 46 * s, 3 * s, 0.8 * s);              // tight angry mouth
        g.setFill(skin);
        g.fillRect(x - 1.5 * s, feetY - 43 * s, 3 * s, 2 * s);               // neck
        g.setFill(Color.rgb(128, 30, 44));
        g.fillRoundRect(x - 8 * s, feetY - 41 * s, 16 * s, 20 * s, 3 * s, 3 * s);    // suit
        g.setFill(Color.rgb(245, 240, 230));
        g.fillPolygon(new double[]{x - 2 * s, x + 2 * s, x}, new double[]{feetY - 41 * s, feetY - 41 * s, feetY - 37 * s}, 3);
        g.setFill(Color.rgb(108, 22, 36));
        g.fillRect(x - 11 * s, feetY - 40 * s, 3 * s, 12 * s);               // arm on the hip
        g.fillRect(x + 8 * s, feetY - 48 * s, 3 * s, 11 * s);                // raised arm
        g.setFill(skin);
        g.fillRect(x - 11 * s, feetY - 28 * s, 3 * s, 2 * s);
        g.fillRect(x + 8 * s, feetY - 51 * s, 3 * s, 3 * s);                 // fist
        g.fillRect(x + 8.5 * s, feetY - 54 * s, 1.2 * s, 3 * s);             // pointing finger
        g.setFill(Color.rgb(40, 36, 44));
        g.fillRect(x - 8 * s, feetY - 21 * s, 16 * s, 13 * s);               // skirt
        g.setFill(Color.rgb(210, 180, 150));
        g.fillRect(x - 6 * s, feetY - 8 * s, 4 * s, 6 * s);                  // legs
        g.fillRect(x + 2 * s, feetY - 8 * s, 4 * s, 6 * s);
        g.setFill(Color.rgb(30, 26, 30));
        g.fillRect(x - 7 * s, feetY - 2 * s, 6 * s, 2 * s);                  // shoes
        g.fillRect(x + 1 * s, feetY - 2 * s, 6 * s, 2 * s);
        if ((int) (time * 3) % 2 == 0) {
            Art.text(g, "!!", x + 15 * s, feetY - 58 * s, 22, Art.PINK, TextAlignment.CENTER);
        }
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
        g.drawImage(Art.image("umi_walk.png"), 0, 0, Art.FRAME_W, Art.FRAME_H, x - w / 2, top, w, h);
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
        int seconds = (int) recTime;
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
