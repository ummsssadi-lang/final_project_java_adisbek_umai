package kg.ecla.album.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginGuardTest {

    @Test
    void fourFailuresDoNotLock() {
        LoginGuard guard = new LoginGuard();
        for (int i = 0; i < 4; i++) {
            guard.recordFailure();
        }
        assertFalse(guard.isLocked());
    }

    @Test
    void fifthFailureLocksForAboutThirtySeconds() {
        LoginGuard guard = new LoginGuard();
        for (int i = 0; i < 5; i++) {
            guard.recordFailure();
        }
        assertTrue(guard.isLocked());
        assertTrue(guard.secondsLeft() > 28 && guard.secondsLeft() <= 30);
    }

    @Test
    void successfulLoginResetsTheCounter() {
        LoginGuard guard = new LoginGuard();
        for (int i = 0; i < 4; i++) {
            guard.recordFailure();
        }
        guard.reset();
        guard.recordFailure();
        assertFalse(guard.isLocked());
    }
}
