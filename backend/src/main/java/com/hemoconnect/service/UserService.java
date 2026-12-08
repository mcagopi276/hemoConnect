package com.hemoconnect.service;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.user.UpdateLanguageRequest;
import com.hemoconnect.dto.user.UpdateUserStatusRequest;
import com.hemoconnect.dto.user.UserSummaryDto;
import com.hemoconnect.entity.User;
import com.hemoconnect.entity.enums.AuditSeverity;
import com.hemoconnect.entity.enums.UserRole;
import com.hemoconnect.exception.BusinessRuleException;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.mapper.UserMapper;
import com.hemoconnect.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, UserMapper userMapper, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public UserSummaryDto updatePreferredLanguage(Long userId, UpdateLanguageRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPreferredLanguage(request.getPreferredLanguage());
        return userMapper.toSummaryDto(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserSummaryDto> listUsers(UserRole role, Pageable pageable) {
        Page<User> page = (role != null)
                ? userRepository.findByRole(role, pageable)
                : userRepository.findAll(pageable);
        return PagedResponse.from(page.map(userMapper::toSummaryDto));
    }

    @Transactional
    public UserSummaryDto updateUserStatus(
            Long adminUserId,
            Long targetUserId,
            UpdateUserStatusRequest request,
            HttpServletRequest httpRequest) {
        if (adminUserId.equals(targetUserId)) {
            throw new BusinessRuleException("Administrators cannot suspend or deactivate their own account");
        }
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));

        target.setAccountStatus(request.getAccountStatus());
        target = userRepository.save(target);

        auditLogService.logEvent(
                admin,
                "USER_STATUS_UPDATED",
                "USER",
                target.getId(),
                Map.of("newStatus", request.getAccountStatus().name(), "reason", request.getReason() != null ? request.getReason() : ""),
                AuditSeverity.WARN,
                httpRequest
        );
        return userMapper.toSummaryDto(target);
    }
}
