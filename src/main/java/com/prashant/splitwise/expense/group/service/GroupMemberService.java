package com.prashant.splitwise.expense.group.service;

import com.prashant.splitwise.auth.user.User;
import com.prashant.splitwise.auth.user.UserService;
import com.prashant.splitwise.common.exception.RecordNotFoundException;
import com.prashant.splitwise.common.exception.ResourceConflictException;
import com.prashant.splitwise.expense.group.dto.AddGroupMemberRequest;
import com.prashant.splitwise.expense.group.dto.GroupMemberResponse;
import com.prashant.splitwise.expense.group.entity.Group;
import com.prashant.splitwise.expense.group.entity.GroupMember;
import com.prashant.splitwise.expense.group.repository.GroupMemberRepository;
import com.prashant.splitwise.expense.group.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Uses GroupRepository (not GroupService) to load groups, because GroupService
 * already depends on this class; going through GroupService would be circular.
 */
@Service
@RequiredArgsConstructor
public class GroupMemberService {

    private final GroupMemberRepository groupMemberRepository;
    private final GroupRepository groupRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public boolean isMember(UUID groupId, UUID userId) {
        return groupMemberRepository.existsByGroupIdAndUserId(groupId, userId);
    }

    /** Used by GroupService when a group is created. */
    @Transactional
    public void addMembers(Group group, Collection<UUID> userIds) {
        var users = userService.getUserEntities(userIds);
        var members = users.stream()
                .map(user -> GroupMember.builder().group(group).user(user).build())
                .toList();
        groupMemberRepository.saveAll(members);
    }

    @Transactional(readOnly = true)
    public List<GroupMemberResponse> getMembers(UUID groupId, UUID currentUserId) {
        requireGroupForMember(groupId, currentUserId);
        return groupMemberRepository.findByGroupIdOrderByJoinedAtAsc(groupId).stream()
                .map(GroupMemberResponse::from)
                .toList();
    }

    @Transactional
    public GroupMemberResponse addMember(UUID groupId, AddGroupMemberRequest request, UUID currentUserId) {
        var group = requireGroupForMember(groupId, currentUserId);
        if (isMember(groupId, request.userId())) {
            throw new ResourceConflictException("User is already a member of this group");
        }
        var user = userService.getUserEntity(request.userId());
        var member = GroupMember.builder().group(group).user(user).build();
        return GroupMemberResponse.from(groupMemberRepository.save(member));
    }

    @Transactional
    public void removeMember(UUID groupId, UUID userId, UUID currentUserId) {
        requireGroupForMember(groupId, currentUserId);
        GroupMember member = groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new RecordNotFoundException("User is not a member of this group"));
        // TODO(balance package): block removal while the member has an unsettled balance
        groupMemberRepository.delete(member);
    }

    private Group requireGroupForMember(UUID groupId, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RecordNotFoundException("Group not found with id: " + groupId));
        if (!isMember(groupId, userId)) {
            throw new RecordNotFoundException("Group not found with id: " + groupId);
        }
        return group;
    }
}