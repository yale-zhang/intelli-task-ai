package com.intellitask.application.service.impl;

import com.intellitask.application.service.LearningPlanService;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.intellitask.infrastructure.repository.LearningPlanRepository;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class LearningPlanServiceImpl implements LearningPlanService {
    
    @Autowired
    private LearningPlanRepository learningPlanRepository;
    
    @Autowired
    private HomeworkTaskRepository homeworkTaskRepository;
    
    @Autowired
    private AIService aiService;

    @Override
    @Transactional
    public LearningPlan upsertLearningPlan(LearningPlan learningPlan) {
        log.info("更新学习计划, planId: {}, userId: {}", learningPlan.getId(), learningPlan.getUser().getId());
        LearningPlan result = learningPlanRepository.save(learningPlan);
        log.info("学习计划更新成功, planId: {}", learningPlan.getId());
        return result;
    }

    @Override
    public LearningPlan getLearningPlanBySourceTaskId(String sourceTaskId) {
        log.debug("查询学习计划, sourceTaskId: {}", sourceTaskId);
        return learningPlanRepository.findBySourceTaskId(sourceTaskId)
                .orElseThrow(() -> {
                    log.warn("学习计划不存在, sourceTaskId: {}", sourceTaskId);
                    return new BusinessException(ErrorCode.LEARNING_PLAN_NOT_FOUND);
                });
    }

    @Override
    public List<LearningPlan> getLearningPlansByUserId(String userId) {
        log.debug("查询用户学习计划列表, userId: {}", userId);
        return learningPlanRepository.findByUserId(userId);
    }

    @Override
    public LearningPlan getLearningPlanById(String planId) {
        log.debug("查询学习计划, planId: {}", planId);
        return learningPlanRepository.findById(planId)
                .orElseThrow(() -> {
                    log.warn("学习计划不存在, planId: {}", planId);
                    return new BusinessException(ErrorCode.LEARNING_PLAN_NOT_FOUND);
                });
    }

    @Override
    @Transactional
    public LearningPlan generateLearningPlanFromHomework(HomeworkTask homeworkTask, String lang) {
        log.info("生成学习计划, taskId: {}, userId: {}", homeworkTask.getId(), homeworkTask.getUser().getId());
        LearningPlan learningPlan = aiService.analyzeHomeworkAndGeneratePlan(homeworkTask, lang);
        LearningPlan result = learningPlanRepository.save(learningPlan);
        log.info("学习计划生成成功, planId: {}, taskId: {}", result.getId(), homeworkTask.getId());
        return result;
    }

    @Override
    @Transactional
    public LearningPlan generateLearningPlanByTaskId(String taskId, String lang) {
        log.info("根据作业ID生成学习计划, taskId: {}", taskId);
        HomeworkTask homeworkTask = homeworkTaskRepository.findById(taskId)
                .orElseThrow(() -> {
                    log.warn("作业任务不存在, taskId: {}", taskId);
                    return new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
                });
        
        return generateLearningPlanFromHomework(homeworkTask, lang);
    }
}