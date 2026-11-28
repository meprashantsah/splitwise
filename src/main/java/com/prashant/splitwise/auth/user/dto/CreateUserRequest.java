package com.prashant.splitwise.auth.user.dto;

import com.prashant.splitwise.common.validation.ValidCurrency;
import com.prashant.splitwise.common.validation.ValidTimeZone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Size(max = 100)
        String name,

        @NotBlank @Email @Size(max = 255)
        String email,

        @Size(max = 100)
        String upiId,

        @ValidTimeZone
        String timeZone,          // optional, defaults to "UTC"

        @ValidCurrency
        String defaultCurrency    // optional, defaults to "INR"
) {
}