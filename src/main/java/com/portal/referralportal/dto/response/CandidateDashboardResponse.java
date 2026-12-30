package com.portal.referralportal.dto.response;

import java.math.BigDecimal;
import java.util.Date;

public record CandidateDashboardResponse(
        String reqId,
        Long offerId,
        Long candidateId,
        String name,
        String email,
        String position,
        Date referralDate,
        Double amount,
        String phoneNumber,
        String location,
        String stage,
        String status,
        String referrerName
) {}


