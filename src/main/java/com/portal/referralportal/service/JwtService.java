package com.portal.referralportal.service;

import com.portal.referralportal.model.Users;

public interface JwtService {
    String generateToken(Users user);
    String extractEmail(String token);
    boolean isTokenValid(String token, Users user);
}

