package kg.ecla.album.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/**
 * Backup and restore of the whole database with the SQLite driver commands
 * "backup to" and "restore from". These commands can not take a ? parameter,
 * so the path is checked first and then written in double quotes.
 * The encrypted columns stay encrypted inside the backup file.
 */
public class BackupService {

    private static final byte[] SQLITE_HEADER = "SQLite format 3\0".getBytes(StandardCharsets.US_ASCII);
    private static final String[] TABLES = {"user", "memory", "game_score"};

    /**
     * Checks a path before it goes into a backup or restore command.
     *
     * @return a message for the user, or null if the path is fine
     */
    public static String checkPath(Path path) {
        return checkPath(path.toString());
    }

    /** The same check for a path as text (Windows can not even make a Path with a " in it). */
    public static String checkPath(String text) {
        if (!text.toLowerCase().endsWith(".db")) {
            return "Файл должен иметь расширение .db";
        }
        if (text.contains("\"") || text.contains("'")) {
            return "В пути к файлу не должно быть кавычек";
        }
        return null;
    }

    /** Copies the whole database to the file. */
    public void backup(Path target) throws SQLException {
        requireValid(target);
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("backup to \"" + target.toAbsolutePath() + "\"");
        }
    }

    /**
     * Replaces the whole database with the backup file. The file must be a SQLite
     * database with our three tables, otherwise nothing is changed.
     */
    public void restore(Path source) throws SQLException, IOException {
        requireValid(source);
        String problem = checkBackupFile(source);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("restore from \"" + source.toAbsolutePath() + "\"");
        }
        Database.init();          // a backup from an older version gets the new column too
    }

    private static void requireValid(Path path) {
        String problem = checkPath(path);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
    }

    /** Is the file a SQLite database with the tables user, memory and game_score? Null = yes. */
    public static String checkBackupFile(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            return "Файл не найден";
        }
        byte[] header = new byte[SQLITE_HEADER.length];
        try (InputStream in = Files.newInputStream(file)) {
            if (in.readNBytes(header, 0, header.length) < header.length || !Arrays.equals(header, SQLITE_HEADER)) {
                return "Это не файл базы данных SQLite";
            }
        }
        String sql = "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath());
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String table : TABLES) {
                ps.setString(1, table);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) == 0) {
                        return "В файле нет таблицы " + table + ": это не бэкап альбома";
                    }
                }
            }
        } catch (SQLException e) {
            return "Файл повреждён и не открывается";
        }
        return null;
    }
}
