package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.LearningPlanService;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.LearningPlanDTO;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class LearningPlanController {
    
    @Autowired
    private LearningPlanService learningPlanService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private HomeworkTaskRepository homeworkTaskRepository;

    @PostMapping("/learning_plans")
    @PreAuthorize("hasAuthority('learning_plan:create') or #learningPlanDTO.userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<LearningPlan>> upsertLearningPlan(@Valid @RequestBody LearningPlanDTO learningPlanDTO,
                                                                        Authentication authentication) {
        assertUserOrAuthority(authentication, learningPlanDTO.getUserId(), "learning_plan:create");
        UserProfile user = userProfileRepository.findById(learningPlanDTO.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        LearningPlan learningPlan = LearningPlan.builder()
                .id(learningPlanDTO.getId())
                .user(user)
                .sourceTaskId(learningPlanDTO.getSourceTaskId())
                .sourceTaskTitle(learningPlanDTO.getSourceTaskTitle())
                .sourceTaskSubject(learningPlanDTO.getSourceTaskSubject())
                .focusArea(learningPlanDTO.getFocusArea())
                .deepAnalysis(learningPlanDTO.getDeepAnalysis())
                .tasks(learningPlanDTO.getTasks())
                .createdAt(learningPlanDTO.getCreatedAt())
                .build();
        
        LearningPlan updatedPlan = learningPlanService.upsertLearningPlan(learningPlan);
        return ResponseEntity.status(201).body(ApiResponse.success(updatedPlan));
    }
    
    @GetMapping("/learning_plans")
    @PreAuthorize("hasAuthority('learning_plan:read')")
    public ResponseEntity<ApiResponse<LearningPlan>> getLearningPlanBySourceTaskId(@RequestParam String source_task_id,
                                                                                   Authentication authentication) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanBySourceTaskId(source_task_id);
        assertUserOrAuthority(authentication, learningPlan.getUser().getId(), "learning_plan:read");
        return ResponseEntity.ok(ApiResponse.success(learningPlan));
    }
    
    @GetMapping("/learning_plans/user/{userId}")
    @PreAuthorize("hasAuthority('learning_plan:read') or #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<List<LearningPlan>>> getLearningPlansByUserId(@PathVariable String userId) {
        List<LearningPlan> plans = learningPlanService.getLearningPlansByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(plans));
    }
    
    @GetMapping("/learning_plans/{planId}")
    @PreAuthorize("hasAuthority('learning_plan:read')")
    public ResponseEntity<ApiResponse<LearningPlan>> getLearningPlanById(@PathVariable String planId,
                                                                         Authentication authentication) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanById(planId);
        assertUserOrAuthority(authentication, learningPlan.getUser().getId(), "learning_plan:read");
        return ResponseEntity.ok(ApiResponse.success(learningPlan));
    }
    
    @PostMapping("/learning_plans/generate/{taskId}")
    @PreAuthorize("hasAuthority('learning_plan:create') or hasAuthority('learning_plan:update')")
    public ResponseEntity<ApiResponse<LearningPlan>> generateLearningPlan(@PathVariable String taskId, 
                                                             @RequestParam(defaultValue = "zh") String lang,
                                                             Authentication authentication) {
        var task = homeworkTaskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND));
        assertUserOrAuthority(authentication, task.getUser().getId(), "learning_plan:create");
        LearningPlan learningPlan = learningPlanService.generateLearningPlanByTaskId(taskId, lang);
        return ResponseEntity.status(201).body(ApiResponse.success(learningPlan));
    }

    private void assertUserOrAuthority(Authentication authentication, String userId, String authority) {
        if (hasAuthority(authentication, authority)) return;
        String principalId = extractPrincipalId(authentication);
        if (principalId == null || !principalId.equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        if (authentication == null) return false;
        Set<String> auths = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        return auths.contains(authority);
    }

    private String extractPrincipalId(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) return null;
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.intellitask.domain.model.User user) {
            return user.getId();
        }
        return authentication.getName();
    }
}
