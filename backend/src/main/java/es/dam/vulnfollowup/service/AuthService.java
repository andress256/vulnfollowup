package es.dam.vulnfollowup.service;

import es.dam.vulnfollowup.dto.LoginResponse;
import es.dam.vulnfollowup.model.AppUser;
import es.dam.vulnfollowup.repository.AppUserRepository;
import es.dam.vulnfollowup.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Checks a username and password against the BCrypt hash and issues a token. */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(AppUserRepository users, PasswordEncoder encoder, TokenService tokens) {
        this.users = users;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    /** Empty when the user does not exist or the password is wrong (the caller answers 401). */
    public Optional<LoginResponse> login(String username, String password) {
        AppUser user = users.findByUsername(username).orElse(null);
        if (user == null || !encoder.matches(password, user.getPasswordHash())) {
            log.warn("Failed login for user '{}'", username); // never log the password
            return Optional.empty();
        }
        String token = tokens.issue(user.getUsername(), user.getRole());
        log.info("User '{}' logged in with role {}", user.getUsername(), user.getRole());
        return Optional.of(new LoginResponse(token, user.getUsername(), user.getRole().name()));
    }
}
