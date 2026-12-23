package kg.ecla.album.scene;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import kg.ecla.album.game.BrowsGame;
import kg.ecla.album.model.Location;

import java.util.List;
import java.util.Random;

/**
 * Scene 6 "Брови-брёвна и 0 ресниц". After the salon the girls walk through
 * Asia Mall for 60 seconds. Hold Shift or the left mouse button: Donya covers
 * her huge brows when somebody looks. Press E or the right mouse button often:
 * Umi scratches her itchy eyes.
 */
public class BrowsScene extends SceneGame {

    private static final double STREET_Y = -110;          // the mall street, moved up to fit
    private static final double FEET = 340;
    private static final double DONYA_X = 330;
    private static final double UMI_X = 440;
    private static final double SCROLL_SPEED = 90;
    private static final Color[] COATS = {Color.rgb(70, 130, 200), Color.rgb(90, 170, 110), Color.rgb(200, 120, 60)};
    private static final Color SKIN = Color.rgb(242, 201, 168);

    private enum State { SALON, WALK, DONE }

    private final BrowsGame rules = new BrowsGame(new Random());
    private State state = State.SALON;
    private boolean covering;
    private double scratchTime;
    private double scroll;
    private double flash;              // red flash after a bust

    @Override
    public Briefing getBriefing() {
        return new Briefing("Пройти через Азия Молл за 60 секунд так, чтобы знакомые не заметили брови Дони и красные глаза Уми.",
                List.of(
                        "Когда над прохожим загорится «!», держи Shift или левую кнопку мыши: Доня прикроет брови рукой.",
                        "Полоска «Зуд» вверху растёт. Жми E или правую кнопку мыши: Уми почешет глаза.",
                        "Если тебя заметили или полоска заполнилась, это «палево». После пяти палев девочки сбегают домой."),
                "100 очков минус 20 за каждое палево.");
    }

    @Override
    public String getHint() {
        return "Держи Shift или левую кнопку: Доня прикрывает брови · жми E или правую кнопку: Уми чешет глаза";
    }

    @Override
    public void begin() {
        host.say(List.of(
                Line.of("Уми", "Салон в Азия Молле. Дорого, красиво, по телевизору идут «Сумерки»."),
                Line.of("Доня", "Хочу брови как у Беллы!"),
                Line.of("Уми", "...Через час. У Дони брови-брёвна. Мои ресницы вообще не видно, а глаза чешутся."),
                Line.of("Доня", "Только бы никого из знакомых не встретить..."),
                Line.of("Уми", "Пройдите через Азия Молл за 60 секунд. Когда над кем-то горит «!», держи Shift: "
                        + "Доня закрывает брови. А глаза Уми чеши клавишей E.")),
                () -> state = State.WALK);
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        scratchTime -= dt;
        flash = Math.max(0, flash - dt);
        if (state != State.WALK) {
            return;
        }
        scroll += SCROLL_SPEED * dt;
        if (rules.update(dt, covering) > 0) {
            flash = 0.6;
            host.playSound("error");
        }
        host.setScore(rules.getScore());
        if (rules.isOver()) {
            state = State.DONE;
            covering = false;
            String end = rules.getBusts() >= BrowsGame.MAX_BUSTS ? "Пять палев... Девочки сбежали домой."
                    : "Дошли! Палева: " + rules.getBusts() + ".";
            host.say(List.of(Line.of("Доня", "Больше никогда не пойду в этот салон."),
                    Line.of("Уми", "А у меня ещё 5 дней глаза чесались от аллергии.")),
                    () -> host.finish(rules.getScore(), end + " Посмотри итоги всей истории: кнопка «Итоги»."));
        }
    }

    @Override
    public void keyPressed(KeyCode key) {
        if (key == KeyCode.SHIFT) {
            covering = true;
        } else if (key == KeyCode.E) {
            scratch();
        }
    }

    @Override
    public void keyReleased(KeyCode key) {
        if (key == KeyCode.SHIFT) {
            covering = false;
        }
    }

    @Override
    public void mousePressed(double x, double y, MouseButton button) {
        if (button == MouseButton.PRIMARY) {
            covering = true;
        } else if (button == MouseButton.SECONDARY) {
            scratch();
        }
    }

    @Override
    public void mouseReleased(double x, double y, MouseButton button) {
        if (button == MouseButton.PRIMARY) {
            covering = false;
        }
    }

    private void scratch() {
        if (state == State.WALK) {
            rules.scratch();
            scratchTime = 0.15;
        }
    }

    @Override
    public void draw(GraphicsContext g) {
        if (state == State.SALON) {
            Art.background(g, Location.SALON);
            drawHeroes(g, Art.FLOOR_Y, 0, false);
            return;
        }
        drawMall(g);
        for (BrowsGame.Acquaintance a : rules.getPeople()) {
            drawPerson(g, a);
        }
        int frame = state == State.WALK ? 1 + (int) (time * 8) % 4 : 0;
        drawHeroes(g, FEET, frame, true);
        drawPanel(g);
        if (flash > 0) {
            g.setFill(Color.rgb(239, 71, 111, flash * 0.6));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            Art.text(g, "ПАЛЕВО!", WIDTH / 2, 200, 30, Art.CREAM, TextAlignment.CENTER);
        }
    }

