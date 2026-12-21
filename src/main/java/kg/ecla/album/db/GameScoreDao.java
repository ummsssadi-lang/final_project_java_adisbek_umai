package kg.ecla.album.db;

import kg.ecla.album.model.GameScore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/** All SQL for the game_score table: one row is saved after every finished mini game. */
public class GameScoreDao {

    /** Saves the score of a finished game with today's date and returns the saved row. */
    public GameScore insert(int memoryId, String gameName, int score) throws SQLException {
        String sql = "INSERT INTO game_score (memory_id, game_name, score, played_on) VALUES (?, ?, ?, ?)";
        String today = LocalDate.now().toString();          // YYYY-MM-DD
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, memoryId);
            ps.setString(2, gameName);
            ps.setInt(3, score);
            ps.setString(4, today);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new GameScore(id, memoryId, gameName, score, today);
            }
        }
    }
}
