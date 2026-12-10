package com.hemoconnect.security;

import com.hemoconnect.config.AppProperties;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AccountStatus;
import com.hemoconnect.entity.enums.LanguageCode;
import com.hemoconnect.entity.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    @Test
    void nonDevProfileRequiresConfiguredJwtSecret() {
        AppProperties props = new AppProperties();
        props.getJwt().setSecret("");
        MockEnvironment prodEnv = new MockEnvironment().withProperty("spring.profiles.active", "prod");
        prodEnv.setActiveProfiles("prod");

        assertThrows(IllegalStateException.class, () -> new JwtTokenProvider(props, prodEnv));
    }

    @Test
    void devProfileGeneratesEphemeralKeyWhenJwtSecretUnset() {
        AppProperties props = new AppProperties();
        props.getJwt().setSecret("");
        MockEnvironment devEnv = new MockEnvironment();
        devEnv.setActiveProfiles("dev");

        JwtTokenProvider provider = new JwtTokenProvider(props, devEnv);

        User user = new User();
        user.setId(42L);
        user.setEmail("dev.donor@hemoconnect.demo");
        user.setPasswordHash("hash");
        user.setRole(UserRole.DONOR);
        user.setPreferredLanguage(LanguageCode.en);
        user.setAccountStatus(AccountStatus.ACTIVE);

        String token = provider.generateToken(new CustomUserPrincipal(user));
        assertTrue(provider.validateToken(token));
        assertEquals("dev.donor@hemoconnect.demo", provider.getEmailFromToken(token));
    }
}
