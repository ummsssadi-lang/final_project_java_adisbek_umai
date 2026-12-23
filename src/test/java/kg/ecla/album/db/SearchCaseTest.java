package kg.ecla.album.db;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchCaseTest {

    @TempDir
    Path dir;

    @Test
    void russianSearchIgnoresCase() throws Exception {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("t.db"))) {
            Database.addFunctions(c);
            try (Statement st = c.createStatement()) {
                st.execute("CREATE TABLE memory (title TEXT)");
                st.execute("INSERT INTO memory VALUES ('Красота'), ('Девочки, есть СМЕТАНА?'), ('Exam')");
            }
            assertEquals(1, count(c, "красота"));
            assertEquals(1, count(c, "сметана"));
            assertEquals(1, count(c, "EXAM"));
        }
    }

    private static int count(Connection c, String text) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM memory WHERE lower_text(title) LIKE ?")) {
            ps.setString(1, "%" + text.toLowerCase(java.util.Locale.ROOT) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getInt(1);
            }
        }
    }
}
