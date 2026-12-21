package kg.ecla.album.security;

/**
 * Lockout rule: after 5 wrong passwords in a row, login is blocked for 30 seconds.
 * A successful login resets the counter.
 */
public class LoginGuard {

    public static final int MAX_FAILURES = 5;
    public static final long LOCK_MILLIS = 30_000;

    private int failures;
    private long lockedUntil;            // time (ms) when the lock ends, 0 = not locked

    public boolean isLocked() {
        return System.currentTimeMillis() < lockedUntil;
    }

    /** Whole seconds left until login is allowed again (rounded up). */
    public long secondsLeft() {
        long millis = lockedUntil - System.currentTimeMillis();
        return millis <= 0 ? 0 : (millis + 999) / 1000;
    }

    /** Call after a wrong password. Returns true if this failure started the lock. */
    public boolean recordFailure() {
        failures++;
        if (failures >= MAX_FAILURES) {
            failures = 0;
            lockedUntil = System.currentTimeMillis() + LOCK_MILLIS;
            return true;
        }
        return false;
    }

    public void reset() {
        failures = 0;
        lockedUntil = 0;
    }
}
