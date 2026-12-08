package com.hemoconnect.controller;

import com.hemoconnect.dto.auth.AuthResponse;
import com.hemoconnect.dto.auth.DonorRegisterRequest;
import com.hemoconnect.dto.auth.HospitalRegisterRequest;
import com.hemoconnect.dto.auth.LoginRequest;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/donor")
    public ResponseEntity<AuthResponse> registerDonor(
            @Valid @RequestBody DonorRegisterRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerDonor(request, httpRequest));
    }

    @PostMapping("/register/hospital")
    public ResponseEntity<AuthResponse> registerHospital(
            @Valid @RequestBody HospitalRegisterRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerHospital(request, httpRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(authService.getCurrentUser(principal));
    }
}
