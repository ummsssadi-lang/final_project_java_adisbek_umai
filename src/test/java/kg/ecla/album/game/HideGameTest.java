package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HideGameTest {

    @Test
    void windowShrinksFromRoundOneToFive() {
        assertEquals(1.2, HideGame.windowSeconds(1), 1e-9);
        assertEquals(0.7, HideGame.windowSeconds(5), 1e-9);
    }

    @Test
    void roundPointsFollowTheFormula() {
        assertEquals(15, HideGame.roundPoints(0.3, 1.2));    // 20 * (1 - 0.25)
        assertEquals(4, HideGame.roundPoints(1.1, 1.2));     // never less than 4
    }

    @Test
    void reprimandsCostFivePointsAndScoreStaysInRange() {
        HideGame game = new HideGame();
        game.reprimand();
        for (int i = 0; i < HideGame.ROUNDS; i++) {
            game.hidden(0.0);                                  // perfect reaction: 20 points
        }
        assertTrue(game.isOver());
        assertEquals(95, game.getScore());
    }

    @Test
    void ranksByReactionTime() {
        assertEquals("Ниндзя", HideGame.rank(0.25));
        assertEquals("Спим", HideGame.rank(0.5));
        assertEquals("Чуть не спалились", HideGame.rank(0.9));
    }
}
