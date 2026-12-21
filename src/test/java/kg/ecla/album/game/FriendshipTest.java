package kg.ecla.album.game;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FriendshipTest {

    @Test
    void emptyDatabaseGivesZero() {
        assertEquals(0, Friendship.percent(Map.of()));
    }

    @Test
    void averagesBestScoresOfAllFiveGames() {
        Map<String, Integer> best = Map.of("Спрячь Доню", 100, "Экзамен БЧТ", 60);
        assertEquals(32, Friendship.percent(best));     // (100 + 60 + 0 + 0 + 0) / 5
    }

    @Test
    void heartsShowTensOfPercent() {
        assertEquals(3, Friendship.fullHearts(37));
        assertEquals(10, Friendship.fullHearts(100));
    }
}
