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

// Inicio de sesion. Comprueba el usuario y la contrasena y si estan bien le da un token.
// Las contrasenas no se guardan tal cual, se guarda una huella (BCrypt) y comparamos con ella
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

    // Si el usuario no existe o la contrasena esta mal devuelve vacio y el controlador contesta 401
    public Optional<LoginResponse> login(String username, String password) {
        AppUser user = users.findByUsername(username).orElse(null);
        if (user == null || !encoder.matches(password, user.getPasswordHash())) {
            log.warn("Failed login for user '{}'", username); // nunca escribimos la contrasena en el log
            return Optional.empty();
        }
        String token = tokens.issue(user.getUsername(), user.getRole());
        log.info("User '{}' logged in with role {}", user.getUsername(), user.getRole());
        return Optional.of(new LoginResponse(token, user.getUsername(), user.getRole().name()));
    }
}
