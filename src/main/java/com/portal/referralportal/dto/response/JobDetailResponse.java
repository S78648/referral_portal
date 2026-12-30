package com.portal.referralportal.dto.response;

import com.portal.referralportal.model.JobDetail;

public record JobDetailResponse(JobDetail detail, String description) {
}
