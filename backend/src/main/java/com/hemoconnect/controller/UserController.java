package com.hemoconnect.controller;

import com.hemoconnect.dto.user.UpdateLanguageRequest;
import com.hemoconnect.dto.user.UserSummaryDto;
import com.hemoconnect.security.CustomUserPrincipal;
import com.hemoconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/me/language")
    public ResponseEntity<UserSummaryDto> updateLanguage(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody UpdateLanguageRequest request) {
        return ResponseEntity.ok(userService.updatePreferredLanguage(principal.getId(), request));
    }
}
