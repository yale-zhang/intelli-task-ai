package com.intellitask.infrastructure.repository;

import com.intellitask.domain.model.AppSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 应用设置仓储接口
 */
@Repository
public interface AppSettingsRepository extends JpaRepository<AppSettings, String> {
}