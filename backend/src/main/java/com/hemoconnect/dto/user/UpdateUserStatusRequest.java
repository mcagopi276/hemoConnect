package com.hemoconnect.dto.user;

import com.hemoconnect.entity.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateUserStatusRequest {
    @NotNull(message = "Account status is required")
    private AccountStatus accountStatus;
    private String reason;

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
