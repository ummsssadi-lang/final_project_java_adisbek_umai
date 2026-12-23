package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.HideGame;
import kg.ecla.album.model.Location;

import java.util.List;
import java.util.Random;

/**
 * Scene 2 "Спрячь Доню". After lights-out the girls whisper on the lower bunk.
 * Steps get louder; when Abla shows up on the radar the player presses Space
 * (or clicks) and Umi throws the blanket over Donya.
 */
public class HideScene extends SceneGame {

    private static final double RADAR_X = 760;
    private static final double RADAR_Y = 120;
    private static final double RADAR_R = 90;
    private static final double MESSAGE_SECONDS = 1.4;

    private enum State { INTRO, WAIT, ALERT, MESSAGE, DONE }

    private final HideGame rules = new HideGame();
    private final Random random = new Random();
    private State state = State.INTRO;
    private double waitLeft;          // seconds until Abla appears
    private double waitTotal;
    private double alertTime;         // seconds since Abla appeared
    private double stepClock;
    private double messageLeft;
    private String message = "";
    private Color messageColor = Art.YELLOW;
    private boolean hidden;           // the blanket is over Donya

    @Override
    public Briefing getBriefing() {
        return new Briefing("Пять раз спрятать Доню под одеяло, чтобы Абла не застала вас за разговором после отбоя.",
                List.of(
                        "Смотри на радар в углу экрана.",
                        "Как только на радаре появится Абла, сразу жми Space или кликни мышкой: Уми накроет Доню одеялом.",
                        "Не жми раньше времени, Абла услышит шорох. Опоздаешь, и она вас заметит. В обоих случаях будет выговор, и раунд начнётся заново.",
                        "С каждым раундом времени на реакцию меньше."),
                "до 20 очков за раунд: чем быстрее реакция, тем больше. За каждый выговор минус 5. Максимум 100.");
    }

