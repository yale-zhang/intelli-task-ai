package com.intellitask.infrastructure.repository;

import com.intellitask.domain.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, com.intellitask.domain.model.UserRoleId> {

    List<UserRole> findByUserId(String userId);

    List<UserRole> findByRoleId(Long roleId);

    void deleteByUserId(String userId);
}
