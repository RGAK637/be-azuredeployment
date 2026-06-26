package com.healthtracker.service;

import com.healthtracker.dto.request.UpdateHealthProfileRequest;
import com.healthtracker.dto.response.HealthMetricsResponse;
import com.healthtracker.dto.response.UserProfileResponse;
import com.healthtracker.entity.HealthMetrics;
import com.healthtracker.entity.HealthProfile;
import com.healthtracker.entity.User;
import com.healthtracker.exception.ResourceNotFoundException;
import com.healthtracker.repository.HealthMetricsRepository;
import com.healthtracker.repository.HealthProfileRepository;
import com.healthtracker.repository.UserRepository;
import com.healthtracker.util.HealthCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final UserRepository userRepository;
    private final HealthProfileRepository healthProfileRepository;
    private final HealthMetricsRepository healthMetricsRepository;
    private final HealthCalculator healthCalculator;

    // --- Read (cached) ---

    @Cacheable(value = "userProfiles", key = "#email")
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String email) {
        User user = findUser(email);
        HealthProfile profile = healthProfileRepository.findByUser(user).orElse(null);
        HealthMetrics latest = healthMetricsRepository
                .findTopByUserIdOrderByCalculatedAtDesc(user.getId()).orElse(null);

        return buildProfileResponse(user, profile, latest);
    }

    @Cacheable(value = "healthMetrics", key = "#email")
    @Transactional(readOnly = true)
    public HealthMetricsResponse getLatestMetrics(String email) {
        User user = findUser(email);
        HealthMetrics metrics = healthMetricsRepository
                .findTopByUserIdOrderByCalculatedAtDesc(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No metrics found. Update your profile to calculate."));
        return healthCalculator.toResponse(metrics);
    }

    @Cacheable(value = "healthHistory", key = "#email + '_' + #page + '_' + #size")
    @Transactional(readOnly = true)
    public Page<HealthMetricsResponse> getMetricsHistory(String email, int page, int size) {
        User user = findUser(email);
        return healthMetricsRepository.findByUserIdOrderByCalculatedAtDesc(
                user.getId(),
                PageRequest.of(page, size, Sort.by("calculatedAt").descending())
        ).map(healthCalculator::toResponse);
    }

    // --- Write ---

    @CacheEvict(value = {"userProfiles", "healthMetrics", "healthHistory"}, key = "#email")
    @Transactional
    public HealthMetricsResponse updateProfileAndRecalculate(String email, UpdateHealthProfileRequest req) {
        User user = findUser(email);
        HealthProfile profile = healthProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Health profile not found"));

        // Patch only provided fields
        if (req.getAge()           != null) profile.setAge(req.getAge());
        if (req.getHeightCm()      != null) profile.setHeightCm(req.getHeightCm());
        if (req.getWeightKg()      != null) profile.setWeightKg(req.getWeightKg());
        if (req.getActivityLevel() != null) profile.setActivityLevel(req.getActivityLevel());
        if (req.getHealthGoal()    != null) profile.setHealthGoal(req.getHealthGoal());
        if (req.getTargetWeightKg() != null) profile.setTargetWeightKg(req.getTargetWeightKg());

        healthProfileRepository.save(profile);

        HealthMetrics metrics = calculateAndSaveMetrics(user, profile);
        return healthCalculator.toResponse(metrics);
    }

    // Called by AuthService on registration too — no cache annotation needed here
    @Transactional
    public HealthMetrics calculateAndSaveMetrics(User user, HealthProfile profile) {
        HealthMetrics metrics = healthCalculator.calculate(profile);
        HealthMetrics entity = HealthMetrics.builder()
                .user(user)
                .bmi(metrics.getBmi())
                .bmiCategory(metrics.getBmiCategory())
                .bmr(metrics.getBmr())
                .tdee(metrics.getTdee())
                .dailyCalorieGoal(metrics.getDailyCalorieGoal())
                .proteinGrams(metrics.getProteinGrams())
                .carbsGrams(metrics.getCarbsGrams())
                .fatGrams(metrics.getFatGrams())
                .heightCmSnapshot(metrics.getHeightCmSnapshot())
                .weightKgSnapshot(metrics.getWeightKgSnapshot())
                .ageSnapshot(metrics.getAgeSnapshot())
                .build();
        return healthMetricsRepository.save(entity);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private UserProfileResponse buildProfileResponse(User user, HealthProfile profile, HealthMetrics metrics) {
        var builder = UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .createdAt(user.getCreatedAt());

        if (profile != null) {
            builder.age(profile.getAge())
                   .gender(profile.getGender())
                   .heightCm(profile.getHeightCm())
                   .weightKg(profile.getWeightKg())
                   .activityLevel(profile.getActivityLevel())
                   .healthGoal(profile.getHealthGoal())
                   .targetWeightKg(profile.getTargetWeightKg());
        }

        if (metrics != null) {
            builder.latestMetrics(healthCalculator.toResponse(metrics));
        }

        return builder.build();
    }
}
