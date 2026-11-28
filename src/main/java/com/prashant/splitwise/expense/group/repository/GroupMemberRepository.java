package com.prashant.splitwise.expense.group.repository;

import com.prashant.splitwise.expense.group.entity.GroupMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {

    boolean existsByGroupIdAndUserId(UUID groupId, UUID userId);

    Optional<GroupMember> findByGroupIdAndUserId(UUID groupId, UUID userId);

    @EntityGraph(attributePaths = "user")   // load users in the same query (no N+1)
    List<GroupMember> findByGroupIdOrderByJoinedAtAsc(UUID groupId);

}