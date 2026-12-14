package cm.savoirplus.core.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Limitation simple en mémoire des tentatives de connexion échouées par adresse IP.
 */
@Service
public class LoginAttemptService {

    static final int MAX_ATTEMPTS = 5;
    static final Duration BLOCK_DURATION = Duration.ofMinutes(15);

    private final Clock utcClock;
    private final Map<String, AttemptState> attemptsByKey = new ConcurrentHashMap<>();

    public LoginAttemptService(Clock utcClock) {
        this.utcClock = utcClock;
    }

    public void recordFailure(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        Instant now = utcClock.instant();
        attemptsByKey.compute(key, (k, existing) -> {
            if (existing == null || isExpired(existing, now)) {
                return new AttemptState(1, now);
            }
            return new AttemptState(existing.count() + 1, existing.lastFailureAt());
        });
    }

    public void recordSuccess(String key) {
        if (key != null && !key.isBlank()) {
            attemptsByKey.remove(key);
        }
    }

    public boolean isBlocked(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        AttemptState state = attemptsByKey.get(key);
        if (state == null) {
            return false;
        }
        if (isExpired(state, utcClock.instant())) {
            attemptsByKey.remove(key);
            return false;
        }
        return state.count() >= MAX_ATTEMPTS;
    }

    private boolean isExpired(AttemptState state, Instant now) {
        return state.lastFailureAt().plus(BLOCK_DURATION).isBefore(now);
    }

    private record AttemptState(int count, Instant lastFailureAt) {
    }
}
