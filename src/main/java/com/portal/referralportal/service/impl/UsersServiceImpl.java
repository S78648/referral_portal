package com.portal.referralportal.service.impl;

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

    @Override
    public AuthResponse processSsoUser(SsoLoginRequest request) {

        // 1️⃣ Read email
        String email = request.email();

        // 2️⃣ Check DB for existing user created by admin
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not registered. Contact admin."));

        // 3️⃣ Update login info
        user.setStatus("ACTIVE");
        user.setLastLogin(new Date());
        user.setUpdatedDate(new Date());

        usersRepository.save(user);

        // 4️⃣ Generate JWT
        String token = jwtService.generateToken(user);

        // 5️⃣ Return Auth Response
        return new AuthResponse(
                user.getId(),
                user.getUserId(), // main id of  - employee/recruiter/admin
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                token
        );
    }
}

