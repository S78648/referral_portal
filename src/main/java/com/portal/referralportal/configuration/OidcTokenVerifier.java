package com.portal.referralportal.configuration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.referralportal.dto.request.SsoLoginRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Verifies Google OIDC ID tokens and Microsoft Graph access tokens for SSO login.
 * Set app.auth.require-sso-token=true in production to disallow email-only login.
 */
@Component
public class OidcTokenVerifier {

    private final boolean requireSsoToken;
    private final String googleClientId;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public OidcTokenVerifier(
            @Value("${app.auth.require-sso-token:false}") boolean requireSsoToken,
            @Value("${app.auth.google-client-id:}") String googleClientId
    ) {
        this.requireSsoToken = requireSsoToken;
        this.googleClientId = googleClientId;
    }

    public String resolveVerifiedEmail(SsoLoginRequest request) {
        if (request == null) {
            throw new BadCredentialsException("Login request is required");
        }

        String token = request.idToken();
        boolean hasToken = token != null && !token.isBlank();

        if (!hasToken) {
            if (requireSsoToken) {
                throw new BadCredentialsException("SSO token is required for login");
            }
            if (request.email() == null || request.email().isBlank()) {
                throw new BadCredentialsException("Email is required for login");
            }
            return request.email().trim().toLowerCase();
        }

        String provider = request.provider() == null ? "GOOGLE" : request.provider().trim().toUpperCase();
        return switch (provider) {
            case "GOOGLE" -> verifyGoogleIdToken(token);
            case "OUTLOOK", "MICROSOFT", "AZURE" -> verifyMicrosoftAccessToken(token);
            default -> throw new BadCredentialsException("Unsupported SSO provider: " + provider);
        };
    }

    private String verifyGoogleIdToken(String idToken) {
        try {
            String encoded = URLEncoder.encode(idToken, StandardCharsets.UTF_8);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?id_token=" + encoded))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new BadCredentialsException("Invalid Google ID token");
            }

            JsonNode body = objectMapper.readTree(response.body());
            if (googleClientId != null && !googleClientId.isBlank()) {
                String aud = body.path("aud").asText("");
                if (!googleClientId.equals(aud)) {
                    throw new BadCredentialsException("Google ID token audience mismatch");
                }
            }

            boolean emailVerified = body.path("email_verified").asBoolean(false)
                    || "true".equalsIgnoreCase(body.path("email_verified").asText());
            String email = body.path("email").asText("");
            if (!emailVerified || email.isBlank()) {
                throw new BadCredentialsException("Google account email is not verified");
            }
            return email.trim().toLowerCase();
        } catch (BadCredentialsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadCredentialsException("Unable to verify Google ID token");
        }
    }

    private String verifyMicrosoftAccessToken(String accessToken) {
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://graph.microsoft.com/v1.0/me"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new BadCredentialsException("Invalid Microsoft SSO token");
            }

            JsonNode body = objectMapper.readTree(response.body());
            String email = body.path("mail").asText("");
            if (email.isBlank()) {
                email = body.path("userPrincipalName").asText("");
            }
            if (email.isBlank()) {
                throw new BadCredentialsException("Microsoft profile did not include an email address");
            }
            return email.trim().toLowerCase();
        } catch (BadCredentialsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadCredentialsException("Unable to verify Microsoft SSO token");
        }
    }
}
