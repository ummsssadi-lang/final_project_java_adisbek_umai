package kg.ecla.album.db;

import kg.ecla.album.model.GameRecord;
import kg.ecla.album.model.Location;
import kg.ecla.album.model.PlaceCount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SQL for the report screen. Reads only open (not encrypted) columns, so it needs no key. */
public class ReportDao {

    /**
     * Records per mini game: a JOIN of game_score with memory. One row per game and
     * memory with the best score, the number of attempts and the last date played.
     */
    public List<GameRecord> findRecords(int userId) throws SQLException {
        String sql = """
                SELECT g.game_name, m.title, MAX(g.score) AS best, COUNT(*) AS attempts,
                       MAX(g.played_on) AS last_played
                FROM game_score g
                JOIN memory m ON m.id = g.memory_id
                WHERE m.user_id = ?
                GROUP BY g.game_name, m.id, m.title
                ORDER BY best DESC, g.game_name""";
        List<GameRecord> records = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new GameRecord(rs.getString("game_name"), rs.getString("title"),
                            rs.getInt("best"), rs.getInt("attempts"), rs.getString("last_played")));
                }
            }
        }
        return records;
    }

    /** How many memories happened in each location, most first. */
    public List<PlaceCount> countByPlace(int userId) throws SQLException {
        String sql = "SELECT place, COUNT(*) AS cnt FROM memory WHERE user_id = ? "
                + "GROUP BY place ORDER BY cnt DESC, place";
        List<PlaceCount> counts = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    counts.add(new PlaceCount(Location.valueOf(rs.getString("place")), rs.getInt("cnt")));
                }
            }
        }
        return counts;
    }

    /** The best score of every mini game the user has played: game name -> best score. */
    public Map<String, Integer> bestPerGame(int userId) throws SQLException {
        String sql = """
                SELECT g.game_name, MAX(g.score) AS best
                FROM game_score g
                JOIN memory m ON m.id = g.memory_id
                WHERE m.user_id = ?
                GROUP BY g.game_name""";
        Map<String, Integer> best = new LinkedHashMap<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    best.put(rs.getString("game_name"), rs.getInt("best"));
                }
            }
        }
        return best;
    }
}
