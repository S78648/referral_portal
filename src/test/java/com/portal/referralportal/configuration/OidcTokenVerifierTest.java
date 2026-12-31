package com.portal.referralportal.configuration;

import com.portal.referralportal.dto.request.SsoLoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OidcTokenVerifierTest {

    @Test
    void resolveVerifiedEmail_allowsEmailOnlyWhenTokenNotRequired() {
        OidcTokenVerifier verifier = new OidcTokenVerifier(false, "");
        String email = verifier.resolveVerifiedEmail(new SsoLoginRequest("Alice@Portal.Local"));
        assertEquals("alice@portal.local", email);
    }

    @Test
    void resolveVerifiedEmail_rejectsMissingTokenWhenRequired() {
        OidcTokenVerifier verifier = new OidcTokenVerifier(true, "my-client-id");
        assertThrows(BadCredentialsException.class,
                () -> verifier.resolveVerifiedEmail(new SsoLoginRequest("alice@portal.local")));
    }

    @Test
    void resolveVerifiedEmail_rejectsUnsupportedProvider() {
        OidcTokenVerifier verifier = new OidcTokenVerifier(true, "");
        assertThrows(BadCredentialsException.class,
                () -> verifier.resolveVerifiedEmail(new SsoLoginRequest("alice@portal.local", "UNKNOWN", "fake-token")));
    }
}
