package kg.ecla.album.db;

import kg.ecla.album.model.Memory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

import org.sqlite.Function;

/**
 * Gives out connections to the SQLite database and creates the tables.
 * The database file lives in the user's home folder, because the folder
 * where the installer puts the program is read-only:
 *   C:\Users\<name>\.funnyalbum\album.db
 */
public class Database {

    private static final Path DATA_DIR = Path.of(System.getProperty("user.home"), ".funnyalbum");
    private static final Path DB_FILE = DATA_DIR.resolve("album.db");

    private Database() {
        // only static methods, no objects needed
    }

    public static Path getDbFile() {
        return DB_FILE;
    }

    /**
     * Opens a new connection. The caller must close it (try-with-resources).
     * Foreign keys are OFF by default in SQLite, so we turn them on every time.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        addFunctions(conn);
        return conn;
    }

    /**
     * SQLite's LIKE and lower() ignore case only for Latin letters, so "красота" would not find
     * "Красота". This adds lower_text(x), which lower-cases any language in Java.
     */
    static void addFunctions(Connection conn) throws SQLException {
        Function.create(conn, "lower_text", new Function() {
            @Override
            protected void xFunc() throws SQLException {
                String value = value_text(0);
                result(value == null ? null : value.toLowerCase(Locale.ROOT));
            }
        });
    }

    /** Creates the data folder and the tables if they do not exist yet (first run). */
    public static void init() throws IOException, SQLException {
        Files.createDirectories(DATA_DIR);
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS user (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        username      TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,   -- PBKDF2 "salt:hash"
                        key_salt      TEXT NOT NULL    -- salt for the AES key
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS memory (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id     INTEGER NOT NULL REFERENCES user(id) ON DELETE CASCADE,
                        title       TEXT NOT NULL,
                        category    TEXT NOT NULL,
                        place       TEXT NOT NULL,     -- Location name, e.g. DORM_ROOM
                        happened_on TEXT NOT NULL,     -- YYYY-MM-DD
                        funny_level INTEGER NOT NULL CHECK (funny_level BETWEEN 1 AND 10),
                        story       TEXT NOT NULL,     -- AES-GCM encrypted, Base64
                        secret_note TEXT NOT NULL,     -- AES-GCM encrypted, Base64 (may hold "")
                        scene_code  TEXT               -- story scene (SMETANA..BROWS), NULL for own memories
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS game_score (
                        id        INTEGER PRIMARY KEY AUTOINCREMENT,
                        memory_id INTEGER NOT NULL REFERENCES memory(id) ON DELETE CASCADE,
                        game_name TEXT NOT NULL,
                        score     INTEGER NOT NULL CHECK (score >= 0),
                        played_on TEXT NOT NULL        -- YYYY-MM-DD
                    )""");
            addSceneCodeColumn(conn);
        }
    }

    /**
     * Databases made by the first versions of the app have no scene_code column.
     * We add it once and mark the six story memories by their titles.
     */
    private static void addSceneCodeColumn(Connection conn) throws SQLException {
        boolean exists = false;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(memory)")) {
            while (rs.next()) {
                exists |= rs.getString("name").equals("scene_code");
            }
        }
        if (exists) {
            return;
        }
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE memory ADD COLUMN scene_code TEXT");
        }
        String sql = "UPDATE memory SET scene_code = ? WHERE title = ? AND scene_code IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Memory m : StarterMemories.forUser(0)) {
                ps.setString(1, m.getSceneCode().name());
                ps.setString(2, m.getTitle());
                ps.executeUpdate();
            }
        }
    }
}
