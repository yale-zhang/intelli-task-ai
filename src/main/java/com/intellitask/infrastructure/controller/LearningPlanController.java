package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.LearningPlanService;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.infrastructure.dto.LearningPlanDTO;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学习计划控制器
 */
@RestController
@RequestMapping("/rest/v1")
public class LearningPlanController {
    
    @Autowired
    private LearningPlanService learningPlanService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    /**
     * 创建或更新学习计划
     */
    @PostMapping("/learning_plans")
    public ResponseEntity<LearningPlan> upsertLearningPlan(@RequestBody LearningPlanDTO learningPlanDTO) {
        UserProfile user = userProfileRepository.findById(learningPlanDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LearningPlan learningPlan = LearningPlan.builder()
                .id(learningPlanDTO.getId())
                .user(user)
                .sourceTaskId(learningPlanDTO.getSourceTaskId())
                .focusArea(learningPlanDTO.getFocusArea())
                .deepAnalysis(learningPlanDTO.getDeepAnalysis())
                .tasks(learningPlanDTO.getTasks())
                .createdAt(learningPlanDTO.getCreatedAt())
                .build();
        
        LearningPlan updatedPlan = learningPlanService.upsertLearningPlan(learningPlan);
        return ResponseEntity.status(201).body(updatedPlan);
    }
    
    /**
     * 根据源作业ID获取学习计划
     */
    @GetMapping("/learning_plans")
    public ResponseEntity<LearningPlan> getLearningPlanBySourceTaskId(@RequestParam String source_task_id) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanBySourceTaskId(source_task_id);
        return ResponseEntity.ok(learningPlan);
    }
    
    /**
     * 获取用户学习计划列表
     */
    @GetMapping("/learning_plans/user/{userId}")
    public ResponseEntity<List<LearningPlan>> getLearningPlansByUserId(@PathVariable String userId) {
        List<LearningPlan> plans = learningPlanService.getLearningPlansByUserId(userId);
        return ResponseEntity.ok(plans);
    }
    
    /**
     * 获取学习计划详情
     */
    @GetMapping("/learning_plans/{planId}")
    public ResponseEntity<LearningPlan> getLearningPlanById(@PathVariable String planId) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanById(planId);
        return ResponseEntity.ok(learningPlan);
    }
    
    /**
     * 根据作业ID生成学习计划
     */
    @PostMapping("/learning_plans/generate/{taskId}")
    public ResponseEntity<LearningPlan> generateLearningPlan(@PathVariable String taskId, 
                                                             @RequestParam(defaultValue = "zh") String lang) {
        LearningPlan learningPlan = learningPlanService.generateLearningPlanByTaskId(taskId, lang);
        return ResponseEntity.status(201).body(learningPlan);
    }
}