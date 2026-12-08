package com.hemoconnect.controller;

import com.hemoconnect.dto.request.BloodCompatibilityRuleDto;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.ValidationStatus;
import com.hemoconnect.matching.ComponentCompatibilityService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BloodCompatibilityController {

    private final ComponentCompatibilityService compatibilityService;

    public BloodCompatibilityController(ComponentCompatibilityService compatibilityService) {
        this.compatibilityService = compatibilityService;
    }

    @GetMapping("/compatibility")
    public ResponseEntity<List<BloodCompatibilityRuleDto>> getRulesByComponent(
            @RequestParam(defaultValue = "PRBC") ComponentType componentType) {
        return ResponseEntity.ok(compatibilityService.getRulesByComponent(componentType));
    }

    @PatchMapping("/admin/compatibility/{ruleId}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BloodCompatibilityRuleDto> validateRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody ValidateRuleRequest req) {
        return ResponseEntity.ok(compatibilityService.validateRule(
                ruleId, req.getValidatorName(), req.getCredential(), req.getValidationStatus()));
    }

    public static class ValidateRuleRequest {
        @NotBlank
        private String validatorName;
        @NotBlank
        private String credential;
        @NotNull
        private ValidationStatus validationStatus;

        public String getValidatorName() { return validatorName; }
        public void setValidatorName(String validatorName) { this.validatorName = validatorName; }
        public String getCredential() { return credential; }
        public void setCredential(String credential) { this.credential = credential; }
        public ValidationStatus getValidationStatus() { return validationStatus; }
        public void setValidationStatus(ValidationStatus validationStatus) { this.validationStatus = validationStatus; }
    }
}
