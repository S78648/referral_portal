package com.portal.referralportal.dto.custom;

import java.util.Date;

public record JourneyStage(
        String stageName,
        Date passedDate,
        String status
) {}
