package com.portal.referralportal.dto.request;

public record SsoLoginRequest(
        String email,      // required in dev email-only mode; derived from token when idToken is supplied
        String provider,   // optional: GOOGLE | OUTLOOK
        String idToken     // optional in dev, required when app.auth.require-sso-token=true
) {
    public SsoLoginRequest(String email) {
        this(email, null, null);
    }
}
