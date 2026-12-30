package com.portal.referralportal.dto.response;


import java.util.Date;

public record ReferralStatsResponse(
        Date referDate,
        Long overall_amount,
        Long credit_amount,
        Long pending_amount,
        Long potential_amount
) {}
