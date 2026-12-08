package com.hemoconnect.repository;

import com.hemoconnect.entity.BloodInventory;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.InventoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BloodInventoryRepository extends JpaRepository<BloodInventory, Long> {
    Optional<BloodInventory> findByBagCode(String bagCode);
    Page<BloodInventory> findByHospitalId(Long hospitalId, Pageable pageable);
    Page<BloodInventory> findByHospitalIdAndStatus(Long hospitalId, InventoryStatus status, Pageable pageable);
    List<BloodInventory> findByStatusAndExpiryDateLessThanEqual(InventoryStatus status, LocalDate date);
    List<BloodInventory> findByHospitalIdAndBloodGroupAndComponentTypeAndStatusOrderByExpiryDateAsc(
            Long hospitalId, BloodGroup bloodGroup, ComponentType componentType, InventoryStatus status);

    @Query("""
            SELECT COALESCE(SUM(b.unitsAvailable), 0)
            FROM BloodInventory b
            WHERE b.hospital.id = :hospitalId
              AND b.bloodGroup = :bloodGroup
              AND b.componentType = :componentType
              AND b.status = 'AVAILABLE'
            """)
    int sumAvailableUnits(
            @Param("hospitalId") Long hospitalId,
            @Param("bloodGroup") BloodGroup bloodGroup,
            @Param("componentType") ComponentType componentType
    );

    @Query("""
            SELECT b.bloodGroup, b.componentType, COALESCE(SUM(b.unitsAvailable), 0)
            FROM BloodInventory b
            WHERE b.status = 'AVAILABLE'
            GROUP BY b.bloodGroup, b.componentType
            """)
    List<Object[]> summarizeAvailableStockNetworkWide();
}
