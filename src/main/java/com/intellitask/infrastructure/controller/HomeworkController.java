package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.HomeworkService;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.HomeworkTaskDTO;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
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
@Tag(name = "作业管理", description = "作业 CRUD、提交、批改接口")
public class HomeworkController {
    
    @Autowired
    private HomeworkService homeworkService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    @PostMapping("/homework_tasks")
    @PreAuthorize("hasAuthority('homework:create') or #homeworkTaskDTO.userId == authentication.principal.id")
    @Operation(summary = "创建/更新作业", description = "创建新作业或更新现有作业")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "操作成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<HomeworkTask>> upsertHomeworkTask(
            @Parameter(description = "作业信息", required = true) @Valid @RequestBody HomeworkTaskDTO homeworkTaskDTO,
                                                                        Authentication authentication) {
        assertUserOrAuthority(authentication, homeworkTaskDTO.getUserId(), "homework:create");
        UserProfile user = userProfileRepository.findById(homeworkTaskDTO.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        
        HomeworkTask homeworkTask = HomeworkTask.builder()
                .id(homeworkTaskDTO.getId())
                .user(user)
                .title(homeworkTaskDTO.getTitle())
                .subject(homeworkTaskDTO.getSubject())
                .category(homeworkTaskDTO.getCategory())
                .status(homeworkTaskDTO.getStatus())
                .content(homeworkTaskDTO.getContent())
                .deadline(homeworkTaskDTO.getDeadline())
                .source(homeworkTaskDTO.getSource())
                .submissionImage(homeworkTaskDTO.getSubmissionImage())
                .result(homeworkTaskDTO.getResult())
                .timestamp(homeworkTaskDTO.getTimestamp())
                .build();
        
        HomeworkTask updatedTask = homeworkService.upsertHomeworkTask(homeworkTask);
        return ResponseEntity.status(201).body(ApiResponse.success(updatedTask));
    }
    
    @GetMapping("/homework_tasks")
    @PreAuthorize("hasAuthority('homework:read') or #user_id == authentication.principal.id")
    @Operation(summary = "获取用户作业列表", description = "获取指定用户的所有作业")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<List<HomeworkTask>>> getHomeworkTasksByUserId(
            @Parameter(description = "用户 ID", required = true) @RequestParam String user_id) {
        List<HomeworkTask> tasks = homeworkService.getHomeworkTasksByUserId(user_id);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/homework_tasks/{taskId}")
    @PreAuthorize("hasAuthority('homework:read')")
    @Operation(summary = "获取作业详情", description = "获取指定作业的详细信息")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "作业不存在")
    })
    public ResponseEntity<ApiResponse<HomeworkTask>> getHomeworkTaskById(
            @Parameter(description = "作业 ID", required = true) @PathVariable String taskId,
            Authentication authentication) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        assertOwnerOrAuthority(authentication, task.getUser().getId(), "homework:read");
        return ResponseEntity.ok(ApiResponse.success(task));
    }
    
    @PostMapping("/homework_tasks/{taskId}/submit")
    @PreAuthorize("hasAuthority('homework:update') or hasAuthority('homework:read')")
    @Operation(summary = "提交作业", description = "提交作业进行批改")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "提交成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "作业不存在")
    })
    public ResponseEntity<ApiResponse<HomeworkTask>> submitHomework(
            @Parameter(description = "作业 ID", required = true) @PathVariable String taskId,
            Authentication authentication) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        assertOwnerOrAuthority(authentication, task.getUser().getId(), "homework:update");
        HomeworkTask updatedTask = homeworkService.submitHomework(taskId);
        return ResponseEntity.ok(ApiResponse.success(updatedTask));
    }
    
    @PostMapping("/homework_tasks/{taskId}/grade")
    @PreAuthorize("hasAuthority('homework:grade') or hasAuthority('homework:update')")
    @Operation(summary = "批改作业", description = "批改作业并返回结果")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "批改成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "作业不存在")
    })
    public ResponseEntity<ApiResponse<HomeworkTask>> gradeHomework(
            @Parameter(description = "作业 ID", required = true) @PathVariable String taskId,
            @Parameter(description = "批改结果 JSON", required = true) @RequestBody String resultJson,
            Authentication authentication) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        assertOwnerOrAuthority(authentication, task.getUser().getId(), "homework:grade");
        HomeworkTask updatedTask = homeworkService.gradeHomework(taskId, resultJson);
        return ResponseEntity.ok(ApiResponse.success(updatedTask));
    }

    private void assertUserOrAuthority(Authentication authentication, String userId, String authority) {
        if (hasAuthority(authentication, authority)) return;
        String principalId = extractPrincipalId(authentication);
        if (principalId == null || !principalId.equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private void assertOwnerOrAuthority(Authentication authentication, String ownerId, String authority) {
        if (hasAuthority(authentication, authority)) return;
        String principalId = extractPrincipalId(authentication);
        if (principalId == null || !principalId.equals(ownerId)) {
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
