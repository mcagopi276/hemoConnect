package com.hemoconnect.ai;

import com.hemoconnect.entity.enums.BloodGroup;
import com.hemoconnect.entity.enums.ComponentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class StockPredictionDto {
    private Long id;
    private Long hospitalId;
    private String hospitalName;
    private BloodGroup bloodGroup;
    private ComponentType componentType;
    private LocalDate forecastDate;
    private int forecastHorizonDays;
    private BigDecimal predictedDemandUnits;
    private BigDecimal predictedLowerBound;
    private BigDecimal predictedUpperBound;
    private BigDecimal confidenceScore;
    private String modelVersion;
    private String methodologyNote;
    private String limitationsNote;
    private Instant generatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getHospitalId() { return hospitalId; }
    public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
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
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
}
