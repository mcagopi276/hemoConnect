package com.hemoconnect.certificate;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.security.CustomUserPrincipal;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<PagedResponse<CertificateDto>> getMyCertificates(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(certificateService.getMyCertificates(
                principal.getId(), PageRequest.of(page, Math.min(size, 50))));
    }

    @GetMapping("/verify/{verificationHash}")
    public ResponseEntity<CertificateDto> verifyCertificate(@PathVariable String verificationHash) {
        return ResponseEntity.ok(certificateService.verifyCertificate(verificationHash));
    }
}
