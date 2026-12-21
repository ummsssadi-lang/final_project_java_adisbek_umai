package kg.ecla.album.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void rightPasswordIsAccepted() throws Exception {
        String stored = PasswordUtil.hash("smetana123".toCharArray());
        assertTrue(PasswordUtil.verify("smetana123".toCharArray(), stored));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        String stored = PasswordUtil.hash("smetana123".toCharArray());
        assertFalse(PasswordUtil.verify("smetana124".toCharArray(), stored));
    }

    @Test
    void samePasswordGivesDifferentHashesBecauseOfSalt() throws Exception {
        String first = PasswordUtil.hash("smetana123".toCharArray());
        String second = PasswordUtil.hash("smetana123".toCharArray());
        assertNotEquals(first, second);
    }

    @Test
    void storedValueDoesNotContainThePassword() throws Exception {
        String stored = PasswordUtil.hash("smetana123".toCharArray());
        assertFalse(stored.contains("smetana123"));
    }
}
