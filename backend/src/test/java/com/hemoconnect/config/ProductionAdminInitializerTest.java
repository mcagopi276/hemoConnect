package com.hemoconnect.config;

import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.UserRole;
import com.hemoconnect.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductionAdminInitializerTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private AppProperties appProperties;
    private ProductionAdminInitializer initializer;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        appProperties = new AppProperties();
        initializer = new ProductionAdminInitializer(appProperties, userRepository, passwordEncoder);
    }

    @Test
    void run_whenDisabled_doesNothing() {
        appProperties.getBootstrapAdmin().setEnabled(false);
        initializer.run();
        verifyNoInteractions(userRepository);
    }

    @Test
    void run_whenAdminAlreadyExists_skipsCreation() {
        appProperties.getBootstrapAdmin().setEnabled(true);
        when(userRepository.countByRole(UserRole.ADMIN)).thenReturn(1L);

        initializer.run();

        verify(userRepository).countByRole(UserRole.ADMIN);
        verify(userRepository, never()).save(any());
    }

    @Test
    void run_whenWeakOrDefaultPassword_throwsException() {
        appProperties.getBootstrapAdmin().setEnabled(true);
        appProperties.getBootstrapAdmin().setEmail("admin@example.org");
        appProperties.getBootstrapAdmin().setPhone("+919900001111");
        appProperties.getBootstrapAdmin().setPassword("HemoDemo@2026");
        when(userRepository.countByRole(UserRole.ADMIN)).thenReturn(0L);

        assertThrows(IllegalStateException.class, () -> initializer.run());
        verify(userRepository, never()).save(any());
    }

    @Test
    void run_whenValidEnvConfigAndNoAdmin_createsEncryptedAdmin() {
        appProperties.getBootstrapAdmin().setEnabled(true);
        appProperties.getBootstrapAdmin().setEmail("Ops.Admin@Example.org");
        appProperties.getBootstrapAdmin().setPhone("+919900001122");
        appProperties.getBootstrapAdmin().setPassword("StrongProdAdmin#9876");
        appProperties.getBootstrapAdmin().setFullName("Operations Admin");

        when(userRepository.countByRole(UserRole.ADMIN)).thenReturn(0L);
        when(userRepository.existsByEmailIgnoreCase("ops.admin@example.org")).thenReturn(false);
        when(userRepository.existsByPhone("+919900001122")).thenReturn(false);

        initializer.run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("ops.admin@example.org", saved.getEmail());
        assertEquals(UserRole.ADMIN, saved.getRole());
        assertTrue(passwordEncoder.matches("StrongProdAdmin#9876", saved.getPasswordHash()));
        assertNotEquals("StrongProdAdmin#9876", saved.getPasswordHash());
    }
}
