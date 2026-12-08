package com.hemoconnect.dto.auth;

import com.hemoconnect.entity.enums.AccountStatus;
import com.hemoconnect.entity.enums.LanguageCode;
import com.hemoconnect.entity.enums.UserRole;
import com.hemoconnect.entity.enums.VerificationStatus;

public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private long expiresInMs;
    private Long userId;
    private String email;
    private String fullName;
    private UserRole role;
    private LanguageCode preferredLanguage;
    private AccountStatus accountStatus;
    private Long donorProfileId;
    private Long hospitalProfileId;
    private VerificationStatus hospitalVerificationStatus;

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    public long getExpiresInMs() { return expiresInMs; }
    public void setExpiresInMs(long expiresInMs) { this.expiresInMs = expiresInMs; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public LanguageCode getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(LanguageCode preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public Long getDonorProfileId() { return donorProfileId; }
    public void setDonorProfileId(Long donorProfileId) { this.donorProfileId = donorProfileId; }
    public Long getHospitalProfileId() { return hospitalProfileId; }
    public void setHospitalProfileId(Long hospitalProfileId) { this.hospitalProfileId = hospitalProfileId; }
    public VerificationStatus getHospitalVerificationStatus() { return hospitalVerificationStatus; }
    public void setHospitalVerificationStatus(VerificationStatus hospitalVerificationStatus) { this.hospitalVerificationStatus = hospitalVerificationStatus; }
}
