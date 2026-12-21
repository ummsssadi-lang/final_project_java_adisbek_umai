package kg.ecla.album.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password hashing with PBKDF2.
 * We never store a password, only "salt:hash". A hash cannot be turned back
 * into the password; to check a login we hash the typed password with the
 * same salt and compare the two hashes.
 */
public final class PasswordUtil {

    /** Many rounds make every guess slow for an attacker (about 0.5 s each). */
    private static final int ITERATIONS = 600_000;
    private static final int KEY_BITS = 256;

    private PasswordUtil() {
    }

    /** Makes a new random salt and returns "salt:hash", both in Base64. */
    public static String hash(char[] password) throws GeneralSecurityException {
        byte[] salt = randomBytes(16);
        byte[] hash = pbkdf2(password, salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    /** True if the password gives the same hash as the stored "salt:hash". */
    public static boolean verify(char[] password, String stored) throws GeneralSecurityException {
        String[] parts = stored.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        // isEqual takes the same time for any input, so timing tells an attacker nothing
        return MessageDigest.isEqual(expected, pbkdf2(password, salt));
    }

    /** PBKDF2 with HMAC-SHA256: password + salt -> 32 bytes. Also used to make the AES key. */
    static byte[] pbkdf2(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();   // remove the copy of the password from memory
        }
    }

    public static byte[] randomBytes(int count) {
        byte[] bytes = new byte[count];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }
}
