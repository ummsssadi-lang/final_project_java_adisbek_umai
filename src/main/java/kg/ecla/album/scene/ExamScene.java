package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.DigitRecognizer;
import kg.ecla.album.game.ExamGame;
import kg.ecla.album.game.ExamQuestion;
import kg.ecla.album.model.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Scene 3 "Экзамен БЧТ". The girls sit at their desks, Donya right behind Umi.
 * Donya writes the number of her question on Umi's back with a finger (the
 * player draws freely with the mouse or a finger on a touch screen); Umi shows
 * the answer with her fingers (1-4 = А-Г). A crooked digit makes Umi answer a
 * different question.
 */
public class ExamScene extends SceneGame {

    // the close-up of Umi's back on the right; the player writes on the shirt
    private static final double CLOSE_X = 520;
    private static final double CLOSE_Y = 12;
    private static final double CLOSE_W = 366;
    private static final double CLOSE_H = 368;
    private static final double SHIRT_LEFT = CLOSE_X + 50;
    private static final double SHIRT_RIGHT = CLOSE_X + CLOSE_W - 50;
    private static final double WRITE_TOP = CLOSE_Y + 120;
    private static final double WRITE_BOTTOM = CLOSE_Y + CLOSE_H - 14;
    private static final String[] LETTERS = {"А", "Б", "В", "Г"};

    private final Random random = new Random();
    private final ExamGame rules = new ExamGame(random);
    private final List<List<double[]>> strokes = new ArrayList<>();
    private List<double[]> stroke;    // the line the finger is drawing now
    private boolean[][] drawn = new boolean[DigitRecognizer.HEIGHT][DigitRecognizer.WIDTH];
    private boolean drawing;          // the player may draw now

    @Override
    public Briefing getBriefing() {
        return new Briefing("Подсказать Доне ответы на экзамене БЧТ: 5 раундов.",
                List.of(
                        "Вверху написано, номер какого вопроса нужен Доне.",
                        "Напиши эту цифру (от 1 до 5) крупно на спине Уми, мышкой или пальцем. Если вышло криво, нажми «Стереть».",
                        "Нажми «Готово» или Enter. Уми скажет, какую цифру она поняла.",
                        "Потом выбери правильный ответ на этот вопрос: клик или клавиши 1–4."),
                "20 очков за раунд, если Уми поняла нужную цифру и выбран правильный ответ. Максимум 100.");
    }

