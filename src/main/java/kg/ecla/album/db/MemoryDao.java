package kg.ecla.album.db;

import kg.ecla.album.model.Location;
import kg.ecla.album.model.Memory;
import kg.ecla.album.model.SceneCode;
import kg.ecla.album.security.Crypto;

import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * All SQL for the memory table. story and secret_note are encrypted HERE,
 * right before they go into the database, and decrypted right after they
 * come out, so the rest of the app only ever sees plain text.
 */
public class MemoryDao {

    /** The best mini game score is read with a sub-query, so the table can show it. */
    private static final String COLUMNS =
            "id, user_id, title, category, place, happened_on, funny_level, story, secret_note, scene_code, "
            + "(SELECT MAX(g.score) FROM game_score g WHERE g.memory_id = memory.id) AS best_score";

    private final Crypto crypto;

    public MemoryDao(Crypto crypto) {
        this.crypto = crypto;
    }

    /** All memories of one user, oldest first. */
    public List<Memory> findAll(int userId) throws SQLException, GeneralSecurityException {
        String sql = "SELECT " + COLUMNS + " FROM memory WHERE user_id = ? ORDER BY happened_on";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAll(ps);
        }
    }

    /**
     * Search by title or category. These columns are not encrypted, so SQL can search them;
     * the encrypted story cannot be searched with LIKE. lower_text() makes it ignore case,
     * also for Russian letters ("сметана" finds "Сметана").
     */
    public List<Memory> search(int userId, String text) throws SQLException, GeneralSecurityException {
        String sql = "SELECT " + COLUMNS + " FROM memory WHERE user_id = ? "
                + "AND (lower_text(title) LIKE ? OR lower_text(category) LIKE ?) ORDER BY happened_on";
        String pattern = "%" + text.toLowerCase(Locale.ROOT) + "%";       // the % signs are added to the VALUE, not to the SQL
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            return readAll(ps);
        }
    }

    /** The story memory of a scene, or null if the user deleted it. */
    public Memory findByScene(int userId, SceneCode code) throws SQLException, GeneralSecurityException {
        String sql = "SELECT " + COLUMNS + " FROM memory WHERE user_id = ? AND scene_code = ? "
                + "ORDER BY id LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, code.name());
            List<Memory> found = readAll(ps);
            return found.isEmpty() ? null : found.get(0);
        }
    }

    /**
     * The story memory of a scene. If the user deleted it, it is created again,
     * because the scores of the mini game must belong to a memory.
     */
    public Memory findOrCreateStory(int userId, SceneCode code) throws SQLException, GeneralSecurityException {
        Memory memory = findByScene(userId, code);
        if (memory == null) {
            memory = StarterMemories.forScene(userId, code);
            insert(memory);
        }
        return memory;
    }

    /** Report: the 5 funniest memories. */
    public List<Memory> findTop5(int userId) throws SQLException, GeneralSecurityException {
        String sql = "SELECT " + COLUMNS + " FROM memory WHERE user_id = ? "
                + "ORDER BY funny_level DESC, happened_on LIMIT 5";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAll(ps);
        }
    }

    /** Saves a new memory and puts the new id into it. */
    public void insert(Memory m) throws SQLException, GeneralSecurityException {
        String sql = "INSERT INTO memory (user_id, title, category, place, happened_on, funny_level, "
                + "story, secret_note, scene_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getUserId());
            fillCommon(ps, m, 2);
            ps.setString(9, m.hasScene() ? m.getSceneCode().name() : null);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
    }

    public void update(Memory m) throws SQLException, GeneralSecurityException {
        String sql = "UPDATE memory SET title = ?, category = ?, place = ?, happened_on = ?, "
                + "funny_level = ?, story = ?, secret_note = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillCommon(ps, m, 1);
            ps.setInt(8, m.getId());
            ps.setInt(9, m.getUserId());
            ps.executeUpdate();
        }
    }

    /** Deletes a memory; its game scores go too (ON DELETE CASCADE). */
    public void delete(int memoryId, int userId) throws SQLException {
        String sql = "DELETE FROM memory WHERE id = ? AND user_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memoryId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Sets the 7 columns shared by INSERT and UPDATE, starting at placeholder number "first". */
    private void fillCommon(PreparedStatement ps, Memory m, int first)
            throws SQLException, GeneralSecurityException {
        ps.setString(first, m.getTitle());
        ps.setString(first + 1, m.getCategory());
        ps.setString(first + 2, m.getPlace().name());
        ps.setString(first + 3, m.getHappenedOn());
        ps.setInt(first + 4, m.getFunnyLevel());
        ps.setString(first + 5, crypto.encrypt(m.getStory()));          // encrypted
        ps.setString(first + 6, crypto.encrypt(m.getSecretNote()));     // encrypted
    }

    private List<Memory> readAll(PreparedStatement ps) throws SQLException, GeneralSecurityException {
        List<Memory> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Memory m = new Memory(rs.getInt("id"), rs.getInt("user_id"), rs.getString("title"),
                        rs.getString("category"), Location.valueOf(rs.getString("place")),
                        rs.getString("happened_on"), rs.getInt("funny_level"),
                        crypto.decrypt(rs.getString("story")),                  // decrypted
                        crypto.decrypt(rs.getString("secret_note")));           // decrypted
                String scene = rs.getString("scene_code");
                m.setSceneCode(scene == null ? null : SceneCode.valueOf(scene));
                int best = rs.getInt("best_score");
                m.setBestScore(rs.wasNull() ? null : best);
                list.add(m);
            }
        }
        return list;
    }
}
