package kg.ecla.album.game;

import kg.ecla.album.model.SceneCode;

import java.util.Map;

/**
 * "Friendship level": the average best score over all mini games, in percent.
 * A game that was never played counts as 0, so an empty database gives 0 %.
 */
public final class Friendship {

    private Friendship() {
    }

    public static int percent(Map<String, Integer> bestPerGame) {
        int sum = 0;
        for (SceneCode code : SceneCode.values()) {
            if (code.hasGame()) {
                sum += Math.min(100, bestPerGame.getOrDefault(code.getGameName(), 0));
            }
        }
        return Math.round(sum / (float) SceneCode.gameCount());
    }

    /** Ten hearts: full hearts for every 10 %. */
    public static String hearts(int percent) {
        int full = percent / 10;
        return "♥".repeat(full) + "♡".repeat(10 - full);
    }
}
