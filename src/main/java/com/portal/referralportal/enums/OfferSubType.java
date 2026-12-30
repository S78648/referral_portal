package com.portal.referralportal.enums;

public enum OfferSubType {
    NONE,
    SPOT_ON,
    MILESTONE;

    public static OfferSubType fromString(String value) {
        if (value == null) return NONE;
        try {
            return OfferSubType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return NONE; // fallback for unknown values
        }
    }
}