    @Override
    public String getHint() {
        return "Space или клик: накрыть Доню одеялом, когда Абла на радаре · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "После отбоя мы с Доней шепчемся на моей нижней полке."),
                Line.of("Доня", "...и тогда я ему говорю: «Сам такой!»"),
                Line.of("Уми", "Тсс! Шаги в коридоре! За разговоры после отбоя дают выговор."),
                Line.of("Уми", "Смотри на радар. Как только там появится Абла, жми Space или кликай: я накрою тебя одеялом.")),
                this::startRound);
    }

    private void startRound() {
        hidden = false;
        waitTotal = 2 + random.nextDouble() * 4;      // Abla comes after 2..6 seconds
        waitLeft = waitTotal;
        stepClock = 0;
        state = State.WAIT;
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        switch (state) {
            case WAIT -> updateWait(dt);
            case ALERT -> {
                alertTime += dt;
                if (alertTime > HideGame.windowSeconds(rules.getRound())) {
                    reprimand("Опоздали! Абла видела, что вы болтаете.");
                }
            }
            case MESSAGE -> {
                messageLeft -= dt;
                if (messageLeft <= 0) {
                    nextAfterMessage();
                }
            }
            default -> { }
        }
    }

    /** Steps sound more and more often while Abla comes closer. */
    private void updateWait(double dt) {
        waitLeft -= dt;
        stepClock -= dt;
        double closeness = 1 - waitLeft / waitTotal;
        if (stepClock <= 0) {
            host.playSound("step");
            stepClock = 0.9 - 0.6 * closeness;
        }
        if (waitLeft <= 0) {
            state = State.ALERT;
            alertTime = 0;
            host.playSound("alarm");
        }
    }

    private void nextAfterMessage() {
        if (rules.isOver()) {
            state = State.DONE;
            host.finish(rules.getScore(), "Все 5 проверок пройдены! Выговоров: " + rules.getReprimands()
                    + ". Абла так ничего и не узнала.");
        } else {
            startRound();
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.SPACE || key == KeyCode.ENTER) {
            hide();
        }
    }

    @Override
    public void mousePressed(double x, double y, MouseButton button) {
        hide();
    }

    private void hide() {
        if (state == State.WAIT) {
            reprimand("Шорох! Абла услышала одеяло раньше времени.");
        } else if (state == State.ALERT) {
            hidden = true;
            int points = rules.hidden(alertTime);
            host.setScore(rules.getScore());
            host.playSound("ok");
            show(HideGame.rank(alertTime) + "! " + Math.round(alertTime * 1000) + " мс, +" + points, Art.GREEN);
        }
    }

    private void reprimand(String text) {
        rules.reprimand();
        host.setScore(rules.getScore());
        host.playSound("error");
        show("Выговор! " + text, Art.PINK);
    }

    private void show(String text, Color color) {
        message = text;
        messageColor = color;
        messageLeft = MESSAGE_SECONDS;
        state = State.MESSAGE;
    }

    @Override
    public void draw(GraphicsContext g) {
        Art.background(g, Location.DORM_BED);
        g.setFill(Color.rgb(10, 10, 50, 0.45));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        drawGirls(g);
        drawRadar(g);
        boolean ablaThere = state == State.ALERT || (state == State.MESSAGE && hidden);
        if (ablaThere) {
            Art.abla(g, 850, Art.FLOOR_Y, true);
        }
        Art.text(g, "Раунд " + Math.min(rules.getRound(), HideGame.ROUNDS) + " из " + HideGame.ROUNDS,
                24, 36, 13, Art.CREAM, TextAlignment.LEFT);
        if (state == State.MESSAGE) {
            Art.text(g, message, WIDTH / 2, 340, 13, messageColor, TextAlignment.CENTER);
        }
    }

    /** The heads of Umi and Donya on the pillow; under the blanket only a hump and "Zzz". */
    private void drawGirls(GraphicsContext g) {
        double pillowY = 236;
        drawHead(g, "donya", 360, pillowY);
        drawHead(g, "umi", 440, pillowY);
        if (hidden) {
            g.setFill(Color.rgb(196, 69, 130));
            g.fillRect(310, pillowY - 66, 190, 96);
            g.setFill(Color.rgb(230, 120, 170));
            for (int x = 314; x < 496; x += 16) {
                g.fillRect(x, pillowY - 62, 8, 8);
            }
            Art.text(g, "Zzz", 500, pillowY - 50, 14, Art.CREAM, TextAlignment.LEFT);
        }
    }

    /** Only the top part (the head) of the standing sprite. */
    private void drawHead(GraphicsContext g, String name, double centerX, double bottomY) {
        int headRows = 42;
        double w = Art.FRAME_W * Art.HERO_SCALE;
        double h = headRows * Art.HERO_SCALE;
        g.drawImage(Art.image(name + "_school.png"), 0, 0, Art.FRAME_W, headRows,
                centerX - w / 2, bottomY - h, w, h);
    }

    /** The corridor radar: a sweeping line, and Abla's red dot that comes closer. */
    private void drawRadar(GraphicsContext g) {
        g.setFill(Color.rgb(6, 40, 30, 0.92));
        g.fillOval(RADAR_X - RADAR_R, RADAR_Y - RADAR_R, RADAR_R * 2, RADAR_R * 2);
        g.setStroke(Art.GREEN);
        g.setLineWidth(3);
        g.strokeOval(RADAR_X - RADAR_R, RADAR_Y - RADAR_R, RADAR_R * 2, RADAR_R * 2);
        g.strokeOval(RADAR_X - RADAR_R / 2, RADAR_Y - RADAR_R / 2, RADAR_R, RADAR_R);
        double angle = time * 3;
        g.strokeLine(RADAR_X, RADAR_Y, RADAR_X + Math.cos(angle) * RADAR_R, RADAR_Y + Math.sin(angle) * RADAR_R);
        Art.text(g, "КОРИДОР", RADAR_X, RADAR_Y + RADAR_R + 22, 10, Art.GREEN, TextAlignment.CENTER);
        if (state == State.ALERT) {
            boolean blink = (int) (time * 8) % 2 == 0;
            g.setFill(blink ? Art.PINK : Color.WHITE);
            g.fillRect(RADAR_X + 20, RADAR_Y - 8, 16, 16);
            Art.text(g, "АБЛА!", RADAR_X, RADAR_Y - RADAR_R - 12, 14, Art.PINK, TextAlignment.CENTER);
        }
    }
}
