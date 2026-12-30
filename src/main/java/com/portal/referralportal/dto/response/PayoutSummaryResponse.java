package com.portal.referralportal.dto.response;

public record PayoutSummaryResponse(
        String type,
        Long typeCandidates,
        Double typePercentage,
        Long hiredCandidates,
        Double hiredPercentage,
        Double totalReferralAmount,
        Double pendingAmount,
        Double totalPercentage
) {}
