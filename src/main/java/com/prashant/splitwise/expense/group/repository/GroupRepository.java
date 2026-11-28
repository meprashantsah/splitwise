package com.prashant.splitwise.expense.group.repository;

import com.prashant.splitwise.expense.group.entity.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface GroupRepository extends JpaRepository<Group, UUID> {

    @Query("""
            select g from Group g
            where g.id in (select m.group.id from GroupMember m where m.user.id = :userId)
            """)
    Page<Group> findGroupsOfUser(@Param("userId") UUID userId, Pageable pageable);

}