package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.LoginStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "login_history")
public class LoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "attempted_email", nullable = false, length = 150)
    private String attemptedEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_status", nullable = false, length = 30)
    private LoginStatus loginStatus;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "suspicious_flag", nullable = false)
    private boolean suspiciousFlag = false;

    @Column(name = "suspicious_reason", length = 255)
    private String suspiciousReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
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
}
