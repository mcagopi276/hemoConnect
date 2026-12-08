package com.hemoconnect.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MatchResponseRequest {
    @NotNull(message = "Accept flag is required")
    private Boolean accepted;

    @Size(max = 255)
    private String note;

    public Boolean getAccepted() { return accepted; }
    public void setAccepted(Boolean accepted) { this.accepted = accepted; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
