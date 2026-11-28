package com.prashant.splitwise.expense.group.dto;

import com.prashant.splitwise.expense.group.entity.Group;

import java.time.Instant;
import java.util.UUID;

public record GroupResponse(
        UUID id,
        String name,
        String description,
        String currency,
        UUID createdById,
        Instant createdAt,
        Instant updatedAt
) {

    public static GroupResponse from(Group group) {
        return new GroupResponse(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getCurrency(),
                group.getCreatedBy().getId(),   // reading the id of a lazy proxy doesn't hit the DB
                group.getCreatedAt(),
                group.getUpdatedAt()
        );
    }
}