package com.hemoconnect.controller;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.request.DonorMatchDto;
import com.hemoconnect.dto.request.MatchResponseRequest;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.BloodRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class DonorMatchController {

    private final BloodRequestService bloodRequestService;

    public DonorMatchController(BloodRequestService bloodRequestService) {
        this.bloodRequestService = bloodRequestService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<PagedResponse<DonorMatchDto>> getMyAlerts(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(bloodRequestService.getMyDonorAlerts(
                principal.getId(), PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @PostMapping("/{matchId}/respond")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonorMatchDto> respondToMatch(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long matchId,
            @Valid @RequestBody MatchResponseRequest request) {
        return ResponseEntity.ok(bloodRequestService.respondToMatch(principal.getId(), matchId, request));
    }
}
