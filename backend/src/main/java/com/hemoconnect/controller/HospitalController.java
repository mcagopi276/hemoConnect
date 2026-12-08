package com.hemoconnect.controller;

import com.hemoconnect.dto.hospital.HospitalProfileDto;
import com.hemoconnect.dto.hospital.HospitalUpdateRequest;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.HospitalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<HospitalProfileDto> getMyHospitalProfile(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(hospitalService.getMyHospitalProfile(principal.getId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<HospitalProfileDto> updateMyHospitalProfile(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody HospitalUpdateRequest request) {
        return ResponseEntity.ok(hospitalService.updateMyHospitalProfile(principal.getId(), request));
    }

    @GetMapping("/verified")
    public ResponseEntity<List<HospitalProfileDto>> listVerifiedHospitals() {
        return ResponseEntity.ok(hospitalService.listVerifiedHospitals());
    }
}
