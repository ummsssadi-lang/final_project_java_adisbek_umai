package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrowsGameTest {

    /** Runs the game for some seconds in small steps. */
    private static void run(BrowsGame game, double seconds, boolean covering, boolean scratching) {
        for (int i = 0; i < seconds * 50; i++) {
            game.update(0.02, covering);
            if (scratching) {
                game.scratch();
            }
        }
    }

    @Test
    void coveringAndScratchingAvoidsEveryBust() {
        BrowsGame game = new BrowsGame(new Random(5));
        run(game, BrowsGame.DURATION, true, true);
        assertTrue(game.isOver());
        assertEquals(0, game.getBusts());
        assertEquals(100, game.getScore());
    }

    @Test
    void itchReachingHundredPercentIsABust() {
        BrowsGame game = new BrowsGame(new Random(5));
        run(game, 9.5, true, false);                 // 0.11 per second: full after about 9 s
        assertEquals(1, game.getBusts());
        assertEquals(80, game.getScore());
    }

    @Test
    void notCoveringEndsTheGameAfterFiveBusts() {
        BrowsGame game = new BrowsGame(new Random(5));
        run(game, BrowsGame.DURATION, false, true);
        assertTrue(game.isOver());
        assertEquals(BrowsGame.MAX_BUSTS, game.getBusts());
        assertEquals(0, game.getScore());
    }
}
