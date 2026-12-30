package com.portal.referralportal.dto.response;
import java.math.BigDecimal;
import java.util.Date;

public record ReferralOfferResponse(
        String reqId,
        Long offerId,
        String offerType,
        String type,
        Date createDate,
        String jobPosition,
        String city,
        String country,
        String workMode,
        String employmentType,
        Double referralAmount,
        String description,
        Long totalReferrals,
        Date startTime,
        Date endTime,
        String NoOfPosition,
        Double minSalary,
        Double maxSalary
) {}


