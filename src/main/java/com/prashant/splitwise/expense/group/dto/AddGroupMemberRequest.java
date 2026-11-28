package com.prashant.splitwise.expense.group.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddGroupMemberRequest(
        @NotNull
        UUID userId
) {
}