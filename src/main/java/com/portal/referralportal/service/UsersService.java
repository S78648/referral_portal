package com.portal.referralportal.service;

import com.portal.referralportal.dto.request.SsoLoginRequest;
import com.portal.referralportal.dto.response.AuthResponse;

public interface UsersService {
    AuthResponse processSsoUser(SsoLoginRequest request);
}

