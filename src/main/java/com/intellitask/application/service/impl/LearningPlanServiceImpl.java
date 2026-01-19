package com.intellitask.application.service.impl;

import com.intellitask.application.service.LearningPlanService;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.repository.LearningPlanRepository;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学习计划服务实现类
 */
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
        return learningPlanRepository.save(learningPlan);
    }

    @Override
    public LearningPlan getLearningPlanBySourceTaskId(String sourceTaskId) {
        return learningPlanRepository.findBySourceTaskId(sourceTaskId)
                .orElseThrow(() -> new RuntimeException("Learning plan not found"));
    }

    @Override
    public List<LearningPlan> getLearningPlansByUserId(String userId) {
        return learningPlanRepository.findByUserId(userId);
    }

    @Override
    public LearningPlan getLearningPlanById(String planId) {
        return learningPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Learning plan not found"));
    }

    @Override
    @Transactional
    public LearningPlan generateLearningPlanFromHomework(HomeworkTask homeworkTask, String lang) {
        // 使用AI服务生成学习计划
        LearningPlan learningPlan = aiService.analyzeHomeworkAndGeneratePlan(homeworkTask, lang);
        return learningPlanRepository.save(learningPlan);
    }

    @Override
    @Transactional
    public LearningPlan generateLearningPlanByTaskId(String taskId, String lang) {
        // 获取作业任务
        HomeworkTask homeworkTask = homeworkTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Homework task not found"));
        
        // 生成学习计划
        return generateLearningPlanFromHomework(homeworkTask, lang);
    }
}