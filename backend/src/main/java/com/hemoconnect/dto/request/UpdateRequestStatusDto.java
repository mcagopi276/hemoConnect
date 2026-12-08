package com.hemoconnect.dto.request;

import com.hemoconnect.entity.enums.RequestStatus;
import jakarta.validation.constraints.Min;

public class UpdateRequestStatusDto {
    private RequestStatus status;
    @Min(0)
    private Integer unitsFulfilled;

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public Integer getUnitsFulfilled() { return unitsFulfilled; }
    public void setUnitsFulfilled(Integer unitsFulfilled) { this.unitsFulfilled = unitsFulfilled; }
}
