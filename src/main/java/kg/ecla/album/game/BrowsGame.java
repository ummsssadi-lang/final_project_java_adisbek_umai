package kg.ecla.album.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Rules of "Брови-брёвна": a 60 second walk through Asia Mall. Acquaintances
 * come by; one second after they appear they look at the girls, and Donya must
 * cover her huge brows. Umi's eyes itch more and more; scratching lowers the itch.
 * Every time somebody sees the brows, or the itch reaches 100 %, it is "палево".
 */
public class BrowsGame {

    public static final double DURATION = 60;
    public static final int MAX_BUSTS = 5;
    public static final double WARNING = 1.0;          // "!" before an acquaintance looks
    public static final double LOOKING = 2.0;          // how long they look
    private static final double ITCH_PER_SECOND = 0.11;
    private static final double SCRATCH = 0.09;
    private static final double ITCH_AFTER_BUST = 0.3;

    /** Someone the girls know. age = seconds since they appeared. */
    public static class Acquaintance {
        private final int look;                         // which of the passer-by pictures
        private double age;
        private boolean noticed;                        // has already caused a bust

        Acquaintance(int look) {
            this.look = look;
        }

        public int getLook() { return look; }
        public double getAge() { return age; }
        public boolean isWarning() { return age < WARNING; }
        public boolean isLooking() { return age >= WARNING && age < WARNING + LOOKING; }
        public boolean isNoticed() { return noticed; }
    }

    private final Random random;
    private final List<Acquaintance> people = new ArrayList<>();
    private double time;
    private double nextPerson;
    private double itch;
    private int busts;

    public BrowsGame(Random random) {
        this.random = random;
        this.nextPerson = 2;
    }

    /**
     * Moves the game on by dt seconds.
     *
     * @param covering Donya holds her hand over the brows right now
     * @return how many new busts happened in this step
     */
    public int update(double dt, boolean covering) {
        int before = busts;
        time += dt;
        itch += ITCH_PER_SECOND * dt;
        if (itch >= 1) {
            busts++;
            itch = ITCH_AFTER_BUST;
        }
        nextPerson -= dt;
        if (nextPerson <= 0 && !isOver()) {
            people.add(new Acquaintance(random.nextInt(3)));
            nextPerson = 3 + random.nextDouble() * 3;
        }
        for (Acquaintance a : people) {
            a.age += dt;
            if (a.isLooking() && !covering && !a.noticed) {
                a.noticed = true;
                busts++;
            }
        }
        people.removeIf(a -> a.age > WARNING + LOOKING + 1.5);
        return busts - before;
    }

    /** Umi scratches her eyes once. */
    public void scratch() {
        itch = Math.max(0, itch - SCRATCH);
    }

    public boolean isOver() {
        return time >= DURATION || busts >= MAX_BUSTS;
    }

    public List<Acquaintance> getPeople() { return people; }
    public double getItch() { return itch; }
    public int getBusts() { return busts; }
    public double getTimeLeft() { return Math.max(0, DURATION - time); }

    /** Score = 100 - 20 for every bust, not below 0. */
    public int getScore() {
        return Math.max(0, 100 - 20 * busts);
    }
}
