package kg.ecla.album.model;

/**
 * A person who can log in to the app.
 * The password itself is never stored, only its PBKDF2 hash ("salt:hash").
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;   // "salt:hash" in Base64, made by PasswordUtil
    private String keySalt;        // random salt (Base64) used to derive the AES key

    public User(int id, String username, String passwordHash, String keySalt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.keySalt = keySalt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getKeySalt() { return keySalt; }
}
