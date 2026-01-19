package com.intellitask.infrastructure.repository;

import com.intellitask.domain.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 用户资料仓储接口
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, String> {
}