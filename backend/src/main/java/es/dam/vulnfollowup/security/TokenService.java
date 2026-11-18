package es.dam.vulnfollowup.security;

import es.dam.vulnfollowup.model.Role;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Opaque session tokens kept in memory (simple on purpose; tokens are lost on restart). */
@Service
public class TokenService {

    public record Session(String username, Role role, Instant expiresAt) {
    }

    private static final long TTL_SECONDS = 8 * 3600;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String issue(String username, Role role) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(username, role, Instant.now().plusSeconds(TTL_SECONDS)));
        return token;
    }

    public Optional<Session> resolve(String token) {
        Session s = sessions.get(token);
        if (s == null) return Optional.empty();
        if (s.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(s);
    }

    // TODO(PSP): logout endpoint and periodic cleanup of expired tokens
}
