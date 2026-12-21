package kg.ecla.album.db;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BackupServiceTest {

    @TempDir
    Path dir;

    @Test
    void acceptsOnlyDbFilesWithoutQuotes() {
        assertNull(BackupService.checkPath(Path.of("album-backup.db")));
        assertEquals("Файл должен иметь расширение .db", BackupService.checkPath(Path.of("album.txt")));
        assertEquals("В пути к файлу не должно быть кавычек", BackupService.checkPath(Path.of("a\"b.db")));
        assertEquals("В пути к файлу не должно быть кавычек", BackupService.checkPath(Path.of("it's.db")));
    }

    @Test
    void rejectsTextFileNamedDb() throws Exception {
        Path fake = dir.resolve("fake.db");
        Files.writeString(fake, "just some text");
        assertEquals("Это не файл базы данных SQLite", BackupService.checkBackupFile(fake));
    }

    @Test
    void rejectsDatabaseWithoutOurTables() throws Exception {
        Path other = dir.resolve("other.db");
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + other);
             Statement st = c.createStatement()) {
            st.execute("CREATE TABLE notes (id INTEGER)");
        }
        assertEquals("В файле нет таблицы user: это не бэкап альбома", BackupService.checkBackupFile(other));
    }

    @Test
    void acceptsDatabaseWithAllThreeTables() throws Exception {
        Path good = dir.resolve("good.db");
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + good);
             Statement st = c.createStatement()) {
            st.execute("CREATE TABLE user (id INTEGER)");
            st.execute("CREATE TABLE memory (id INTEGER)");
            st.execute("CREATE TABLE game_score (id INTEGER)");
        }
        assertNull(BackupService.checkBackupFile(good));
    }
}
