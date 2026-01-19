package com.intellitask.application.service;

import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.model.HomeworkTask;

import java.util.List;

/**
 * 学习计划应用服务
 */
public interface LearningPlanService {
    /**
     * 创建或更新学习计划
     * @param learningPlan 学习计划
     * @return 更新后的学习计划
     */
    LearningPlan upsertLearningPlan(LearningPlan learningPlan);
    
    /**
     * 根据源作业ID获取学习计划
     * @param sourceTaskId 源作业ID
     * @return 学习计划
     */
    LearningPlan getLearningPlanBySourceTaskId(String sourceTaskId);
    
    /**
     * 获取用户学习计划列表
     * @param userId 用户ID
     * @return 学习计划列表
     */
    List<LearningPlan> getLearningPlansByUserId(String userId);
    
    /**
     * 获取学习计划详情
     * @param planId 学习计划ID
     * @return 学习计划详情
     */
    LearningPlan getLearningPlanById(String planId);
    
    /**
     * 根据作业分析生成学习计划
     * @param homeworkTask 作业任务
     * @param lang 语言
     * @return 生成的学习计划
     */
    LearningPlan generateLearningPlanFromHomework(HomeworkTask homeworkTask, String lang);
    
    /**
     * 根据作业ID生成学习计划
     * @param taskId 作业ID
     * @param lang 语言
     * @return 生成的学习计划
     */
    LearningPlan generateLearningPlanByTaskId(String taskId, String lang);
}