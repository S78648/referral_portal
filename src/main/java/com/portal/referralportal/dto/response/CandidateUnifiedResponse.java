package com.portal.referralportal.dto.response;

import java.util.Date;

public record CandidateUnifiedResponse(
        Long candidateId,
        Long offerId,
        String name,
        String email,
        String country,
        String position,
        String referrerName,
        String referralTypeStatus, // e.g. "Promotional Referral Program - Spot On"
        String currentStage,       // Candidate stage / milestone
        String status,             // Hired / Pending / Rejected// Job name
        Date referredDate,
        Double paidAmount,
        Double pendingAmount,// Used for Credit view
        Date creditDate,           // Used for Credit view
        String paymentStatus       // Used for Credit view
) {}

