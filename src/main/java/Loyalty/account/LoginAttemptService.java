package Loyalty.account;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private record State(int failures, Instant lockedUntil) {}

    private final ConcurrentHashMap<String, State> attempts = new ConcurrentHashMap<>();

    public static String key(String username) {
        return username == null ? "" : username.trim().toLowerCase();
    }

    public void failed(String key) {
        attempts.compute(key, (k, s) -> {
            Instant now = Instant.now();
            if (s == null || (s.lockedUntil() != null && s.lockedUntil().isBefore(now))) {
                s = new State(0, null);
            }
            int f = s.failures() + 1;
            return new State(f, f >= MAX_FAILURES ? now.plus(LOCK_TIME) : null);
        });
    }

    public void succeeded(String key) {
        attempts.remove(key);
    }

    public boolean isLocked(String key) {
        State s = attempts.get(key);
        if (s == null || s.lockedUntil() == null) return false;
        if (s.lockedUntil().isBefore(Instant.now())) {
            attempts.remove(key);
            return false;
        }
        return true;
    }
}