package es.dam.vulnfollowup.config;

import es.dam.vulnfollowup.model.AppUser;
import es.dam.vulnfollowup.model.Asset;
import es.dam.vulnfollowup.model.Role;
import es.dam.vulnfollowup.repository.AppUserRepository;
import es.dam.vulnfollowup.repository.AssetRepository;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import java.nio.file.Files;
import java.nio.file.Path;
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

    record AssetSeed(String name, String type, String owner, String environment, Boolean active) {
    }

    @Bean
    CommandLineRunner seed(AppUserRepository users, AssetRepository assets, PasswordEncoder encoder,
                           @Value("${vulnfollowup.seed.admin-password}") String adminPw,
                           @Value("${vulnfollowup.seed.analyst-password}") String analystPw,
                           @Value("${vulnfollowup.seed.viewer-password}") String viewerPw,
                           @Value("${vulnfollowup.data.assets-file}") String assetsFile,
                           ObjectMapper mapper) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("admin", encoder.encode(adminPw), Role.ADMIN));
                users.save(new AppUser("analyst", encoder.encode(analystPw), Role.ANALYST));
                users.save(new AppUser("viewer", encoder.encode(viewerPw), Role.VIEWER));
                log.info("Test users created");
            }
            if (assets.count() == 0) {
                Path file = Path.of(assetsFile);
                if (Files.exists(file)) {
                    for (AssetSeed a : mapper.readValue(file.toFile(), AssetSeed[].class)) {
                        Asset asset = new Asset(a.name(), a.type(), a.owner(), a.environment());
                        asset.setActive(a.active() == null || a.active());
                        assets.save(asset);
                    }
                    log.info("Test assets loaded from {}", file);
                } else {
                    log.warn("Assets file {} not found, no assets loaded", file);
                }
            }
        };
    }
}
