package com.intellitask.infrastructure.repository;

import com.intellitask.domain.model.LearningPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 学习计划仓储接口
 */
@Repository
public interface LearningPlanRepository extends JpaRepository<LearningPlan, String> {
    
    /**
     * 根据源作业ID查询学习计划
     * @param sourceTaskId 源作业ID
     * @return 学习计划
     */
    Optional<LearningPlan> findBySourceTaskId(String sourceTaskId);
    
    /**
     * 根据用户ID查询学习计划列表
     * @param userId 用户ID
     * @return 学习计划列表
     */
    java.util.List<LearningPlan> findByUserId(String userId);
}