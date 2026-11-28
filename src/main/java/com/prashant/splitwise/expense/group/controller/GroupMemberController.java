package com.prashant.splitwise.expense.group.controller;

import com.prashant.splitwise.expense.group.dto.AddGroupMemberRequest;
import com.prashant.splitwise.expense.group.dto.GroupMemberResponse;
import com.prashant.splitwise.expense.group.service.GroupMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// TODO(auth module): replace the X-User-Id header with the authenticated user from the JWT
@RestController
@RequestMapping("/api/groups/{groupId}/members")
@RequiredArgsConstructor
public class GroupMemberController {

    private final GroupMemberService groupMemberService;

    @GetMapping
    public List<GroupMemberResponse> getMembers(@RequestHeader("X-User-Id") UUID currentUserId,
                                                @PathVariable UUID groupId) {
        return groupMemberService.getMembers(groupId, currentUserId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupMemberResponse addMember(@RequestHeader("X-User-Id") UUID currentUserId,
                                         @PathVariable UUID groupId,
                                         @Valid @RequestBody AddGroupMemberRequest request) {
        return groupMemberService.addMember(groupId, request, currentUserId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@RequestHeader("X-User-Id") UUID currentUserId,
                             @PathVariable UUID groupId,
                             @PathVariable UUID userId) {
        groupMemberService.removeMember(groupId, userId, currentUserId);
    }
}