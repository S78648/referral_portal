package com.portal.referralportal.enums;

public enum CandidateStatus {
    REFERRED,
    APPLIED,
    PENDING,
    COMPLETED,
    REJECTED,
    CANCELLED,
    PASSED,
    CREDITED,
    ON_PROCESS;

    public static CandidateStatus fromString(String stage) {
        if (stage == null) return PENDING;
        try {
            return CandidateStatus.valueOf(stage.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING; // fallback
        }
    }
}