    /** The mall street scrolls by, so the girls seem to walk. */
    private void drawMall(GraphicsContext g) {
        Image street = Art.image("street_mall.png");
        double w = street.getWidth() * Art.SCALE;
        double h = street.getHeight() * Art.SCALE;
        double x = -(scroll % w);
        g.drawImage(street, x, STREET_Y, w, h);
        g.drawImage(street, x + w, STREET_Y, w, h);
    }

    private void drawHeroes(GraphicsContext g, double feet, int frame, boolean outside) {
        Art.hero(g, "donya", false, DONYA_X, feet, frame, true);
        Art.hero(g, "umi", false, UMI_X, feet, frame, true);
        double top = feet - Art.FEET * Art.HERO_SCALE;
        drawBrows(g, DONYA_X - Art.FRAME_W, top, outside && covering);
        drawEyes(g, UMI_X - Art.FRAME_W, top);
    }

    /** Donya's huge brows, or her hand over them. Sprite pixel (x, y) is drawn 2 x 2. */
    private void drawBrows(GraphicsContext g, double left, double top, boolean cover) {
        int s = Art.HERO_SCALE;
        if (cover) {
            g.setFill(SKIN);
            g.fillRect(left + 14 * s, top + 17 * s, 28 * s, 7 * s);          // the palm over the forehead
            g.setFill(Color.rgb(214, 160, 130));
            for (int i = 0; i < 4; i++) {
                g.fillRect(left + (16 + i * 6) * s, top + 17 * s, s, 7 * s);  // fingers
            }
            return;
        }
        // the "logs": brown, so they show on the black bangs
        g.setFill(Color.rgb(120, 70, 35));
        g.fillRect(left + 13 * s, top + 20 * s, 14 * s, 5 * s);
        g.fillRect(left + 29 * s, top + 20 * s, 14 * s, 5 * s);
        g.setFill(Color.rgb(160, 100, 50));
        g.fillRect(left + 14 * s, top + 20 * s, 12 * s, s);
        g.fillRect(left + 30 * s, top + 20 * s, 12 * s, s);
    }

    /** Umi's eyes get red when they itch; while she scratches, her hand covers them. */
    private void drawEyes(GraphicsContext g, double left, double top) {
        int s = Art.HERO_SCALE;
        double itch = rules.getItch();
        if (itch > 0.25) {
            g.setFill(Color.rgb(235, 40, 60, Math.min(0.9, itch)));       // red, swollen eyelids
            g.fillRect(left + 16 * s, top + 18 * s, 8 * s, 2 * s);
            g.fillRect(left + 27 * s, top + 18 * s, 8 * s, 2 * s);
            g.fillRect(left + 16 * s, top + 24 * s, 8 * s, 2 * s);
            g.fillRect(left + 27 * s, top + 24 * s, 8 * s, 2 * s);
        }
        if (scratchTime > 0) {
            g.setFill(SKIN);
            g.fillRect(left + 15 * s, top + 19 * s, 20 * s, 5 * s);
        }
    }

    /** An acquaintance walking towards the girls; "!" first, then "?!" while looking. */
    private void drawPerson(GraphicsContext g, BrowsGame.Acquaintance a) {
        double x = WIDTH + 60 - a.getAge() * 150;
        double s = 4;
        double feet = FEET;
        g.setFill(Color.rgb(60, 40, 35));
        g.fillRect(x - 5 * s, feet - 50 * s, 10 * s, 9 * s);                   // hair
        g.setFill(SKIN);
        g.fillRect(x - 4 * s, feet - 46 * s, 8 * s, 7 * s);                    // face
        g.setFill(COATS[a.getLook()]);
        g.fillRect(x - 7 * s, feet - 39 * s, 14 * s, 22 * s);                  // coat
        g.setFill(Color.rgb(40, 40, 60));
        g.fillRect(x - 5 * s, feet - 17 * s, 4 * s, 17 * s);                   // legs
        g.fillRect(x + 1 * s, feet - 17 * s, 4 * s, 17 * s);
        if (a.isWarning()) {
            Art.text(g, "!", x, feet - 56 * s, 28, Art.YELLOW, TextAlignment.CENTER);
        } else if (a.isLooking()) {
            Art.text(g, a.isNoticed() ? "ХА!" : "?!", x, feet - 56 * s, 20, Art.PINK, TextAlignment.CENTER);
        }
    }

    private void drawPanel(GraphicsContext g) {
        Art.panel(g, 16, 12, 400, 70);
        Art.text(g, "Время: " + (int) Math.ceil(rules.getTimeLeft()) + " с", 30, 40, 12, Art.CREAM, TextAlignment.LEFT);
        Art.text(g, "Палево: " + rules.getBusts() + "/" + BrowsGame.MAX_BUSTS, 230, 40, 12, Art.PINK,
                TextAlignment.LEFT);
        Art.text(g, "Зуд", 30, 68, 11, Art.CREAM, TextAlignment.LEFT);
        Art.bar(g, 80, 54, 320, 20, rules.getItch(), Art.PINK);
    }
}
