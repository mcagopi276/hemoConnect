package com.hemoconnect.appointment;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<AppointmentDto> bookAppointment(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody BookAppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(principal.getId(), request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<PagedResponse<AppointmentDto>> getMyAppointments(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(
                principal.getId(), PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "appointmentDate"))));
    }

    @GetMapping("/hospital")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<PagedResponse<AppointmentDto>> getHospitalAppointments(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(appointmentService.getHospitalAppointments(
                principal.getId(), PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "appointmentDate"))));
    }

    @PatchMapping("/{appointmentId}/status")
    public ResponseEntity<AppointmentDto> updateStatus(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long appointmentId,
            @Valid @RequestBody UpdateAppointmentStatusRequest request) {
        return ResponseEntity.ok(appointmentService.updateStatus(principal, appointmentId, request));
    }
}
