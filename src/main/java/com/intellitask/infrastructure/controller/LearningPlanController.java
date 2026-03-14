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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "学习计划", description = "AI 生成和管理学习计划接口")
public class LearningPlanController {
    
    @Autowired
    private LearningPlanService learningPlanService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private HomeworkTaskRepository homeworkTaskRepository;

    @PostMapping("/learning_plans")
    @PreAuthorize("hasAuthority('learning_plan:create') or #learningPlanDTO.userId == authentication.principal.id")
    @Operation(summary = "创建/更新学习计划", description = "创建或更新用户的学习计划")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "创建成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<LearningPlan>> upsertLearningPlan(
            @Parameter(description = "学习计划信息", required = true) @Valid @RequestBody LearningPlanDTO learningPlanDTO,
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
    @Operation(summary = "获取学习计划", description = "根据源任务 ID 获取学习计划")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "学习计划不存在")
    })
    public ResponseEntity<ApiResponse<LearningPlan>> getLearningPlanBySourceTaskId(
            @Parameter(description = "源任务 ID", required = true) @RequestParam String source_task_id,
            Authentication authentication) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanBySourceTaskId(source_task_id);
        assertUserOrAuthority(authentication, learningPlan.getUser().getId(), "learning_plan:read");
        return ResponseEntity.ok(ApiResponse.success(learningPlan));
    }
    
    @GetMapping("/learning_plans/user/{userId}")
    @PreAuthorize("hasAuthority('learning_plan:read') or #userId == authentication.principal.id")
    @Operation(summary = "获取用户学习计划列表", description = "获取指定用户的所有学习计划")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<List<LearningPlan>>> getLearningPlansByUserId(
            @Parameter(description = "用户 ID", required = true) @PathVariable String userId) {
        List<LearningPlan> plans = learningPlanService.getLearningPlansByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(plans));
    }
    
    @GetMapping("/learning_plans/{planId}")
    @PreAuthorize("hasAuthority('learning_plan:read')")
    @Operation(summary = "获取学习计划详情", description = "获取指定学习计划的详细信息")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "学习计划不存在")
    })
    public ResponseEntity<ApiResponse<LearningPlan>> getLearningPlanById(
            @Parameter(description = "学习计划 ID", required = true) @PathVariable String planId,
            Authentication authentication) {
        LearningPlan learningPlan = learningPlanService.getLearningPlanById(planId);
        assertUserOrAuthority(authentication, learningPlan.getUser().getId(), "learning_plan:read");
        return ResponseEntity.ok(ApiResponse.success(learningPlan));
    }
    
    @PostMapping("/learning_plans/generate/{taskId}")
    @PreAuthorize("hasAuthority('learning_plan:create') or hasAuthority('learning_plan:update')")
    @Operation(summary = "AI 生成学习计划", description = "根据作业任务 AI 自动生成个性化学习计划")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "生成成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "作业任务不存在")
    })
    public ResponseEntity<ApiResponse<LearningPlan>> generateLearningPlan(
            @Parameter(description = "作业任务 ID", required = true) @PathVariable String taskId,
            @Parameter(description = "语言 (zh/en)", required = false) @RequestParam(defaultValue = "zh") String lang,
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
