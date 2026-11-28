package com.prashant.splitwise.expense.group.dto;

import com.prashant.splitwise.expense.group.entity.GroupMember;

import java.time.Instant;
import java.util.UUID;

public record GroupMemberResponse(
        UUID userId,
        String name,
        String email,
        Instant joinedAt
) {

    public static GroupMemberResponse from(GroupMember member) {
        return new GroupMemberResponse(
                member.getUser().getId(),
                member.getUser().getName(),
                member.getUser().getEmail(),
                member.getJoinedAt()
        );
    }
}