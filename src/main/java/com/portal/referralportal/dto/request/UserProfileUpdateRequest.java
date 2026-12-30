package com.portal.referralportal.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserProfileUpdateRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Invalid email format") String email,
        @NotBlank(message = "Country is required") String country,
        String status
) {}

