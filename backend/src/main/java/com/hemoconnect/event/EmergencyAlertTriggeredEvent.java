package com.hemoconnect.event;

import com.hemoconnect.entity.BloodRequest;
import com.hemoconnect.entity.DonorMatch;

import java.util.List;

public class EmergencyAlertTriggeredEvent {
    private final BloodRequest bloodRequest;
    private final List<DonorMatch> newMatches;
    private final int escalationTier;
    private final int radiusKm;

    public EmergencyAlertTriggeredEvent(BloodRequest bloodRequest, List<DonorMatch> newMatches, int escalationTier, int radiusKm) {
        this.bloodRequest = bloodRequest;
        this.newMatches = newMatches;
        this.escalationTier = escalationTier;
        this.radiusKm = radiusKm;
    }

    public BloodRequest getBloodRequest() { return bloodRequest; }
    public List<DonorMatch> getNewMatches() { return newMatches; }
    public int getEscalationTier() { return escalationTier; }
    public int getRadiusKm() { return radiusKm; }
}
