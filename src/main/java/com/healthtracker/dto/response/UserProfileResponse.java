package com.healthtracker.dto.response;

import com.healthtracker.entity.HealthProfile.ActivityLevel;
import com.healthtracker.entity.HealthProfile.Gender;
import com.healthtracker.entity.HealthProfile.HealthGoal;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class UserProfileResponse {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private Instant createdAt;

    // Health profile fields (null if not yet created)
    private Integer age;
    private Gender gender;
    private Double heightCm;
    private Double weightKg;
    private ActivityLevel activityLevel;
    private HealthGoal healthGoal;
    private Double targetWeightKg;

    // Latest metrics (null if never calculated)
    private HealthMetricsResponse latestMetrics;
}
