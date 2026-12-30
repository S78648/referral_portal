package com.portal.referralportal.dto.request;

import com.portal.referralportal.enums.OfferSubType;
import com.portal.referralportal.enums.OfferType;

import java.util.List;

import jakarta.validation.constraints.*;

public record ReferralOfferRequest(

        @NotNull(message = "Request ID is required") String reqId,

        @NotNull(message = "Offer subtype is required") OfferSubType type,

        @NotNull(message = "Offer type is required") OfferType offerType,

        Double amount,

        @NotNull(message = "Recruiter ID is required") Long recruiterId,

        String startDate,

        String endDate,

        Long timePeriod,

        String programName,

        Long merchandiseId,

        Long merchandiseEligibilityPeriod,

        String incentiveType,

        List<Milestones> milestones
) {}




