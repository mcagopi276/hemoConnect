package com.hemoconnect.inventory;

import com.hemoconnect.entity.enums.TestingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QuarantineReleaseRequest {
    @NotNull(message = "Testing status is required")
    private TestingStatus testingStatus;

    @NotBlank(message = "Releasing/reviewing officer name is required")
    @Size(max = 120)
    private String reviewedBy;

    @Size(max = 255)
    private String remarks;

    public TestingStatus getTestingStatus() { return testingStatus; }
    public void setTestingStatus(TestingStatus testingStatus) { this.testingStatus = testingStatus; }
    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