    @Override
    public String getHint() {
        return "Мышь или палец: пиши цифру крупно на спине · Enter: готово · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Четвертной экзамен, БЧТ. Мы с Доней в одном классе, она сидит прямо за мной."),
                Line.of("Доня", "Уми... я не знаю ответы. Я начерчу номер вопроса у тебя на спине."),
                Line.of("Уми", "А я покажу ответ пальцами: 1, 2, 3, 4, то есть А, Б, В, Г."),
                Line.of("Уми", "Ты играешь за Доню: напиши номер вопроса крупно на моей спине, мышкой или пальцем, и нажми «Готово».")),
                this::startRound);
    }

    private void startRound() {
        strokes.clear();
        stroke = null;
        drawing = true;
        Button clear = new Button("Стереть");
        clear.getStyleClass().add("secondary");
        clear.setOnAction(e -> strokes.clear());
        Button done = new Button("Готово");
        done.setOnAction(e -> submit());
        host.setControls(clear, done);
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.ENTER && drawing) {
            submit();
        }
    }

    @Override
    public void mousePressed(double x, double y, MouseButton button) {
        if (drawing && onShirt(x, y)) {
            stroke = new ArrayList<>();
            stroke.add(new double[]{x, y});
            strokes.add(stroke);
        }
    }

    @Override
    public void mouseDragged(double x, double y, MouseButton button) {
        if (!drawing) {
            return;
        }
        if (!onShirt(x, y)) {
            stroke = null;                        // the finger left the back
            return;
        }
        if (stroke == null) {
            stroke = new ArrayList<>();
            strokes.add(stroke);
        }
        stroke.add(new double[]{x, y});
    }

    @Override
    public void mouseReleased(double x, double y, MouseButton button) {
        stroke = null;
    }

    private static boolean onShirt(double x, double y) {
        return x >= SHIRT_LEFT && x <= SHIRT_RIGHT && y >= WRITE_TOP && y <= WRITE_BOTTOM;
    }

    /** Umi feels the digit on her back and answers the question she understood. */
    private void submit() {
        drawing = false;
        stroke = null;
        host.setControls();
        drawn = DigitRecognizer.rasterize(strokes);
        int understood = DigitRecognizer.recognize(drawn);
        int needed = rules.currentNumber();
        int accuracy = (int) Math.round(DigitRecognizer.similarity(drawn, needed) * 100);
        if (understood == 0) {
            host.say(List.of(Line.of("Уми", "...Я ничего не почувствовала. Пропускаем.")),
                    () -> endRound(0, false));
            return;
        }
        String feel = "Похоже на " + understood + "! (точность начертания: " + accuracy + "%)";
        host.say(List.of(Line.of("Уми", feel)), () -> askUmi(understood));
    }

    private void askUmi(int understood) {
        ExamQuestion q = rules.question(understood);
        List<String> options = q.shuffledOptions(random);
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            labels.add(LETTERS[i] + ") " + options.get(i));
        }
        host.choose("Уми (за неё играешь ты)", "Вопрос " + understood + ", " + q.subject().toLowerCase()
                + ": " + q.text(), labels, i -> endRound(understood, options.get(i).equals(q.correct())));
    }

    private void endRound(int understood, boolean answerRight) {
        int needed = rules.currentNumber();
        boolean helped = rules.finishRound(drawn, understood, answerRight);
        host.setScore(rules.getScore());
        host.playSound(helped ? "ok" : "error");
        String text;
        if (helped) {
            text = "Доня списала правильный ответ на вопрос " + needed + "!";
        } else if (understood != needed) {
            text = "Уми подсказала ответ на вопрос " + understood + ", а Доне нужен был " + needed + "!";
        } else {
            text = "Номер поняли, но Уми сама ошиблась в ответе.";
        }
        host.say(List.of(Line.of("Доня", text)), this::nextOrEnd);
    }

    private void nextOrEnd() {
        if (!rules.isOver()) {
            startRound();
            return;
        }
        host.finish(rules.getScore(), "Итог экзамена. Точность начертания: " + rules.getAccuracyPercent()
                + "%. Уми поняла номер: " + rules.getUnderstood() + " из 5. Верных ответов: "
                + rules.getCorrect() + " из 5.");
    }

    @Override
    public void draw(GraphicsContext g) {
        Art.background(g, Location.CLASSROOM);
        // Donya in the second row, right behind Umi; both sit at their desks
        Art.hero(g, "donya", true, 150, Art.FLOOR_Y - 26, 0, true);
        desk(g, 150, Art.FLOOR_Y - 26 - 72, 0.9);
        Art.hero(g, "umi", true, 340, Art.FLOOR_Y + 30, 0, true);
        desk(g, 340, Art.FLOOR_Y + 30 - 72, 1.0);
        drawBack(g);
        int round = Math.min(rules.getRound(), ExamGame.ROUNDS);
        Art.panel(g, 16, 16, 490, 56);
        Art.text(g, "Раунд " + round + "/5 · Доне нужен вопрос №" + rules.currentNumberOrLast(),
                32, 50, 12, Art.YELLOW, TextAlignment.LEFT);
    }

    /** A school desk seen from the front; it hides the legs of the girl behind it. */
    private static void desk(GraphicsContext g, double centerX, double topY, double size) {
        double w = 150 * size;
        double left = centerX - w / 2;
        g.setFill(Color.rgb(120, 86, 60));
        g.fillRect(left + 8, topY + 12, 10, SceneGame.HEIGHT - topY);              // legs
        g.fillRect(left + w - 18, topY + 12, 10, SceneGame.HEIGHT - topY);
        g.setFill(Color.rgb(176, 132, 92));
        g.fillRect(left + 4, topY + 12, w - 8, 70 * size);                        // front panel
        g.setFill(Color.rgb(150, 110, 76));
        g.fillRect(left + 4, topY + 12 + 70 * size - 6, w - 8, 6);
        g.setFill(Color.rgb(228, 196, 150));
        g.fillRect(left, topY, w, 14);                                            // desk top
        g.setFill(Color.rgb(250, 250, 245));
        g.fillRect(centerX - 30 * size, topY - 4, 50 * size, 6);                  // exam paper
    }

    /** A big picture of Umi's back: hair over her shoulders, a clean white shirt. */
    private void drawBack(GraphicsContext g) {
        g.save();
        g.beginPath();
        g.rect(CLOSE_X, CLOSE_Y, CLOSE_W, CLOSE_H);
        g.clip();
        g.setFill(Color.rgb(64, 96, 150));
        g.fillRect(CLOSE_X, CLOSE_Y, CLOSE_W, CLOSE_H);
        double cx = CLOSE_X + CLOSE_W / 2;
        // shirt: shoulders and back, plain white
        g.setFill(Color.rgb(246, 246, 240));
        g.fillRoundRect(SHIRT_LEFT - 30, CLOSE_Y + 96, SHIRT_RIGHT - SHIRT_LEFT + 60, CLOSE_H, 80, 80);
        // neck and the back of the head
        g.setFill(Color.rgb(238, 196, 170));
        g.fillRect(cx - 20, CLOSE_Y + 70, 40, 34);
        Color hair = Color.rgb(30, 26, 34);
        g.setFill(hair);
        g.fillOval(cx - 58, CLOSE_Y + 4, 116, 96);
        // long hair: two locks thrown over the shoulders to the front
        g.fillPolygon(new double[]{cx - 58, cx - 24, cx - 50, cx - 96},
                new double[]{CLOSE_Y + 52, CLOSE_Y + 80, CLOSE_Y + 124, CLOSE_Y + 112}, 4);
        g.fillPolygon(new double[]{cx + 58, cx + 24, cx + 50, cx + 96},
                new double[]{CLOSE_Y + 52, CLOSE_Y + 80, CLOSE_Y + 124, CLOSE_Y + 112}, 4);
        g.setFill(Color.rgb(64, 56, 72));
        g.fillOval(cx - 34, CLOSE_Y + 18, 26, 12);                                // shine
        // what Donya wrote
        g.setStroke(Color.rgb(46, 58, 150));
        g.setLineWidth(10);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        for (List<double[]> line : strokes) {
            if (line.size() == 1) {
                double[] p = line.get(0);
                g.setFill(Color.rgb(46, 58, 150));
                g.fillOval(p[0] - 5, p[1] - 5, 10, 10);
                continue;
            }
            g.beginPath();
            g.moveTo(line.get(0)[0], line.get(0)[1]);
            for (int i = 1; i < line.size(); i++) {
                g.lineTo(line.get(i)[0], line.get(i)[1]);
            }
            g.stroke();
        }
        g.setLineCap(StrokeLineCap.SQUARE);
        g.setLineJoin(StrokeLineJoin.MITER);
        if (drawing && strokes.isEmpty()) {
            Art.text(g, "Пиши здесь", cx, CLOSE_Y + 250, 12, Color.rgb(170, 170, 180), TextAlignment.CENTER);
        }
        g.restore();
        g.setStroke(Art.CREAM);
        g.setLineWidth(4);
        g.strokeRect(CLOSE_X, CLOSE_Y, CLOSE_W, CLOSE_H);
        Art.text(g, "Спина Уми", CLOSE_X + 14, CLOSE_Y + 28, 11, Art.CREAM, TextAlignment.LEFT);
    }
}
