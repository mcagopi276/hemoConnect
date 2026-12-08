package com.hemoconnect.controller;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.hospital.HospitalProfileDto;
import com.hemoconnect.dto.hospital.HospitalVerificationRequest;
import com.hemoconnect.dto.user.UpdateUserStatusRequest;
import com.hemoconnect.dto.user.UserSummaryDto;
import com.hemoconnect.entity.enums.UserRole;
import com.hemoconnect.entity.enums.VerificationStatus;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.HospitalService;
import com.hemoconnect.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminManagementController {

    private final UserService userService;
    private final HospitalService hospitalService;

    public AdminManagementController(UserService userService, HospitalService hospitalService) {
        this.userService = userService;
        this.hospitalService = hospitalService;
    }

    @GetMapping("/users")
    public ResponseEntity<PagedResponse<UserSummaryDto>> listUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(userService.listUsers(role, PageRequest.of(page, Math.min(size, 100))));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<UserSummaryDto> updateUserStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(userService.updateUserStatus(principal.getId(), userId, request, httpRequest));
    }

    @GetMapping("/hospitals")
    public ResponseEntity<PagedResponse<HospitalProfileDto>> listHospitals(
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(hospitalService.listHospitalsForAdmin(status, PageRequest.of(page, Math.min(size, 100))));
    }

    @PatchMapping("/hospitals/{hospitalId}/verify")
    public ResponseEntity<HospitalProfileDto> verifyHospital(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long hospitalId,
            @Valid @RequestBody HospitalVerificationRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(hospitalService.verifyHospital(principal.getId(), hospitalId, request, httpRequest));
    }
}
