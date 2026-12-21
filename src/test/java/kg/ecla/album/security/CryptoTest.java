package kg.ecla.album.security;

import org.junit.jupiter.api.Test;

import java.security.GeneralSecurityException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CryptoTest {

    private static final byte[] SALT = PasswordUtil.randomBytes(16);

    @Test
    void decryptGivesBackTheText() throws Exception {
        Crypto crypto = new Crypto("password1".toCharArray(), SALT);
        String secret = crypto.encrypt("Девочки, есть сметана?");
        assertEquals("Девочки, есть сметана?", crypto.decrypt(secret));
    }

    @Test
    void encryptedTextIsUnreadableAndDifferentEachTime() throws Exception {
        Crypto crypto = new Crypto("password1".toCharArray(), SALT);
        String first = crypto.encrypt("сметана");
        String second = crypto.encrypt("сметана");
        assertFalse(first.contains("сметана"));
        assertNotEquals(first, second);   // new random IV every time
    }

    @Test
    void wrongPasswordCannotDecrypt() throws Exception {
        String secret = new Crypto("password1".toCharArray(), SALT).encrypt("сметана");
        Crypto wrong = new Crypto("password2".toCharArray(), SALT);
        assertThrows(GeneralSecurityException.class, () -> wrong.decrypt(secret));
    }
}
