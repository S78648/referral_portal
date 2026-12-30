package com.portal.referralportal.dto.response;

public record AuthResponse(
        Long id,
        Long userId,
        String name,
        String email,
        String role,
        String status,
        String jwtToken
) {}
