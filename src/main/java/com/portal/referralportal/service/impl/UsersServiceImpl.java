package com.portal.referralportal.service.impl;

import com.portal.referralportal.configuration.OidcTokenVerifier;
import com.portal.referralportal.dto.request.SsoLoginRequest;
import com.portal.referralportal.dto.response.AuthResponse;
import com.portal.referralportal.model.Users;
import com.portal.referralportal.repository.UsersRepository;
import com.portal.referralportal.service.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersRepository usersRepository;
    private final JwtServiceImpl jwtService;
    private final OidcTokenVerifier oidcTokenVerifier;

    @Override
    public AuthResponse processSsoUser(SsoLoginRequest request) {

        // 1. Verify SSO token (when provided or when app.auth.require-sso-token=true)
        String email = oidcTokenVerifier.resolveVerifiedEmail(request);

        // 2. Check DB for existing user created by admin
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not registered. Contact admin."));

        // 3. Update login info
        user.setStatus("ACTIVE");
        if (request.provider() != null && !request.provider().isBlank()) {
            user.setProvider(request.provider().trim().toUpperCase());
        }
        user.setLastLogin(new Date());
        user.setUpdatedDate(new Date());

        usersRepository.save(user);

        // 4. Generate JWT
        String token = jwtService.generateToken(user);

        // 5. Return Auth Response
        return new AuthResponse(
                user.getId(),
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                token
        );
    }
}
