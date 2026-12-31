package com.portal.referralportal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record JobDetailRequest(
        String reqId,
        @NotBlank(message = "Job name is required") String jobName,
        @NotBlank(message = "Location is required") String location,
        @NotBlank(message = "Country is required") String country,
        @NotBlank(message = "Job mode is required") String jobMode,
        @NotBlank(message = "Job type is required") String jobType,
        @NotBlank(message = "Position is required") String position,
        @NotNull(message = "Minimum salary is required") @PositiveOrZero(message = "Minimum salary must be non-negative") Double salaryMin,
        @NotNull(message = "Maximum salary is required") @Positive(message = "Maximum salary must be positive") Double salaryMax,
        String description
) {}


