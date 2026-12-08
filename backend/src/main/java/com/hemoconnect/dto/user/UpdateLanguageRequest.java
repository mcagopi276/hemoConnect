package com.hemoconnect.dto.user;

import com.hemoconnect.entity.enums.LanguageCode;
import jakarta.validation.constraints.NotNull;

public class UpdateLanguageRequest {
    @NotNull(message = "Preferred language is required")
    private LanguageCode preferredLanguage;

    public LanguageCode getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(LanguageCode preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
