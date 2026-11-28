package com.prashant.splitwise.expense.group.service;

import com.prashant.splitwise.auth.user.User;
import com.prashant.splitwise.auth.user.UserService;
import com.prashant.splitwise.common.exception.RecordNotFoundException;
import com.prashant.splitwise.common.pagination.PageResponse;
import com.prashant.splitwise.common.pagination.PageableUtils;
import com.prashant.splitwise.expense.group.dto.CreateGroupRequest;
import com.prashant.splitwise.expense.group.dto.GroupResponse;
import com.prashant.splitwise.expense.group.dto.UpdateGroupRequest;
import com.prashant.splitwise.expense.group.entity.Group;
import com.prashant.splitwise.expense.group.repository.GroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GroupService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "createdAt");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final GroupRepository groupRepository;
    private final GroupMemberService groupMemberService;
    private final UserService userService;

    @Transactional
    public GroupResponse createGroup(CreateGroupRequest request, UUID currentUserId) {
        var creator = userService.getUserEntity(currentUserId);

        var group = groupRepository.save(Group.builder()
                .name(request.name().trim())
                .description(request.description())
                .currency(request.currency() != null ? request.currency() : creator.getDefaultCurrency())
                .createdBy(creator)
                .build());

        Set<UUID> memberIds = new LinkedHashSet<>();
        memberIds.add(currentUserId);
        if (request.memberIds() != null) {
            memberIds.addAll(request.memberIds());
        }
        groupMemberService.addMembers(group, memberIds);

        return GroupResponse.from(group);
    }

    @Transactional(readOnly = true)
    public GroupResponse getGroup(UUID groupId, UUID currentUserId) {
        return GroupResponse.from(getGroupForMember(groupId, currentUserId));
    }

    @Transactional(readOnly = true)
    public PageResponse<GroupResponse> getMyGroups(UUID currentUserId, Pageable pageable) {
        Pageable safePageable = PageableUtils.sanitize(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        return PageResponse.from(groupRepository.findGroupsOfUser(currentUserId, safePageable), GroupResponse::from);
    }

    @Transactional
    public GroupResponse updateGroup(UUID groupId, UpdateGroupRequest request, UUID currentUserId) {
        Group group = getGroupForMember(groupId, currentUserId);
        group.setName(request.name().trim());
        group.setDescription(request.description());
        return GroupResponse.from(groupRepository.saveAndFlush(group)); // flush so updatedAt is current
    }

    /**
     * Returns the group only if the user is a member. Non-members get "not found",
     * so they can't discover which group ids exist.
     * Used by the expense and balance packages too.
     */
    @Transactional(readOnly = true)
    public Group getGroupForMember(UUID groupId, UUID userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> groupNotFound(groupId));
        if (!groupMemberService.isMember(groupId, userId)) {
            throw groupNotFound(groupId);
        }
        return group;
    }

    private static RecordNotFoundException groupNotFound(UUID groupId) {
        return new RecordNotFoundException("Group not found with id: " + groupId);
    }
}