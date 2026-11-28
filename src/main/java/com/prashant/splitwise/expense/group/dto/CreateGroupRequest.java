package com.prashant.splitwise.expense.group.dto;

import com.prashant.splitwise.common.validation.ValidCurrency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record CreateGroupRequest(
        @NotBlank @Size(max = 100)
        String name,

        @Size(max = 500)
        String description,

        @ValidCurrency
        String currency,          // optional, defaults to the creator's currency

        @Size(max = 50)
        Set<UUID> memberIds      // optional; the creator is always added
) {
}