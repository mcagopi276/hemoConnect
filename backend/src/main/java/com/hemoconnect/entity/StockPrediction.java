package com.hemoconnect.entity;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "stock_predictions")
public class StockPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private HospitalProfile hospital;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", nullable = false, length = 10)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 25)
    private ComponentType componentType;

    @Column(name = "forecast_date", nullable = false)
    private LocalDate forecastDate;

    @Column(name = "forecast_horizon_days", nullable = false)
    private int forecastHorizonDays;

    @Column(name = "predicted_demand_units", nullable = false, precision = 8, scale = 2)
    private BigDecimal predictedDemandUnits;

    @Column(name = "predicted_lower_bound", nullable = false, precision = 8, scale = 2)
    private BigDecimal predictedLowerBound;

    @Column(name = "predicted_upper_bound", nullable = false, precision = 8, scale = 2)
    private BigDecimal predictedUpperBound;

    @Column(name = "confidence_score", nullable = false, precision = 4, scale = 3)
    private BigDecimal confidenceScore;

    @Column(name = "model_version", nullable = false, length = 50)
    private String modelVersion;

    @Column(name = "methodology_note", nullable = false, length = 255)
    private String methodologyNote;

    @Column(name = "limitations_note", nullable = false, length = 255)
    private String limitationsNote;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private Instant generatedAt;

    @PrePersist
    protected void onCreate() {
        this.generatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public HospitalProfile getHospital() { return hospital; }
    public void setHospital(HospitalProfile hospital) { this.hospital = hospital; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public ComponentType getComponentType() { return componentType; }
    public void setComponentType(ComponentType componentType) { this.componentType = componentType; }
    public LocalDate getForecastDate() { return forecastDate; }
    public void setForecastDate(LocalDate forecastDate) { this.forecastDate = forecastDate; }
    public int getForecastHorizonDays() { return forecastHorizonDays; }
    public void setForecastHorizonDays(int forecastHorizonDays) { this.forecastHorizonDays = forecastHorizonDays; }
    public BigDecimal getPredictedDemandUnits() { return predictedDemandUnits; }
    public void setPredictedDemandUnits(BigDecimal predictedDemandUnits) { this.predictedDemandUnits = predictedDemandUnits; }
    public BigDecimal getPredictedLowerBound() { return predictedLowerBound; }
    public void setPredictedLowerBound(BigDecimal predictedLowerBound) { this.predictedLowerBound = predictedLowerBound; }
    public BigDecimal getPredictedUpperBound() { return predictedUpperBound; }
    public void setPredictedUpperBound(BigDecimal predictedUpperBound) { this.predictedUpperBound = predictedUpperBound; }
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(BigDecimal confidenceScore) { this.confidenceScore = confidenceScore; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public String getMethodologyNote() { return methodologyNote; }
    public void setMethodologyNote(String methodologyNote) { this.methodologyNote = methodologyNote; }
    public String getLimitationsNote() { return limitationsNote; }
    public void setLimitationsNote(String limitationsNote) { this.limitationsNote = limitationsNote; }
    public Instant getGeneratedAt() { return generatedAt; }
}
