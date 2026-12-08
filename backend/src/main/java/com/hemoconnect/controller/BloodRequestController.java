package com.hemoconnect.controller;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.request.*;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.BloodRequestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;

    public BloodRequestController(BloodRequestService bloodRequestService) {
        this.bloodRequestService = bloodRequestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<BloodRequestDto> createRequest(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateBloodRequestDto dto,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bloodRequestService.createRequest(principal.getId(), dto, httpRequest));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<BloodRequestDto>> listRequests(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(bloodRequestService.listRequests(
                principal, PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<BloodRequestDto> getRequest(@PathVariable Long requestId) {
        return ResponseEntity.ok(bloodRequestService.getRequestById(requestId));
    }

    @GetMapping("/{requestId}/matches")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<List<DonorMatchDto>> getMatches(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long requestId) {
        return ResponseEntity.ok(bloodRequestService.getMatchesForRequest(principal, requestId));
    }

    @PostMapping("/{requestId}/escalate")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<BloodRequestDto> escalateRequest(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long requestId,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(bloodRequestService.escalateRequest(principal.getId(), requestId, httpRequest));
    }

    @PatchMapping("/{requestId}/status")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<BloodRequestDto> updateStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long requestId,
            @Valid @RequestBody UpdateRequestStatusDto dto) {
        return ResponseEntity.ok(bloodRequestService.updateRequestStatus(principal.getId(), requestId, dto));
    }
}
