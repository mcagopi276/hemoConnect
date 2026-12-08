package com.hemoconnect.repository;

import com.hemoconnect.entity.DonorProfile;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ScreeningStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {
    Optional<DonorProfile> findByUserId(Long userId);
    Optional<DonorProfile> findByDonorCode(String donorCode);
    Optional<DonorProfile> findByQrToken(String qrToken);

    @Query("""
            SELECT d FROM DonorProfile d
            JOIN FETCH d.user u
            WHERE d.bloodGroup IN :bloodGroups
              AND d.available = true
              AND d.screeningStatus IN :allowedStatuses
              AND u.accountStatus = 'ACTIVE'
            """)
    List<DonorProfile> findEligibleCandidatesByBloodGroups(
            @Param("bloodGroups") Collection<BloodGroup> bloodGroups,
            @Param("allowedStatuses") Collection<ScreeningStatus> allowedStatuses
    );

    @Query("""
            SELECT d FROM DonorProfile d
            JOIN d.user u
            WHERE (:bloodGroup IS NULL OR d.bloodGroup = :bloodGroup)
              AND (:city IS NULL OR LOWER(d.city) LIKE LOWER(CONCAT('%', :city, '%')))
              AND (:availableOnly = false OR d.available = true)
              AND u.accountStatus = 'ACTIVE'
            """)
    Page<DonorProfile> searchDonors(
            @Param("bloodGroup") BloodGroup bloodGroup,
            @Param("city") String city,
            @Param("availableOnly") boolean availableOnly,
            Pageable pageable
    );

    @Query("SELECT d FROM DonorProfile d JOIN FETCH d.user u WHERE u.accountStatus = 'ACTIVE'")
    List<DonorProfile> findAllActiveWithUser();

    long countByAvailableTrue();
}
