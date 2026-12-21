package kg.ecla.album.security;

import kg.ecla.album.model.User;

/**
 * Who is logged in right now, and the AES key (inside Crypto) for their data.
 * Both live only in memory. logout() forgets them, so after logout nothing
 * can be decrypted until the user types the password again.
 */
public final class Session {

    private static User user;
    private static Crypto crypto;

    private Session() {
    }

    /** The result of a successful password check: the user and their AES key. */
    public record Login(User user, Crypto crypto) {
    }

    public static void login(User loggedIn, Crypto key) {
        user = loggedIn;
        crypto = key;
    }

    public static void logout() {
        user = null;
        crypto = null;   // the only reference to the key is dropped
    }

    public static boolean isLoggedIn() {
        return user != null && crypto != null;
    }

    public static User getUser() {
        return user;
    }

    public static Crypto getCrypto() {
        return crypto;
    }
}
