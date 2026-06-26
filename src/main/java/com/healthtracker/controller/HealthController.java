package com.healthtracker.controller;

import com.healthtracker.dto.request.UpdateHealthProfileRequest;
import com.healthtracker.dto.response.ApiResponse;
import com.healthtracker.dto.response.HealthMetricsResponse;
import com.healthtracker.dto.response.UserProfileResponse;
import com.healthtracker.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Tag(name = "Health")
@SecurityRequirement(name = "bearerAuth")
public class HealthController {

    private final HealthService healthService;

    @GetMapping("/profile")
    @Operation(summary = "Get full profile with latest health metrics")
    public ApiResponse<UserProfileResponse> getProfile(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(healthService.getProfile(user.getUsername()));
    }

    @GetMapping("/metrics")
    @Operation(summary = "Get the most recent calculated metrics")
    public ApiResponse<HealthMetricsResponse> getLatestMetrics(@AuthenticationPrincipal UserDetails user) {
        return ApiResponse.ok(healthService.getLatestMetrics(user.getUsername()));
    }

    @GetMapping("/metrics/history")
    @Operation(summary = "Get paginated history of all metric calculations")
    public ApiResponse<Page<HealthMetricsResponse>> getHistory(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(healthService.getMetricsHistory(user.getUsername(), page, size));
    }

    @PatchMapping("/profile")
    @Operation(summary = "Update health profile — triggers recalculation and clears cache")
    public ApiResponse<HealthMetricsResponse> updateProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody UpdateHealthProfileRequest request
    ) {
        return ApiResponse.ok(
                "Profile updated and metrics recalculated",
                healthService.updateProfileAndRecalculate(user.getUsername(), request)
        );
    }
}
