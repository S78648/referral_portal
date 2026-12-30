package com.portal.referralportal.controller;

import com.portal.referralportal.dto.request.SsoLoginRequest;
import com.portal.referralportal.dto.response.AuthResponse;
import com.portal.referralportal.service.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class SsoController {

    private final UsersService usersService;

    @PostMapping("/sso-login")
    public ResponseEntity<AuthResponse> ssoLogin(@RequestBody SsoLoginRequest request) {
        return ResponseEntity.ok(usersService.processSsoUser(request));
    }
}

