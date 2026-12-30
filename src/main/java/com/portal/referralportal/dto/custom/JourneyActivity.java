package com.portal.referralportal.dto.custom;

import java.util.Date;

public record JourneyActivity(
        String activity,
        Date dateTime,
        String status
) {}
