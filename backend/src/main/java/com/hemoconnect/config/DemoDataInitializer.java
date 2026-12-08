package com.hemoconnect.config;

import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AccountStatus;
import com.hemoconnect.entity.enums.LanguageCode;
import com.hemoconnect.entity.enums.UserRole;
import com.hemoconnect.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Ensures synthetic demo accounts from sample-data.sql (or fresh dev DB) have
 * valid BCrypt hashes for the configured dev demo password without storing
 * live credentials in SQL files.
 */
@Component
@Profile("!test")
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            AppProperties appProperties,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!appProperties.getSeed().isEnabled()) {
            return;
        }

        String rawPassword = appProperties.getSeed().getDemoPassword();
        if (!StringUtils.hasText(rawPassword)) {
            log.warn("Demo seeding is enabled, but APP_DEMO_DEFAULT_PASSWORD is not set; skipping demo password initialization.");
            return;
        }
        List<User> users = userRepository.findAll();

        if (users.isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@hemoconnect.demo");
            admin.setPasswordHash(passwordEncoder.encode(rawPassword));
            admin.setFullName("Dr. Kavita Deshpande");
            admin.setPhone("+919800000001");
            admin.setRole(UserRole.ADMIN);
            admin.setPreferredLanguage(LanguageCode.en);
            admin.setAccountStatus(AccountStatus.ACTIVE);
            admin.setEmailVerified(true);
            userRepository.save(admin);
            log.info("Seeded default dev Admin account: admin@hemoconnect.demo");
            return;
        }

        int updated = 0;
        for (User user : users) {
            if (user.getPasswordHash() != null && user.getPasswordHash().startsWith("$2a$10$SYNTHETIC")) {
                user.setPasswordHash(passwordEncoder.encode(rawPassword));
                userRepository.save(user);
                updated++;
            }
        }
        if (updated > 0) {
            log.info("Initialized BCrypt password hashes for {} synthetic demo accounts", updated);
        }
    }
}
