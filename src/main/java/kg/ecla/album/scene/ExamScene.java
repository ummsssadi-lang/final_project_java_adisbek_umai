package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.DigitRecognizer;
import kg.ecla.album.game.ExamGame;
import kg.ecla.album.game.ExamQuestion;
import kg.ecla.album.model.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Scene 3 "Экзамен БЧТ". Donya sits behind Umi and draws the number of her
 * question on Umi's back (a 5 x 7 grid); Umi shows the answer with her fingers
 * (1-4 = А-Г). A crooked digit makes Umi answer a different question.
 */
public class ExamScene extends SceneGame {

    private static final double CELL = 40;
    private static final double BACK_X = 560;
    private static final double BACK_Y = 60;
    private static final String[] LETTERS = {"А", "Б", "В", "Г"};

    private final Random random = new Random();
    private final ExamGame rules = new ExamGame(random);
    private boolean[][] drawn = new boolean[DigitRecognizer.HEIGHT][DigitRecognizer.WIDTH];
    private boolean drawing;          // the player may draw now
    private boolean erasing;          // right mouse button erases

    @Override
    public String getHint() {
        return "Мышь: рисовать цифру на спине (правая кнопка: стереть) · Enter: готово · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Четвертной экзамен, БЧТ. Мы с Доней в одном классе, она сидит прямо за мной."),
                Line.of("Доня", "Уми... я не знаю ответы. Я начерчу номер вопроса у тебя на спине."),
                Line.of("Уми", "А я покажу ответ пальцами: 1, 2, 3, 4, то есть А, Б, В, Г."),
                Line.of("Уми", "Ты играешь за Доню: начерти мышкой номер вопроса на клетках спины и нажми «Готово».")),
                this::startRound);
    }

    private void startRound() {
        drawn = new boolean[DigitRecognizer.HEIGHT][DigitRecognizer.WIDTH];
        drawing = true;
        Button clear = new Button("Стереть");
        clear.getStyleClass().add("secondary");
        clear.setOnAction(e -> drawn = new boolean[DigitRecognizer.HEIGHT][DigitRecognizer.WIDTH]);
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
        erasing = button == MouseButton.SECONDARY;
        paint(x, y);
    }

    @Override
    public void mouseDragged(double x, double y, MouseButton button) {
        paint(x, y);
    }

    /** Fills (or erases) the cell under the mouse. */
    private void paint(double x, double y) {
        if (!drawing) {
            return;
        }
        int col = (int) Math.floor((x - BACK_X) / CELL);
        int row = (int) Math.floor((y - BACK_Y) / CELL);
        if (col >= 0 && col < DigitRecognizer.WIDTH && row >= 0 && row < DigitRecognizer.HEIGHT) {
            drawn[row][col] = !erasing;
        }
    }

    /** Umi feels the digit on her back and answers the question she understood. */
    private void submit() {
        drawing = false;
        host.setControls();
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
        Art.hero(g, "donya", true, 180, Art.FLOOR_Y, 0, true);
        Art.hero(g, "umi", true, 320, Art.FLOOR_Y, 0, true);
        drawBack(g);
        int round = Math.min(rules.getRound(), ExamGame.ROUNDS);
        Art.panel(g, 20, 16, 470, 56);
        Art.text(g, "Раунд " + round + "/5 · Доне нужен вопрос №" + rules.currentNumberOrLast(),
                36, 50, 12, Art.YELLOW, TextAlignment.LEFT);
    }

    /** Umi's back: the white polo with a 5 x 7 grid on it. */
    private void drawBack(GraphicsContext g) {
        double w = CELL * DigitRecognizer.WIDTH;
        double h = CELL * DigitRecognizer.HEIGHT;
        g.setFill(Color.rgb(250, 250, 245));
        g.fillRect(BACK_X - 30, BACK_Y - 30, w + 60, h + 40);
        g.setFill(Color.rgb(200, 40, 50));
        g.fillRect(BACK_X - 30, BACK_Y - 30, w + 60, 10);              // red trim of the collar
        g.setStroke(Color.rgb(210, 210, 220));
        g.setLineWidth(1);
        for (int r = 0; r < DigitRecognizer.HEIGHT; r++) {
            for (int c = 0; c < DigitRecognizer.WIDTH; c++) {
                double x = BACK_X + c * CELL;
                double y = BACK_Y + r * CELL;
                if (drawn[r][c]) {
                    g.setFill(Color.rgb(40, 50, 140));
                    g.fillRect(x + 2, y + 2, CELL - 4, CELL - 4);
                }
                g.strokeRect(x, y, CELL, CELL);
            }
        }
        Art.text(g, "Спина Уми", BACK_X + w / 2, BACK_Y + h + 30, 11, Art.CREAM, TextAlignment.CENTER);
    }
}
