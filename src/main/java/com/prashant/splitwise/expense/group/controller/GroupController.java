package com.prashant.splitwise.expense.group.controller;

import com.prashant.splitwise.common.pagination.PageResponse;
import com.prashant.splitwise.expense.group.dto.CreateGroupRequest;
import com.prashant.splitwise.expense.group.dto.GroupResponse;
import com.prashant.splitwise.expense.group.dto.UpdateGroupRequest;
import com.prashant.splitwise.expense.group.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

// TODO(auth module): replace the X-User-Id header with the authenticated user from the JWT
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@RequestHeader("X-User-Id") UUID currentUserId,
                                     @Valid @RequestBody CreateGroupRequest request) {
        return groupService.createGroup(request, currentUserId);
    }

    @GetMapping
    public PageResponse<GroupResponse> getMyGroups(@RequestHeader("X-User-Id") UUID currentUserId,
                                                   Pageable pageable) {
        return groupService.getMyGroups(currentUserId, pageable);
    }

    @GetMapping("/{groupId}")
    public GroupResponse getGroup(@RequestHeader("X-User-Id") UUID currentUserId,
                                  @PathVariable UUID groupId) {
        return groupService.getGroup(groupId, currentUserId);
    }

    @PutMapping("/{groupId}")
    public GroupResponse updateGroup(@RequestHeader("X-User-Id") UUID currentUserId,
                                     @PathVariable UUID groupId,
                                     @Valid @RequestBody UpdateGroupRequest request) {
        return groupService.updateGroup(groupId, request, currentUserId);
    }
}