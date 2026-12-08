package com.hemoconnect.controller;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.dto.donor.*;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.DonorService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/donors")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonorProfileDto> getMyProfile(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(donorService.getMyProfile(principal.getId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonorProfileDto> updateMyProfile(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody DonorProfileUpdateRequest request) {
        return ResponseEntity.ok(donorService.updateMyProfile(principal.getId(), request));
    }

    @PatchMapping("/me/availability")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonorProfileDto> updateAvailability(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestBody DonorAvailabilityRequest request) {
        return ResponseEntity.ok(donorService.updateAvailability(principal.getId(), request));
    }

    @GetMapping("/me/qr")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonorQrDto> getMyQrCard(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(donorService.getMyQrCard(principal.getId()));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<PagedResponse<DonorPublicMapDto>> searchDonors(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(required = false) BloodGroup bloodGroup,
            @RequestParam(required = false) ComponentType componentType,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "true") boolean availableOnly,
            @RequestParam(required = false) BigDecimal lat,
            @RequestParam(required = false) BigDecimal lng,
            @RequestParam(required = false) Integer radiusKm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(donorService.searchDonors(
                principal, bloodGroup, componentType, city, availableOnly, lat, lng, radiusKm,
                PageRequest.of(page, Math.min(size, 50))));
    }

    @GetMapping("/map")
    public ResponseEntity<List<DonorPublicMapDto>> getMapMarkers(
            @RequestParam(required = false) BloodGroup bloodGroup,
            @RequestParam(required = false) ComponentType componentType,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal lat,
            @RequestParam(required = false) BigDecimal lng,
            @RequestParam(required = false) Integer radiusKm) {
        return ResponseEntity.ok(donorService.getMapMarkers(bloodGroup, componentType, city, lat, lng, radiusKm));
    }
}
