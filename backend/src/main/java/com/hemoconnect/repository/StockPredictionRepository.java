package com.hemoconnect.repository;

import com.hemoconnect.entity.StockPrediction;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockPredictionRepository extends JpaRepository<StockPrediction, Long> {
    List<StockPrediction> findByHospitalIdAndComponentTypeAndBloodGroupOrderByForecastDateAsc(
            Long hospitalId, ComponentType componentType, BloodGroup bloodGroup);
    Page<StockPrediction> findByHospitalIdOrderByGeneratedAtDesc(Long hospitalId, Pageable pageable);
    Page<StockPrediction> findByHospitalIsNullOrderByGeneratedAtDesc(Pageable pageable);
}
