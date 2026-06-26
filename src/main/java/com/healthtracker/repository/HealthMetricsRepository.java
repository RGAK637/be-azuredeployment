package com.healthtracker.repository;

import com.healthtracker.entity.HealthMetrics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface HealthMetricsRepository extends JpaRepository<HealthMetrics, UUID> {

    // Most recent calculation for a user
    Optional<HealthMetrics> findTopByUserIdOrderByCalculatedAtDesc(UUID userId);

    // Paginated history — caller passes PageRequest.of(page, size, Sort.by("calculatedAt").descending())
    Page<HealthMetrics> findByUserIdOrderByCalculatedAtDesc(UUID userId, Pageable pageable);
}
