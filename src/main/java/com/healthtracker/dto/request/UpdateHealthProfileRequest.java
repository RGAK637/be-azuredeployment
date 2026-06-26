package com.healthtracker.dto.request;

import com.healthtracker.entity.HealthProfile.ActivityLevel;
import com.healthtracker.entity.HealthProfile.HealthGoal;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateHealthProfileRequest {

    @Min(13) @Max(120)
    private Integer age;

    @DecimalMin("50.0") @DecimalMax("300.0")
    private Double heightCm;

    @DecimalMin("20.0") @DecimalMax("500.0")
    private Double weightKg;

    private ActivityLevel activityLevel;

    private HealthGoal healthGoal;

    @DecimalMin("20.0") @DecimalMax("500.0")
    private Double targetWeightKg;
}
