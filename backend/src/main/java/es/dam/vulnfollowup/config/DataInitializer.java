package es.dam.vulnfollowup.config;

import es.dam.vulnfollowup.model.AppUser;
import es.dam.vulnfollowup.model.Asset;
import es.dam.vulnfollowup.model.Role;
import es.dam.vulnfollowup.repository.AppUserRepository;
import es.dam.vulnfollowup.repository.AssetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** CU1: leaves test users and assets available on first start. */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seed(AppUserRepository users, AssetRepository assets, PasswordEncoder encoder,
                           @Value("${vulnfollowup.seed.admin-password}") String adminPw,
                           @Value("${vulnfollowup.seed.analyst-password}") String analystPw,
                           @Value("${vulnfollowup.seed.viewer-password}") String viewerPw) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("admin", encoder.encode(adminPw), Role.ADMIN));
                users.save(new AppUser("analyst", encoder.encode(analystPw), Role.ANALYST));
                users.save(new AppUser("viewer", encoder.encode(viewerPw), Role.VIEWER));
                log.info("Test users created");
            }
            if (assets.count() == 0) {
                // TODO(AD): read these from data/assets.json (configured path) instead of hardcoding
                assets.save(new Asset("Payments API", "API", "analyst", "PRODUCTION"));
                assets.save(new Asset("Application Server", "SERVER", "analyst", "PRODUCTION"));
                assets.save(new Asset("Core Database", "DATABASE", "admin", "PRODUCTION"));
                log.info("Test assets created");
            }
        };
    }
}
