package com.prashant.splitwise.auth.user.dto;

import com.prashant.splitwise.auth.user.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String upiId,
        String timeZone,
        String defaultCurrency,
        Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getUpiId(),
                user.getTimeZone(),
                user.getDefaultCurrency(),
                user.getCreatedAt()
        );
    }
}