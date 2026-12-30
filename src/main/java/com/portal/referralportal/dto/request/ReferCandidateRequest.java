package com.portal.referralportal.dto.request;

public record ReferCandidateRequest(
        String name,
        String email,
        String phone,
        Long referralOfferId,
        Long referrerId
) {}

