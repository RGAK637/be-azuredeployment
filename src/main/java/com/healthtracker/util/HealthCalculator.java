package com.healthtracker.util;

import com.healthtracker.dto.response.HealthMetricsResponse;
import com.healthtracker.entity.HealthMetrics;
import com.healthtracker.entity.HealthProfile;
import org.springframework.stereotype.Component;

/**
 * Pure calculation logic — no DB, no Spring beans, easy to unit-test.
 *
 * Formulas used:
 *   BMI  = weight(kg) / height(m)^2
 *   BMR  = Mifflin-St Jeor equation
 *   TDEE = BMR * activity multiplier
 *   Goal calories = TDEE + health-goal adjustment
 *   Macros: Protein 30%, Carbs 40%, Fat 30% of goal calories
 *           (1g protein = 4 kcal, 1g carbs = 4 kcal, 1g fat = 9 kcal)
 */
@Component
public class HealthCalculator {

    public HealthMetrics calculate(HealthProfile profile) {
        double height = profile.getHeightCm();
        double weight = profile.getWeightKg();
        int    age    = profile.getAge();

        double bmi     = computeBmi(weight, height);
        double bmr     = computeBmr(weight, height, age, profile.getGender());
        double tdee    = bmr * profile.getActivityLevel().multiplier;
        int    calories = (int) Math.round(tdee) + profile.getHealthGoal().calorieAdjustment;
        calories = Math.max(calories, 1200); // safety floor

        int protein = (int) Math.round(calories * 0.30 / 4);
        int carbs   = (int) Math.round(calories * 0.40 / 4);
        int fat     = (int) Math.round(calories * 0.30 / 9);

        return HealthMetrics.builder()
                .bmi(round2(bmi))
                .bmiCategory(bmiCategory(bmi))
                .bmr(round2(bmr))
                .tdee(round2(tdee))
                .dailyCalorieGoal(calories)
                .proteinGrams(protein)
                .carbsGrams(carbs)
                .fatGrams(fat)
                .heightCmSnapshot(height)
                .weightKgSnapshot(weight)
                .ageSnapshot(age)
                .build();
    }

    public HealthMetricsResponse toResponse(HealthMetrics m) {
        return HealthMetricsResponse.builder()
                .id(m.getId())
                .bmi(m.getBmi())
                .bmiCategory(m.getBmiCategory())
                .bmr(m.getBmr())
                .tdee(m.getTdee())
                .dailyCalorieGoal(m.getDailyCalorieGoal())
                .proteinGrams(m.getProteinGrams())
                .carbsGrams(m.getCarbsGrams())
                .fatGrams(m.getFatGrams())
                .heightCm(m.getHeightCmSnapshot())
                .weightKg(m.getWeightKgSnapshot())
                .age(m.getAgeSnapshot())
                .calculatedAt(m.getCalculatedAt())
                .tip(tip(m.getBmiCategory()))
                .build();
    }

    private double computeBmi(double weightKg, double heightCm) {
        double heightM = heightCm / 100.0;
        return weightKg / (heightM * heightM);
    }

    private double computeBmr(double weightKg, double heightCm, int age, HealthProfile.Gender gender) {
        // Mifflin-St Jeor
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;
        return gender == HealthProfile.Gender.MALE ? base + 5 : base - 161;
    }

    private String bmiCategory(double bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 25.0) return "Normal weight";
        if (bmi < 30.0) return "Overweight";
        return "Obese";
    }

    private String tip(String category) {
        return switch (category) {
            case "Underweight" -> "Focus on nutrient-dense foods to reach a healthy weight.";
            case "Normal weight" -> "Great job! Maintain your balanced diet and exercise routine.";
            case "Overweight" -> "A modest caloric deficit with regular exercise can help.";
            default -> "Consult a healthcare professional for a personalised plan.";
        };
    }

    private double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
