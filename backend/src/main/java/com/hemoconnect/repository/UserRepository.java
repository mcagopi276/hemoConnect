package com.hemoconnect.repository;

import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AccountStatus;
import com.hemoconnect.entity.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByPhone(String phone);
    Page<User> findByRole(UserRole role, Pageable pageable);
    Page<User> findByAccountStatus(AccountStatus status, Pageable pageable);
    long countByRole(UserRole role);
}
