package com.hemoconnect.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class StockIssueRequest {
    @Min(value = 1, message = "Units to issue must be at least 1")
    private int unitsToIssue = 1;

    private Long requestId;

    @Size(max = 255)
    private String reason;

    public int getUnitsToIssue() { return unitsToIssue; }
    public void setUnitsToIssue(int unitsToIssue) { this.unitsToIssue = unitsToIssue; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
