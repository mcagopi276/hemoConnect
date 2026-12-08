package com.hemoconnect.dto.auth;

import com.hemoconnect.entity.enums.LoginStatus;

import java.time.Instant;

public class LoginHistoryDto {
    private Long id;
    private Long userId;
    private String attemptedEmail;
    private LoginStatus loginStatus;
    private String ipAddress;
    private String userAgent;
    private boolean suspiciousFlag;
    private String suspiciousReason;
    private Instant createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAttemptedEmail() { return attemptedEmail; }
    public void setAttemptedEmail(String attemptedEmail) { this.attemptedEmail = attemptedEmail; }
    public LoginStatus getLoginStatus() { return loginStatus; }
    public void setLoginStatus(LoginStatus loginStatus) { this.loginStatus = loginStatus; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public boolean isSuspiciousFlag() { return suspiciousFlag; }
    public void setSuspiciousFlag(boolean suspiciousFlag) { this.suspiciousFlag = suspiciousFlag; }
    public String getSuspiciousReason() { return suspiciousReason; }
    public void setSuspiciousReason(String suspiciousReason) { this.suspiciousReason = suspiciousReason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
