package com.hemoconnect.repository;

import com.hemoconnect.entity.BloodCompatibility;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.entity.enums.ValidationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BloodCompatibilityRepository extends JpaRepository<BloodCompatibility, Long> {
    List<BloodCompatibility> findByComponentTypeAndRecipientBloodGroupAndValidationStatusOrderByPriorityRankAsc(
            ComponentType componentType,
            BloodGroup recipientBloodGroup,
            ValidationStatus validationStatus
    );

    Optional<BloodCompatibility> findByComponentTypeAndDonorBloodGroupAndRecipientBloodGroup(
            ComponentType componentType,
            BloodGroup donorBloodGroup,
            BloodGroup recipientBloodGroup
    );

    List<BloodCompatibility> findByComponentTypeOrderByPriorityRankAsc(ComponentType componentType);
}
