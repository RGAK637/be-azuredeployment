package com.healthtracker.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

// Immutable snapshot — every recalculation creates a new row (audit trail)
@Entity
@Table(name = "health_metrics", indexes = {
    @Index(name = "idx_health_metrics_user_id", columnList = "user_id"),
    @Index(name = "idx_health_metrics_calculated_at", columnList = "calculated_at")
})
@EntityListeners(AuditingEntityListener.class)
@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class HealthMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // --- BMI ---
    private Double bmi;
    private String bmiCategory;

    // --- Mifflin-St Jeor BMR (kcal/day) ---
    private Double bmr;

    // --- Total Daily Energy Expenditure ---
    private Double tdee;

    // --- Goal-adjusted daily calories ---
    private Integer dailyCalorieGoal;

    // --- Macros in grams ---
    private Integer proteinGrams;
    private Integer carbsGrams;
    private Integer fatGrams;

    // --- Snapshot of inputs at time of calculation ---
    private Double heightCmSnapshot;
    private Double weightKgSnapshot;
    private Integer ageSnapshot;

    @CreatedDate
    @Column(name = "calculated_at", nullable = false, updatable = false)
    private Instant calculatedAt;
}
