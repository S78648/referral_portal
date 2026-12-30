package com.portal.referralportal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record Milestones(
        @NotBlank(message = "Stage order is required") Integer stageOrder,
        @NotBlank(message = "Stage name is required") String stageName,
        @NotNull(message = "Milestone amount is required") @Positive(message = "Milestone amount must be positive") Double amount,
        @NotNull(message = "incentive Type is required") String incentiveTpe,
        Long merchandiseId,
        Long merchandiseEligibilityPeriod
) {}


