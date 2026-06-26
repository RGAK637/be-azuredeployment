package com.healthtracker.dto.request;

import com.healthtracker.entity.HealthProfile.ActivityLevel;
import com.healthtracker.entity.HealthProfile.Gender;
import com.healthtracker.entity.HealthProfile.HealthGoal;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    // --- Account ---
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 100, message = "Password must be 8–100 characters")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&]).+$",
        message = "Password must contain uppercase, lowercase, digit and special character"
    )
    private String password;

    @NotBlank @Size(max = 100)
    private String firstName;

    @NotBlank @Size(max = 100)
    private String lastName;

    // --- Health Profile ---
    @NotNull @Min(13) @Max(120)
    private Integer age;

    @NotNull
    private Gender gender;

    @NotNull @DecimalMin("50.0") @DecimalMax("300.0")
    private Double heightCm;

    @NotNull @DecimalMin("20.0") @DecimalMax("500.0")
    private Double weightKg;

    @NotNull
    private ActivityLevel activityLevel;

    @NotNull
    private HealthGoal healthGoal;

    @DecimalMin("20.0") @DecimalMax("500.0")
    private Double targetWeightKg;   // optional
}
