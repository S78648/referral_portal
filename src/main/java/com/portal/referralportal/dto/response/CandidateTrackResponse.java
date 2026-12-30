package com.portal.referralportal.dto.response;

import java.util.Date;

public record CandidateTrackResponse(
        Long candidateId,
        String candidateName,
        String email,
        String country,
        String position,
        String employmentStatus,
        String currentStage,
        String type,
        Date referredDate
) {}

