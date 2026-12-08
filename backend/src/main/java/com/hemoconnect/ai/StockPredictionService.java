package com.hemoconnect.ai;

import com.hemoconnect.entity.HospitalProfile;
import com.hemoconnect.entity.StockMovement;
import com.hemoconnect.entity.StockPrediction;
import com.hemoconnect.entity.enums.MovementType;
import com.hemoconnect.exception.ResourceNotFoundException;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.StockMovementRepository;
import com.hemoconnect.repository.StockPredictionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Baseline Blood Stock Demand Forecasting Service.
 * Computes historical daily issue velocity over stock_movements, applies a
 * horizon multiplier, and reports explicit confidence intervals, model version,
 * methodology, and clinical/statistical limitations.
 */
@Service
public class StockPredictionService {

    public static final String MODEL_VERSION = "moving-avg-seasonal-v1.0";

    private final StockMovementRepository stockMovementRepository;
    private final StockPredictionRepository stockPredictionRepository;
    private final HospitalProfileRepository hospitalProfileRepository;

    public StockPredictionService(
            StockMovementRepository stockMovementRepository,
            StockPredictionRepository stockPredictionRepository,
            HospitalProfileRepository hospitalProfileRepository) {
        this.stockMovementRepository = stockMovementRepository;
        this.stockPredictionRepository = stockPredictionRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
    }

    @Transactional
    public StockPredictionDto generateForecast(StockPredictionRequest req) {
        HospitalProfile hospital = null;
        if (req.getHospitalId() != null) {
            hospital = hospitalProfileRepository.findById(req.getHospitalId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hospital profile not found"));
        }

        int lookbackDays = 30;
        Instant since = Instant.now().minus(lookbackDays, ChronoUnit.DAYS);
        List<StockMovement> historicalIssues = stockMovementRepository.findHistoricalMovements(
                req.getHospitalId(),
                req.getBloodGroup(),
                req.getComponentType(),
                MovementType.ISSUE_OUT,
                since
        );

        double totalIssued = historicalIssues.stream()
                .mapToInt(m -> Math.abs(m.getUnitsChanged()))
                .sum();

        double avgDailyDemand = historicalIssues.isEmpty()
                ? 0.50 // conservative baseline prior when sparse history exists
                : totalIssued / lookbackDays;

        int horizon = req.getHorizonDays();
        double predicted = Math.max(0.5, avgDailyDemand * horizon);
        double uncertaintyMargin = Math.max(1.0, predicted * (historicalIssues.size() < 5 ? 0.55 : 0.30));
        double lower = Math.max(0.0, predicted - uncertaintyMargin);
        double upper = predicted + uncertaintyMargin;
        double confidence = historicalIssues.size() >= 15 ? 0.820
                : (historicalIssues.size() >= 5 ? 0.720 : 0.580);

        StockPrediction entity = new StockPrediction();
        entity.setHospital(hospital);
        entity.setBloodGroup(req.getBloodGroup());
        entity.setComponentType(req.getComponentType());
        entity.setForecastDate(LocalDate.now().plusDays(horizon));
        entity.setForecastHorizonDays(horizon);
        entity.setPredictedDemandUnits(bd2(predicted));
        entity.setPredictedLowerBound(bd2(lower));
        entity.setPredictedUpperBound(bd2(upper));
        entity.setConfidenceScore(BigDecimal.valueOf(confidence).setScale(3, RoundingMode.HALF_UP));
        entity.setModelVersion(MODEL_VERSION);
        entity.setMethodologyNote(String.format(
                "30-day historical ISSUE_OUT moving average (%d movement records, %.2f units/day baseline) projected over %d-day horizon.",
                historicalIssues.size(), avgDailyDemand, horizon));
        entity.setLimitationsNote(
                "Baseline statistical forecast only. Cannot predict sudden mass-casualty incidents, seasonal outbreaks, or external hospital diversions.");

        entity = stockPredictionRepository.save(entity);
        return toDto(entity);
    }

    @Transactional(readOnly = true)
    public List<StockPredictionDto> listPredictions(Long hospitalId) {
        if (hospitalId != null) {
            return stockPredictionRepository.findByHospitalIdOrderByGeneratedAtDesc(hospitalId, PageRequest.of(0, 30))
                    .stream().map(this::toDto).toList();
        }
        return stockPredictionRepository.findAll(PageRequest.of(0, 30))
                .stream().map(this::toDto).toList();
    }

    private StockPredictionDto toDto(StockPrediction entity) {
        StockPredictionDto dto = new StockPredictionDto();
        dto.setId(entity.getId());
        if (entity.getHospital() != null) {
            dto.setHospitalId(entity.getHospital().getId());
            dto.setHospitalName(entity.getHospital().getHospitalName());
        } else {
            dto.setHospitalName("Network-Wide");
        }
        dto.setBloodGroup(entity.getBloodGroup());
        dto.setComponentType(entity.getComponentType());
        dto.setForecastDate(entity.getForecastDate());
        dto.setForecastHorizonDays(entity.getForecastHorizonDays());
        dto.setPredictedDemandUnits(entity.getPredictedDemandUnits());
        dto.setPredictedLowerBound(entity.getPredictedLowerBound());
        dto.setPredictedUpperBound(entity.getPredictedUpperBound());
        dto.setConfidenceScore(entity.getConfidenceScore());
        dto.setModelVersion(entity.getModelVersion());
        dto.setMethodologyNote(entity.getMethodologyNote());
        dto.setLimitationsNote(entity.getLimitationsNote());
        dto.setGeneratedAt(entity.getGeneratedAt());
        return dto;
    }

    private BigDecimal bd2(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }
}
