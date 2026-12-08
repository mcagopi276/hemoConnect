package com.hemoconnect.repository;

import com.hemoconnect.entity.StockMovement;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    Page<StockMovement> findByHospitalIdOrderByCreatedAtDesc(Long hospitalId, Pageable pageable);
    List<StockMovement> findByInventoryIdOrderByCreatedAtDesc(Long inventoryId);

    @Query("""
            SELECT sm FROM StockMovement sm
            JOIN sm.inventory inv
            WHERE (:hospitalId IS NULL OR sm.hospital.id = :hospitalId)
              AND inv.bloodGroup = :bloodGroup
              AND inv.componentType = :componentType
              AND sm.movementType = :movementType
              AND sm.createdAt >= :since
            ORDER BY sm.createdAt ASC
            """)
    List<StockMovement> findHistoricalMovements(
            @Param("hospitalId") Long hospitalId,
            @Param("bloodGroup") BloodGroup bloodGroup,
            @Param("componentType") ComponentType componentType,
            @Param("movementType") MovementType movementType,
            @Param("since") Instant since
    );
}
