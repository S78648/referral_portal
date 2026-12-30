package com.portal.referralportal.dto.response;


import com.portal.referralportal.dto.custom.JourneyActivity;
import com.portal.referralportal.dto.custom.JourneyStage;

import java.util.List;

public record CandidateJourneyResponse(
        List<JourneyStage> overview,
        List<JourneyActivity> detailedJourney
) {}
