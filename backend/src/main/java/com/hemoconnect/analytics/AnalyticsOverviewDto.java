package com.hemoconnect.analytics;

import java.util.List;
import java.util.Map;

public class AnalyticsOverviewDto {
    private long totalUsers;
    private long totalDonors;
    private long availableDonors;
    private long verifiedHospitals;
    private long pendingHospitals;
    private long activeRequests;
    private long criticalRequests;
    private long totalClearedDonations;
    private long totalAvailableUnits;
    private long expiringSoonBatches;
    private List<Map<String, Object>> stockByBloodGroup;
    private List<Map<String, Object>> stockByComponent;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalDonors() { return totalDonors; }
    public void setTotalDonors(long totalDonors) { this.totalDonors = totalDonors; }
    public long getAvailableDonors() { return availableDonors; }
    public void setAvailableDonors(long availableDonors) { this.availableDonors = availableDonors; }
    public long getVerifiedHospitals() { return verifiedHospitals; }
    public void setVerifiedHospitals(long verifiedHospitals) { this.verifiedHospitals = verifiedHospitals; }
    public long getPendingHospitals() { return pendingHospitals; }
    public void setPendingHospitals(long pendingHospitals) { this.pendingHospitals = pendingHospitals; }
    public long getActiveRequests() { return activeRequests; }
    public void setActiveRequests(long activeRequests) { this.activeRequests = activeRequests; }
    public long getCriticalRequests() { return criticalRequests; }
    public void setCriticalRequests(long criticalRequests) { this.criticalRequests = criticalRequests; }
    public long getTotalClearedDonations() { return totalClearedDonations; }
    public void setTotalClearedDonations(long totalClearedDonations) { this.totalClearedDonations = totalClearedDonations; }
    public long getTotalAvailableUnits() { return totalAvailableUnits; }
    public void setTotalAvailableUnits(long totalAvailableUnits) { this.totalAvailableUnits = totalAvailableUnits; }
    public long getExpiringSoonBatches() { return expiringSoonBatches; }
    public void setExpiringSoonBatches(long expiringSoonBatches) { this.expiringSoonBatches = expiringSoonBatches; }
    public List<Map<String, Object>> getStockByBloodGroup() { return stockByBloodGroup; }
    public void setStockByBloodGroup(List<Map<String, Object>> stockByBloodGroup) { this.stockByBloodGroup = stockByBloodGroup; }
    public List<Map<String, Object>> getStockByComponent() { return stockByComponent; }
    public void setStockByComponent(List<Map<String, Object>> stockByComponent) { this.stockByComponent = stockByComponent; }
}
