package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.model.Location;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Scene 1 "Девочки, есть сметана?". First night in the dorm: Abla checks that
 * everybody sleeps, Donya bursts in and has to say something. Only the real
 * phrase works; then the whole room explodes with laughter. No score.
 */
public class SmetanaScene extends SceneGame {

    private static final String CANON = "Девочки, есть сметана?";
    private static final double DONYA_STOP = 330;
    private static final double ABLA_X = 690;
    private static final double LAUGH_SECONDS = 3.6;

    private enum State { INTRO, WALK_IN, TALK, LAUGH, END }

    private final Random random = new Random();
    private final List<double[]> laughs = new ArrayList<>();   // {x, y, age}
    private State state = State.INTRO;
    private double donyaX = -60;
    private double laughTime;

    @Override
    public Briefing getBriefing() {
        return new Briefing("Помочь Доне выкрутиться: Абла застала её ночью не в кровати.",
                List.of(
                        "Читай диалог: Space, Enter или клик по окну диалога.",
                        "Когда появятся варианты, выбери, что ответит Доня: кликни по фразе или нажми 1, 2 или 3.",
                        "Вспомни, что Доня сказала на самом деле. На другие фразы Абла не поверит, и можно выбрать ещё раз."),
                "Это сюжетная сцена без очков: просто вспомни, как всё было.");
    }

    @Override
    public String getHint() {
        return "Space или клик: дальше · 1-3: выбрать фразу · Esc: пауза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Начало 7 класса. Первая ночь в общаге: пять двухъярусных кроватей и десять девочек."),
                Line.of("Абла", "Так. Отбой был час назад. Проверяю, все ли спят..."),
                Line.of("Уми", "И тут дверь резко открывается.")),
                () -> state = State.WALK_IN);
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        if (state == State.WALK_IN) {
            donyaX = Math.min(DONYA_STOP, donyaX + 160 * dt);
            if (donyaX >= DONYA_STOP) {
                state = State.TALK;
                host.say(List.of(Line.of("Абла", "Доня?! Ты почему не в кровати?"),
                        Line.of("Уми", "Доня замерла. Надо срочно что-то сказать...")), this::askPhrase);
            }
        } else if (state == State.LAUGH) {
            updateLaugh(dt);
        }
    }

    private void askPhrase() {
        List<String> options = new ArrayList<>(List.of(CANON, "Я... лунатик.", "Абла, вы сегодня такая красивая!"));
        Collections.shuffle(options, random);
        host.choose("Доня", "Что сказать Абле?", options, i -> onPhrase(options.get(i)));
    }

    private void onPhrase(String phrase) {
        if (phrase.equals(CANON)) {
            state = State.LAUGH;
            laughTime = 0;
            host.playSound("laugh");
            return;
        }
        host.playSound("error");
        String answer = phrase.startsWith("Я")
                ? "Лунатики не ходят с открытыми глазами и пачкой печенья."
                : "Не подлизывайся. Попробуй ещё раз.";
        host.say(List.of(Line.of("Доня", phrase), Line.of("Абла", answer)), this::askPhrase);
    }

    private void updateLaugh(double dt) {
        laughTime += dt;
        if (random.nextDouble() < dt * 9) {
            laughs.add(new double[]{40 + random.nextDouble() * 820, 120 + random.nextDouble() * 220, 0});
        }
        for (double[] l : laughs) {
            l[1] -= 40 * dt;
            l[2] += dt;
        }
        laughs.removeIf(l -> l[2] > 1.4);
        if (laughTime >= LAUGH_SECONDS) {
            state = State.END;
            laughs.clear();
            host.say(List.of(Line.of("Абла", "...Сметана. В час ночи."),
                    Line.of("Уми", "После этого не спал уже никто. Это стало легендой общаги.")),
                    () -> host.finish(null, "Сцена пройдена! «Девочки, есть сметана?» теперь знает вся общага."));
        }
    }

    @Override
    public void draw(GraphicsContext g) {
        boolean shaking = state == State.LAUGH;
        double shake = shaking ? Math.sin(time * 60) * 4 : 0;
        g.save();
        g.translate(shake, 0);
        Art.background(g, Location.DORM_ROOM);
        g.restore();
        g.setFill(Color.rgb(10, 10, 50, shaking ? 0.25 : 0.5));    // night; the light goes on when they laugh
        g.fillRect(0, 0, WIDTH, HEIGHT);
        Art.abla(g, ABLA_X, Art.FLOOR_Y, true);
        if (state != State.INTRO) {
            boolean walking = state == State.WALK_IN;
            int frame = walking ? 1 + (int) (time * 8) % 4 : 0;
            Art.hero(g, "donya", true, donyaX, Art.FLOOR_Y, frame, true);
        }
        for (double[] l : laughs) {
            Art.text(g, "ХА-ХА-ХА", l[0], l[1], 16, Art.YELLOW, TextAlignment.CENTER);
        }
        if (state == State.TALK || state == State.END) {
            Art.text(g, "!", donyaX, Art.FLOOR_Y - 215, 22, Art.YELLOW, TextAlignment.CENTER);
        }
    }
}
