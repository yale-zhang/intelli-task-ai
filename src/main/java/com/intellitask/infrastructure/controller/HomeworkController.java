package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.HomeworkService;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.HomeworkTaskDTO;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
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
public class HomeworkController {
    
    @Autowired
    private HomeworkService homeworkService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    @PostMapping("/homework_tasks")
    @PreAuthorize("hasAuthority('homework:create') or #homeworkTaskDTO.userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<HomeworkTask>> upsertHomeworkTask(@Valid @RequestBody HomeworkTaskDTO homeworkTaskDTO,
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
    public ResponseEntity<ApiResponse<List<HomeworkTask>>> getHomeworkTasksByUserId(@RequestParam String user_id) {
        List<HomeworkTask> tasks = homeworkService.getHomeworkTasksByUserId(user_id);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
    
    @GetMapping("/homework_tasks/{taskId}")
    @PreAuthorize("hasAuthority('homework:read')")
    public ResponseEntity<ApiResponse<HomeworkTask>> getHomeworkTaskById(@PathVariable String taskId,
                                                                         Authentication authentication) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        assertOwnerOrAuthority(authentication, task.getUser().getId(), "homework:read");
        return ResponseEntity.ok(ApiResponse.success(task));
    }
    
    @PostMapping("/homework_tasks/{taskId}/submit")
    @PreAuthorize("hasAuthority('homework:update') or hasAuthority('homework:read')")
    public ResponseEntity<ApiResponse<HomeworkTask>> submitHomework(@PathVariable String taskId,
                                                                    Authentication authentication) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        assertOwnerOrAuthority(authentication, task.getUser().getId(), "homework:update");
        HomeworkTask updatedTask = homeworkService.submitHomework(taskId);
        return ResponseEntity.ok(ApiResponse.success(updatedTask));
    }
    
    @PostMapping("/homework_tasks/{taskId}/grade")
    @PreAuthorize("hasAuthority('homework:grade') or hasAuthority('homework:update')")
    public ResponseEntity<ApiResponse<HomeworkTask>> gradeHomework(@PathVariable String taskId,
                                                                   @RequestBody String resultJson,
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
