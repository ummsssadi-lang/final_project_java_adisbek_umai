package kg.ecla.album.db;

import kg.ecla.album.model.User;
import kg.ecla.album.security.PasswordUtil;

import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;

/**
 * All SQL for the user table. Every value goes in through a "?" placeholder
 * of a PreparedStatement, so typed text can never change the SQL itself
 * (no SQL injection).
 */
public class UserDao {

    /** True if at least one account exists; if not, the app shows "Create account". */
    public boolean hasAnyUser() throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM user");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Creates an account: stores the PBKDF2 hash (never the password) and a random key salt. */
    public User create(String username, char[] password) throws SQLException, GeneralSecurityException {
        String passwordHash = PasswordUtil.hash(password);
        String keySalt = Base64.getEncoder().encodeToString(PasswordUtil.randomBytes(16));
        String sql = "INSERT INTO user (username, password_hash, key_salt) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, keySalt);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getInt(1), username, passwordHash, keySalt);
            }
        }
    }

    /** Finds a user by name, or returns null if there is no such user. */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, key_salt FROM user WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password_hash"), rs.getString("key_salt"));
            }
        }
    }
}
