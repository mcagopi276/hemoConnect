package com.hemoconnect.repository;

import com.hemoconnect.entity.DonorAppointment;
import com.hemoconnect.entity.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

public interface DonorAppointmentRepository extends JpaRepository<DonorAppointment, Long> {
    Optional<DonorAppointment> findByAppointmentCode(String appointmentCode);
    Page<DonorAppointment> findByDonorId(Long donorId, Pageable pageable);
    Page<DonorAppointment> findByHospitalId(Long hospitalId, Pageable pageable);
    boolean existsByDonorIdAndAppointmentDateAndStatusIn(Long donorId, LocalDate appointmentDate, Collection<AppointmentStatus> statuses);
    boolean existsByDonorIdAndStatusIn(Long donorId, Collection<AppointmentStatus> statuses);
    long countByHospitalIdAndAppointmentDateAndTimeSlotAndStatusIn(
            Long hospitalId, LocalDate appointmentDate, String timeSlot, Collection<AppointmentStatus> statuses);
}
