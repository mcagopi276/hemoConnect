package com.hemoconnect.campaign;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.enums.CampaignStatus;
import com.hemoconnect.entity.enums.RegistrationStatus;
import com.hemoconnect.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<CampaignDto>> listCampaigns(
            @RequestParam(required = false) CampaignStatus status,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(campaignService.listCampaigns(
                status, city, PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.ASC, "startDatetime"))));
    }

    @GetMapping("/{campaignId}")
    public ResponseEntity<CampaignDto> getCampaign(@PathVariable Long campaignId) {
        return ResponseEntity.ok(campaignService.getCampaignById(campaignId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<CampaignDto> createCampaign(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateCampaignRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(campaignService.createCampaign(principal, request));
    }

    @PatchMapping("/{campaignId}/status")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<CampaignDto> updateStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long campaignId,
            @RequestBody Map<String, CampaignStatus> body) {
        return ResponseEntity.ok(campaignService.updateCampaignStatus(principal, campaignId, body.get("status")));
    }

    @PostMapping("/{campaignId}/register")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<CampaignRegistrationDto> registerForCampaign(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long campaignId,
            @RequestBody(required = false) Map<String, String> body) {
        String slot = body != null ? body.get("preferredSlot") : null;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(campaignService.registerDonor(principal.getId(), campaignId, slot));
    }

    @GetMapping("/registrations/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<List<CampaignRegistrationDto>> getMyRegistrations(
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(campaignService.getMyRegistrations(principal.getId()));
    }

    @GetMapping("/{campaignId}/registrations")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<List<CampaignRegistrationDto>> getCampaignRegistrations(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long campaignId) {
        return ResponseEntity.ok(campaignService.getCampaignRegistrations(principal, campaignId));
    }

    @PatchMapping("/{campaignId}/registrations/{regId}/status")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<CampaignRegistrationDto> updateRegistrationStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long campaignId,
            @PathVariable Long regId,
            @RequestBody Map<String, RegistrationStatus> body) {
        return ResponseEntity.ok(campaignService.updateRegistrationStatus(principal, campaignId, regId, body.get("status")));
    }
}
