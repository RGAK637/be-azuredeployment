package com.healthtracker.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class HealthMetricsResponse {
    private UUID id;

    // BMI
    private Double bmi;
    private String bmiCategory;

    // Energy
    private Double bmr;
    private Double tdee;
    private Integer dailyCalorieGoal;

    // Macros
    private Integer proteinGrams;
    private Integer carbsGrams;
    private Integer fatGrams;

    // Context
    private Double heightCm;
    private Double weightKg;
    private Integer age;
    private Instant calculatedAt;

    // Human-readable tip for the frontend to display
    private String tip;
}
