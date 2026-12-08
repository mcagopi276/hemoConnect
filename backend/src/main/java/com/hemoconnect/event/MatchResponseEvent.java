package com.hemoconnect.event;

import com.hemoconnect.entity.DonorMatch;

public class MatchResponseEvent {
    private final DonorMatch match;

    public MatchResponseEvent(DonorMatch match) {
        this.match = match;
    }

    public DonorMatch getMatch() { return match; }
}
