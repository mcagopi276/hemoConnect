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
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

/**
 * Controlled, idempotent initial production Admin bootstrapper.
 * Creates an initial ADMIN account solely from environment variables when no ADMIN exists yet.
 * Never creates demo donor/hospital accounts and never accepts hardcoded default/placeholder passwords.
 */
@Component
@Profile("!test")
@Order(10)
public class ProductionAdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductionAdminInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final Set<String> DISALLOWED_PASSWORDS = Set.of(
            "change_me", "changeme", "admin", "admin123", "password", "hemodemo@2026"
    );

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProductionAdminInitializer(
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
        AppProperties.BootstrapAdmin cfg = appProperties.getBootstrapAdmin();
        if (!cfg.isEnabled()) {
            return;
        }

        if (userRepository.countByRole(UserRole.ADMIN) > 0) {
            log.info("Admin bootstrap skipped: at least one ADMIN account already exists.");
            return;
        }

        if (!StringUtils.hasText(cfg.getEmail())
                || !StringUtils.hasText(cfg.getPassword())
                || !StringUtils.hasText(cfg.getPhone())) {
            throw new IllegalStateException(
                    "APP_BOOTSTRAP_ADMIN_ENABLED=true requires APP_BOOTSTRAP_ADMIN_EMAIL, APP_BOOTSTRAP_ADMIN_PASSWORD, and APP_BOOTSTRAP_ADMIN_PHONE.");
        }

        String rawPassword = cfg.getPassword().trim();
        if (rawPassword.length() < MIN_PASSWORD_LENGTH
                || DISALLOWED_PASSWORDS.contains(rawPassword.toLowerCase())) {
            throw new IllegalStateException(
                    "APP_BOOTSTRAP_ADMIN_PASSWORD must be at least 12 characters and must not use a default or placeholder value.");
        }

        String normalizedEmail = cfg.getEmail().trim().toLowerCase();
        String normalizedPhone = cfg.getPhone().trim();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail) || userRepository.existsByPhone(normalizedPhone)) {
            throw new IllegalStateException(
                    "Cannot bootstrap initial ADMIN: a user with the configured email or phone already exists.");
        }

        User admin = new User();
        admin.setEmail(normalizedEmail);
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setFullName(StringUtils.hasText(cfg.getFullName()) ? cfg.getFullName().trim() : "HemoConnect System Admin");
        admin.setPhone(normalizedPhone);
        admin.setRole(UserRole.ADMIN);
        admin.setPreferredLanguage(LanguageCode.en);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        log.info("Bootstrapped initial ADMIN account for {}", normalizedEmail);
    }
}
