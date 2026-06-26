package com.healthtracker.util;

import com.healthtracker.entity.HealthMetrics;
import com.healthtracker.entity.HealthProfile;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class HealthCalculatorTest {

    private final HealthCalculator calculator = new HealthCalculator();

    @Test
    void bmiCalculation_isCorrect() {
        HealthProfile profile = buildProfile(70.0, 175.0, 30, HealthProfile.Gender.MALE,
                HealthProfile.ActivityLevel.SEDENTARY, HealthProfile.HealthGoal.MAINTAIN);

        HealthMetrics metrics = calculator.calculate(profile);

        // 70 / (1.75)^2 = 22.86
        assertThat(metrics.getBmi()).isEqualTo(22.86);
        assertThat(metrics.getBmiCategory()).isEqualTo("Normal weight");
    }

    @Test
    void bmrCalculation_male() {
        HealthProfile profile = buildProfile(70.0, 175.0, 30, HealthProfile.Gender.MALE,
                HealthProfile.ActivityLevel.SEDENTARY, HealthProfile.HealthGoal.MAINTAIN);

        HealthMetrics metrics = calculator.calculate(profile);

        // Mifflin male: 10*70 + 6.25*175 - 5*30 + 5 = 700 + 1093.75 - 150 + 5 = 1648.75
        assertThat(metrics.getBmr()).isEqualTo(1648.75);
    }

    @Test
    void calorieGoal_neverBelowSafetyFloor() {
        // Even extreme deficit should not go below 1200 kcal
        HealthProfile profile = buildProfile(30.0, 150.0, 80, HealthProfile.Gender.FEMALE,
                HealthProfile.ActivityLevel.SEDENTARY, HealthProfile.HealthGoal.LOSE_WEIGHT);

        HealthMetrics metrics = calculator.calculate(profile);

        assertThat(metrics.getDailyCalorieGoal()).isGreaterThanOrEqualTo(1200);
    }

    @Test
    void macrosAddUpToCalories() {
        HealthProfile profile = buildProfile(80.0, 180.0, 25, HealthProfile.Gender.MALE,
                HealthProfile.ActivityLevel.MODERATELY_ACTIVE, HealthProfile.HealthGoal.GAIN_MUSCLE);

        HealthMetrics metrics = calculator.calculate(profile);

        int macroCalories = metrics.getProteinGrams() * 4
                + metrics.getCarbsGrams() * 4
                + metrics.getFatGrams() * 9;

        // Allow ±5% rounding tolerance
        assertThat(macroCalories).isBetween(
                (int) (metrics.getDailyCalorieGoal() * 0.95),
                (int) (metrics.getDailyCalorieGoal() * 1.05)
        );
    }

    private HealthProfile buildProfile(
            double weight, double height, int age,
            HealthProfile.Gender gender,
            HealthProfile.ActivityLevel activity,
            HealthProfile.HealthGoal goal
    ) {
        return HealthProfile.builder()
                .weightKg(weight)
                .heightCm(height)
                .age(age)
                .gender(gender)
                .activityLevel(activity)
                .healthGoal(goal)
                .build();
    }
}
