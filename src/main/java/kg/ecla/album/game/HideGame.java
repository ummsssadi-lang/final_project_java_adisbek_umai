package kg.ecla.album.game;

/**
 * Rules of "Спрячь Доню": 5 rounds; Abla appears on the radar and Umi must
 * hide Donya under the blanket inside the reaction window. Pressing too early
 * ("шорох") or too late gives a reprimand and the round starts again.
 */
public class HideGame {

    public static final int ROUNDS = 5;
    public static final int REPRIMAND_PENALTY = 5;
    private static final double FIRST_WINDOW = 1.2;
    private static final double LAST_WINDOW = 0.7;

    private int round = 1;
    private int reprimands;
    private int points;

    /** Reaction window in seconds: 1.2 s in round 1, down to 0.7 s in round 5. */
    public static double windowSeconds(int round) {
        return FIRST_WINDOW - (FIRST_WINDOW - LAST_WINDOW) * (round - 1) / (ROUNDS - 1);
    }

    /** Points for one round: 20 * (1 - reaction / window), but at least 4. */
    public static int roundPoints(double reactionSeconds, double windowSeconds) {
        double points = 20 * (1 - reactionSeconds / windowSeconds);
        return Math.max(4, (int) Math.round(points));
    }

    /** Rank of a reaction: under 400 ms "Ниндзя", under 700 ms "Спим", otherwise "Чуть не спалились". */
    public static String rank(double reactionSeconds) {
        if (reactionSeconds < 0.4) {
            return "Ниндзя";
        }
        return reactionSeconds < 0.7 ? "Спим" : "Чуть не спалились";
    }

    /** Umi hid Donya in time; returns the points of this round. */
    public int hidden(double reactionSeconds) {
        int p = roundPoints(reactionSeconds, windowSeconds(round));
        points += p;
        round++;
        return p;
    }

    /** Too early or too late: a reprimand, the same round again. */
    public void reprimand() {
        reprimands++;
    }

    public boolean isOver() {
        return round > ROUNDS;
    }

    public int getRound() {
        return round;
    }

    public int getReprimands() {
        return reprimands;
    }

    /** Final score from 0 to 100: the points minus 5 for every reprimand. */
    public int getScore() {
        return Math.clamp(points - REPRIMAND_PENALTY * reprimands, 0, 100);
    }
}
