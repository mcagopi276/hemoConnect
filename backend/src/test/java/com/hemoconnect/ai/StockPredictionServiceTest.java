package com.hemoconnect.ai;

import com.hemoconnect.entity.StockMovement;
import com.hemoconnect.entity.StockPrediction;
import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import com.hemoconnect.repository.HospitalProfileRepository;
import com.hemoconnect.repository.StockMovementRepository;
import com.hemoconnect.repository.StockPredictionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockPredictionServiceTest {

    @Mock private StockMovementRepository stockMovementRepository;
    @Mock private StockPredictionRepository stockPredictionRepository;
    @Mock private HospitalProfileRepository hospitalProfileRepository;

    @InjectMocks
    private StockPredictionService predictionService;

    @Test
    void generateForecast_shouldReturnBoundsConfidenceAndLimitations() {
        StockMovement m1 = new StockMovement();
        m1.setUnitsChanged(-3);
        StockMovement m2 = new StockMovement();
        m2.setUnitsChanged(-6);

        when(stockMovementRepository.findHistoricalMovements(any(), any(), any(), any(), any()))
                .thenReturn(List.of(m1, m2));
        when(stockPredictionRepository.save(any(StockPrediction.class))).thenAnswer(inv -> inv.getArgument(0));

        StockPredictionRequest req = new StockPredictionRequest();
        req.setBloodGroup(BloodGroup.O_POS);
        req.setComponentType(ComponentType.PRBC);
        req.setHorizonDays(7);

        StockPredictionDto dto = predictionService.generateForecast(req);

        assertThat(dto.getModelVersion()).isEqualTo(StockPredictionService.MODEL_VERSION);
        assertThat(dto.getPredictedDemandUnits()).isGreaterThanOrEqualTo(dto.getPredictedLowerBound());
        assertThat(dto.getPredictedUpperBound()).isGreaterThanOrEqualTo(dto.getPredictedDemandUnits());
        assertThat(dto.getLimitationsNote()).contains("Baseline statistical forecast");
    }
}
