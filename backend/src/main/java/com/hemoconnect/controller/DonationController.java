package com.hemoconnect.controller;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.donation.DonationDto;
import com.hemoconnect.dto.donation.RecordDonationRequest;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<DonationDto> recordDonation(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody RecordDonationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(donationService.recordDonation(principal.getId(), request));
    }

    @PatchMapping("/{donationId}/clear")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<DonationDto> clearDonation(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long donationId) {
        return ResponseEntity.ok(donationService.clearDonation(principal.getId(), donationId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<PagedResponse<DonationDto>> getMyDonations(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(donationService.getMyDonations(
                principal.getId(), PageRequest.of(page, Math.min(size, 50))));
    }

    @GetMapping("/hospital")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<PagedResponse<DonationDto>> getHospitalDonations(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(donationService.getHospitalDonations(
                principal.getId(), PageRequest.of(page, Math.min(size, 50))));
    }
}
